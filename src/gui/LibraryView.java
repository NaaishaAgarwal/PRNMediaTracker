package gui;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import model.Media;
import service.Library;

/** Displays completed media with partial search, exact hash lookup, and sorting. */
public final class LibraryView extends BorderPane {
    /** The shared collection and its completed-media indexes. */
    private final Library library;
    /** The title or title fragment to search for. */
    private final TextField query = new TextField();
    /** Selects partial title search or exact hash lookup. */
    private final ComboBox<String> mode = new ComboBox<>(
        FXCollections.observableArrayList("Contains", "Exact title"));
    /** Limits results to one type or allows all supported types. */
    private final ComboBox<String> type = new ComboBox<>(
        FXCollections.observableArrayList("All types", "Book", "Movie", "TV Show"));
    /** The ordering applied after matching titles. */
    private final ComboBox<String> sort = new ComboBox<>(FXCollections.observableArrayList(
        "Title", "Genre", "Year", "Status", "Type", "Rating"));
    /** The read-only summaries of matching completed media. */
    private final TextArea results = new TextArea();

    /**
     * Creates search controls and displays the completed collection.
     * @param library the shared library to search and sort
     */
    public LibraryView(Library library) {
        this.library = library;
        getStyleClass().add("view");
        query.setId("search-query");
        query.setPromptText("All or part of a title");
        query.setPrefColumnCount(15);
        mode.setId("search-mode");
        mode.setValue("Contains");
        type.setId("search-type");
        type.setValue("All types");
        sort.setId("sort-order");
        sort.setValue("Title");
        Label titleLabel = new Label("Title:");
        titleLabel.setLabelFor(query);
        Label modeLabel = new Label("Match:");
        modeLabel.setLabelFor(mode);
        Label typeLabel = new Label("Type:");
        typeLabel.setLabelFor(type);
        Label sortLabel = new Label("Sort by:");
        sortLabel.setLabelFor(sort);
        Button search = new Button("Search");
        search.setId("search");
        Button showAll = new Button("Show All");
        showAll.setId("show-all");
        FlowPane controls = new FlowPane(10, 10, titleLabel, query, modeLabel, mode,
            typeLabel, type, search, showAll, sortLabel, sort);
        controls.getStyleClass().add("toolbar");
        setTop(controls);
        results.setId("completed-results");
        results.setEditable(false);
        results.setWrapText(true);
        setCenter(results);
        search.setOnAction(event -> refresh());
        showAll.setOnAction(event -> showAll());
        query.setOnAction(event -> refresh());
        mode.valueProperty().addListener((observable, previous, current) -> refresh());
        type.valueProperty().addListener((observable, previous, current) -> refresh());
        sort.valueProperty().addListener((observable, previous, current) -> refresh());
        refresh();
    }

    /** Clears the search and type filter while keeping the chosen sort order. */
    private void showAll() {
        query.clear();
        mode.setValue("Contains");
        type.setValue("All types");
        refresh();
    }

    /** Refreshes results using the current search mode, type, and sort order. */
    public void refresh() {
        String title = query.getText().trim();
        if ("Exact title".equals(mode.getValue()) && title.isEmpty()) {
            results.setText("Enter a title for exact search.");
            return;
        }
        List<Media> matches = "Exact title".equals(mode.getValue())
            ? findExactMatches(title) : library.searchTitles(title);
        List<Media> sorted = sortedCompleted();
        sorted.retainAll(matches);
        if (!"All types".equals(type.getValue())) {
            String selectedType = type.getValue().replace(" ", "");
            sorted.removeIf(item -> !item.getType().equals(selectedType));
        }
        String text = sorted.stream().map(Media::displaySummary).collect(Collectors.joining("\n\n"));
        results.setText(text.isEmpty() ? "No completed media found." : text);
        results.positionCaret(0);
    }

    /**
     * Uses the library's hash index for each selected media type.
     * @param title the nonblank, complete title to look up without regard to case
     * @return the exact matches, with at most one item per type
     */
    private List<Media> findExactMatches(String title) {
        List<Media> matches = new ArrayList<>();
        List<String> types = "All types".equals(type.getValue())
            ? List.of("Book", "Movie", "TVShow") : List.of(type.getValue().replace(" ", ""));
        for (String mediaType : types) {
            Media item = library.findExact(mediaType, title);
            if (item != null) {
                matches.add(item);
            }
        }
        return matches;
    }

    /**
     * Gets a sorted copy so searching cannot change the completed collection.
     * @return all completed media in the selected order
     */
    private List<Media> sortedCompleted() {
        switch (sort.getValue()) {
            case "Genre": return library.sortByGenre();
            case "Year": return library.sortByYear();
            case "Status": return library.sortByStatus();
            case "Type": return library.sortByType();
            case "Rating": return library.sortByRating();
            default: return library.sortByTitle();
        }
    }
}
