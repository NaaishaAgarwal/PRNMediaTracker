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
import model.Movie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import service.Library;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises JavaFX controls and the real application's shared-library wiring. */
public class GuiIntegrationTest {
    /** Starts the toolkit once. These tests need a desktop display. */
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

    /** Adds every media type and checks updates through the actual app callbacks. */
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

    /** Checks completed additions, duplicates, and validation feedback. */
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

    /** Invalid numeric input never modifies either collection. */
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

    /** Checks dynamic labels, disabled episode input, and TV episode validation. */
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

    /** Searches by button and Enter and checks all six sort choices. */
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

    /** Empty planned actions are disabled and become disabled again after removal. */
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

    /** A failed completion keeps the planned item and displays feedback. */
    @Test
    public void testFailedCompletion() throws Exception {
        onFxThread(() -> {
            Fixture app = new Fixture();
            Book planned = new Book("Title", "Fiction", 2020, "Author", 100);
            app.library.addToConsume(planned);
            app.library.addFinished(new Book("TITLE", "Fiction", 2020, "Author", 100));
            app.planned.refresh();
            click(app.planned, "finish-next");
            assertSame(planned, app.library.peekToConsume());
            assertFalse(planned.isCompleted());
            assertEquals("Already in completed media.", label(app.planned, "planned-message").getText());
        });
    }

    /** Shows the real window and checks that CSS loads and changes rendered properties. */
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

    /** Runs each test's controls and assertions on the JavaFX application thread. */
    private static void onFxThread(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(15, TimeUnit.SECONDS);
    }

    /** Uses the real scene and callbacks rather than replacing the app's wiring. */
    private static final class Fixture {
        private final Library library = new Library();
        private final Scene scene = new MediaTrackerApp().createScene(library);
        private final TabPane tabs = (TabPane) scene.lookup("#media-tabs");
        private final LibraryView completed = (LibraryView) tabs.getTabs().get(0).getContent();
        private final WatchlistView planned = (WatchlistView) tabs.getTabs().get(1).getContent();
        private final AddMediaView form = (AddMediaView) tabs.getTabs().get(2).getContent();

        private void showTab(int index) {
            tabs.getSelectionModel().select(index);
            scene.getRoot().applyCss();
            scene.getRoot().layout();
        }
    }

    private static void fillBook(Parent form, String title) {
        fill(form, "title", title);
        fill(form, "genre", "Fantasy");
        fill(form, "year", "2020");
        fill(form, "creator", "Author");
        fill(form, "length", "100");
    }

    /** Looks through layout children and ScrollPane content, including inactive tabs. */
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

    private static TextField field(Parent view, String id) {
        return (TextField) java.util.Objects.requireNonNull(find(view, id), id);
    }

    private static void fill(Parent view, String id, String value) {
        field(view, id).setText(value);
    }

    private static void select(Parent view, String id, String value) {
        ComboBox<?> box = (ComboBox<?>) find(view, id);
        box.getSelectionModel().select(box.getItems().indexOf(value));
    }

    private static Button button(Parent view, String id) {
        return (Button) java.util.Objects.requireNonNull(find(view, id), id);
    }

    private static void click(Parent view, String id) {
        button(view, id).fire();
    }

    private static Label label(Parent view, String id) {
        return (Label) java.util.Objects.requireNonNull(find(view, id), id);
    }

    private static String text(Parent view, String id) {
        return ((TextArea) java.util.Objects.requireNonNull(find(view, id), id)).getText();
    }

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
