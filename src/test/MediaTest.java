package test;

import java.util.Locale;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests media identity, comparisons, and validation. */
public class MediaTest {
    /** Creates a test instance for media validation, identity, and state changes. */
    public MediaTest() {
    }

    /** The public getters preserve titles and use the hash index's canonical type names. */
    @Test
    public void testTitleAndTypeGetters() {
        Book book = new Book("Mixed CASE title", "Fiction", 2020, "Author", 100);
        Movie movie = new Movie("Movie", "Drama", 2020, 3, "Not Started", "Director", 90);
        TVShow show = new TVShow("Show", "Drama", 2020, Double.NaN, "Not Started", "Creator", 1, 8);
        assertEquals("Mixed CASE title", book.getTitle());
        assertEquals("Book", book.getType());
        assertEquals("Movie", movie.getType());
        assertEquals("TVShow", show.getType());
        book.finish();
        book.rate(5);
        assertEquals("Mixed CASE title", book.getTitle());
        assertEquals("Book", book.getType());
    }

    /** Tests identity using only the media type and title. */
    @Test
    public void testEquality() {
        Book first = new Book("Twilight", "Fantasy", 2005, "Author", 498);
        Book second = new Book("TWILIGHT", "Romance", 2006, "Other Author", 500);
        Book third = new Book("twilight", "Fantasy", 2005, "Author", 498);
        Movie movie = new Movie("Twilight", "Fantasy", 2008, 4, "Completed", "Director", 122);

        assertEquals(first, first);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(second, third);
        assertEquals(first, third);
        assertNotEquals(first, movie);
        assertNotEquals(first, new Book("Other", "Fantasy", 2005, "Author", 100));
        assertNotEquals(first, null);
        assertNotEquals(first, "Twilight");
    }

    /** Tests consistent hashes and stable identity after updates. */
    @Test
    public void testHashing() {
        Book first = new Book("Twilight", "Fantasy", 2005, "Author", 498);
        Book second = new Book("TWILIGHT", "Romance", 2006, "Other Author", 500);
        int hash = first.hashCode();

        assertEquals(hash, second.hashCode());
        assertEquals(hash, Media.identityHash("BOOK", "twilight"));
        first.start();
        first.rate(5);
        first.finish();
        assertEquals(hash, first.hashCode());
        assertEquals(first, second);
    }

    /** Tests exact and partial title matching separately. */
    @Test
    public void testTitleMatching() {
        Book book = new Book("Fourth Wing", "Fantasy", 2023, "Author", 528);

        assertTrue(book.matchesTitle("FOURTH WING"));
        assertFalse(book.matchesTitle("Wing"));
        assertFalse(book.matchesTitle(null));
        assertTrue(book.containsTitle("WING"));
        assertTrue(book.containsTitle(""));
        assertFalse(book.containsTitle("Other"));
        assertThrows(IllegalArgumentException.class, () -> book.containsTitle(null));
        assertTrue(book.matchesGenre("FANTASY"));
        assertFalse(book.matchesGenre(null));
    }

    /** Tests identity without depending on the default locale. */
    @Test
    public void testLocaleIndependentIdentity() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            Book first = new Book("INSIDE", "Fiction", 2020, "Author", 100);
            Book second = new Book("inside", "Fiction", 2020, "Author", 100);

