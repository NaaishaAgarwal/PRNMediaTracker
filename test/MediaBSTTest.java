package test;

import structures.MediaBST;
import model.Media;
import model.Book;
import model.Movie;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MediaBSTTest {

    @Test
    public void testEmptyTree() {
        MediaBST tree = new MediaBST();

        assertTrue(tree.inOrder().isEmpty());
        assertTrue(tree.searchDFS("Fourth Wing").isEmpty());
    }

    @Test
    public void testSingleInsertion() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book);

        assertEquals(1, tree.inOrder().size());
        assertSame(book, tree.inOrder().get(0));
    }

    @Test
    public void testInOrderTraversal() {
        MediaBST tree = new MediaBST();

        Book book1 = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        Book book2 = new Book(
            "Binding 13", "Romance", 2018,
            "Chloe Walsh", 600
        );

        Book book3 = new Book(
            "Powerless", "Fantasy", 2023,
            "Lauren Roberts", 500
        );

        tree.insert("Fourth Wing", book1);
        tree.insert("Powerless", book3);
        tree.insert("Binding 13", book2);

        List<Media> result = tree.inOrder();

        assertEquals(3, result.size());
        assertSame(book2, result.get(0));
        assertSame(book1, result.get(1));
        assertSame(book3, result.get(2));
    }

    @Test
    public void testDuplicateInsertion() {
        MediaBST tree = new MediaBST();

        Book book1 = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        Book book2 = new Book(
            "FOURTH WING", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book1);
        tree.insert("FOURTH WING", book2);

        assertEquals(1, tree.inOrder().size());
        assertSame(book1, tree.inOrder().get(0));
    }

    @Test
    public void testSameTitleDifferentTypes() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Twilight", "Fantasy", 2005,
            "Stephenie Meyer", 498
        );

        Movie movie = new Movie(
            "Twilight", "Fantasy", 2008,
            Double.NaN, "Not Started",
            "Catherine Hardwicke", 122
        );

        tree.insert("Twilight", movie);
        tree.insert("Twilight", book);

        List<Media> result = tree.inOrder();

        assertEquals(2, result.size());
        assertSame(book, result.get(0));
        assertSame(movie, result.get(1));
    }

    @Test
    public void testPartialTitleSearch() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book);

        List<Media> result = tree.searchDFS("Wing");

        assertEquals(1, result.size());
        assertSame(book, result.get(0));
    }

    @Test
    public void testCaseInsensitiveSearch() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book);

        assertSame(book, tree.searchDFS("WING").get(0));
        assertSame(book, tree.searchDFS("wing").get(0));
    }

    @Test
    public void testMultipleSearchMatches() {
        MediaBST tree = new MediaBST();

        Book book1 = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        Book book2 = new Book(
            "A Court of Wings and Ruin", "Fantasy", 2017,
            "Sarah J. Maas", 700
        );

        Book book3 = new Book(
            "The Serpent and the Wings of Night", "Fantasy", 2022,
            "Carissa Broadbent", 500
        );

        tree.insert("Fourth Wing", book1);
        tree.insert("A Court of Wings and Ruin", book2);
        tree.insert("The Serpent and the Wings of Night", book3);

        List<Media> result = tree.searchDFS("wing");

        assertEquals(3, result.size());
        assertTrue(result.contains(book1));
        assertTrue(result.contains(book2));
        assertTrue(result.contains(book3));
    }

    @Test
    public void testNoSearchMatches() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book);

        assertTrue(tree.searchDFS("xyz").isEmpty());
    }

    @Test
    public void testEmptyQuery() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        tree.insert("Fourth Wing", book);

        assertEquals(1, tree.searchDFS("").size());
    }

    @Test
    public void testInvalidInput() {
        MediaBST tree = new MediaBST();

        Book book = new Book(
            "Fourth Wing", "Fantasy", 2023,
            "Rebecca Yarros", 528
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tree.insert("Fourth Wing", null)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tree.insert(null, book)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tree.insert("", book)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tree.insert("Powerless", book)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> tree.searchDFS(null)
        );
    }
}