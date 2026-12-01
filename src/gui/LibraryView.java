package gui;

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

/** Displays and searches sorted completed media. */
public final class LibraryView extends BorderPane {
    private final Library library;
    private final TextField query = new TextField();
    private final ComboBox<String> sort = new ComboBox<>(FXCollections.observableArrayList(
        "Title", "Genre", "Year", "Status", "Type", "Rating"));
    private final TextArea results = new TextArea();

    /** Creates the completed media view. */
    public LibraryView(Library library) {
        this.library = library;
        getStyleClass().add("view");
        query.setId("search-query");
        query.setPromptText("All or part of a title");
        query.setPrefColumnCount(15);
        sort.setId("sort-order");
        sort.setValue("Title");
        Label searchLabel = new Label("Title contains:");
        searchLabel.setLabelFor(query);
        Label sortLabel = new Label("Sort by:");
        sortLabel.setLabelFor(sort);
        Button search = new Button("Search");
        search.setId("search");
        FlowPane controls = new FlowPane(10, 10, searchLabel, query, search, sortLabel, sort);
        controls.getStyleClass().add("toolbar");
        setTop(controls);
        results.setId("completed-results");
        results.setEditable(false);
        results.setWrapText(true);
        setCenter(results);
        search.setOnAction(event -> refresh());
        query.setOnAction(event -> refresh());
        sort.valueProperty().addListener((observable, previous, current) -> refresh());
        refresh();
    }

    /** Refreshes the sorted results using the current title search. */
    public void refresh() {
        List<Media> sorted;
        switch (sort.getValue()) {
            case "Genre": sorted = library.sortByGenre(); break;
            case "Year": sorted = library.sortByYear(); break;
            case "Status": sorted = library.sortByStatus(); break;
            case "Type": sorted = library.sortByType(); break;
            case "Rating": sorted = library.sortByRating(); break;
            default: sorted = library.sortByTitle(); break;
        }
        sorted.retainAll(library.searchTitles(query.getText().trim()));
        String text = sorted.stream().map(Media::displaySummary).collect(Collectors.joining("\n\n"));
        results.setText(text.isEmpty() ? "No completed media found." : text);
        results.positionCaret(0);
    }
}
