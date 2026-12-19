package fr.arnisgps.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Autoradio : des "stations" qui enchaînent les musiques du jeu (musiques de fond, Nether, disques...).
 * Tout passe par le moteur de son de Minecraft : aucune bibliothèque en plus, aucun réseau, rien à ouvrir.
 * Le volume est celui du curseur « Musique » des options du jeu.
 */
public final class Radio {
    private static final class Station {
        final String name;
        String[] events;
        String[] titles;         // null = tirage au sort parmi les évènements, sans titre affiché
        Station(String name, String[] events, String[] titles) {
            this.name = name;
            this.events = events;
            this.titles = titles;
        }
    }

    private static final String NS = "arnisgps";
    private static final String[][] TROLL = {
            {"sommet_du_chaos", "Sommet du chaos"},
            {"hey_its_me_verity", "Hey it's me, it's Verity"},
            {"get_a_job", "Get a Job"},
            {"sybau", "SYBAU"},
    };
    private static final int PERSO_SLOTS = 20;

    private static final Station[] STATIONS = {
            new Station("Troll FM", new String[0], new String[0]),   // index 0 : tes musiques (voir README)
            new Station("Overworld FM", new String[]{"music.game", "music.creative"}, null),
            new Station("Disques FM", new String[]{
                    "music_disc.13", "music_disc.cat", "music_disc.blocks", "music_disc.chirp", "music_disc.far",
                    "music_disc.mall", "music_disc.mellohi", "music_disc.stal", "music_disc.strad", "music_disc.ward",
                    "music_disc.11", "music_disc.wait", "music_disc.otherside", "music_disc.pigstep", "music_disc.5",
                    "music_disc.relic"}, new String[]{
                    "C418 - 13", "C418 - cat", "C418 - blocks", "C418 - chirp", "C418 - far",
                    "C418 - mall", "C418 - mellohi", "C418 - stal", "C418 - strad", "C418 - ward",
                    "C418 - 11", "C418 - wait", "Lena Raine - otherside", "Lena Raine - Pigstep", "Samuel Aberg - 5",
                    "Aaron Cherof - Relic"}),
            new Station("Nether FM", new String[]{
                    "music.nether.nether_wastes", "music.nether.soul_sand_valley", "music.nether.crimson_forest",
                    "music.nether.warped_forest", "music.nether.basalt_deltas"}, null),
            new Station("End FM", new String[]{"music.end", "music.dragon"}, null),
            new Station("Menu FM", new String[]{"music.menu"}, null),
    };

    private static final Random RND = new Random();
    private static boolean on;
    private static int station;
    private static int trackIdx = -1;
    private static SimpleSoundInstance current;
    private static String title = "";
    private static int sinceStart, silent, tickCount;

    private Radio() {}

    private static boolean allowed(int i) { return i == 0 || GpsConfig.RADIO_VANILLA.get(); }

    /** Cherche les fichiers .ogg présents (jar ou pack de ressources) : sounds/radio/<nom>.ogg. Sommet du chaos passe en premier. */
    private static void rebuildTroll(Minecraft mc) {
        List<String> ev = new ArrayList<>(), ti = new ArrayList<>();
        for (String[] t : TROLL) addIfPresent(mc, ev, ti, t[0], t[1]);
        for (int i = 1; i <= PERSO_SLOTS; i++) {
            addIfPresent(mc, ev, ti, String.format(Locale.ROOT, "perso_%02d", i), "Troll perso " + i);
        }
        STATIONS[0].events = ev.toArray(new String[0]);
        STATIONS[0].titles = ti.toArray(new String[0]);
    }

    private static void addIfPresent(Minecraft mc, List<String> ev, List<String> ti, String id, String title) {
        if (mc.getResourceManager().getResource(new ResourceLocation(NS, "sounds/radio/" + id + ".ogg")).isPresent()) {
            ev.add(NS + ":radio." + id);
            ti.add(title);
        }
    }

    public static boolean isOn() { return on; }
    public static String stationName() { return STATIONS[station].name; }

    /** "♪ Station · titre" ou null si la radio est éteinte. */
    public static String line() {
        if (!on) return null;
        return "\u266A " + STATIONS[station].name + (title.isEmpty() ? "" : " \u00B7 " + title);
    }

    public static void toggle(Minecraft mc) {
        if (!GpsConfig.RADIO_ENABLED.get()) return;
        on = !on;
        if (!on) stopSound(mc);
        if (on && station == 0) {
            rebuildTroll(mc);
            if (STATIONS[0].events.length == 0) {
                on = false;
                say(mc, Component.translatable("gui.arnisgps.radio.empty"));
                return;
            }
        }
        say(mc, on ? Component.translatable("gui.arnisgps.radio.on", STATIONS[station].name)
                   : Component.translatable("gui.arnisgps.radio.off"));
    }

    /** Station suivante (+1) ou précédente (-1) ; allume la radio si elle était éteinte. */
    public static void next(Minecraft mc, int dir) {
        if (!GpsConfig.RADIO_ENABLED.get()) return;
        int n = STATIONS.length, tries = 0;
        do {
            station = (station + dir + n) % n;
        } while (!allowed(station) && ++tries < n);
        if (!allowed(station)) station = 0;
        if (station == 0) rebuildTroll(mc);
        trackIdx = -1;
        title = "";
        stopSound(mc);
        on = true;
        say(mc, Component.translatable("gui.arnisgps.radio.on", STATIONS[station].name));
    }

    /** Coupe le son (déconnexion, désactivation) sans éteindre la radio. */
    public static void stop(Minecraft mc) { stopSound(mc); }

    private static void say(Minecraft mc, Component c) {
        if (mc.player != null) mc.player.displayClientMessage(c, true);
    }

    private static void stopSound(Minecraft mc) {
        if (current != null) {
            mc.getSoundManager().stop(current);
            current = null;
        }
        sinceStart = 0;
        silent = 0;
    }

    /** Appelé à chaque tick client. */
    public static void tick(Minecraft mc) {
        if (mc.player == null || !GpsConfig.RADIO_ENABLED.get()) {
            stopSound(mc);
            return;
        }
        boolean want = on && (mc.player.getVehicle() != null || !GpsConfig.RADIO_ONLY_IN_VEHICLE.get());
        if (!want) {
            stopSound(mc);
            return;
        }
        if (tickCount++ % 10 == 0) mc.getMusicManager().stopPlaying(); // pas de musique de fond par-dessus la radio
        if (current != null) {
            sinceStart++;
            if (mc.getSoundManager().isActive(current)) {
                silent = 0;
                return;
            }
            // on laisse 2 s au son pour démarrer, puis 1 s de silence = fin de la piste
            if (sinceStart < 40 || ++silent < 20) return;
        }
        playNext(mc);
    }

    private static void playNext(Minecraft mc) {
        if (station == 0) rebuildTroll(mc);
        Station s = STATIONS[station];
        if (s.events.length == 0) {
            on = false;
            stopSound(mc);
            say(mc, Component.translatable("gui.arnisgps.radio.empty"));
            return;
        }
        String ev;
        if (s.titles != null) {
            trackIdx = (trackIdx + 1) % s.events.length;
            ev = s.events[trackIdx];
            title = s.titles[trackIdx];
        } else {
            ev = s.events[RND.nextInt(s.events.length)];
            title = "";
        }
        SoundEvent se = SoundEvent.createVariableRangeEvent(new ResourceLocation(ev));
        current = SimpleSoundInstance.forMusic(se);
        mc.getSoundManager().play(current);
        sinceStart = 0;
        silent = 0;
    }
}
