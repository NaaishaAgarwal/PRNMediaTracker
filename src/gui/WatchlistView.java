package gui;

import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Media;
import service.Library;

/** Shows the whole planned stack, a type filter, and actions for the next overall item. */
public final class WatchlistView extends BorderPane {
    /** The shared library whose planned stack is displayed. */
    private final Library library;
    /** Filters the full list without changing the next overall item. */
    private final ComboBox<String> type = new ComboBox<>(
        FXCollections.observableArrayList("All types", "Book", "Movie", "TV Show"));
    /** The separate preview of the stack top targeted by both actions. */
    private final TextArea next = new TextArea();
    /** All planned summaries matching the selected type, in stack order. */
    private final TextArea results = new TextArea();
    /** The visible count compared with the total planned count. */
    private final Label count = new Label();
    /** Feedback from the most recent completion or removal. */
    private final Label message = new Label(" ");
    /** Moves the next overall item from Planned to Completed. */
    private final Button finish = new Button("Mark next completed");
    /** Removes the next overall item from the planned stack. */
    private final Button remove = new Button("Remove next");

    /**
     * Creates the planned list and actions without changing the stack's order.
     * @param library the shared collection of planned and completed media
     * @param onChange refreshes the other views after completion or removal
     */
    public WatchlistView(Library library, Runnable onChange) {
        this.library = library;
        getStyleClass().add("view");
        type.setId("planned-type");
        type.setValue("All types");
        Label filterLabel = new Label("Show planned:");
        filterLabel.setLabelFor(type);
        count.setId("planned-count");
        Label heading = new Label("Next overall (most recently added):");
        next.setId("next-planned");
        next.setEditable(false);
        next.setWrapText(true);
        next.setPrefRowCount(4);
        VBox header = new VBox(10, new HBox(10, filterLabel, type, count), heading, next,
            new Label("Planned media in next-to-consume order:"));
        header.getStyleClass().add("toolbar");
        setTop(header);
        results.setId("planned-results");
        results.setEditable(false);
        results.setWrapText(true);
        setCenter(results);
        finish.setId("finish-next");
        finish.getStyleClass().add("primary-button");
        remove.setId("remove-next");
        message.setId("planned-message");
        message.setWrapText(true);
        message.getStyleClass().add("message");
        VBox controls = new VBox(10, new HBox(10, finish, remove), message);
        controls.getStyleClass().add("actions");
        setBottom(controls);
        type.valueProperty().addListener((observable, previous, current) -> refresh());
        finish.setOnAction(event -> {
            Media completed = library.finishFirstToConsume();
            onChange.run();
            refresh();
            message.setText(completed == null ? "No item could be completed." : "Completed.");
        });
        remove.setOnAction(event -> {
            library.popToConsume();
            onChange.run();
            refresh();
            message.setText("Removed.");
        });
        refresh();
    }

    /** Refreshes both displays; filtering never changes which item is next overall. */
    public void refresh() {
        Media item = library.peekToConsume();
        next.setText(item == null ? "No planned media." : item.displaySummary());
        next.positionCaret(0);
        List<Media> planned = library.listToConsume();
        int total = planned.size();
        if (!"All types".equals(type.getValue())) {
            String selectedType = type.getValue().replace(" ", "");
            planned.removeIf(media -> !media.getType().equals(selectedType));
        }
        String text = planned.stream().map(Media::displaySummary).collect(Collectors.joining("\n\n"));
        results.setText(text.isEmpty() ? "No planned media found." : text);
        results.positionCaret(0);
        count.setText(planned.size() + " of " + total + " items");
        finish.setDisable(item == null);
        remove.setDisable(item == null);
        message.setText(" ");
    }
}
