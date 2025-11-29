package model;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * SoundManager - Manages sound playback in the game
 * This class follows the Singleton pattern to ensure only one instance exists
 */
public class SoundManager {
    private static SoundManager instance;
    private boolean soundEnabled;
    
    private SoundManager() {
        soundEnabled = true; // Sound enabled by default
    }
    
    /**
     * Get the singleton instance of the SoundManager
     * @return The SoundManager instance
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }
    
    /**
     * Play a sound file
     * @param soundPath The path to the sound file
     */
    public void playSound(String soundPath) {
        if (!soundEnabled) {
            return; // Sound is disabled
        }
        
        try {
            // Get the sound file
            File soundFile = new File(soundPath);
            
            // Create an audio input stream
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            
            // Get a sound clip resource
            Clip clip = AudioSystem.getClip();
            
            // Open audio clip and load samples from the audio input stream
            clip.open(audioIn);
            
            // Start playing the clip
            clip.start();
            
            // The clip will play in a separate thread, so we don't need to wait for it
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error playing sound: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Enable or disable sound
     * @param enabled Whether sound should be enabled
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
    }
    
    /**
     * Check if sound is enabled
     * @return true if sound is enabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }
} 