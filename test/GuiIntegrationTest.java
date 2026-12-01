package test;

import gui.AddMediaView;
import gui.LibraryView;
import gui.WatchlistView;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import model.Book;
import org.junit.jupiter.api.Test;
import service.Library;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the GUI panels with a shared library on the Swing event thread. */
public class GuiIntegrationTest {
    /**
     * Tests adding all media types and completing the top planned item.
     * @throws Exception if the Swing action fails
     */
    @Test
    public void testSharedLibrary() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Library library = new Library();
            LibraryView completed = new LibraryView(library);
            WatchlistView planned = new WatchlistView(library, completed::refresh);
            AddMediaView form = new AddMediaView(library, planned::refresh);
            fill(form, "Title:", "Book title");
            fill(form, "Genre:", "Fantasy");
            fill(form, "Release year:", "2020");
            fill(form, "Author:", "Author");
            fill(form, "Pages:", "100");
            click(form, "Add media");
            assertTrue(components(planned, JTextArea.class).get(0).getText().contains("Book title"));

            select(form, "Type:", "Movie");
            fill(form, "Title:", "Movie title");
            click(form, "Add media");
            assertTrue(components(planned, JTextArea.class).get(0).getText().contains("Movie title"));

            select(form, "Type:", "TVShow");
            fill(form, "Title:", "Show title");
            fill(form, "Seasons:", "1");
            fill(form, "Episodes (TV shows only):", "10");
            click(form, "Add media");
            click(planned, "Mark completed");

            assertTrue(library.findExact("TVShow", "Show title").isCompleted());
            assertTrue(components(completed, JTextArea.class).get(0).getText().contains("Show title"));
            assertTrue(library.peekToConsume().matchesTitle("Movie title"));
            planned.refresh();
            click(planned, "Remove next");
            assertTrue(library.peekToConsume().matchesTitle("Book title"));
            assertEquals(1, library.listFinished().size());
        });
    }

    /**
     * Tests completed additions, validation, and duplicate messages.
     * @throws Exception if the Swing action fails
     */
    @Test
    public void testCompletedForm() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Library library = new Library();
            LibraryView completed = new LibraryView(library);
            AddMediaView form = new AddMediaView(library, completed::refresh);
            click(form, "Add media");
            assertTrue(library.listFinished().isEmpty());
            assertTrue(components(form, JLabel.class).stream()
                .anyMatch(label -> label.getText().startsWith("Check the fields:")));

            fill(form, "Title:", "Title");
            fill(form, "Genre:", "Fantasy");
            fill(form, "Release year:", "2020");
            fill(form, "Author:", "Author");
            fill(form, "Pages:", "100");
            fill(form, "Rating (0 to 5, optional):", "5");
            select(form, "Add to:", "Completed");
            click(form, "Add media");
            click(form, "Add media");

            assertEquals(1, library.listFinished().size());
            assertTrue(library.findExact("Book", "Title").isCompleted());
            assertTrue(components(completed, JTextArea.class).get(0).getText().contains("Rating: 5.0/5"));
            assertTrue(components(form, JLabel.class).stream()
                .anyMatch(label -> label.getText().equals("This media is already in the library.")));
        });
    }

    /**
     * Tests title search and rating sorting in the completed view.
     * @throws Exception if the Swing action fails
     */
    @Test
    public void testSearchAndSorting() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Library library = new Library();
            library.addFinished(new Book("Alpha", "Fantasy", 2020, "Author", 100));
            library.addFinished(new Book("Zebra", "Fantasy", 2020, 5, "Not Started", "Author", 100));
            LibraryView view = new LibraryView(library);
            JTextArea results = components(view, JTextArea.class).get(0);
            JComboBox<?> sort = components(view, JComboBox.class).get(0);

            assertTrue(results.getText().indexOf("Alpha") < results.getText().indexOf("Zebra"));
            sort.setSelectedItem("Rating");
            assertTrue(results.getText().indexOf("Zebra") < results.getText().indexOf("Alpha"));
            components(view, JTextField.class).get(0).setText("ALP");
            click(view, "Search");
            assertTrue(results.getText().contains("Alpha"));
            assertFalse(results.getText().contains("Zebra"));
            assertEquals(2, library.listFinished().size());
        });
    }

    /**
     * Finds controls of a given type.
     * @param parent the parent container
     * @param type the control type
     * @param <T> the component type
     * @return the matching controls
     */
    private <T extends Component> List<T> components(Container parent, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                matches.add(type.cast(child));
            }
            if (child instanceof Container) {
                matches.addAll(components((Container) child, type));
            }
        }
        return matches;
    }

    /**
     * Finds a field by its label.
     * @param view the form
     * @param text the label text
     * @return the labeled field
     */
    private Component field(Container view, String text) {
        return components(view, JLabel.class).stream()
            .filter(label -> label.getText().equals(text)).findFirst().orElseThrow().getLabelFor();
    }

    /**
     * Fills a text field.
     * @param view the form
     * @param label the field label
     * @param value the input text
     */
    private void fill(Container view, String label, String value) {
        ((JTextField) field(view, label)).setText(value);
    }

    /**
     * Selects a form option.
     * @param view the form
     * @param label the field label
     * @param value the option
     */
    private void select(Container view, String label, String value) {
        ((JComboBox<?>) field(view, label)).setSelectedItem(value);
    }

    /**
     * Clicks a named button.
     * @param view the view
     * @param text the button text
     */
    private void click(Container view, String text) {
        components(view, JButton.class).stream().filter(button -> button.getText().equals(text))
            .findFirst().orElseThrow().doClick(0);
    }
}
