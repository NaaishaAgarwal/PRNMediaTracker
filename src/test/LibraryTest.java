package test;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import org.junit.jupiter.api.Test;
import service.Library;

import static org.junit.jupiter.api.Assertions.*;

/** Tests completed media, planned media, and library queries. */
public class LibraryTest {
    /** Creates a test instance for library invariants, searching, and sorting. */
    public LibraryTest() {
    }

    /** Tests an empty library and its iterator. */
    @Test
    public void testEmptyLibrary() {
        Library library = new Library();

        assertTrue(library.listFinished().isEmpty());
        assertTrue(library.searchTitles("").isEmpty());
        assertTrue(library.sortByTitle().isEmpty());
        assertTrue(library.sortByGenre().isEmpty());
        assertTrue(library.sortByYear().isEmpty());
        assertTrue(library.sortByStatus().isEmpty());
        assertTrue(library.sortByType().isEmpty());
        assertTrue(library.sortByRating().isEmpty());
        assertNull(library.findExact("Book", "Missing"));
        assertNull(library.peekToConsume());
        assertNull(library.popToConsume());
        assertNull(library.finishFirstToConsume());
        assertFalse(library.iterator().hasNext());
        assertThrows(NoSuchElementException.class, () -> library.iterator().next());
    }

    /** Tests completed duplicates and identical titles with different types. */
    @Test
    public void testCompletedDuplicates() {
        Library library = new Library();
        Book first = new Book("Twilight", "Fantasy", 2005, "Author", 498);
        Book duplicate = new Book("TWILIGHT", "Fantasy", 2005, "Author", 498);
        Movie movie = new Movie("Twilight", "Fantasy", 2008, 4, "Not Started", "Director", 122);

        assertTrue(library.addFinished(first));
        assertFalse(library.addFinished(first));
        assertFalse(library.addFinished(duplicate));
        assertTrue(duplicate.isNotStarted());
        assertTrue(library.addFinished(movie));
        assertTrue(first.isCompleted());
        assertTrue(movie.isCompleted());
        assertEquals(List.of(first, movie), library.listFinished());
        assertSame(first, library.findExact("book", "TWILIGHT"));
        assertSame(movie, library.findExact("MOVIE", "twilight"));
    }

    /** Tests one planned stack for books, movies, and TV shows. */
    @Test
    public void testCombinedStack() {
        Library library = new Library();
        Book book = new Book("Book", "Fantasy", 2020, "Author", 100);
        Movie movie = new Movie("Movie", "Drama", 2021, 4, "Not Started", "Director", 100);
        TVShow show = new TVShow("Show", "Drama", 2022, Double.NaN, "In Progress", "Creator", 1, 10);

        assertSame(book, library.addToConsume(book));
        assertSame(movie, library.addToConsume(movie));
        assertSame(show, library.addToConsume(show));
        assertSame(show, library.peekToConsume());
        assertSame(show, library.popToConsume());
        assertSame(movie, library.popToConsume());
        assertSame(book, library.popToConsume());
        assertNull(library.popToConsume());
        assertTrue(book.isNotStarted());
        assertTrue(show.isInProgress());
        assertTrue(library.listFinished().isEmpty());
    }

    /** Tests duplicate and completed rejection in the planned stack. */
    @Test
    public void testPlannedDuplicates() {
        Library library = new Library();
        Book book = new Book("Title", "Fantasy", 2020, "Author", 100);
        Book duplicate = new Book("TITLE", "Fantasy", 2020, "Author", 100);
        Book completed = new Book("Other", "Fantasy", 2020, 3, "Completed", "Author", 100);

        assertSame(book, library.addToConsume(book));
        assertNull(library.addToConsume(book));
        assertNull(library.addToConsume(duplicate));
        assertNull(library.addToConsume(completed));
        assertSame(book, library.popToConsume());
        assertNull(library.popToConsume());
        assertTrue(library.addFinished(book));
        assertNull(library.addToConsume(duplicate));
    }

