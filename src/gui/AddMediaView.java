package gui;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import service.Library;

/** Adds books, movies, and TV shows to the shared library. */
public final class AddMediaView extends BorderPane {
    /** The kind of media used to choose the author, director, or creator inputs. */
    private final ComboBox<String> type = new ComboBox<>(
        FXCollections.observableArrayList("Book", "Movie", "TVShow"));
    /** Whether a successful addition goes to Planned or Completed. */
    private final ComboBox<String> destination = new ComboBox<>(
        FXCollections.observableArrayList("Planned", "Completed"));
    /** The title entered by the user. */
    private final TextField title = new TextField();
    /** The genre entered by the user. */
    private final TextField genre = new TextField();
    /** The positive release year entered as text. */
    private final TextField year = new TextField();
    /** The optional rating; blank input means unrated. */
    private final TextField rating = new TextField();
    /** The author, director, or show creator for the selected type. */
    private final TextField creator = new TextField();
    /** The page count, running time, or season count for the selected type. */
    private final TextField length = new TextField();
    /** The total episode count, enabled only for TV shows. */
    private final TextField episodes = new TextField();
    /** The accessible label whose wording follows the selected media type. */
    private final Label creatorLabel = new Label("Author:");
    /** The label that identifies the type-specific positive count. */
    private final Label lengthLabel = new Label("Pages:");
    /** Validation, duplicate, or successful-addition feedback. */
    private final Label message = new Label(" ");

    /**
     * Creates inputs for each supported media type and destination.
     * @param library the shared library that receives valid additions
     * @param onChange refreshes the other views after a successful addition
     */
    public AddMediaView(Library library, Runnable onChange) {
        getStyleClass().add("view");
        type.setValue("Book");
        destination.setValue("Planned");
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(12);
        ColumnConstraints labels = new ColumnConstraints();
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labels, fields);
        addField(form, 0, new Label("Type:"), type, "media-type");
        addField(form, 1, new Label("Title:"), title, "title");
        addField(form, 2, new Label("Genre:"), genre, "genre");
        addField(form, 3, new Label("Release year:"), year, "year");
        addField(form, 4, new Label("Rating (0 to 5, optional):"), rating, "rating");
        addField(form, 5, creatorLabel, creator, "creator");
        addField(form, 6, lengthLabel, length, "length");
        addField(form, 7, new Label("Episodes (TV shows only):"), episodes, "episodes");
        addField(form, 8, new Label("Add to:"), destination, "destination");
        type.setMaxWidth(Double.MAX_VALUE);
        destination.setMaxWidth(Double.MAX_VALUE);
        rating.setPromptText("Leave blank for unrated");
        ScrollPane scroll = new ScrollPane(form);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        setCenter(scroll);

        Button save = new Button("Add media");
        save.setId("add-media");
        save.getStyleClass().add("primary-button");
        message.setId("form-message");
        message.setWrapText(true);
        message.getStyleClass().add("message");
        VBox controls = new VBox(10, save, message);
        controls.getStyleClass().add("actions");
        setBottom(controls);
        type.valueProperty().addListener((observable, previous, current) -> updateFields());
        save.setOnAction(event -> {
            try {
                Media item = createMedia();
                boolean added = "Completed".equals(destination.getValue())
                    ? library.addFinished(item) : library.addToConsume(item) != null;
                if (added) {
                    onChange.run();
                }
                message.setText(added ? "Added." : "This media is already in the library.");
            } catch (IllegalArgumentException exception) {
                message.setText("Check the fields: " + exception.getMessage());
            }
        });
        updateFields();
    }

    /**
     * Associates a label and input and places them on one form row.
     * @param form the grid that contains the inputs
     * @param row the zero-based row to fill
     * @param label the accessible input label
     * @param field the input control
     * @param id the control's stable scene lookup identifier
     */
    private void addField(GridPane form, int row, Label label, Node field, String id) {
        label.setLabelFor(field);
        field.setId(id);
        form.addRow(row, label, field);
    }

    /** Updates the type-specific labels and episode input. */
    private void updateFields() {
        String selected = type.getValue();
        creatorLabel.setText("Book".equals(selected) ? "Author:"
            : "Movie".equals(selected) ? "Director:" : "Creator:");
        lengthLabel.setText("Book".equals(selected) ? "Pages:"
            : "Movie".equals(selected) ? "Duration (minutes):" : "Seasons:");
        episodes.setDisable(!"TVShow".equals(selected));
    }

    /**
     * Reads and validates the form before constructing the selected media type.
     * @return a new, not-started item with the entered rating and details
     * @throws IllegalArgumentException if any required detail or number is invalid
     */
    private Media createMedia() {
        String name = title.getText().trim();
        String category = genre.getText().trim();
        int releaseYear = positiveInteger(year, "Release year");
        double stars = Double.NaN;
        if (!rating.getText().isBlank()) {
            try {
                stars = Double.parseDouble(rating.getText().trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Rating must be a number from 0 to 5.");
            }
            if (!Double.isFinite(stars) || stars < 0 || stars > 5) {
                throw new IllegalArgumentException("Rating must be a number from 0 to 5.");
            }
        }
        String person = creator.getText().trim();
        int amount = positiveInteger(length, lengthLabel.getText().replace(":", ""));
        switch (type.getValue()) {
            case "Book":
                return new Book(name, category, releaseYear, stars, "Not Started", person, amount);
            case "Movie":
                return new Movie(name, category, releaseYear, stars, "Not Started", person, amount);
            default:
                return new TVShow(name, category, releaseYear, stars, "Not Started", person,
                    amount, positiveInteger(episodes, "Episodes"));
        }
    }

    /**
     * Reads a positive integer with a field-specific validation message.
     * @param field the input containing a whole number
     * @param name the field name used in error messages
     * @return the parsed positive integer
     * @throws IllegalArgumentException if the input is missing, nonpositive, fractional, or too large
     */
    private int positiveInteger(TextField field, String name) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException exception) {
            // Use the same message for missing, nonnumeric, and out-of-range input.
        }
        throw new IllegalArgumentException(name + " must be a positive whole number.");
    }
}
