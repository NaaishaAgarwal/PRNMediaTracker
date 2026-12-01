# Media Tracker (JavaFX)

Media Tracker is a Java desktop app for keeping track of books, movies, and TV
shows. It has three tabs:

- **Completed:** search part of a title or choose **Exact title** for a hash-map
  lookup. Choose a media type, sort results, or click **Show All** to reset search.
- **Planned:** see every planned item and filter by Book, Movie, or TV Show.
  The separate **Next overall** preview shows the item that **Mark next completed**
  and **Remove next** act on. Filtering the list keeps the stack order unchanged.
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
  Download an SDK for your own operating system and CPU (for example, macOS
  ARM64, macOS x64, Windows x64, or Linux x64). Native JavaFX libraries differ
  between platforms; use your own SDK rather than a teammate's SDK files.
- For tests, a JUnit Platform Console Standalone jar in `lib/`.
  The current local jar is `lib/junit-platform-console-standalone-1.13.2.jar`.
- A desktop session to open the app and run the JavaFX GUI tests.

Use the `.sh` scripts on macOS/Linux and the `.ps1` scripts in Windows PowerShell.
Run them from the project folder. You do not need Maven or Gradle.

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

On Windows, run the matching PowerShell script:

```powershell
$env:JAVAFX_HOME = 'C:\path\to\javafx-sdk'
.\run.ps1
```

Use `.\run.ps1 --empty` for an empty library. Windows also discovers SDKs in
the project folder or your `JavaLibraries` folder automatically.

To compile without opening a window:

```sh
./build.sh
```

On Windows, use `.\build.ps1`.

## Run in VS Code

1. Open this project folder in VS Code with the Extension Pack for Java installed.
2. Run `./build.sh` (macOS/Linux) or `.\build.ps1` (Windows) once so the Java
   extension can find the SDK libraries.
3. Open **Run and Debug**, choose **Run Media Tracker (JavaFX)**, and press **F5**.

The launch configuration builds the project and runs `mediaTracker.Main`, which
opens `gui.MediaTrackerApp`. All IDE paths are project-relative. The build creates
`build/javafx`, a symbolic link on macOS/Linux or a junction on Windows, pointing
to your local SDK. It is generated and ignored by Git. Teammates do not edit
`launch.json` or `settings.json`: they supply their own SDK through the discovery
folders or `JAVAFX_HOME` and build. If the SDK moves, set its new location and rebuild.

## Try it

1. Open **Add media** and enter a title, genre, release year, and author.
2. For a book, enter the page count. Movies use duration in minutes. TV shows
   use seasons and total episodes.
3. Leave the rating blank, or enter a number from 0 to 5.
4. Choose **Planned** and click **Add media**.
5. Open **Planned**, check **Next overall**, and click **Mark next completed**.
6. Open **Completed** to see the item. Search using any part of its title,
   choose **Exact title** for the full title, or choose a sort order. **Show All**
   clears the title, search mode, and type filter while keeping your sort choice.

Years, page counts, duration, seasons, and episodes must be positive whole
numbers. The same type and title cannot exist in both Planned and Completed,
and title comparisons ignore case. To finish a planned item, use the completion
action to move it into Completed. A book and movie named *Twilight* are separate
items because their types differ. Rating sort shows the highest ratings first,
with unrated items last.

## Run the tests

```sh
./test.sh
```

On Windows, use `.\test.ps1`. To use a JUnit jar outside `lib/`, set
`$env:JUNIT_JAR = 'C:\path\to\junit-platform-console-standalone.jar'` first.

This builds the project and runs all JUnit tests, including the JavaFX GUI tests.
The GUI tests run on the JavaFX application thread and briefly open a window.
They check adding media, validation, duplicates across both collections,
completion, removal, exact and partial search, Show All, planned type filters,
sorting, independent snapshots, getters, and stylesheet loading.
Do not set `java.awt.headless=true`; these are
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

Models expose `getTitle()` and `getType()`. The type names used by the hash index
are `Book`, `Movie`, and `TVShow`; the GUI displays TVShow as **TV Show**.

To generate the source Javadocs with strict checks on macOS/Linux:

```sh
./javadoc.sh
```

Open `build/javadoc/index.html` to read them. Windows users can run the same
JDK `javadoc` tool against `src/`, using `build/javafx` as the module path and
adding the `javafx.controls` module.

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
