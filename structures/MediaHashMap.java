package structures;

import java.util.ArrayList;
import java.util.Locale;
import model.Media;

public class MediaHashMap {

    private static final int BUCKET_COUNT = 16;
    private final ArrayList<ArrayList<Media>> buckets;

    public MediaHashMap() {
        buckets = new ArrayList<>();

        for (int i = 0; i < BUCKET_COUNT; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    /**
     * Creates a unique key for the media item based on its type and title.
     * The key is in the format: "type|title", where both type and title are converted to lowercase.
     * @param type the type of the media item
     * @param title the title of the media item
     * @return the unique key for the media item
     */
    private String createKey(String type, String title) {
        return type.toLowerCase(Locale.ROOT) + "|"
            + title.toLowerCase(Locale.ROOT);
    }

    /**
     * Computes the hash index for the given type and title.
     * @param type the type of the media item
     * @param title the title of the media item
     * @return the hash index for the media item
     */
    private int hash(String type, String title) {
        String key = createKey(type, title);
        return Math.floorMod(key.hashCode(), BUCKET_COUNT);
    }

    /**
     * Adds a media item to the hash map.
     * @param title the title of the media item
     * @param item the media item to add
     * @throws IllegalArgumentException if the media item is null, the title is null or blank, or the title does not match the media item.
     * @return true if the item was added, false if it already exists
     */
    public boolean put(String title, Media item) {
        if (item == null || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Invalid media or title");
        }

        if (!item.matchesTitle(title)) {
            throw new IllegalArgumentException("Title does not match media");
        }

        String type = item.getClass().getSimpleName();

        if (get(type, title) != null) {
            return false;
        }

        int index = hash(type, title);
        buckets.get(index).add(item);

        return true;
    }


    /**
     * Retrieves a media item from the hash map based on its type and title.
     * @param type the type of the media item
     * @param title the title of the media item
     * @throws IllegalArgumentException if the type or title is null
     * @return the media item if found, null otherwise
     */
    public Media get(String type, String title) {
        if (type == null || title == null) {
            throw new IllegalArgumentException("Invalid type or title");
        }

        int index = hash(type, title);
        ArrayList<Media> bucket = buckets.get(index);

        for (Media item : bucket) {
            String itemType = item.getClass().getSimpleName();

            if (itemType.equalsIgnoreCase(type)
                    && item.matchesTitle(title)) {
                return item;
            }
        }

        return null;
    }

    /**
     * Checks if the hash map contains a media item with the specified type and title.
     * @param type the type of the media item
     * @param title the title of the media item
     * @return true if the hash map contains the media item, false otherwise
     */
    public boolean contains(String type, String title) {
    return get(type, title) != null;
}
}