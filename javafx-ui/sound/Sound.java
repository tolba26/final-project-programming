package com.racing;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Button;
import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaException;

import java.util.Locale;

// Sound: all game sound effects and mute control
public enum Sound {
    // sound list
    CLICK(.22), SELECT(.25), START(.35), COUNTDOWN(.35), GO(.45), CHECKPOINT(.25),
    LAP(.4), FINAL_LAP(.4), FINISH(.45), VICTORY(.45),
    OIL(.3), BRAKE(.23), REVERSE(.22), GRASS(.18), WRONG_WAY(.3),
    RESPAWN(.35), ROCK(.45), BARREL(.4), CONE(.3), VEHICLE_CRASH(.45), WALL(.35),
    PAUSE(.25), RESUME(.25), MENU(.3);

    // fields
    private static final BooleanProperty muted = new SimpleBooleanProperty(false);
    private static final long MIN_GAP_NANOS = 70_000_000L;

    private final double volume;
    private AudioClip clip;
    private long lastPlayed;

    // constructor
    Sound(double volume) {
        this.volume = volume;
    }

    // play centered
    public void play() {
        play(0);
    }

    // play with pan
    public void play(double pan) {
        long now = System.nanoTime();
        if (muted.get() || now - lastPlayed < MIN_GAP_NANOS) return;
        lastPlayed = now;
        try {
            // load clip once
            if (clip == null) {
                String file = "/" + name().toLowerCase(Locale.ROOT) + ".wav";
                clip = new AudioClip(Sound.class.getResource(file).toExternalForm());
            }
            clip.play(volume, 0, 1, pan, 1);
        } catch (MediaException exception) {
            System.err.println("Audio unavailable: " + exception.getMessage());
        }
    }

    // mute toggle
    public static void toggleMute() {
        muted.set(!muted.get());
        if (muted.get()) stopAll();
        else CLICK.play();
    }

    // sound button
    public static Button createButton() {
        Button button = new Button();
        button.textProperty().bind(Bindings.when(muted).then("SOUND: OFF (M)").otherwise("SOUND: ON (M)"));
        button.getStyleClass().add("sound-button");
        button.setOnAction(event -> {
            toggleMute();
            CLICK.play();
        });
        button.setFocusTraversable(false);
        return button;
    }

    // stop all sounds
    public static void stopAll() {
        for (Sound sound : values()) {
            if (sound.clip != null) sound.clip.stop();
        }
    }
}
