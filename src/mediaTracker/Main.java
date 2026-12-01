package mediaTracker;

import gui.MediaTrackerApp;

/** Launches the JavaFX application from the project's main package. */
public final class Main {
    /** Prevents construction of the command-line launcher. */
    private Main() {
    }

    /**
     * Opens the media tracker window.
     * @param args options passed through to JavaFX, including --empty
     */
    public static void main(String[] args) {
        MediaTrackerApp.main(args);
    }
}
