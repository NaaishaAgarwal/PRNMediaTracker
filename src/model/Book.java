package model;

/** Stores a book and its author and page count. */
public class Book extends Media {

    /** The author credited for this book. */
    private final String author;
    /** The positive page count for the selected edition. */
    private final int pageCount;

    /**
     * Creates a book.
     * @param title the title
     * @param genre the genre
     * @param releaseYear the release year
     * @param rating the rating, or NaN if unrated
     * @param status the consumption status
     * @param author the author
     * @param pageCount the number of pages
     * @throws IllegalArgumentException if any detail is invalid
     */
    public Book(String title, String genre,
                int releaseYear, double rating,
                String status, String author,
                int pageCount) {

        super(title, genre, releaseYear, rating, status);

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException(
                "Author cannot be empty."
            );
        }

        if (pageCount <= 0) {
            throw new IllegalArgumentException(
                "Page count must be positive."
            );
        }

        this.author = author;
        this.pageCount = pageCount;
    }

    /**
     * Creates an unrated, not-started book.
     * @param title the title
     * @param genre the genre
     * @param releaseYear the release year
     * @param author the author
     * @param pageCount the number of pages
     * @throws IllegalArgumentException if any detail is invalid
     */
    public Book(String title, String genre,
                int releaseYear, String author,
                int pageCount) {

        this(title, genre, releaseYear,
             Double.NaN, "Not Started",
             author, pageCount);
    }

    /**
     * Checks the author, ignoring case.
     * @param name the author name
     * @return true if the author matches
     */
    public boolean writtenBy(String name) {
        return name != null
            && author.equalsIgnoreCase(name);
    }

    /**
     * Checks the page count.
     * @param pages the number of pages to compare
     * @return true if the book has more pages
     */
    public boolean isLongerThan(int pages) {
        return pageCount > pages;
    }

    /**
     * Describes the book.
     * @return a summary of the book
     */
    @Override
    public String displaySummary() {
        return "BOOK\n"
            + describeBasicInfo()
            + "\nAuthor: " + author
            + "\nPages: " + pageCount;
    }

}
