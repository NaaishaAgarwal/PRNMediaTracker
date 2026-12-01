package interfaces;

/** Provides rating operations. */
public interface Rateable {
    /**
     * Sets the rating.
     * @param stars the rating from 0 to 5
     * @throws IllegalArgumentException if the rating is invalid
     */
    void rate(double stars);

    /**
     * Checks whether a rating has been set.
     * @return true if a rating has been set
     */
    boolean isRated();

    /**
     * Displays the rating.
     * @return the rating text
     */
    String displayRating();

    /**
     * Compares ratings from lowest to highest, with unrated items lowest.
     * @param other the other item
     * @return the rating comparison
     * @throws IllegalArgumentException if the other item cannot be compared
     */
    int compareRatingTo(Rateable other);

}
