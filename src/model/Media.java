package model;

import interfaces.Rateable;
import java.util.Locale;

/** Stores the shared details of a media item. */
public abstract class Media implements Rateable {
    /** The immutable title used with the media type to identify this item. */
    private final String title;
    /** The immutable genre used for display and sorting. */
    private final String genre;
    /** The positive release year supplied for this edition or title. */
    private final int releaseYear;
    /** A rating between zero and five, or NaN when no rating was provided. */
    private double rating;
    /** The current Not Started, In Progress, or Completed state. */
    private String status;

    /**
     * Creates a media item.
     * @param title the title
     * @param genre the genre
     * @param releaseYear the positive release year
     * @param rating the rating from 0 to 5, or NaN if unrated
     * @param status Not Started, In Progress, or Completed
     * @throws IllegalArgumentException if any detail is invalid
     */
    protected Media(String title, String genre, int releaseYear,
                    double rating, String status) {
        if (title == null || title.isBlank() || genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Title and genre cannot be empty.");
        }
        if (releaseYear <= 0) {
            throw new IllegalArgumentException("Year must be positive.");
        }
        if (!"Not Started".equals(status) && !"In Progress".equals(status)
                && !"Completed".equals(status)) {
            throw new IllegalArgumentException("Invalid status.");
        }
        if (!Double.isNaN(rating) && (!Double.isFinite(rating) || rating < 0 || rating > 5)) {
            throw new IllegalArgumentException("Rating must be between 0 and 5.");
        }
        this.title = title;
        this.genre = genre;
        this.releaseYear = releaseYear;
        this.rating = rating;
        this.status = status;
    }

    /**
     * Returns the title entered for this item.
     * @return the media title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the type name used by the library's hash index.
     * @return Book, Movie, or TVShow for the supported media classes
     */
    public String getType() {
        return getClass().getSimpleName();
    }

    /** Marks the item as in progress. */
    public void start() {
        status = "In Progress";
    }

    /** Marks the item as completed. */
    public void finish() {
        status = "Completed";
    }

    /**
     * Checks whether the item is completed.
     * @return true if the item is completed
     */
    public boolean isCompleted() {
        return status.equals("Completed");
    }

    /**
     * Checks whether the item is in progress.
     * @return true if the item is in progress
     */
    public boolean isInProgress() {
        return status.equals("In Progress");
    }

    /**
     * Checks whether the item has not been started.
     * @return true if the item has not been started
     */
    public boolean isNotStarted() {
        return status.equals("Not Started");
    }

    /**
     * Converts text to lowercase consistently.
     * @param text the text
     * @return the lowercase text
     */
    private static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT);
    }

    /**
     * Checks for an exact title match, ignoring case.
     * @param title the title to match
     * @return true if the titles match
     */
    public boolean matchesTitle(String title) {
        return title != null && normalize(this.title).equals(normalize(title));
    }

    /**
     * Checks for a partial title match, ignoring case.
     * @param query the text to find
     * @return true if the title contains the query
     * @throws IllegalArgumentException if the query is null
     */
    public boolean containsTitle(String query) {
        if (query == null) {
            throw new IllegalArgumentException("Query cannot be null.");
        }
        return normalize(title).contains(normalize(query));
    }

    /**
     * Checks for an exact genre match, ignoring case.
     * @param genre the genre to match
     * @return true if the genres match
     */
    public boolean matchesGenre(String genre) {
        return this.genre.equalsIgnoreCase(genre);
    }

    /**
     * Compares titles alphabetically, ignoring case.
     * @param other the other item
     * @return the title comparison
     */
    public int compareTitleTo(Media other) {
        return normalize(title).compareTo(normalize(other.title));
    }

    /**
     * Compares genres alphabetically, ignoring case.
     * @param other the other item
     * @return the genre comparison
     */
    public int compareGenreTo(Media other) {
        return genre.compareToIgnoreCase(other.genre);
    }

    /**
     * Compares release years from oldest to newest.
     * @param other the other item
     * @return the year comparison
     */
    public int compareYearTo(Media other) {
        return Integer.compare(releaseYear, other.releaseYear);
    }

    /**
     * Compares statuses alphabetically.
     * @param other the other item
     * @return the status comparison
     */
    public int compareStatusTo(Media other) {
        return status.compareTo(other.status);
    }

    /**
     * Compares media types alphabetically.
     * @param other the other item
     * @return the type comparison
     */
    public int compareTypeTo(Media other) {
        return getClass().getSimpleName().compareToIgnoreCase(other.getClass().getSimpleName());
    }

    /**
     * Compares media by type and title, ignoring title case.
     * @param obj the object to compare
     * @return true if the media have the same identity
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return matchesTitle(((Media) obj).title);
    }

    /**
     * Hashes the media type and title.
     * @return the hash of the media type and title
     */
    @Override
    public int hashCode() {
        return identityHash(getClass().getSimpleName(), title);
    }

    /**
     * Hashes a type and title, ignoring case.
     * @param type the media type
     * @param title the title
     * @return the identity hash
     * @throws IllegalArgumentException if the type or title is null or blank
     */
    public static int identityHash(String type, String title) {
        if (type == null || type.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Type and title cannot be empty.");
        }
        return (normalize(type) + "|" + normalize(title)).hashCode();
    }

    /**
     * Describes the shared media details.
     * @return the shared media details
     */
    protected String describeBasicInfo() {
        String ratingText = isRated() ? rating + "/5" : "Not rated";
        return "Title: " + title
            + "\nGenre: " + genre
            + "\nYear: " + releaseYear
            + "\nRating: " + ratingText
            + "\nStatus: " + status;
    }

    /**
     * Describes the media item.
     * @return a summary of the media item
     */
    public abstract String displaySummary();

    /**
     * Sets the rating.
     * @param stars the rating from 0 to 5
     * @throws IllegalArgumentException if the rating is invalid
     */
    @Override
    public void rate(double stars) {
        if (!Double.isFinite(stars) || stars < 0 || stars > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5.");
        }
        rating = stars;
    }

    /**
     * Checks whether a rating has been set.
     * @return true if the item has a rating
     */
    @Override
    public boolean isRated() {
        return !Double.isNaN(rating);
    }

    /**
     * Displays the rating.
     * @return the rating text
     */
    @Override
    public String displayRating() {
        return isRated() ? "Rating: " + rating + "/5" : "Not rated yet.";
    }

    /**
     * Compares ratings from lowest to highest, with unrated items lowest.
     * @param other the other item
     * @return the rating comparison
     * @throws IllegalArgumentException if the other item is not media
     */
    @Override
    public int compareRatingTo(Rateable other) {
        if (!(other instanceof Media)) {
            throw new IllegalArgumentException("Can only compare ratings with other media.");
        }
        Media otherMedia = (Media) other;
        if (!isRated()) {
            return otherMedia.isRated() ? -1 : 0;
        }
        if (!otherMedia.isRated()) {
            return 1;
        }
        return Double.compare(rating, otherMedia.rating);
    }
}
