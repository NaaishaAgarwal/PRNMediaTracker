package structures;

import java.util.ArrayList;
import java.util.List;
import model.Media;

/** Stores media in title order using a binary search tree. */
public class MediaBST {

    /** Stores a media item and its child nodes. */
    private static class Node {

        /** The media item that determines this node's type-and-title ordering. */
        private final Media data;
        /** The subtree containing earlier titles or media types. */
        private Node left;
        /** The subtree containing later titles or media types. */
        private Node right;

        /**
         * Creates a node.
         * @param data the media item
         */
        private Node(Media data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    /** The root node, or null for an empty tree. */
    private Node root;

    /** Creates an empty tree. */
    public MediaBST() {
        root = null;
    }

    /**
     * Inserts a media item unless its type and title already exist.
     * @param item the media item to insert
     * @throws IllegalArgumentException if the item is null
     */
    public void insert(Media item) {
        if (item == null) {
            throw new IllegalArgumentException("Media cannot be null");
        }

        root = insertRecursive(root, item);
    }

    /**
     * Recursively inserts a media item into the binary search tree.
     * @param current the current node in the tree
     * @param item the media item to insert
     * @return the updated node
     */
    private Node insertRecursive(Node current, Media item) {
        if (current == null) {
            return new Node(item);
        }

        int comparison = item.compareTitleTo(current.data);

        if (comparison == 0) {
            comparison = item.compareTypeTo(current.data);
        }

        if (comparison < 0) {
            current.left = insertRecursive(current.left, item);
        } else if (comparison > 0) {
            current.right = insertRecursive(current.right, item);
        }

        return current;
    }

    /**
     * Returns media in title order, breaking ties by type.
     * @return a new list of the media items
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
     * Searches titles for matching text, ignoring case.
     * @param query the search query
     * @throws IllegalArgumentException if the query is null
     * @return a list of matching media items
     */
    public List<Media> searchDFS(String query) {
        if (query == null) {
            throw new IllegalArgumentException("Invalid search query");
        }

        List<Media> result = new ArrayList<>();
        searchRecursive(root, query, result);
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

        if (current.data.containsTitle(query)) {
            result.add(current.data);
        }

        searchRecursive(current.left, query, result);
        searchRecursive(current.right, query, result);
    }
}
