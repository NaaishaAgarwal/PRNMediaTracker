# Media Tracker (JavaFX)

Media Tracker is a Java desktop app for keeping track of books, movies, and TV
shows. It has three tabs:

- **Completed:** see finished media, search by title, and sort the results.
- **Planned:** see the next item you want to read or watch. You can mark it
  completed or remove it. The most recently added item comes first.
- **Add media:** enter a book, movie, or TV show and choose Planned or Completed.

The app opens with 75 personal examples: 50 completed items and 25 planned items.
These use your Goodreads read/TBR shelves and Netflix viewing history, plus
movie and show recommendations. Your Goodreads ratings are kept; Netflix items
are unrated. Netflix completion is inferred from viewing activity, with full
episode coverage and finale entries checked for completed shows.

Everything is stored in memory. Restarting the app restores the original sample
library and clears changes from the previous session. The titles, sources, and
recommendation reasons are listed in [Sample data](docs/SAMPLE_DATA.md).

## What you need

- A JDK and a compatible [JavaFX SDK](https://openjfx.io/openjfx-docs/).
  This project was checked with JDK 25 and the installed JavaFX SDK 27.0.1.1.
- For tests, a JUnit Platform Console Standalone jar in `lib/`.
  The current local jar is `lib/junit-platform-console-standalone-1.13.2.jar`.
- A desktop session to open the app and run the JavaFX GUI tests.

The scripts below work on macOS and Linux. Run them from the project folder.
You do not need Maven or Gradle.

## Run the app

```sh
./run.sh
```

This compiles the Java files, copies the stylesheet, and opens the Media Tracker
window. The scripts automatically find an SDK inside `~/JavaLibraries/` or an
extracted `javafx-sdk*` folder inside this project.

To open an empty library instead of the personal examples:

```sh
./run.sh --empty
```

If your SDK is somewhere else, set its location first:

```sh
export JAVAFX_HOME="/path/to/javafx-sdk"
./run.sh
```

`JAVAFX_HOME` can point to the SDK folder or its `lib` folder. If you set
`JAVA_HOME`, the scripts use the Java and compiler from that JDK.

To compile without opening a window:

```sh
./build.sh
```

## Run in VS Code

1. Open this project folder in VS Code with the Extension Pack for Java installed.
2. Open **Run and Debug**.
3. Choose **Run Media Tracker (JavaFX)** and press **F5**.

The launch configuration builds the project and runs `mediaTracker.Main`, which
opens `gui.MediaTrackerApp`. The VS Code files currently use the SDK at
`~/JavaLibraries/javafx-sdk-27.0.1.1/lib`. If you move your SDK, update the module
path in `.vscode/launch.json` and the SDK paths in `.vscode/settings.json`.

## Try it

1. Open **Add media** and enter a title, genre, release year, and author.
2. For a book, enter the page count. Movies use duration in minutes. TV shows
   use seasons and total episodes.
3. Leave the rating blank, or enter a number from 0 to 5.
4. Choose **Planned** and click **Add media**.
5. Open **Planned** and click **Mark completed**.
6. Open **Completed** to see the item. Search using any part of its title,
   or choose a sort order.

Years, page counts, duration, seasons, and episodes must be positive whole
numbers. Duplicate titles of the same media type are rejected within a collection;
for example, you can track both a book and a movie named *Twilight*. Rating sort
shows the highest ratings first, with unrated items last.

## Run the tests

```sh
./test.sh
```

This builds the project and runs all JUnit tests, including the JavaFX GUI tests.
The GUI tests run on the JavaFX application thread and briefly open a window.
They check adding media, validation, duplicates, completion, removal, search,
sorting, and stylesheet loading. Do not set `java.awt.headless=true`; these are
JavaFX tests and require a display.

If your JUnit jar is outside `lib/`:

```sh
JUNIT_JAR="/path/to/junit-platform-console-standalone.jar" ./test.sh
```

To run only the model and data structure tests without a desktop display:

```sh
./test.sh --exclude-classname='.*GuiIntegrationTest'
```

## Project files

- `src/mediaTracker/Main.java`: starts the JavaFX app.
- `src/mediaTracker/ConsoleDemo.java`: the original console demonstration.
- `src/gui/`: the JavaFX window and its three views.
- `src/model/`: books, movies, TV shows, ratings, and status.
- `src/service/Library.java`: stores and searches completed and planned media.
- `src/service/SampleLibrary.java`: the 75 personal examples loaded at startup.
- `src/structures/`: the custom stack, hash map, and binary search tree.
- `src/interfaces/`: shared rating and sorting operations.
- `src/resources/styles.css`: JavaFX styling, loaded as `/resources/styles.css`.
- `src/test/`: JUnit tests.
- `out/` and `build/`: generated files; do not edit them.

The stylesheet uses JavaFX `-fx-` properties, following the
[JavaFX CSS reference](https://openjfx.io/javadoc/25/javafx.graphics/javafx/scene/doc-files/cssref.html).
The build copies it to `out/resources/` so it is available when the app starts.

To run the original console demonstration after building:

```sh
java -cp out mediaTracker.ConsoleDemo
```

If you see a missing JavaFX SDK message, check `JAVAFX_HOME`. If you see
`UnsupportedClassVersionError` or a compiler error about a class file version,
your JDK is too old for that SDK; select a compatible JDK using `JAVA_HOME`.
If you see a missing stylesheet message, run `./build.sh` again.
