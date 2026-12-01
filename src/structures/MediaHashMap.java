package structures;

import java.util.ArrayList;
import model.Media;

/** Stores media in chained buckets by type and title. */
public class MediaHashMap {
    /** The fixed number of buckets used by the chained hash table. */
    private static final int BUCKET_COUNT = 16;
    /** Collision chains containing media with the same bucket index. */
    private final ArrayList<ArrayList<Media>> buckets;

    /** Creates an empty hash map. */
    public MediaHashMap() {
        buckets = new ArrayList<>();
        for (int i = 0; i < BUCKET_COUNT; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    /**
     * Finds the bucket for a type and title.
     * @param type the media type
     * @param title the title
     * @return the bucket index
     */
    private int hash(String type, String title) {
        return Math.floorMod(Media.identityHash(type, title), BUCKET_COUNT);
    }

    /**
     * Finds the bucket for a media item.
     * @param item the media item
     * @return the bucket index
     */
    private int hash(Media item) {
        return Math.floorMod(item.hashCode(), BUCKET_COUNT);
    }

    /**
     * Adds a media item unless it already exists.
     * @param item the media item
     * @return true if the item was added
     * @throws IllegalArgumentException if the item is null
     */
    public boolean put(Media item) {
        if (contains(item)) {
            return false;
        }
        buckets.get(hash(item)).add(item);
        return true;
    }

    /**
     * Finds a media item by type and exact title, ignoring case.
     * @param type the media type
     * @param title the title
     * @return the matching item, or null if absent
     * @throws IllegalArgumentException if the type or title is null or blank
     */
    public Media get(String type, String title) {
        for (Media item : buckets.get(hash(type, title))) {
            if (item.getClass().getSimpleName().equalsIgnoreCase(type) && item.matchesTitle(title)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Checks for an item with the same type and title.
     * @param item the media item
     * @return true if the item exists
     * @throws IllegalArgumentException if the item is null
     */
    public boolean contains(Media item) {
        if (item == null) {
            throw new IllegalArgumentException("Media cannot be null.");
        }
        for (Media stored : buckets.get(hash(item))) {
            if (stored.equals(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for an item by type and title.
     * @param type the media type
     * @param title the title
     * @return true if the item exists
     * @throws IllegalArgumentException if the type or title is null or blank
     */
    public boolean contains(String type, String title) {
        return get(type, title) != null;
    }
}
