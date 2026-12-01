package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import service.Library;

/** Adds books, movies, and TV shows to the shared library. */
public final class AddMediaView extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JComboBox<String> type = new JComboBox<>(new String[] {"Book", "Movie", "TVShow"});
    private final JComboBox<String> destination = new JComboBox<>(new String[] {"Planned", "Completed"});
    private final JTextField title = new JTextField();
    private final JTextField genre = new JTextField();
    private final JTextField year = new JTextField();
    private final JTextField rating = new JTextField();
    private final JTextField creator = new JTextField();
    private final JTextField length = new JTextField();
    private final JTextField episodes = new JTextField();
    private final JLabel creatorLabel = new JLabel("Author:");
    private final JLabel lengthLabel = new JLabel("Pages:");
    private final JLabel message = new JLabel(" ");

    /**
     * Creates the media form.
     * @param library the shared library
     * @param onChange refreshes the application after an addition
     */
    public AddMediaView(Library library, Runnable onChange) {
        super(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addField(form, "Type:", type);
        addField(form, "Title:", title);
        addField(form, "Genre:", genre);
        addField(form, "Release year:", year);
        addField(form, "Rating (0 to 5, optional):", rating);
        creatorLabel.setLabelFor(creator);
        form.add(creatorLabel);
        form.add(creator);
        lengthLabel.setLabelFor(length);
        form.add(lengthLabel);
        form.add(length);
        addField(form, "Episodes (TV shows only):", episodes);
        addField(form, "Add to:", destination);
        add(form, BorderLayout.CENTER);
        JPanel controls = new JPanel();
        JButton save = new JButton("Add media");
        controls.add(save);
        controls.add(message);
        add(controls, BorderLayout.SOUTH);
        type.addActionListener(event -> updateFields());
        save.addActionListener(event -> {
            try {
                Media item = createMedia();
                boolean added = destination.getSelectedIndex() == 1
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
     * Adds a labeled field to the form.
     * @param form the form panel
     * @param text the label text
     * @param field the input field
     */
    private void addField(JPanel form, String text, JComponent field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        form.add(label);
        form.add(field);
    }

    /** Updates labels for the selected media type. */
    private void updateFields() {
        int selected = type.getSelectedIndex();
        creatorLabel.setText(selected == 0 ? "Author:" : selected == 1 ? "Director:" : "Creator:");
        lengthLabel.setText(selected == 0 ? "Pages:" : selected == 1 ? "Duration (minutes):" : "Seasons:");
        episodes.setEnabled(selected == 2);
    }

    /**
     * Creates media from the form fields.
     * @return the new media item
     * @throws IllegalArgumentException if a field is invalid
     */
    private Media createMedia() {
        String name = title.getText().trim();
        String category = genre.getText().trim();
        int releaseYear = Integer.parseInt(year.getText().trim());
        double stars = rating.getText().isBlank() ? Double.NaN : Double.parseDouble(rating.getText().trim());
        String person = creator.getText().trim();
        int amount = Integer.parseInt(length.getText().trim());
        switch (type.getSelectedIndex()) {
            case 0:
                return new Book(name, category, releaseYear, stars, "Not Started", person, amount);
            case 1:
                return new Movie(name, category, releaseYear, stars, "Not Started", person, amount);
            default:
                return new TVShow(name, category, releaseYear, stars, "Not Started", person,
                    amount, Integer.parseInt(episodes.getText().trim()));
        }
    }
}
