package gui;

import java.net.URL;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.Library;
import service.SampleLibrary;

/** Opens the JavaFX media tracker with one shared library. */
public class MediaTrackerApp extends Application {
    /** The completed collection view refreshed after library changes. */
    private LibraryView libraryView;
    /** The planned collection view refreshed after library changes. */
    private WatchlistView watchlistView;

    /** Creates the application instance that the JavaFX launcher initializes. */
    public MediaTrackerApp() {
    }

    /** Creates the application window on the JavaFX application thread. */
    @Override
    public void start(Stage stage) {
        stage.setTitle("Media Tracker");
        boolean startEmpty = getParameters() != null && getParameters().getRaw().contains("--empty");
        stage.setScene(createScene(startEmpty ? new Library() : SampleLibrary.create()));
        stage.setMinWidth(640);
        stage.setMinHeight(600);
        stage.show();
    }

    /**
     * Creates the three views around one library and loads the classpath stylesheet.
     * @param library the library shared by all views
     * @return the styled application scene
     * @throws IllegalStateException if the build has not copied the stylesheet
     */
    public Scene createScene(Library library) {
        libraryView = new LibraryView(library);
        watchlistView = new WatchlistView(library, this::refresh);
        TabPane tabs = new TabPane(
            new Tab("Completed", libraryView),
            new Tab("Planned", watchlistView),
            new Tab("Add media", new AddMediaView(library, this::refresh)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setId("media-tabs");

        Label heading = new Label("Media Tracker");
        heading.getStyleClass().add("heading");
        Label description = new Label("Keep track of your books, movies, and TV shows.");
        description.getStyleClass().add("subtitle");
        VBox header = new VBox(6, heading, description);
        header.getStyleClass().add("header");
        BorderPane root = new BorderPane(tabs);
        root.setTop(header);
        Scene scene = new Scene(root, 800, 700);
        URL stylesheet = MediaTrackerApp.class.getResource("/resources/styles.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Missing resources/styles.css. Run ./build.sh again.");
        }
        scene.getStylesheets().add(stylesheet.toExternalForm());
        return scene;
    }

    /** Refreshes both collections after an addition, completion, or removal. */
    private void refresh() {
        libraryView.refresh();
        watchlistView.refresh();
    }

    /**
     * Starts JavaFX from the regular launcher or directly from this class.
     * @param args application options, including --empty to omit the sample library
     */
    public static void main(String[] args) {
        launch(args);
    }
}
