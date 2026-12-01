package test;

import gui.AddMediaView;
import gui.LibraryView;
import gui.MediaTrackerApp;
import gui.WatchlistView;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import service.Library;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises JavaFX controls and the real application's shared-library wiring. */
public class GuiIntegrationTest {
    /** Creates a test instance; the shared JavaFX toolkit is started by BeforeAll. */
    public GuiIntegrationTest() {
    }

    /**
     * Starts the toolkit once. These tests need a desktop display.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @BeforeAll
    public static void startJavaFx() throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        Platform.startup(() -> {
            Platform.setImplicitExit(false);
            ready.countDown();
        });
        assertTrue(ready.await(15, TimeUnit.SECONDS), "JavaFX startup timed out");
    }

    /** Shuts down the toolkit so the JUnit process can exit normally. */
    @AfterAll
    public static void stopJavaFx() {
        Platform.exit();
    }

    /**
     * Adds every media type and checks updates through the actual app callbacks.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testSharedLibrary() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            app.showTab(2);
            fillBook(app.form, "Book title");
            click(app.form, "add-media");
            assertTrue(text(app.planned, "next-planned").contains("Book title"));
            assertFalse(button(app.planned, "finish-next").isDisabled());

            select(app.form, "media-type", "Movie");
            fill(app.form, "title", "Movie title");
            click(app.form, "add-media");
            assertTrue(text(app.planned, "next-planned").contains("Movie title"));

            select(app.form, "media-type", "TVShow");
            fill(app.form, "title", "Show title");
            fill(app.form, "length", "1");
            fill(app.form, "episodes", "10");
            click(app.form, "add-media");
            app.showTab(1);
            click(app.planned, "finish-next");
            assertTrue(app.library.findExact("TVShow", "Show title").isCompleted());
            assertTrue(text(app.completed, "completed-results").contains("Show title"));
            assertTrue(text(app.planned, "next-planned").contains("Movie title"));
            assertEquals("Completed.", label(app.planned, "planned-message").getText());

            click(app.planned, "remove-next");
            assertTrue(app.library.peekToConsume().matchesTitle("Book title"));
            assertTrue(text(app.planned, "next-planned").contains("Book title"));
            assertEquals(1, app.library.listFinished().size());
        });
    }

    /**
     * Checks completed additions, duplicates, and validation feedback.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testCompletedForm() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            app.showTab(2);
            click(app.form, "add-media");
            assertTrue(app.library.listFinished().isEmpty());
            assertTrue(label(app.form, "form-message").getText().startsWith("Check the fields:"));

            fillBook(app.form, "Title");
            fill(app.form, "rating", "5");
            select(app.form, "destination", "Completed");
            click(app.form, "add-media");
            assertEquals("Added.", label(app.form, "form-message").getText());
            click(app.form, "add-media");
            assertEquals(1, app.library.listFinished().size());
            assertTrue(app.library.findExact("Book", "Title").isCompleted());
            assertTrue(text(app.completed, "completed-results").contains("Rating: 5.0/5"));
            assertEquals("This media is already in the library.",
                label(app.form, "form-message").getText());
            select(app.form, "destination", "Planned");
            click(app.form, "add-media");
            assertNull(app.library.peekToConsume());
        });
    }

    /**
     * Invalid numeric input never modifies either collection.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testInvalidNumbersAndOptionalRating() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            app.showTab(2);
            fillBook(app.form, "Title");
            for (String invalid : new String[] {"NaN", "Infinity", "six", "-1", "5.1"}) {
                fill(app.form, "rating", invalid);
                click(app.form, "add-media");
                assertNull(app.library.peekToConsume(), invalid);
                assertTrue(label(app.form, "form-message").getText().contains("Rating must"));
            }
            fill(app.form, "rating", "");
            for (String invalid : new String[] {"", "year", "0", "-2", "2020.5", "999999999999"}) {
                fill(app.form, "year", invalid);
                click(app.form, "add-media");
                assertNull(app.library.peekToConsume(), invalid);
                assertTrue(label(app.form, "form-message").getText().contains("Release year must"));
            }
            fill(app.form, "year", "2020");
            fill(app.form, "length", "0");
            click(app.form, "add-media");
            assertNull(app.library.peekToConsume());
            fill(app.form, "length", "100");
            click(app.form, "add-media");
            assertFalse(app.library.peekToConsume().isRated());
            click(app.form, "add-media");
            assertSame(app.library.peekToConsume(), app.library.popToConsume());
            assertNull(app.library.peekToConsume(), "Duplicate planned items must be rejected");
        });
    }

    /**
     * Checks dynamic labels, disabled episode input, and TV episode validation.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testTypeSpecificFields() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            app.showTab(2);
            fillBook(app.form, "Show");
            assertTrue(field(app.form, "episodes").isDisabled());
            assertEquals("Author:", labelFor(app.form, "creator").getText());
            select(app.form, "media-type", "Movie");
            assertEquals("Director:", labelFor(app.form, "creator").getText());
            assertEquals("Duration (minutes):", labelFor(app.form, "length").getText());
            select(app.form, "media-type", "TVShow");
            assertFalse(field(app.form, "episodes").isDisabled());
            assertEquals("Creator:", labelFor(app.form, "creator").getText());
            assertEquals("Seasons:", labelFor(app.form, "length").getText());
            for (String invalid : new String[] {"", "0", "1.5"}) {
                fill(app.form, "episodes", invalid);
                click(app.form, "add-media");
                assertNull(app.library.peekToConsume());
            }
            fill(app.form, "episodes", "10");
            click(app.form, "add-media");
            assertNotNull(app.library.peekToConsume());
        });
    }

    /**
     * Searches by button and Enter and checks all six sort choices.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testSearchAndSorting() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            app.library.addFinished(new Book("Alpha", "Fantasy", 2020, "Author", 100));
            app.library.addFinished(new Movie("Zebra", "Action", 2000, 5, "Not Started", "Director", 90));
            app.completed.refresh();
            for (String order : new String[] {"Title", "Genre", "Year", "Status", "Type", "Rating"}) {
                select(app.completed, "sort-order", order);
                String result = text(app.completed, "completed-results");
                boolean alphaFirst = order.equals("Title") || order.equals("Status") || order.equals("Type");
                assertEquals(alphaFirst, result.indexOf("Alpha") < result.indexOf("Zebra"), order);
            }
            fill(app.completed, "search-query", " ALP ");
            click(app.completed, "search");
            assertTrue(text(app.completed, "completed-results").contains("Alpha"));
            assertFalse(text(app.completed, "completed-results").contains("Zebra"));
            fill(app.completed, "search-query", "missing");
            field(app.completed, "search-query").fireEvent(new ActionEvent());
            assertEquals("No completed media found.", text(app.completed, "completed-results"));
            fill(app.completed, "search-query", "");
            click(app.completed, "search");
            assertTrue(text(app.completed, "completed-results").contains("Zebra"));
            assertEquals(2, app.library.listFinished().size());
        });
    }

    /**
     * Empty planned actions are disabled and become disabled again after removal.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testEmptyPlannedView() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            assertEquals("No planned media.", text(app.planned, "next-planned"));
            assertTrue(button(app.planned, "finish-next").isDisabled());
            assertTrue(button(app.planned, "remove-next").isDisabled());
            click(app.planned, "finish-next");
            assertTrue(app.library.listFinished().isEmpty());
            app.library.addToConsume(new Book("Book", "Fiction", 2020, "Author", 100));
            app.planned.refresh();
            click(app.planned, "remove-next");
            assertNull(app.library.peekToConsume());
            assertEquals("No planned media.", text(app.planned, "next-planned"));
            assertTrue(button(app.planned, "finish-next").isDisabled());
            assertTrue(button(app.planned, "remove-next").isDisabled());
        });
    }

    /**
     * The form rejects cross-collection duplicates while the completion action moves the item.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testCrossCollectionDuplicatesAndCompletion() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            Book planned = new Book("Title", "Fiction", 2020, "Author", 100);
            app.library.addToConsume(planned);
            app.planned.refresh();
            app.showTab(2);
            fillBook(app.form, "TITLE");
            select(app.form, "destination", "Completed");
            click(app.form, "add-media");
            assertSame(planned, app.library.peekToConsume());
            assertTrue(app.library.listFinished().isEmpty());
            assertFalse(planned.isCompleted());
            assertEquals("This media is already in the library.", label(app.form, "form-message").getText());
            click(app.planned, "finish-next");
            assertNull(app.library.peekToConsume());
            assertSame(planned, app.library.findExact("Book", "Title"));
            assertTrue(planned.isCompleted());
            select(app.form, "destination", "Planned");
            click(app.form, "add-media");
            assertNull(app.library.peekToConsume());
            assertEquals(1, app.library.listFinished().size());
        });
    }

    /**
     * Exact matching calls findExact rather than the partial-search tree; Show All resets it.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testExactSearchAndShowAll() throws Exception {
        onFxThread(() -> {
            ExactLookupLibrary library = new ExactLookupLibrary();
            library.addFinished(new Book("Twilight", "Fantasy", 2005, "Author", 100));
            library.addFinished(new Movie("Twilight", "Fantasy", 2008, 5, "Not Started", "Director", 90));
            library.addFinished(new Book("Twilight Saga", "Fantasy", 2009, "Author", 100));
            library.addFinished(new TVShow("Show", "Drama", 2020, Double.NaN, "Not Started", "Creator", 1, 8));
            LibraryView view = new LibraryView(library);
            new Scene(view).getRoot().applyCss();
            fill(view, "search-query", "  tWiLiGhT  ");
            select(view, "search-mode", "Exact title");
            library.exactCalls = 0;
            library.partialCalls = 0;
            click(view, "search");
            assertEquals(3, library.exactCalls);
            assertEquals(0, library.partialCalls);
            assertEquals(2, text(view, "completed-results").split("\\n\\n").length);
            assertFalse(text(view, "completed-results").contains("Twilight Saga"));
            select(view, "search-type", "Book");
            library.exactCalls = 0;
            click(view, "search");
            assertEquals(1, library.exactCalls);
            assertTrue(text(view, "completed-results").startsWith("BOOK"));
            assertFalse(text(view, "completed-results").contains("MOVIE"));
            fill(view, "search-query", "Twil");
            click(view, "search");
            assertEquals("No completed media found.", text(view, "completed-results"));
            fill(view, "search-query", " ");
            library.exactCalls = 0;
            click(view, "search");
            assertEquals("Enter a title for exact search.", text(view, "completed-results"));
            assertEquals(0, library.exactCalls);
            select(view, "sort-order", "Rating");
            click(view, "show-all");
            assertEquals("", field(view, "search-query").getText());
            assertEquals("Contains", ((ComboBox<?>) find(view, "search-mode")).getValue());
            assertEquals("All types", ((ComboBox<?>) find(view, "search-type")).getValue());
            assertEquals("Rating", ((ComboBox<?>) find(view, "sort-order")).getValue());
            assertEquals(4, text(view, "completed-results").split("\\n\\n").length);
            assertTrue(text(view, "completed-results").startsWith("MOVIE"));
            select(view, "search-mode", "Exact title");
            select(view, "search-type", "TV Show");
            fill(view, "search-query", "show");
            click(view, "search");
            assertTrue(text(view, "completed-results").startsWith("TV SHOW"));
        });
    }

    /**
     * Filters every planned type without changing the stack or targeting a hidden filtered item.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testPlannedListAndFilters() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            Book book = new Book("First book", "Fiction", 2020, "Author", 100);
            Movie movie = new Movie("Next movie", "Drama", 2021, 4, "Not Started", "Director", 90);
            TVShow show = new TVShow("Top show", "Drama", 2022, Double.NaN, "Not Started", "Creator", 1, 8);
            app.library.addToConsume(book);
            app.library.addToConsume(movie);
            app.library.addToConsume(show);
            app.showTab(1);
            app.planned.refresh();
            String all = text(app.planned, "planned-results");
            assertTrue(all.indexOf("Top show") < all.indexOf("Next movie"));
            assertTrue(all.indexOf("Next movie") < all.indexOf("First book"));
            String[] types = {"Book", "Movie", "TV Show"};
            String[] titles = {"First book", "Next movie", "Top show"};
            for (int i = 0; i < types.length; i++) {
                select(app.planned, "planned-type", types[i]);
                assertTrue(text(app.planned, "planned-results").contains(titles[i]));
                assertEquals(1, text(app.planned, "planned-results").split("\\n\\n").length);
                assertEquals("1 of 3 items", label(app.planned, "planned-count").getText());
                assertEquals(List.of(show, movie, book), app.library.listToConsume());
            }
            select(app.planned, "planned-type", "Book");
            assertTrue(text(app.planned, "next-planned").contains("Top show"));
            click(app.planned, "finish-next");
            assertSame(show, app.library.findExact("TVShow", "Top show"));
            assertEquals(List.of(movie, book), app.library.listToConsume());
            assertEquals("1 of 2 items", label(app.planned, "planned-count").getText());
            select(app.planned, "planned-type", "TV Show");
            assertEquals("No planned media found.", text(app.planned, "planned-results"));
            assertEquals("0 of 2 items", label(app.planned, "planned-count").getText());
            select(app.planned, "planned-type", "All types");
            assertEquals(2, text(app.planned, "planned-results").split("\\n\\n").length);
            click(app.planned, "remove-next");
            assertFalse(text(app.planned, "planned-results").contains("Next movie"));
        });
    }

    /** Counts which library search API the completed view invokes. */
    private static final class ExactLookupLibrary extends Library {
        /** The number of calls to the instrumented exact lookup. */
        private int exactCalls;
        /** The number of calls to the instrumented partial search. */
        private int partialCalls;

