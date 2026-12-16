import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Toolkit;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/** Everything visual and audible: GIF playback, win screens, sound effects, and the hum. */
public class Media {

    static final String ASSETS = "assets/";

    private final JLabel view = new JLabel();
    private final Map<String, byte[]> images = new HashMap<>();   // raw file bytes, kept in memory
    private final Map<String, Clip> sounds = new HashMap<>();
    private Clip lastClip;
    private Timer timer;
    private int generation = 0;   // invalidates stale timers

    public Media() {
        view.setOpaque(true);
        view.setBackground(Color.BLACK);
    }

    public JLabel getView() {
        return view;
    }

    public void loadAll() {
        preloadImages();
        loadSounds();
    }

    // =====================================================
    // Playback
    // =====================================================
    /**
     * Shows a GIF, plays its sound, and runs on Finish after durationMs.
     * player = 1 or 2 -> uses base + player (e.g. death1.gif)
     * player = 0      -> uses base only (e.g. static.gif)
     * The sound is always base + ".wav" (shared by both players).
     */
    public void play(String base, int player, int durationMs, Runnable onFinish) {
        if (timer != null) timer.stop();
        final int myGen = ++generation;

        view.setIcon(iconFor(base + (player == 0 ? "" : String.valueOf(player))));
        playSound(base);

        timer = new Timer(durationMs, e -> {
            if (myGen == generation && onFinish != null) onFinish.run();
        });
        timer.setRepeats(false);
        timer.start();
    }

    /** Shows a still/win image and cancels any pending animation timer. */
    public void showImage(String name) {
        if (timer != null) timer.stop();
        generation++;
        ImageIcon icon = iconFor(name);
        view.setIcon(icon);
        if (icon == null) {
            System.out.println("Image missing: " + name);
        }
    }

    /** Builds a FRESH image from the in-memory bytes, so the GIF always starts at frame 1. */
    private ImageIcon iconFor(String name) {
        byte[] data = images.get(name);
        if (data == null) return null;
        return new ImageIcon(Toolkit.getDefaultToolkit().createImage(data));
    }

    // loading
    
    private void preloadImages() {
        String[] perPlayer = {"start", "idle", "gungive_aim", "empty", "death" };
        for (String base : perPlayer) {
            for (int p = 1; p <= 2; p++) cacheImage(base + p, ".gif");
        }
        cacheImage("static", ".gif");
        cacheImage("menu", ".gif");
        cacheImage("select", ".gif");
        for (int p = 1; p <= 2; p++) cacheImage("win" + p, ".png", ".gif");
    }

    private void cacheImage(String name, String... extensions) {
        for (String ext : extensions) {
            File f = new File(ASSETS + name + ext);
            if (f.exists()) {
                try {
                    images.put(name, Files.readAllBytes(f.toPath()));
                } catch (Exception ex) {
                    System.out.println("Could not read: " + f.getAbsolutePath());
                }
                return;
            }
        }
        System.out.println("MISSING image: " + new File(ASSETS + name + extensions[0]).getAbsolutePath());
    }

    private void loadSounds() {
        String[] names = { "start", "gungive_aim", "empty", "death", "static" };
        for (String n : names) {
            File f = new File(ASSETS + n + ".wav");
            if (!f.exists()) {
                System.out.println("SOUND MISSING: " + f.getAbsolutePath());
                continue;
            }
            try {
                Clip c = AudioSystem.getClip();
                c.open(AudioSystem.getAudioInputStream(f));  
                sounds.put(n, c);
                System.out.println("Sound loaded: " + n);
            } catch (Exception ex) {
                System.out.println("SOUND FAILED: " + n + " -> " + ex);
            }
        }
    }

    // for the audio

    private void playSound(String name) {
        if (lastClip != null) lastClip.stop(); 
        Clip c = sounds.get(name);
        if (c == null) return;
        c.stop();
        c.setFramePosition(0);
        c.start();
        lastClip = c;
    }

    public void startHum() {
        try {
            Clip hum = AudioSystem.getClip();
            hum.open(AudioSystem.getAudioInputStream(new File(ASSETS + "hum.wav")));
            FloatControl vol = (FloatControl) hum.getControl(FloatControl.Type.MASTER_GAIN);
            vol.setValue(-12f);          // quieter; try -6 to -20
            hum.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception ex) {
            System.out.println("Could not start hum: " + ex.getMessage());
        }
    }
}
