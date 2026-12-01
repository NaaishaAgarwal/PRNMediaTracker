# PRNMediaTracker

Tracks completed books, movies, and TV shows, with one stack for planned media.
The most recently added planned item is next. Completed media support exact
lookup, partial title search, and sorting by title, genre, year, status, type,
or rating. Ratings sort highest first, with unrated items last.

Use Java 17 or newer. Compile and launch the Swing app from the project folder:

```sh
mkdir -p out
javac -d out interfaces/*.java model/*.java structures/*.java service/*.java gui/*.java mediaTracker/*.java
java -cp out gui.MediaTrackerApp
```

Data stays in memory during the session. The original console demonstration is
available with `java -cp out mediaTracker.Main`.

To run the JUnit tests, set `JUNIT_JAR` to your JUnit Platform Console Standalone
jar, then run:

```sh
javac -cp "$JUNIT_JAR:out" -d out test/*.java
java -Djava.awt.headless=true -jar "$JUNIT_JAR" execute --class-path out --scan-class-path
```

Titles and genres must be nonblank, years must be positive, and ratings must be
between 0 and 5. Leave the rating blank in the form for unrated media. Valid
statuses are `Not Started`, `In Progress`, and `Completed`.
