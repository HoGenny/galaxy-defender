package javaFinal;

import javax.sound.sampled.*;
import java.io.File;

public class SoundManager {
    public void playSound(String filepath, boolean loop) {
        try {
            File file = new File(filepath);
            if (!file.exists()) return;

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            try {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                if (filepath.contains("shoot")) gain.setValue(-25.0f);
                else if (filepath.contains("bgm")) gain.setValue(-15.0f);
                else gain.setValue(-10.0f);
            } catch (Exception ignored) {}

            if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
        } catch (Exception ignored) {}
    }
}
