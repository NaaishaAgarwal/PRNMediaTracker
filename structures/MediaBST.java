package structures;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.Media;

public class MediaBST {

    private static class Node {

        private final Media data;
        private final String title;
        private Node left;
        private Node right;

        private Node(String title, Media data) {
            this.title = title;
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private Node root;

    public MediaBST() {
        root = null;
    }

    /**
     * Inserts a media item into the binary search tree.
     * @param title the title of the media item
     * @param item the media item to insert
     * @throws IllegalArgumentException if the title or item is null or if the title does not match the media item or if the title is blank
     */
    public void insert(String title, Media item) {
        if (item == null || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Invalid media or title");
        }

        if (!item.matchesTitle(title)) {
            throw new IllegalArgumentException("Title does not match media");
        }

        root = insertRecursive(root, title, item);
    }

    /**
     * Recursively inserts a media item into the binary search tree.
     * @param current the current node in the tree
     * @param title the title of the media item
     * @param item the media item to insert
     * @return the updated node
     */
    private Node insertRecursive(Node current, String title, Media item) {
        if (current == null) {
            return new Node(title, item);
        }

        int comparison = item.compareTitleTo(current.data);

        if (comparison == 0) {
            comparison = item.getClass().getSimpleName()
                .compareToIgnoreCase(
                    current.data.getClass().getSimpleName()
                );
        }

        if (comparison < 0) {
            current.left = insertRecursive(current.left, title, item);
        } else if (comparison > 0) {
            current.right = insertRecursive(current.right, title, item);
        }

        return current;
    }

    /**
     * Returns a list of all media items in the tree, in alphabetical order.
     * @return a list of all media items in the tree, in order
     */
    public List<Media> inOrder() {
        List<Media> result = new ArrayList<>();
        inOrderRecursive(root, result);
        return result;
    }

    /**
     * Recursively traverses the tree in order.
     * @param current the current node in the tree
     * @param result the list to add the media items to
     */
    private void inOrderRecursive(Node current, List<Media> result) {
        if (current == null) {
            return;
        }

        inOrderRecursive(current.left, result);
        result.add(current.data);
        inOrderRecursive(current.right, result);
    }

    /**
     * Searches the tree for media items that match the given query with case-insensitive substring matching.
     * @param query the search query
     * @throws IllegalArgumentException if the query is null
     * @return a list of matching media items
     */
    public List<Media> searchDFS(String query) {
        if (query == null) {
            throw new IllegalArgumentException("Invalid search query");
        }

        List<Media> result = new ArrayList<>();
        searchRecursive(root, query.toLowerCase(Locale.ROOT), result);
        return result;
    }

    /**
     * Recursively searches the tree for media items that match the given query.
     * @param current the current node in the tree
     * @param query the search query
     * @param result the list to add the matching media items to
     */
    private void searchRecursive(Node current, String query,
                                 List<Media> result) {
        if (current == null) {
            return;
        }

        if (current.title.toLowerCase(Locale.ROOT).contains(query)) {
            result.add(current.data);
        }

        searchRecursive(current.left, query, result);
        searchRecursive(current.right, query, result);
    }
}