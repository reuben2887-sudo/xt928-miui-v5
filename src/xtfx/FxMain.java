package xtfx;

import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.Virtualizer;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/*
 * System-wide audio post-processing chain for Android 4.1 (OMAP4 / XT928).
 * Attaches bundle effects to the output-mix session (0) so every stream is shaped
 * without per-app cooperation.
 */
public class FxMain {
    private static final String CFG = "/data/local/fx.ini";

    private static boolean enabled = true;
    private static int bassStrength = 700;
    private static int virtStrength = 550;

    public static void main(String[] args) {
        while (true) {
            try {
                run();
            } catch (Throwable t) {
                System.out.println("fx: restart after " + t);
            }
            try { Thread.sleep(3000); } catch (Throwable t) {}
        }
    }

    private static void run() throws Throwable {
        load();

        Equalizer eq = null;
        BassBoost bb = null;
        Virtualizer vz = null;
        for (int i = 0; i < 60 && eq == null; i++) {
            try { eq = new Equalizer(0, 0); } catch (Throwable t) { System.out.println("eq: " + t); }
            try { bb = new BassBoost(0, 0); } catch (Throwable t) { System.out.println("bass: " + t); }
            try { vz = new Virtualizer(0, 0); } catch (Throwable t) { System.out.println("virt: " + t); }
            if (eq == null) Thread.sleep(5000);
        }
        if (eq == null) throw new IllegalStateException("audioflinger not ready");
        System.out.println("fx: eq=" + (eq != null) + " bass=" + (bb != null) + " virt=" + (vz != null));
        short[] range = eq.getBandLevelRange();
        System.out.println("fx: bands=" + eq.getNumberOfBands() + " range=" + range[0] + ".." + range[1] + " mB");
        apply(eq, bb, vz);

        boolean last = enabled;
        while (true) {
            Thread.sleep(4000);
            load();
            if (enabled != last) {
                apply(eq, bb, vz);
                last = enabled;
            }
            if (!eq.getEnabled() && enabled) eq.setEnabled(true);
        }
    }

    private static void apply(Equalizer eq, BassBoost bb, Virtualizer vz) {
        short n = eq.getNumberOfBands();
        for (short b = 0; b < n; b++) {
            int[] r = eq.getBandFreqRange(b);
            int f = (r[0] + r[1]) / 2000;   /* milliHertz -> Hz */
            short lvl = curve(f);
            try {
                eq.setBandLevel(b, lvl);
                System.out.println("fx: band " + b + " " + f + "Hz " + lvl + "mB");
            } catch (Throwable t) {
                System.out.println("fx: band " + b + " failed: " + t);
            }
        }
        eq.setEnabled(enabled);
        if (bb != null) {
            bb.setStrength((short) (enabled ? clamp(bassStrength, 0, 1000) : 0));
            bb.setEnabled(enabled);
            System.out.println("fx: bass " + (enabled ? bassStrength : 0));
        }
        if (vz != null) {
            vz.setStrength((short) (enabled ? clamp(virtStrength, 0, 1000) : 0));
            vz.setEnabled(enabled);
            System.out.println("fx: virt " + (enabled ? virtStrength : 0));
        }
    }

    /* Smile curve: lifted low end, gentle presence, restored top octave. */
    private static short curve(int f) {
        if (f <= 100) return 400;
        if (f <= 350) return 250;
        if (f <= 1500) return 0;
        if (f <= 4000) return 150;
        return 300;
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static void load() {
        File f = new File(CFG);
        if (!f.exists()) return;
        Properties p = new Properties();
        InputStream in = null;
        try {
            in = new FileInputStream(f);
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true").trim());
            bassStrength = Integer.parseInt(p.getProperty("bass", "700").trim());
            virtStrength = Integer.parseInt(p.getProperty("virt", "550").trim());
        } catch (Throwable t) {
            System.out.println("fx: config: " + t);
        } finally {
            if (in != null) try { in.close(); } catch (Throwable t) {}
        }
    }
}
