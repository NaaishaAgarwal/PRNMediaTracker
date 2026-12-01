package service;

import java.util.List;
import model.Book;
import model.Media;
import model.Movie;
import model.TVShow;

/** Personal examples selected from Goodreads and Netflix exports. See docs/SAMPLE_DATA.md. */
public final class SampleLibrary {
    /** Prevents instantiation of the sample-library factory. */
    private SampleLibrary() {
    }

    /**
     * Creates fresh media instances from the selected Goodreads and Netflix examples.
     * @return an independent library with 50 completed and 25 planned items
     */
    public static Library create() {
        Library library = new Library();
        List<Media> completed = List.of(
            new Book("Grim Tidings (Ghosted, #2)", "Fiction", 2026, 5.0, "Not Started", "B.K. Borison", 384),
            new Book("Chained (A Choice of Light and Dark, #1)", "Fiction", 2023, 2.5, "Not Started", "Lacey Lehotzky", 462),
            new Book("Daggermouth (The Heart, #1)", "Fiction", 2026, 5.0, "Not Started", "H.M.  Wolfe", 516),
            new Book("The Sixth Faction (The Sixth Faction, #1)", "Fiction", 2026, 3.75, "Not Started", "Veronica Roth", 528),
            new Book("Mad as Hell (Mad World, #2)", "Fiction", 2022, 3.0, "Not Started", "Hannah  McBride", 613),
            new Book("Mad World (Mad World, #1)", "Fiction", 2021, 3.0, "Not Started", "Hannah  McBride", 470),
            new Book("72 Hours of You", "Fiction", 2026, 5.0, "Not Started", "Darianne Schramm", 336),
            new Book("Daybreak (Sorrowsong University, #2)", "Fiction", 2026, 5.0, "Not Started", "Autumn  Woods", 416),
            new Book("Nightshade (Sorrowsong University, #1)", "Fiction", 2025, 5.0, "Not Started", "Autumn  Woods", 416),
            new Book("The Devil's Den (De Kysa Mafia #1)", "Fiction", 2023, 3.0, "Not Started", "Penny Dee", 400),
            new Book("Nobody in Particular", "Fiction", 2025, 3.0, "Not Started", "Sophie Gonzales", 352),
            new Book("Souls In Ruin", "Fiction", 2026, 3.0, "Not Started", "Jacqueline White", 596),
            new Book("The Favorites", "Fiction", 2025, 4.0, "Not Started", "Layne Fargo", 448),
            new Book("The Mountain Is You: Transforming Self-Sabotage Into Self-Mastery", "Self-help", 2020, 5.0, "Not Started", "Brianna Wiest", 250),
            new Book("And So The Breaking Begins (Mindbreaker Duet #1; An Age of War and Prophecy #3)", "Fiction", 2026, 4.0, "Not Started", "Lacey Lehotzky", 638),
            new Book("The Naturals (The Naturals, #1)", "Fiction", 2013, 5.0, "Not Started", "Jennifer Lynn Barnes", 308),
            new Book("Between Tides & Thunder", "Fiction", 2026, 5.0, "Not Started", "Leena Kazak", 496),
            new Book("A Magic So Deadly (Kingdom of Dark Magic, #2)", "Fiction", 2026, 5.0, "Not Started", "Vasilisa Drake", 479),
            new Book("A Bargain So Bloody (Kingdom of Dark Magic, #1)", "Fiction", 2025, 4.0, "Not Started", "Vasilisa Drake", 498),
            new Book("Cinder  (MC Fables, #2)", "Fiction", 2025, 3.0, "Not Started", "Penny Dee", 446),
            new Book("A Thousand Perfect Lies", "Fiction", 2026, 3.0, "Not Started", "Monica  Murphy", 352),
            new Book("Chained Hands (Keir & Sailor Duet #1; Chained Hearts Duets, #1)", "Fiction", 2021, 3.0, "Not Started", "T.L.  Smith", 234),
            new Book("The Poison Daughter", "Fiction", 2025, 5.0, "Not Started", "Sheila Masterson", 668),
            new Book("Bloodworth and Grave", "Fiction", 2026, 4.0, "Not Started", "Marisa Haartz", 461),
            new Book("The Stopover (The Miles High Club #1)", "Fiction", 2025, 3.0, "Not Started", "T.L. Swan", 432),
            new Movie("Set It Up", "Romantic comedy", 2018, Double.NaN, "Not Started", "Claire Scanlon", 105),
            new Movie("Candy Jar", "Romantic comedy", 2018, Double.NaN, "Not Started", "Ben Shelton", 92),
            new Movie("The Kissing Booth", "Romantic comedy", 2018, Double.NaN, "Not Started", "Vince Marcello", 105),
            new Movie("Moxie", "Comedy-drama", 2021, Double.NaN, "Not Started", "Amy Poehler", 111),
            new Movie("The Adam Project", "Science fiction", 2022, Double.NaN, "Not Started", "Shawn Levy", 106),
            new Movie("The Wedding Date", "Romantic comedy", 2005, Double.NaN, "Not Started", "Clare Kilner", 90),
            new Movie("The Proposal", "Romantic comedy", 2009, Double.NaN, "Not Started", "Anne Fletcher", 107),
            new Movie("To All the Boys I've Loved Before", "Romantic comedy", 2018, Double.NaN, "Not Started", "Susan Johnson", 99),
            new Movie("To All the Boys: P.S. I Still Love You", "Romantic comedy", 2020, Double.NaN, "Not Started", "Michael Fimognari", 102),
            new Movie("To All the Boys: Always and Forever", "Romantic comedy", 2021, Double.NaN, "Not Started", "Michael Fimognari", 115),
            new Movie("Along for the Ride", "Romantic drama", 2022, Double.NaN, "Not Started", "Sofia Alvarez", 106),
            new Movie("The Half of It", "Coming-of-age", 2020, Double.NaN, "Not Started", "Alice Wu", 104),
            new Movie("10 Things I Hate About You", "Romantic comedy", 1999, Double.NaN, "Not Started", "Gil Junger", 97),
            new Movie("Flipped", "Romantic comedy-drama", 2010, Double.NaN, "Not Started", "Rob Reiner", 90),
            new Movie("Clueless", "Teen comedy", 1995, Double.NaN, "Not Started", "Amy Heckerling", 97),
            new TVShow("Gossip Girl", "Teen drama", 2007, Double.NaN, "Not Started", "Josh Schwartz and Stephanie Savage", 6, 121),
            new TVShow("Never Have I Ever", "Comedy-drama", 2020, Double.NaN, "Not Started", "Mindy Kaling and Lang Fisher", 4, 40),
            new TVShow("Greenhouse Academy", "Teen drama", 2017, Double.NaN, "Not Started", "Giora Chamizer", 4, 40),
            new TVShow("Legacies", "Supernatural fantasy", 2018, Double.NaN, "Not Started", "Julie Plec", 4, 68),
            new TVShow("On My Block", "Comedy-drama", 2018, Double.NaN, "Not Started", "Lauren Iungerich, Eddie Gonzalez, and Jeremy Haft", 4, 38),
            new TVShow("Cobra Kai", "Martial arts comedy-drama", 2018, Double.NaN, "Not Started", "Josh Heald, Jon Hurwitz, and Hayden Schlossberg", 6, 65),
            new TVShow("No Good Nick", "Comedy-drama", 2019, Double.NaN, "Not Started", "David H. Steinberg and Keetgi Kogan", 1, 20),
            new TVShow("The Lying Game", "Teen mystery", 2011, Double.NaN, "Not Started", "Charles Pratt Jr.", 2, 30),
            new TVShow("Teenage Bounty Hunters", "Comedy-drama", 2020, Double.NaN, "Not Started", "Kathleen Jordan", 1, 10),
            new TVShow("Queen Charlotte: A Bridgerton Story", "Historical romance", 2023, Double.NaN, "Not Started", "Shonda Rhimes", 1, 6));
        for (Media item : completed) {
            library.addFinished(item);
        }

        // First listed is first to consume. Push in reverse because the watchlist is a stack.
        List<Media> planned = List.of(
            new Book("The Midnight Library (The Midnight World, #1)", "Fiction", 2020, Double.NaN, "Not Started", "Matt Haig", 288),
            new Movie("The DUFF", "Teen comedy", 2015, Double.NaN, "Not Started", "Ari Sandel", 101),
            new Book("Ninth House (Ninth House Trilogy, #1)", "Fiction", 2019, Double.NaN, "Not Started", "Leigh Bardugo", 480),
            new Movie("Easy A", "Romantic comedy", 2010, Double.NaN, "Not Started", "Will Gluck", 92),
            new Book("Queen of Roses (Blood of a Fae, #1)", "Fiction", 2023, Double.NaN, "Not Started", "Briar Boleyn", 361),
            new Movie("Love, Rosie", "Romantic comedy-drama", 2014, Double.NaN, "Not Started", "Christian Ditter", 102),
            new Book("This Book Kills", "Fiction", 2024, Double.NaN, "Not Started", "Ravena Guron", 357),
            new Movie("The Hating Game", "Romantic comedy", 2021, Double.NaN, "Not Started", "Peter Hutchings", 102),
            new Book("The Weight of Blood", "Fiction", 2022, Double.NaN, "Not Started", "Tiffany D. Jackson", 416),
            new Movie("Anyone but You", "Romantic comedy", 2023, Double.NaN, "Not Started", "Will Gluck", 103),
            new Book("The Lying Game", "Fiction", 2017, Double.NaN, "Not Started", "Ruth Ware", 370),
            new TVShow("Pretty Little Liars", "Teen mystery", 2010, Double.NaN, "Not Started", "I. Marlene King", 7, 160),
            new Book("Golden Son (Red Rising Saga, #2)", "Fiction", 2015, Double.NaN, "Not Started", "Pierce Brown", 466),
            new TVShow("The O.C.", "Teen drama", 2003, Double.NaN, "Not Started", "Josh Schwartz", 4, 92),
            new Book("Heartless Hunter (The Crimson Moth, #1)", "Fiction", 2024, Double.NaN, "Not Started", "Kristen Ciccarelli", 406),
            new TVShow("Dash & Lily", "Romantic comedy", 2020, Double.NaN, "Not Started", "Joe Tracz", 1, 8),
            new Book("The Rose Bargain (The Rose Bargain, #1)", "Fiction", 2025, Double.NaN, "Not Started", "Sasha Peyton Smith", 389),
            new TVShow("Maxton Hall: Season 1", "Romantic drama", 2024, Double.NaN, "Not Started", "Daphne Ferraro", 1, 6),
            new Book("Defy the Night (Defy the Night, #1)", "Fiction", 2021, Double.NaN, "Not Started", "Brigid Kemmerer", 448),
            new TVShow("My Lady Jane", "Historical fantasy romance", 2024, Double.NaN, "Not Started", "Gemma Burgess", 1, 8),
            new Book("Shield of Sparrows (Shield of Sparrows, #1)", "Fiction", 2025, Double.NaN, "Not Started", "Devney Perry", 528),
            new Book("The Will of the Many (Hierarchy, #1)", "Fiction", 2023, Double.NaN, "Not Started", "James Islington", 640),
            new Book("Belladonna (Belladonna, #1)", "Fiction", 2022, Double.NaN, "Not Started", "Adalyn  Grace", 409),
            new Book("They Wish They Were Us", "Fiction", 2020, Double.NaN, "Not Started", "Jessica  Goodman", 336),
            new Book("Her Royal Highness (Royals, #2)", "Fiction", 2019, Double.NaN, "Not Started", "Rachel Hawkins", 274));
        for (int index = planned.size() - 1; index >= 0; index--) {
            library.addToConsume(planned.get(index));
        }
        return library;
    }
}