            assertEquals(first, second);
            assertEquals(first.hashCode(), Media.identityHash("BOOK", "inside"));
            assertEquals(0, first.compareTitleTo(second));
            assertTrue(first.containsTitle("SIDE"));
        } finally {
            Locale.setDefault(original);
        }
    }

    /** Tests all media comparisons. */
    @Test
    public void testComparisons() {
        Book first = new Book("Alpha", "fantasy", 2000, 2, "Not Started", "Author", 100);
        Book second = new Book("Beta", "Romance", 2020, 5, "Completed", "Author", 100);
        Book same = new Book("ALPHA", "FANTASY", 2000, 2, "Not Started", "Author", 100);
        Movie movie = new Movie("Alpha", "Fantasy", 2000, 2, "Not Started", "Director", 100);

        assertTrue(first.compareTitleTo(second) < 0);
        assertTrue(second.compareTitleTo(first) > 0);
        assertEquals(0, first.compareTitleTo(same));
        assertTrue(first.compareGenreTo(second) < 0);
        assertEquals(0, first.compareGenreTo(same));
        assertTrue(first.compareYearTo(second) < 0);
        assertEquals(0, first.compareYearTo(same));
        assertTrue(first.compareStatusTo(second) > 0);
        assertEquals(0, first.compareStatusTo(same));
        assertTrue(first.compareTypeTo(movie) < 0);
        assertEquals(0, first.compareTypeTo(second));
        assertTrue(first.compareRatingTo(second) < 0);
        assertTrue(second.compareRatingTo(first) > 0);
        assertEquals(0, first.compareRatingTo(same));
    }

    /** Tests rated and unrated comparisons, including a zero rating. */
    @Test
    public void testUnratedComparison() {
        Book first = new Book("Alpha", "Fantasy", 2020, "Author", 100);
        Book second = new Book("Beta", "Fantasy", 2020, "Author", 100);

        assertEquals(0, first.compareRatingTo(second));
        first.rate(0);
        assertTrue(first.isRated());
        assertFalse(second.isRated());
        assertTrue(first.compareRatingTo(second) > 0);
        assertTrue(second.compareRatingTo(first) < 0);
        assertThrows(IllegalArgumentException.class, () -> first.compareRatingTo(null));
    }

    /** Tests invalid titles, genres, years, and statuses. */
    @Test
    public void testInvalidDetails() {
        for (String text : new String[] {null, "", "  "}) {
            assertThrows(IllegalArgumentException.class,
                () -> new Book(text, "Fantasy", 2020, "Author", 100));
            assertThrows(IllegalArgumentException.class,
                () -> new Book("Title", text, 2020, "Author", 100));
            assertThrows(IllegalArgumentException.class, () -> Media.identityHash(text, "Title"));
            assertThrows(IllegalArgumentException.class, () -> Media.identityHash("Book", text));
        }
        for (int year : new int[] {0, -1}) {
            assertThrows(IllegalArgumentException.class,
                () -> new Book("Title", "Fantasy", year, "Author", 100));
        }
        for (String status : new String[] {null, "", "  ", "completed", "Unknown"}) {
            assertThrows(IllegalArgumentException.class,
                () -> new Book("Title", "Fantasy", 2020, 3, status, "Author", 100));
        }
    }

    /** Tests rating validation in the constructor and rate method. */
    @Test
    public void testRatingValidation() {
        Book book = new Book("Title", "Fantasy", 2020, "Author", 100);
        for (double rating : new double[] {-0.1, 5.1, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                () -> new Book("Title", "Fantasy", 2020, rating, "Not Started", "Author", 100));
            assertThrows(IllegalArgumentException.class, () -> book.rate(rating));
        }
        assertThrows(IllegalArgumentException.class, () -> book.rate(Double.NaN));
        assertFalse(book.isRated());
        for (double rating : new double[] {0, 5}) {
            Book rated = new Book("Title", "Fantasy", 2020, rating, "Not Started", "Author", 100);
            assertTrue(rated.isRated());
            book.rate(rating);
            assertEquals(0, book.compareRatingTo(rated));
        }
    }

    /** Tests the status methods and TV episode progress. */
    @Test
    public void testStatusManagement() {
        TVShow show = new TVShow("Show", "Drama", 2020, Double.NaN, "Not Started", "Creator", 1, 2);

        assertTrue(show.isNotStarted());
        show.watchEpisode();
        assertTrue(show.isInProgress());
        assertFalse(show.hasFinishedAllEpisodes());
        show.watchEpisode();
        assertTrue(show.isCompleted());
        assertTrue(show.hasFinishedAllEpisodes());
        assertThrows(IllegalStateException.class, show::watchEpisode);
    }

    /** Completing a show from the GUI must also complete its episode count. */
    @Test
    public void testCompletedShowEpisodes() {
        TVShow show = new TVShow("Show", "Drama", 2020, Double.NaN, "Not Started", "Creator", 1, 10);
        show.watchEpisode();
        show.finish();
        assertTrue(show.hasFinishedAllEpisodes());
        assertTrue(show.displaySummary().contains("Episodes watched: 10/10"));
        assertThrows(IllegalStateException.class, show::watchEpisode);

        TVShow completed = new TVShow("Other", "Drama", 2020, 5, "Completed", "Creator", 2, 20);
        assertTrue(completed.hasFinishedAllEpisodes());
        assertThrows(IllegalStateException.class, completed::watchEpisode);
    }
}
