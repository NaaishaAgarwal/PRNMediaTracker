package test;

import structures.MediaHashMap;
import model.Book;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MediaHashMapTest {

    @Test
    public void testEmptyHashMap() {
        MediaHashMap map = new MediaHashMap();

        assertNull(map.get("Book", "Fourth Wing"));
    }

    @Test
    public void testPutAndGet() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        assertTrue(map.put("Fourth Wing", book));
        assertSame(book, map.get("Book", "Fourth Wing"));
    }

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

        assertTrue(map.put("Fourth Wing", book1));
        assertFalse(map.put("Fourth Wing", book2));
        assertSame(book1, map.get("Book", "Fourth Wing"));
    }

    @Test
    public void testCaseInsensitiveSearch() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put("Fourth Wing", book);

        assertSame(book, map.get("book", "FOURTH WING"));
        assertSame(book, map.get("BOOK", "fourth wing"));
        assertFalse(map.put("FOURTH WING", book));
    }

    @Test
    public void testWrongMediaType() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put("Fourth Wing", book);

        assertNull(map.get("Movie", "Fourth Wing"));
    }

    @Test
    public void testCollision() {
        MediaHashMap map = new MediaHashMap();

        Book book1 = new Book(
            "A", "Fantasy", 2023, "Author A", 100
        );

        Book book2 = new Book(
            "Q", "Fantasy", 2023, "Author B", 200
        );

        assertTrue(map.put("A", book1));
        assertTrue(map.put("Q", book2));

        assertSame(book1, map.get("Book", "A"));
        assertSame(book2, map.get("Book", "Q"));
    }

    @Test
    public void testMissingTitle() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        map.put("Fourth Wing", book);

        assertNull(map.get("Book", "Powerless"));
    }

    @Test
    public void testMismatchedTitle() {
        MediaHashMap map = new MediaHashMap();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> map.put("Powerless", book)
        );
    }

    @Test
    public void testInvalidInput() {
        MediaHashMap map = new MediaHashMap();

        assertThrows(
            IllegalArgumentException.class,
            () -> map.put("Fourth Wing", null)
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

    @Test
public void testContains() {
    MediaHashMap map = new MediaHashMap();

    Book book = new Book(
        "Fourth Wing", "Fantasy", 2023,
        "Rebecca Yarros", 528
    );

    map.put("Fourth Wing", book);

    assertTrue(map.contains("Book", "Fourth Wing"));
    assertFalse(map.contains("Book", "Powerless"));
}

@Test
public void testContainsEmptyMap() {
    MediaHashMap map = new MediaHashMap();

    assertFalse(map.contains("Book", "Fourth Wing"));
}

@Test
public void testContainsCaseInsensitive() {
    MediaHashMap map = new MediaHashMap();

    Book book = new Book(
        "Fourth Wing", "Fantasy", 2023,
        "Rebecca Yarros", 528
    );

    map.put("Fourth Wing", book);

    assertTrue(map.contains("book", "FOURTH WING"));
    assertTrue(map.contains("BOOK", "fourth wing"));
}

@Test
public void testContainsWrongType() {
    MediaHashMap map = new MediaHashMap();

    Book book = new Book(
        "Fourth Wing", "Fantasy", 2023,
        "Rebecca Yarros", 528
    );

    map.put("Fourth Wing", book);

    assertFalse(map.contains("Movie", "Fourth Wing"));
}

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