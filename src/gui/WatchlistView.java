package gui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Media;
import service.Library;

/** Displays the next item in the combined planned stack. */
public final class WatchlistView extends BorderPane {
    private final Library library;
    private final TextArea next = new TextArea();
    private final Label message = new Label(" ");
    private final Button finish = new Button("Mark completed");
    private final Button remove = new Button("Remove next");

    /** Creates the planned media view and its completion and removal actions. */
    public WatchlistView(Library library, Runnable onChange) {
        this.library = library;
        getStyleClass().add("view");
        Label heading = new Label("Next planned item (most recently added):");
        heading.getStyleClass().add("toolbar");
        setTop(heading);
        next.setId("next-planned");
        next.setEditable(false);
        next.setWrapText(true);
        setCenter(next);
        finish.setId("finish-next");
        finish.getStyleClass().add("primary-button");
        remove.setId("remove-next");
        message.setId("planned-message");
        message.setWrapText(true);
        message.getStyleClass().add("message");
        VBox controls = new VBox(10, new HBox(10, finish, remove), message);
        controls.getStyleClass().add("actions");
        setBottom(controls);
        finish.setOnAction(event -> {
            Media completed = library.finishFirstToConsume();
            onChange.run();
            refresh();
            message.setText(completed == null ? "Already in completed media." : "Completed.");
        });
        remove.setOnAction(event -> {
            library.popToConsume();
            onChange.run();
            refresh();
            message.setText("Removed.");
        });
        refresh();
    }

    /** Refreshes the next planned item and disables actions when the stack is empty. */
    public void refresh() {
        Media item = library.peekToConsume();
        next.setText(item == null ? "No planned media." : item.displaySummary());
        next.positionCaret(0);
        finish.setDisable(item == null);
        remove.setDisable(item == null);
        message.setText(" ");
    }
}
