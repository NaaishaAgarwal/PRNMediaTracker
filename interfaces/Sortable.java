package interfaces;

import java.util.List;
import model.Media;

/** Provides sorted copies of a media collection. */
public interface Sortable {
    /**
     * Sorts media by title.
     * @return media in title order
     */
    List<Media> sortByTitle();

    /**
     * Sorts media by genre.
     * @return media in genre order
     */
    List<Media> sortByGenre();

    /**
     * Sorts media by year.
     * @return media from oldest to newest
     */
    List<Media> sortByYear();

    /**
     * Sorts media by status.
     * @return media in alphabetical status order
     */
    List<Media> sortByStatus();

    /**
     * Sorts media by type.
     * @return media in type order
     */
    List<Media> sortByType();

    /**
     * Sorts media by rating.
     * @return media from highest to lowest rating, with unrated items last
     */
    List<Media> sortByRating();
}
