package test;

import structures.MediaHashMap;
import model.Book;
import model.Movie;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests hashed media insertion and lookup. */
public class MediaHashMapTest {
    /** Creates a test instance for hashed identity and collision behavior. */
    public MediaHashMapTest() {
    }


    /** Tests identity lookup using a separate media object. */
    @Test
    public void testContainsMedia() {
        MediaHashMap map = new MediaHashMap();
        Book book = new Book("Twilight", "Fantasy", 2005, "Author", 498);
        Book duplicate = new Book("TWILIGHT", "Romance", 2006, "Other", 100);
        Movie movie = new Movie("Twilight", "Fantasy", 2008, 4, "Not Started", "Director", 122);

        assertFalse(map.contains(book));
        assertTrue(map.put(book));
        assertTrue(map.contains(duplicate));
        assertFalse(map.put(duplicate));
        assertFalse(map.contains(movie));
        assertTrue(map.put(movie));
        assertTrue(map.contains(movie));
        assertSame(book, map.get("Book", "Twilight"));
        assertSame(movie, map.get("Movie", "Twilight"));
    }

    /** Tests null media and blank lookup keys. */
    @Test
    public void testInvalidMediaAndKeys() {
        MediaHashMap map = new MediaHashMap();

        assertThrows(IllegalArgumentException.class, () -> map.contains(null));
        for (String text : new String[] {"", "  "}) {
            assertThrows(IllegalArgumentException.class, () -> map.get(text, "Title"));
            assertThrows(IllegalArgumentException.class, () -> map.get("Book", text));
            assertThrows(IllegalArgumentException.class, () -> map.contains(text, "Title"));
            assertThrows(IllegalArgumentException.class, () -> map.contains("Book", text));
        }
    }

    /** Tests lookup after mutable media details change. */
    @Test
    public void testLookupAfterUpdates() {
        MediaHashMap map = new MediaHashMap();
        Book book = new Book("Title", "Fantasy", 2020, "Author", 100);
        map.put(book);
        book.start();
        book.rate(4);
        book.finish();

        assertTrue(map.contains(book));
        assertSame(book, map.get("BOOK", "TITLE"));
    }

    /** Tests empty hash map. */
    @Test
    public void testEmptyHashMap() {
        MediaHashMap map = new MediaHashMap();

        assertNull(map.get("Book", "Fourth Wing"));
    }

    /** Tests put and get. */
    @Test
    public void testPutAndGet() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        assertTrue(map.put(book));
        assertSame(book, map.get("Book", "Fourth Wing"));
    }

    /** Tests duplicate. */
    @Test
    public void testDuplicate() {
        MediaHashMap map = new MediaHashMap();

        Book book1 = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        Book book2 = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        assertTrue(map.put(book1));
        assertFalse(map.put(book2));
        assertSame(book1, map.get("Book", "Fourth Wing"));
    }

    /** Tests case insensitive search. */
    @Test
    public void testCaseInsensitiveSearch() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertSame(book, map.get("book", "FOURTH WING"));
        assertSame(book, map.get("BOOK", "fourth wing"));
        assertFalse(map.put(book));
    }

    /** Tests wrong media type. */
    @Test
    public void testWrongMediaType() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertNull(map.get("Movie", "Fourth Wing"));
    }

    /** Tests collision. */
    @Test
    public void testCollision() {
        MediaHashMap map = new MediaHashMap();

        Book book1 = new Book(
            "A", "Fantasy", 2023, "Author A", 100
        );

        Book book2 = new Book(
            "Q", "Fantasy", 2023, "Author B", 200
        );

        assertTrue(map.put(book1));
        assertTrue(map.put(book2));

        assertSame(book1, map.get("Book", "A"));
        assertSame(book2, map.get("Book", "Q"));
    }

    /** Tests missing title. */
    @Test
    public void testMissingTitle() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertNull(map.get("Book", "Powerless"));
    }

    /** Tests invalid input. */
    @Test
    public void testInvalidInput() {
        MediaHashMap map = new MediaHashMap();

        assertThrows(
            IllegalArgumentException.class,
            () -> map.put(null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> map.get(null, "Fourth Wing")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> map.get("Book", null)
        );
    }

    /** Tests item lookup. */
    @Test
    public void testContains() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertTrue(map.contains("Book", "Fourth Wing"));
        assertFalse(map.contains("Book", "Powerless"));
    }

    /** Tests contains empty map. */
    @Test
    public void testContainsEmptyMap() {
        MediaHashMap map = new MediaHashMap();

        assertFalse(map.contains("Book", "Fourth Wing"));
    }

    /** Tests contains case insensitive. */
    @Test
    public void testContainsCaseInsensitive() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertTrue(map.contains("book", "FOURTH WING"));
        assertTrue(map.contains("BOOK", "fourth wing"));
    }

    /** Tests contains wrong type. */
    @Test
    public void testContainsWrongType() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put(book);

        assertFalse(map.contains("Movie", "Fourth Wing"));
    }

    /** Tests contains invalid input. */
    @Test
    public void testContainsInvalidInput() {
        MediaHashMap map = new MediaHashMap();

        assertThrows(
            IllegalArgumentException.class,
            () -> map.contains(null, "Fourth Wing")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> map.contains("Book", null)
        );
    }
}