    /** Tests completing only the top planned item. */
    @Test
    public void testFinishFirstToConsume() {
        Library library = new Library();
        Book first = new Book("Alpha", "Fantasy", 2020, "Author", 100);
        Book second = new Book("Beta", "Fantasy", 2020, "Author", 100);
        library.addToConsume(first);
        library.addToConsume(second);

        assertSame(second, library.finishFirstToConsume());
        assertTrue(second.isCompleted());
        assertSame(first, library.peekToConsume());
        assertSame(second, library.findExact("Book", "Beta"));
        assertEquals(List.of(second), library.sortByTitle());
        assertSame(first, library.finishFirstToConsume());
        assertNull(library.peekToConsume());
        assertEquals(List.of(second, first), library.listFinished());
    }

    /** Rejects a completed duplicate without changing the existing planned item. */
    @Test
    public void testCrossCollectionDuplicates() {
        Library library = new Library();
        Book planned = new Book("Title", "Fantasy", 2020, "Author", 100);
        Book completed = new Book("TITLE", "Fantasy", 2020, "Author", 100);
        library.addToConsume(planned);
        assertFalse(library.addFinished(completed));
        assertFalse(library.addFinished(planned));

        assertSame(planned, library.peekToConsume());
        assertTrue(planned.isNotStarted());
        assertTrue(completed.isNotStarted());
        assertTrue(library.listFinished().isEmpty());
        assertSame(planned, library.finishFirstToConsume());
        assertNull(library.peekToConsume());
        assertEquals(List.of(planned), library.listFinished());
        assertNull(library.addToConsume(completed));
        assertFalse(library.addFinished(completed));
    }

    /** A duplicate below the top is rejected; snapshots cannot mutate stack order. */
    @Test
    public void testPlannedSnapshotAndBuriedDuplicate() {
        Library library = new Library();
        Book first = new Book("First", "Fiction", 2020, "Author", 100);
        Movie top = new Movie("Top", "Drama", 2021, 4, "Not Started", "Director", 90);
        assertTrue(library.listToConsume().isEmpty());
        library.addToConsume(first);
        library.addToConsume(top);
        List<Media> snapshot = library.listToConsume();
        assertEquals(List.of(top, first), snapshot);
        snapshot.clear();
        assertEquals(List.of(top, first), library.listToConsume());
        Book duplicate = new Book("FIRST", "Fiction", 2020, "Author", 100);
        assertFalse(library.addFinished(duplicate));
        assertTrue(duplicate.isNotStarted());
        assertSame(top, library.finishFirstToConsume());
        assertEquals(List.of(first), library.listToConsume());
        assertTrue(library.addFinished(new Movie("FIRST", "Drama", 2020,
            Double.NaN, "Not Started", "Director", 90)), "Same title with a different type is allowed");
        assertEquals(List.of(first), library.listToConsume());
    }

    /** Tests all six sorting methods without changing insertion order. */
    @Test
    public void testSorting() {
        Library library = new Library();
        Book book = new Book("Zebra", "fantasy", 2000, 2, "Not Started", "Author", 100);
        Movie movie = new Movie("Alpha", "Action", 2010, 5, "Not Started", "Director", 100);
        TVShow show = new TVShow("Middle", "Drama", 2020, Double.NaN, "Not Started", "Creator", 1, 10);
        library.addFinished(show);
        library.addFinished(book);
        library.addFinished(movie);

        assertEquals(List.of(movie, show, book), library.sortByTitle());
        assertEquals(List.of(movie, show, book), library.sortByGenre());
        assertEquals(List.of(book, movie, show), library.sortByYear());
        assertEquals(List.of(show, book, movie), library.sortByStatus());
        assertEquals(List.of(book, movie, show), library.sortByType());
        assertEquals(List.of(movie, book, show), library.sortByRating());
        assertEquals(List.of(show, book, movie), library.listFinished());
    }

