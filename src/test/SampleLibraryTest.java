package test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import org.junit.jupiter.api.Test;
import service.Library;
import service.SampleLibrary;

import static org.junit.jupiter.api.Assertions.*;

/** Checks the personal sample's counts, ratings, stack order, and independent state. */
public class SampleLibraryTest {
    @Test
    public void testCompletedExamples() {
        Library library = SampleLibrary.create();
        List<Media> completed = library.listFinished();
        assertEquals(50, completed.size());
        assertEquals(25, count(completed, Book.class));
        assertEquals(15, count(completed, Movie.class));
        assertEquals(10, count(completed, TVShow.class));
        assertEquals(50, new HashSet<>(completed).size());
        assertEquals(50, library.searchTitles("").size());
        assertEquals(50, library.sortByTitle().size());
        for (Media item : completed) {
            assertTrue(item.isCompleted());
            if (item instanceof TVShow) {
                assertTrue(((TVShow) item).hasFinishedAllEpisodes());
            }
            if (!(item instanceof Book)) {
                assertFalse(item.isRated(), "Netflix provides no personal ratings");
            }
        }
    }

    @Test
    public void testPlannedExamplesAndNoOverlap() {
        Library library = SampleLibrary.create();
        Set<Media> completed = new HashSet<>(library.listFinished());
        List<Media> planned = drainPlanned(library);
        assertEquals(25, planned.size());
        assertEquals(15, count(planned, Book.class));
        assertEquals(5, count(planned, Movie.class));
        assertEquals(5, count(planned, TVShow.class));
        assertEquals(25, new HashSet<>(planned).size());
        for (Media item : planned) {
            assertTrue(item.isNotStarted());
            assertFalse(item.isRated());
            assertFalse(completed.contains(item));
        }
        assertTrue(planned.get(0).matchesTitle("The Midnight Library (The Midnight World, #1)"));
        assertTrue(planned.get(1).matchesTitle("The DUFF"));
        assertTrue(planned.stream().anyMatch(item -> item.matchesTitle("Pretty Little Liars")));
        assertTrue(planned.stream().anyMatch(item -> item.matchesTitle("Maxton Hall: Season 1")));
        assertNull(library.peekToConsume());
    }

    @Test
    public void testSourceRatingsAndSelections() {
        Library library = SampleLibrary.create();
        Media book = library.findExact("Book", "The Sixth Faction (The Sixth Faction, #1)");
        assertNotNull(book);
        assertEquals("Rating: 3.75/5", book.displayRating());
        assertTrue(book.displaySummary().contains("Pages: 528"));
        assertEquals("Rating: 2.5/5", library.findExact("Book",
            "Chained (A Choice of Light and Dark, #1)").displayRating());
        assertNotNull(library.findExact("Movie", "To All the Boys I've Loved Before"));
        assertNotNull(library.findExact("TVShow", "Queen Charlotte: A Bridgerton Story"));
        assertNull(library.findExact("Book", "Our Dark Incantations"), "Currently reading is not completed");
        assertNull(library.findExact("Book", "Rose in Chains (The Evermore Trilogy, #1)"),
            "Did-not-finish books are not completed");
    }

    @Test
    public void testSamplesAreIndependentAndBaseLibraryStaysEmpty() {
        Library first = SampleLibrary.create();
        Library second = SampleLibrary.create();
        Media original = second.peekToConsume();
        Media completed = first.finishFirstToConsume();
        assertNotNull(completed);
        assertTrue(completed.isCompleted());
        assertEquals(51, first.listFinished().size());
        assertEquals(24, drainPlanned(first).size());
        assertTrue(original.isNotStarted());
        assertEquals(50, second.listFinished().size());
        assertEquals(25, drainPlanned(second).size());
        Library empty = new Library();
        assertTrue(empty.listFinished().isEmpty());
        assertNull(empty.peekToConsume());
    }

    private static long count(List<Media> items, Class<? extends Media> type) {
        return items.stream().filter(type::isInstance).count();
    }

    private static List<Media> drainPlanned(Library library) {
        List<Media> result = new ArrayList<>();
        Media next;
        while ((next = library.popToConsume()) != null) {
            result.add(next);
        }
        return result;
    }
}