        /** Creates an empty library with zero search calls. */
        private ExactLookupLibrary() {
        }

        /**
         * Counts a hash lookup before using the real library implementation.
         * @param type the canonical media type
         * @param title the full title
         * @return the item found by the hash index, or null
         */
        @Override
        public Media findExact(String type, String title) {
            exactCalls++;
            return super.findExact(type, title);
        }

        /**
         * Counts a partial search before using the real title tree.
         * @param query the title fragment
         * @return the matching completed items
         */
        @Override
        public List<Media> searchTitles(String query) {
            partialCalls++;
            return super.searchTitles(query);
        }
    }

    /**
     * Shows the real window and checks that CSS loads and changes rendered properties.
     * @throws Exception if JavaFX startup or the queued action fails or times out
     */
    @Test
    public void testWindowAndStylesheet() throws Exception {
        onFxThread(() -> {
            Stage stage = new Stage();
            try {
                new MediaTrackerApp().start(stage);
                assertTrue(stage.isShowing());
                assertEquals("Media Tracker", stage.getTitle());
                Scene scene = stage.getScene();
                assertEquals(1, scene.getStylesheets().size());
                scene.getRoot().applyCss();
                scene.getRoot().layout();
                Label heading = (Label) scene.lookup(".heading");
                assertEquals(26, heading.getFont().getSize(), 0.01);
                assertEquals(Color.WHITE, heading.getTextFill());
                TabPane tabs = (TabPane) scene.lookup("#media-tabs");
                assertEquals(3, tabs.getTabs().size());
                assertEquals(TabPane.TabClosingPolicy.UNAVAILABLE, tabs.getTabClosingPolicy());
                Parent completed = (Parent) tabs.getTabs().get(0).getContent();
                Parent planned = (Parent) tabs.getTabs().get(1).getContent();
                assertTrue(text(completed, "completed-results").contains("Grim Tidings"));
                assertTrue(text(completed, "completed-results").contains("Set It Up"));
                assertTrue(text(completed, "completed-results").contains("Gossip Girl"));
                assertTrue(text(planned, "next-planned").contains("The Midnight Library"));
                tabs.getSelectionModel().select(2);
                scene.getRoot().applyCss();
                scene.getRoot().layout();
                Button save = button((Parent) tabs.getTabs().get(2).getContent(), "add-media");
                assertEquals(Color.WHITE, save.getTextFill());
                assertEquals(Color.web("#3559a6"), save.getBackground().getFills().get(0).getFill());
            } finally {
                stage.close();
            }
        });
    }

