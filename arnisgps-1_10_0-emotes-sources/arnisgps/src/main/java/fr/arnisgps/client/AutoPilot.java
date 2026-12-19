package fr.arnisgps.client;

import fr.arnisgps.geo.AutoPilotCore;
import fr.arnisgps.geo.GeoMapper;
import fr.arnisgps.geo.RouteData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.MovementInputUpdateEvent;

/**
 * Pilote automatique pour les voitures du mod Automobility (aucune dépendance de compilation : on reconnaît la voiture
 * par son identifiant "automobility:automobile" et on remplace simplement les touches du joueur avant qu'Automobility
 * ne les lise). Tout est côté client, rien à installer sur le serveur.
 *
 * <p>Fonctionnement : le joueur choisit une destination sur le GPS, monte dans une voiture, active le pilote (touche C).
 * La voiture suit alors l'itinéraire calculé par ArnisGPS. Désactivation : touche C, ou quitter la voiture.
 */
public final class AutoPilot {
    private static final ResourceLocation AUTOMOBILE = new ResourceLocation("automobility", "automobile");

    private static volatile boolean enabled;
    private static boolean ridden;          // on a déjà été au volant depuis l'activation
    private static boolean engaged;         // la voiture est réellement pilotée ce tick (pour le HUD / les flèches)
    private static int holdTicks;
    private static boolean hadDest;       // une destination a existé depuis l'activation (sert à détecter l'arrivée)

    private static final AutoPilotCore CORE = new AutoPilotCore();
    private static RouteData coreRoute;
    private static GeoMapper coreMapper;

    private static boolean haveLast;
    private static double lastX, lastZ, speed;   // vitesse en blocs/tick
    private static AutoPilotCore.Controls last = new AutoPilotCore.Controls();

    private AutoPilot() {}

    // ------------------------------------------------------------------ état (utile pour le HUD / les flèches)

    /** Le joueur a activé le pilote (même s'il n'est pas encore dans une voiture). */
    public static boolean enabled() { return enabled; }

    /** La voiture est pilotée en ce moment. */
    public static boolean engaged() { return enabled && engaged; }

    /** Vitesse actuelle de la voiture (blocs/tick). */
    public static double speedBlocksPerTick() { return speed; }

    /** Dernière décision (distance restante, vitesse visée...). */
    public static AutoPilotCore.Controls last() { return last; }

    // ------------------------------------------------------------------ commandes

    public static void toggle(Minecraft mc) {
        if (enabled) disable(mc, true);
        else enable(mc);
    }

    public static void enable(Minecraft mc) {
        enabled = true;
        ridden = false;
        engaged = false;
        holdTicks = 0;
        hadDest = false;
        haveLast = false;
        speed = 0;
        if (mc.player == null) return;
        String key;
        if (!ArnisGpsClient.hasDestination()) key = "gui.arnisgps.autopilot.on_no_dest";
        else if (!isDrivingAutomobile(mc.player)) key = "gui.arnisgps.autopilot.on_no_car";
        else key = "gui.arnisgps.autopilot.on";
        mc.player.displayClientMessage(Component.translatable(key), true);
    }

    public static void disable(Minecraft mc, boolean message) {
        boolean was = enabled;
        enabled = false;
        engaged = false;
        ridden = false;
        holdTicks = 0;
        hadDest = false;
        haveLast = false;
        if (was && message && mc != null && mc.player != null) {
            mc.player.displayClientMessage(Component.translatable("gui.arnisgps.autopilot.off"), true);
        }
    }

    /** Déconnexion : on repart de zéro. */
    public static void reset() {
        enabled = false;
        engaged = false;
        ridden = false;
        haveLast = false;
        speed = 0;
        coreRoute = null;
        coreMapper = null;
        CORE.reset();
    }

    /** Appelé à chaque tick client : coupe le pilote quand on descend de la voiture. */
    public static void clientTick(Minecraft mc) {
        if (!enabled || mc.player == null) return;
        boolean driving = isDrivingAutomobile(mc.player);
        if (!driving) {
            engaged = false;
            haveLast = false;
            if (ridden) disable(mc, true); // on est descendu : on ne repart pas tout seul à la prochaine voiture
        }
    }

    // ------------------------------------------------------------------ pilotage

    /** Évènement Forge appelé à chaque tick du joueur, juste après la lecture du clavier / de la manette. */
    public static void onInput(MovementInputUpdateEvent e) {
        if (!enabled) return;
        Minecraft mc = Minecraft.getInstance();
        Player p = e.getEntity();
        if (p != mc.player) return;
        if (!isDrivingAutomobile(p)) {
            engaged = false;
            return;
        }
        Entity car = p.getVehicle();
        ridden = true;
        engaged = true;

        // vitesse mesurée sur le déplacement réel de la voiture (blocs/tick)
        double cx = car.getX(), cz = car.getZ();
        if (haveLast) {
            double s = Math.hypot(cx - lastX, cz - lastZ);
            speed += (s - speed) * 0.5;
        }
        lastX = cx;
        lastZ = cz;
        haveLast = true;

        AutoPilotCore.Controls c = decide(car);
        if (c == null) return; // rien à piloter pour l'instant : le joueur garde la main
        last = c;

        Input in = e.getInput();
        in.up = c.accel;
        in.down = c.brake;
        in.left = c.left;
        in.right = c.right;
        in.jumping = false; // Espace = dérapage dans Automobility : jamais en pilote auto
        in.forwardImpulse = c.accel == c.brake ? 0f : (c.accel ? 1f : -1f);
        in.leftImpulse = c.left == c.right ? 0f : (c.left ? 1f : -1f);
        // shiftKeyDown n'est volontairement pas touché : Maj permet toujours de descendre de la voiture.
    }

    private static AutoPilotCore.Controls decide(Entity car) {
        Minecraft mc = Minecraft.getInstance();

        if (!ArnisGpsClient.hasDestination()) {
            if (!hadDest) return null; // pilote activé avant d'avoir choisi une destination : on attend, le joueur conduit
            // destination atteinte ou annulée : on freine, puis on rend la main
            if (speed <= 0.03 || ++holdTicks > 80) disable(mc, true);
            return AutoPilotCore.hold(speed);
        }
        hadDest = true;
        holdTicks = 0;

        GeoMapper m = ArnisGpsClient.mapper();
        RouteManager rm = RouteManager.INSTANCE;
        RouteData r = rm.selected();
        // Route en calcul / indisponible : la voiture s'arrête en attendant.
        if (m == null || r == null || !rm.ready()) return AutoPilotCore.hold(speed);

        if (r != coreRoute || m != coreMapper) {
            int n = r.size();
            double[] x = new double[n], z = new double[n];
            for (int i = 0; i < n; i++) {
                x[i] = m.x(r.lon[i]);
                z[i] = m.z(r.lat[i]);
            }
            CORE.setRoute(x, z);
            coreRoute = r;
            coreMapper = m;
        }

        // vitesse max : km/h réels -> blocs/tick selon l'échelle de la map (1 bloc = metersPerBlock mètres)
        double mpb = Math.max(0.05, ArnisGpsClient.metersPerBlock());
        double vmax = GpsConfig.AUTOPILOT_MAX_KMH.get() / 3.6 / mpb / 20.0;
        return CORE.step(car.getX(), car.getZ(), car.getYRot(), speed, vmax);
    }

    private static boolean isDrivingAutomobile(Player p) {
        Entity v = p.getVehicle();
        if (v == null || v.getFirstPassenger() != p) return false;
        return AUTOMOBILE.equals(BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()));
    }
}
