package fr.arnisgps.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.client.event.MovementInputUpdateEvent;

/**
 * Emotes sans serveur ni mod en plus : chaque emote est une suite de VRAIS gestes du joueur (coup de bras, accroupi,
 * saut, mouvement de tête), que le serveur renvoie à tous les joueurs. Tout le monde les voit, même sans ce mod.
 * L'emote s'arrête toute seule dès que vous bougez, ouvrez un menu ou montez dans un véhicule.
 */
public final class Emotes {
    /** Ordres de l'emote pour un tick. */
    public static final class Ctl {
        boolean sneak, jump, swing;
        float yawOff, pitchOff;   // décalage de la tête par rapport au départ (degrés)
        float spin;               // rotation en plus, définitive (degrés par tick)
    }

    private interface Script { void run(int t, Ctl c); }

    public static final class Emote {
        public final String key;
        final int ticks;
        final Script script;
        Emote(String key, int ticks, Script script) {
            this.key = key;
            this.ticks = ticks;
            this.script = script;
        }
    }

    public static final Emote[] LIST = {
            new Emote("wave", 50, (t, c) -> { if (t % 10 == 0) c.swing = true; }),
            new Emote("dance", 80, (t, c) -> {
                c.sneak = (t / 4) % 2 == 0;
                if (t % 8 == 0) c.swing = true;
                c.yawOff = (float) (12.0 * Math.sin(t * 0.4));
            }),
            new Emote("jump", 52, (t, c) -> { if (t % 13 == 0) c.jump = true; }),
            new Emote("no", 40, (t, c) -> c.yawOff = (float) (35.0 * Math.sin(t * 0.7))),
            new Emote("yes", 40, (t, c) -> c.pitchOff = (float) (25.0 * Math.sin(t * 0.6))),
            new Emote("spin", 20, (t, c) -> c.spin = 18f),
            new Emote("clap", 40, (t, c) -> { if (t % 3 == 0) c.swing = true; }),
            new Emote("bow", 40, (t, c) -> {
                c.sneak = true;
                c.pitchOff = (float) (45.0 * Math.min(1.0, t / 8.0));
            }),
    };

    private static Emote cur;
    private static int tick;
    private static float appliedYaw, appliedPitch;
    private static boolean wantSneak, wantJump;
    private static final Ctl CTL = new Ctl();

    private Emotes() {}

    public static boolean playing() { return cur != null; }

    public static void start(Minecraft mc, int index) {
        if (index < 0 || index >= LIST.length || mc.player == null || !GpsConfig.EMOTES_ENABLED.get()) return;
        if (mc.player.getVehicle() != null) return;
        stop(mc);
        cur = LIST[index];
        tick = 0;
        appliedYaw = 0;
        appliedPitch = 0;
    }

    public static void stop(Minecraft mc) {
        if (cur != null && mc != null && mc.player != null) {
            LocalPlayer p = mc.player;
            if (appliedYaw != 0) {
                p.setYRot(p.getYRot() - appliedYaw);
                p.yRotO -= appliedYaw;
            }
            if (appliedPitch != 0) {
                p.setXRot(Mth.clamp(p.getXRot() - appliedPitch, -90f, 90f));
                p.xRotO -= appliedPitch;
            }
        }
        cur = null;
        appliedYaw = 0;
        appliedPitch = 0;
        wantSneak = false;
        wantJump = false;
    }

    private static boolean userMoves(Minecraft mc) {
        return mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown() || mc.options.keyJump.isDown();
    }

    /** Appelé à chaque tick client (fin de tick). */
    public static void clientTick(Minecraft mc) {
        wantSneak = false;
        wantJump = false;
        if (cur == null) return;
        LocalPlayer p = mc.player;
        if (p == null || mc.screen != null || p.getVehicle() != null || userMoves(mc)
                || !GpsConfig.EMOTES_ENABLED.get()) {
            stop(mc);
            return;
        }
        if (tick >= cur.ticks) {
            stop(mc);
            return;
        }
        CTL.sneak = false;
        CTL.jump = false;
        CTL.swing = false;
        CTL.yawOff = 0f;
        CTL.pitchOff = 0f;
        CTL.spin = 0f;
        cur.script.run(tick, CTL);

        wantSneak = CTL.sneak;
        wantJump = CTL.jump && p.onGround();
        if (CTL.swing) p.swing(InteractionHand.MAIN_HAND);

        float dy = CTL.yawOff - appliedYaw;
        appliedYaw = CTL.yawOff;
        dy += CTL.spin;
        if (dy != 0f) {
            p.setYRot(p.getYRot() + dy);
            p.yRotO += dy;
        }
        float dp = CTL.pitchOff - appliedPitch;
        appliedPitch = CTL.pitchOff;
        if (dp != 0f) {
            p.setXRot(Mth.clamp(p.getXRot() + dp, -90f, 90f));
            p.xRotO += dp;
        }
        tick++;
    }

    /** Accroupi / saut demandés par l'emote, appliqués juste après la lecture du clavier. */
    public static void onInput(MovementInputUpdateEvent e) {
        if (cur == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (e.getEntity() != mc.player) return;
        Input in = e.getInput();
        if (wantSneak) in.shiftKeyDown = true;
        if (wantJump) in.jumping = true;
    }
}
