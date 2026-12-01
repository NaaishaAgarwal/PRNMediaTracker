package service;

import interfaces.Sortable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import model.Media;
import structures.CustomStack;
import structures.MediaBST;
import structures.MediaHashMap;

/** Manages completed media and a stack of planned media. */
public class Library implements Sortable, Iterable<Media> {
    /** Completed media in insertion order. */
    private final ArrayList<Media> finished;
    /** Planned media in last-in, first-out consumption order. */
    private final CustomStack<Media> toConsume;
    /** The type-and-title hash index over completed media. */
    private final MediaHashMap hashIndex;
    /** The completed-media tree used for title sorting and partial search. */
    private final MediaBST titleTree;

    /** Creates an empty library. */
    public Library() {
        finished = new ArrayList<>();
        toConsume = new CustomStack<>();
        hashIndex = new MediaHashMap();
        titleTree = new MediaBST();
    }

    /**
     * Adds an item to the completed collection.
     * @param m the media item
     * @return true if added, or false if this type and title already exist in either collection
     * @throws IllegalArgumentException if the item is null
     */
    public boolean addFinished(Media m) {
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (hashIndex.contains(m) || toConsume.contains(m)) {
            return false;
        }
        storeFinished(m);
        return true;
    }

    /**
     * Updates the completed collection and both indexes after duplicate checks.
     * @param m the item to mark completed and index
     */
    private void storeFinished(Media m) {
        m.finish();
        finished.add(m);
        hashIndex.put(m);
        titleTree.insert(m);
    }

    /**
     * Copies the completed collection.
     * @return a copy of the completed collection in insertion order
     */
    public List<Media> listFinished() {
        return new ArrayList<>(finished);
    }

    /**
     * Adds an unfinished item to the planned stack.
     * @param m the media item
     * @return the added item, or null if completed or already present
     * @throws IllegalArgumentException if the item is null
     */
    public Media addToConsume(Media m) {
        if (m == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }
        if (m.isCompleted() || hashIndex.contains(m) || toConsume.contains(m)) {
            return null;
        }
        toConsume.push(m);
        return m;
    }

    /**
     * Returns the next planned item without removing it.
     * @return the next planned item, or null if the stack is empty
     */
    public Media peekToConsume() {
        return toConsume.isEmpty() ? null : toConsume.peek();
    }

    /**
     * Removes the next planned item.
     * @return the removed planned item, or null if the stack is empty
     */
    public Media popToConsume() {
        return toConsume.isEmpty() ? null : toConsume.pop();
    }

    /**
     * Copies all planned media without consuming the stack.
     * @return a new list in next-to-consume order, from stack top to bottom
     */
    public List<Media> listToConsume() {
        return toConsume.toList();
    }

    /**
     * Moves the next planned item to Completed and updates both completed indexes.
     * @return the completed top item, or null if it could not be completed
     */
    public Media finishFirstToConsume() {
        if (toConsume.isEmpty() || hashIndex.contains(toConsume.peek())) {
            return null;
        }
        Media next = toConsume.pop();
        storeFinished(next);
        return next;
    }

    /**
     * Finds completed media by type and exact title, ignoring case.
     * @param type the media type
     * @param title the title
     * @return the matching item, or null if absent
     * @throws IllegalArgumentException if the type or title is null or blank
     */
    public Media findExact(String type, String title) {
        return hashIndex.get(type, title);
    }

    /**
     * Searches completed titles for matching text, ignoring case.
     * @param query the search text
     * @return the matching items
     * @throws IllegalArgumentException if the query is null
     */
    public List<Media> searchTitles(String query) {
        return titleTree.searchDFS(query);
    }

    /**
     * Sorts completed media by title.
     * @return completed media in title order
     */
    @Override
    public List<Media> sortByTitle() {
        return titleTree.inOrder();
    }

    /**
     * Sorts completed media by genre.
     * @return completed media in genre order
     */
    @Override
    public List<Media> sortByGenre() {
        List<Media> sorted = listFinished();
        sorted.sort(Media::compareGenreTo);
        return sorted;
    }

    /**
     * Sorts completed media by year.
     * @return completed media from oldest to newest
     */
    @Override
    public List<Media> sortByYear() {
        List<Media> sorted = listFinished();
        sorted.sort(Media::compareYearTo);
        return sorted;
    }

    /**
     * Sorts completed media by status.
     * @return completed media in alphabetical status order
     */
    @Override
    public List<Media> sortByStatus() {
        List<Media> sorted = listFinished();
        sorted.sort(Media::compareStatusTo);
        return sorted;
    }

    /**
     * Sorts completed media by type.
     * @return completed media in type order
     */
    @Override
    public List<Media> sortByType() {
        List<Media> sorted = listFinished();
        sorted.sort(Media::compareTypeTo);
        return sorted;
    }

    /**
     * Sorts completed media by rating.
     * @return completed media from highest to lowest rating, with unrated items last
     */
    @Override
    public List<Media> sortByRating() {
        List<Media> sorted = listFinished();
        sorted.sort((first, second) -> second.compareRatingTo(first));
        return sorted;
    }

    /** Iterates over completed media in insertion order. */
    private class LibraryIterator implements Iterator<Media> {
        /** The next position returned by this completed-media iterator. */
        private int index;

        /** Creates an iterator at the start of the collection. */
        private LibraryIterator() {
            index = 0;
        }

        /**
         * Checks whether another completed item is available.
         * @return true if another item is available
         */
        @Override
        public boolean hasNext() {
            return index < finished.size();
        }

        /**
         * Returns the next completed item.
         * @return the next item
         * @throws NoSuchElementException if no items remain
         */
        @Override
        public Media next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No more media");
            }
            return finished.get(index++);
        }
    }

    /**
     * Creates an iterator over completed media.
     * @return an iterator over completed media
     */
    @Override
    public Iterator<Media> iterator() {
        return new LibraryIterator();
    }
}
