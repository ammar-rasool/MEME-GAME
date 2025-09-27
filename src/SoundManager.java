import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.util.Objects;

public class SoundManager {
    public static MediaPlayer bgMusic;
    public static MediaPlayer bossBGMusic;
    public static final AudioClip enterGameButtonSound = new AudioClip(SoundManager.class.getResource("play.mp3").toString());

    public static final AudioClip playerHit = new AudioClip(SoundManager.class.getResource("playerHit.mp3").toString());
    public static final AudioClip enemyFire = new AudioClip(SoundManager.class.getResource("enemyFireSound.mp3").toString());
    public static final AudioClip playerFire = new AudioClip(SoundManager.class.getResource("playerFire.mp3").toString());
    public static final AudioClip exitHover = new AudioClip(SoundManager.class.getResource("exitHover2.mp4").toString());
    public static final AudioClip backHover = new AudioClip(SoundManager.class.getResource("backHover.mp4").toString());
    public static final AudioClip enemy1EntrySound = new AudioClip(SoundManager.class.getResource("enemy1EntrySound.mp4").toString());
    public static final AudioClip enemy2EntrySound = new AudioClip(SoundManager.class.getResource("enemy2EntrySound.mp4").toString());
    public static final AudioClip enemy3EntrySound = new AudioClip(SoundManager.class.getResource("enemy3EntrySound.mp3").toString());
    public static final AudioClip enemy4EntrySound = new AudioClip(SoundManager.class.getResource("enemy4EntrySound.mp4").toString());
    public static final AudioClip gameOverSound = new AudioClip(SoundManager.class.getResource("gameOverSound.mp4").toString());
    public static final AudioClip bossBGSound = new AudioClip(SoundManager.class.getResource("bossBGMusic.mp4").toString());
    public static final AudioClip stageSelectionSound = new AudioClip(SoundManager.class.getResource("stageSelectionSound.mp4").toString());
    public static final AudioClip victorySound = new AudioClip(SoundManager.class.getResource("victorySound.mp3").toString());
    public static final AudioClip explosionSound = new AudioClip(SoundManager.class.getResource("explosionSound.mp3").toString());
    public static final AudioClip clickSound = new AudioClip(SoundManager.class.getResource("explosionSound.mp3").toString());
    public static void playBGMusic() {
        if (bgMusic == null) {
            Media sound = new Media(Objects.requireNonNull(SoundManager.class.getResource("bgMusic.mp3")).toString());
            bgMusic = new MediaPlayer(sound);
            bgMusic.setCycleCount(MediaPlayer.INDEFINITE);
            bgMusic.setVolume(0.5);
        }
        bgMusic.play();
    }


    public static void playEnterGameButtonSound(){
        enterGameButtonSound.play();
    }


    public static void playPlayerHitSound(){
        playerHit.setVolume(1.0);
        playerHit.play();
    }

    public static void playEnemyFireSound(){
        enemyFire.setVolume(0.5);
        enemyFire.play();
    }

    public static void playPlayerFireSound(){
        playerFire.setVolume(0.5);
        playerFire.play();
    }

    public static void playExitHoverSound(){
        exitHover.setVolume(1.0);
        exitHover.play();
    }

    public static void playBackHoverSound(){
        backHover.play();
    }
}
