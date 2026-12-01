package gui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import service.Library;

/** Opens the media tracker with one shared library. */
public class MediaTrackerApp {
    private final LibraryView libraryView;
    private final WatchlistView watchlistView;

    /** Creates the library and opens the application window. */
    public MediaTrackerApp() {
        Library library = new Library();
        libraryView = new LibraryView(library);
        watchlistView = new WatchlistView(library, this::refresh);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Completed", libraryView);
        tabs.addTab("Planned", watchlistView);
        tabs.addTab("Add media", new AddMediaView(library, this::refresh));
        JFrame window = new JFrame("Media Tracker");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.add(tabs);
        window.setSize(700, 600);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    /** Refreshes the completed collection and next planned item. */
    private void refresh() {
        libraryView.refresh();
        watchlistView.refresh();
    }

    /**
     * Starts the application on the Swing event thread.
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MediaTrackerApp::new);
    }
}
