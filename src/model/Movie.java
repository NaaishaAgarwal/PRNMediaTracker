
package model;

/** Stores a movie and its director and duration. */
public class Movie extends Media {

    /** The director credited for this movie. */
    private final String director;
    /** The positive running time in minutes. */
    private final int durationMinutes;

    /**
     * Creates a movie.
     * @param title the title
     * @param genre the genre
     * @param releaseYear the release year
     * @param rating the rating, or NaN if unrated
     * @param status the consumption status
     * @param director the director
     * @param durationMinutes the duration in minutes
     * @throws IllegalArgumentException if any detail is invalid
     */
    public Movie(String title, String genre,
                 int releaseYear, double rating,
                 String status, String director,
                 int durationMinutes) {

        super(title, genre, releaseYear, rating, status);

        if (director == null || director.isBlank()) {
            throw new IllegalArgumentException(
                "Director cannot be empty."
            );
        }

        if (durationMinutes <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }

        this.director = director;
        this.durationMinutes = durationMinutes;
    }

    /**
     * Checks the director, ignoring case.
     * @param name the director name
     * @return true if the director matches
     */
    public boolean directedBy(String name) {
        return name != null
            && director.equalsIgnoreCase(name);
    }

    /**
     * Checks the duration.
     * @param minutes the number of minutes to compare
     * @return true if the movie is longer
     */
    public boolean isLongerThan(int minutes) {
        return durationMinutes > minutes;
    }

    /**
     * Describes the movie.
     * @return a summary of the movie
     */
    @Override
    public String displaySummary() {
        return "MOVIE\n"
            + describeBasicInfo()
            + "\nDirector: " + director
            + "\nDuration: " + durationMinutes
            + " minutes";
    }
}
