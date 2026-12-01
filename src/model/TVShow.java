
package model;

/** Stores a TV show and tracks watched episodes. */
public class TVShow extends Media {

    private final String creator;
    private final int totalSeasons;
    private final int totalEpisodes;

    private int episodesWatched;

    /**
     * Creates a TV show.
     * @param title the title
     * @param genre the genre
     * @param releaseYear the release year
     * @param rating the rating, or NaN if unrated
     * @param status the consumption status
     * @param creator the creator
     * @param totalSeasons the number of seasons
     * @param totalEpisodes the number of episodes
     * @throws IllegalArgumentException if any detail is invalid
     */
    public TVShow(String title, String genre,
                  int releaseYear, double rating,
                  String status, String creator,
                  int totalSeasons, int totalEpisodes) {

        super(title, genre, releaseYear, rating, status);

        if (creator == null || creator.isBlank()) {
            throw new IllegalArgumentException(
                "Creator cannot be empty."
            );
        }

        if (totalSeasons <= 0 || totalEpisodes <= 0) {
            throw new IllegalArgumentException(
                "Seasons and episodes must be positive."
            );
        }

        this.creator = creator;
        this.totalSeasons = totalSeasons;
        this.totalEpisodes = totalEpisodes;
        this.episodesWatched = "Completed".equals(status) ? totalEpisodes : 0;
    }

    /** Marks the show completed and records that all its episodes were watched. */
    @Override
    public void finish() {
        super.finish();
        episodesWatched = totalEpisodes;
    }

    /**
     * Records one watched episode and updates the status.
     * @throws IllegalStateException if the show is already completed
     */
    public void watchEpisode() {
        if (episodesWatched >= totalEpisodes) {
            throw new IllegalStateException(
                "All episodes have been watched."
            );
        }

        if (isNotStarted()) {
            start();
        }

        if (isCompleted()) {
            throw new IllegalStateException(
                "Cannot watch a completed show."
            );
        }

        episodesWatched++;

        if (episodesWatched == totalEpisodes) {
            finish();
        }
    }

    /**
     * Checks whether all episodes have been watched.
     * @return true if all episodes have been watched
     */
    public boolean hasFinishedAllEpisodes() {
        return episodesWatched == totalEpisodes;
    }

    /**
     * Describes the TV show.
     * @return a summary of the TV show
     */
    @Override
    public String displaySummary() {
        return "TV SHOW\n"
            + describeBasicInfo()
            + "\nCreator: " + creator
            + "\nSeasons: " + totalSeasons
            + "\nEpisodes watched: "
            + episodesWatched + "/" + totalEpisodes;
    }
}