    /**
     * Runs assertions on the JavaFX thread and propagates failures to JUnit.
     * @param action the assertions and control interactions to execute
     * @throws Exception if the action fails or does not finish within fifteen seconds
     */
    private static void onFxThread(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }

    /** Uses the real scene and callbacks rather than replacing the app's wiring. */
    private static final class Fixture {
        /** The empty library shared by this fixture's real application views. */
        private final Library library = new Library();
        /** The real scene created with the fixture's empty library. */
        private final Scene scene = new MediaTrackerApp().createScene(library);
        /** The tab pane that owns all three fixture views. */
        private final TabPane tabs = (TabPane) scene.lookup("#media-tabs");
        /** The completed tab extracted from the real application scene. */
        private final LibraryView completed = (LibraryView) tabs.getTabs().get(0).getContent();
        /** The planned tab extracted from the real application scene. */
        private final WatchlistView planned = (WatchlistView) tabs.getTabs().get(1).getContent();
        /** The add-media tab whose callbacks refresh the shared views. */
        private final AddMediaView form = (AddMediaView) tabs.getTabs().get(2).getContent();

        /** Creates the fixture after its shared library and views have been initialized. */
        private Fixture() {
        }

        /**
         * Selects a tab and installs its control skins before assertions inspect it.
         * @param index the zero-based tab index
         */
        private void showTab(int index) {
            tabs.getSelectionModel().select(index);
            scene.getRoot().applyCss();
            scene.getRoot().layout();
        }
    }