    /** Tests rated items before unrated items, including a zero rating. */
    @Test
    public void testRatedBeforeUnrated() {
        Library library = new Library();
        Book unrated = new Book("Unrated", "Fantasy", 2020, "Author", 100);
        Book zero = new Book("Zero", "Fantasy", 2020, 0, "Not Started", "Author", 100);
        Book highest = new Book("Highest", "Fantasy", 2020, 5, "Not Started", "Author", 100);
        library.addFinished(unrated);
        library.addFinished(zero);
        library.addFinished(highest);

        assertEquals(List.of(highest, zero, unrated), library.sortByRating());
    }

    /** Tests title ties ordered by media type. */
    @Test
    public void testTitleTies() {
        Library library = new Library();
        Book book = new Book("Same", "Fantasy", 2020, "Author", 100);
        Movie movie = new Movie("SAME", "Drama", 2020, 4, "Not Started", "Director", 100);
        library.addFinished(movie);
        library.addFinished(book);

        assertEquals(List.of(book, movie), library.sortByTitle());
    }

    /** Tests exact and partial searches over completed media only. */
    @Test
    public void testSearching() {
        Library library = new Library();
        Book finished = new Book("Fourth Wing", "Fantasy", 2023, "Author", 528);
        Book planned = new Book("Other Wing", "Fantasy", 2023, "Author", 100);
        library.addFinished(finished);
        library.addToConsume(planned);

        assertSame(finished, library.findExact("BOOK", "fourth wing"));
        assertNull(library.findExact("Book", "Wing"));
        assertNull(library.findExact("Movie", "Fourth Wing"));
        assertNull(library.findExact("Book", "Other Wing"));
        assertEquals(List.of(finished), library.searchTitles("WING"));
        assertEquals(List.of(finished), library.searchTitles(""));
        assertTrue(library.searchTitles("Missing").isEmpty());
    }

    /** Tests that returned lists cannot change the library collections. */
    @Test
    public void testDefensiveCopies() {
        Library library = new Library();
        Book book = new Book("Title", "Fantasy", 2020, "Author", 100);
        library.addFinished(book);
        for (List<Media> result : List.of(library.listFinished(), library.searchTitles(""),
                library.sortByTitle(), library.sortByGenre(), library.sortByYear(),
                library.sortByStatus(), library.sortByType(), library.sortByRating())) {
            result.clear();
        }

        assertEquals(List.of(book), library.listFinished());
        assertEquals(List.of(book), library.sortByTitle());
        assertSame(book, library.findExact("Book", "Title"));
    }

    /** Tests independent iterators, exhaustion, and unsupported removal. */
    @Test
    public void testIterator() {
        Library library = new Library();
        Book first = new Book("Beta", "Fantasy", 2020, "Author", 100);
        Book second = new Book("Alpha", "Fantasy", 2020, "Author", 100);
        library.addFinished(first);
        library.addFinished(second);
        Iterator<Media> iterator = library.iterator();
        Iterator<Media> other = library.iterator();

        assertTrue(iterator.hasNext());
        assertTrue(iterator.hasNext());
        assertSame(first, iterator.next());
        assertSame(second, iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertSame(first, other.next());
    }

    /** Tests invalid additions and searches without modifying the library. */
    @Test
    public void testInvalidInput() {
        Library library = new Library();

        assertThrows(IllegalArgumentException.class, () -> library.addFinished(null));
        assertThrows(IllegalArgumentException.class, () -> library.addToConsume(null));
        assertThrows(IllegalArgumentException.class, () -> library.searchTitles(null));
        for (String text : new String[] {null, "", "  "}) {
            assertThrows(IllegalArgumentException.class, () -> library.findExact(text, "Title"));
            assertThrows(IllegalArgumentException.class, () -> library.findExact("Book", text));
        }
        assertTrue(library.listFinished().isEmpty());
        assertNull(library.peekToConsume());
    }
}