    /**
     * Fills a minimal valid book form while preserving the other form choices.
     * @param form the add-media view
     * @param title the title to enter
     */
    private static void fillBook(Parent form, String title) {
        fill(form, "title", title);
        fill(form, "genre", "Fantasy");
        fill(form, "year", "2020");
        fill(form, "creator", "Author");
        fill(form, "length", "100");
    }

    /**
     * Finds a stable control identifier, including content inside an unskinned scroll pane.
     * @param root the node whose subtree is searched
     * @param id the exact node identifier
     * @return the matching node, or null when absent
     */
    private static Node find(Node root, String id) {
        if (id.equals(root.getId())) {
            return root;
        }
        if (root instanceof ScrollPane) {
            Node found = find(((ScrollPane) root).getContent(), id);
            if (found != null) {
                return found;
            }
        }
        if (root instanceof Parent) {
            for (Node child : ((Parent) root).getChildrenUnmodifiable()) {
                Node found = find(child, id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Gets a required text field by its scene identifier.
     * @param view the containing view
     * @param id the text field identifier
     * @return the text field; fails immediately when it is absent
     */
    private static TextField field(Parent view, String id) {
        return (TextField) java.util.Objects.requireNonNull(find(view, id), id);
    }

    /**
     * Replaces a form or search field's text.
     * @param view the containing view
     * @param id the text field identifier
     * @param value the replacement input
     */
    private static void fill(Parent view, String id, String value) {
        field(view, id).setText(value);
    }

    /**
     * Chooses an existing combo-box option through its selection model.
     * @param view the containing view
     * @param id the combo-box identifier
     * @param value the option to select
     */
    private static void select(Parent view, String id, String value) {
        ComboBox<?> box = (ComboBox<?>) find(view, id);
        box.getSelectionModel().select(box.getItems().indexOf(value));
    }

    /**
     * Gets a required button by its scene identifier.
     * @param view the containing view
     * @param id the button identifier
     * @return the matching button; fails immediately when it is absent
     */
    private static Button button(Parent view, String id) {
        return (Button) java.util.Objects.requireNonNull(find(view, id), id);
    }

    /**
     * Fires the named JavaFX button without using a native mouse.
     * @param view the containing view
     * @param id the button identifier
     */
    private static void click(Parent view, String id) {
        button(view, id).fire();
    }

    /**
     * Gets a required label by its scene identifier.
     * @param view the containing view
     * @param id the label identifier
     * @return the matching label; fails immediately when it is absent
     */
    private static Label label(Parent view, String id) {
        return (Label) java.util.Objects.requireNonNull(find(view, id), id);
    }

    /**
     * Reads a view's result or preview text area.
     * @param view the containing view
     * @param id the text-area identifier
     * @return the current displayed text
     */
    private static String text(Parent view, String id) {
        return ((TextArea) java.util.Objects.requireNonNull(find(view, id), id)).getText();
    }

    /**
     * Finds the accessible label associated with a form input.
     * @param view the containing form
     * @param id the input's identifier
     * @return the label whose labelFor property refers to the input
     */
    private static Label labelFor(Parent view, String id) {
        Node input = find(view, id);
        for (Node node : input.getParent().getChildrenUnmodifiable()) {
            if (node instanceof Label && ((Label) node).getLabelFor() == input) {
                return (Label) node;
            }
        }
        throw new AssertionError("Missing label for " + id);
    }
}
