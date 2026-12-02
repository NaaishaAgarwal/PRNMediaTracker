# Media Tracker

## 1. Project Description

Media Tracker is a Java desktop application that allows users to organize and track books, movies, and TV shows. Users can add media, manage their planned and completed collections, search for titles, and sort completed media.

The application uses JavaFX for its graphical user interface and incorporates custom data structures to store, organize, and retrieve media. The application starts with 75 sample media items: 50 completed and 25 planned.

## 2. Course Topics

### Object-Oriented Programming

- **Inheritance:** Book, Movie, and TVShow extend the abstract Media class, sharing common functionality while maintaining their own specialized attributes and behaviors.
- **Abstraction:** The abstract Media class defines common media behaviors and requires subclasses to implement their own display summaries.
- **Interfaces:** Interfaces define shared behaviors, including rating and comparison operations.
- **Polymorphism:** Different media types can be stored and manipulated as Media objects within the same data structures.
- **Encapsulation:** Private fields and controlled methods protect object data and manage interactions between classes.
- **Generics:** CustomStack uses generics to store different types of objects without requiring separate stack implementations.

### Data Structures

- **Stack:** A custom generic linked stack manages planned media using Last-In, First-Out (LIFO) ordering. Users can add, view, remove, and complete the next planned item.
- **Hash Map:** A custom hash map supports exact-title searches and duplicate detection. It uses 16 buckets and collision chaining to store multiple items that hash to the same index. Media type and title are used together to distinguish items.
- **Binary Search Tree:** A custom binary search tree organizes media alphabetically by title. Media type is used to distinguish items with identical titles.
- **ArrayLists:** ArrayLists are used to store collections, hash map buckets, and search results.

### Algorithms

- **Hashing:** Media types and titles are normalized and converted into bucket indices for exact-title lookup.
- **Depth-First Search (DFS):** Recursive DFS traverses the binary search tree to find case-insensitive partial-title matches.
- **In-Order Traversal:** The binary search tree is traversed in order to return media alphabetically.
- **Recursion:** Recursive methods are used for BST insertion, in-order traversal, and depth-first search.
- **Sorting:** Users can sort completed media, including by title and rating.
- **Iteration:** Media collections are traversed to support filtering, searching, and displaying items.

### Testing

JUnit tests are used to verify individual data structures, model behavior, and library functionality. Tests cover insertion, retrieval, duplicate detection, hash collisions, traversal, invalid inputs, and other edge cases.

### Graphical User Interface

JavaFX is used to create an interactive desktop application with three main views: Completed, Planned, and Add Media. CSS is used to style the application.

## 3. Using the Application

#### Completed Tab

- Search for media using a full or partial title.
- Select Exact Title to search using the hash map.
- Filter results by media type.
- Sort completed media.
- Select Show All to reset the search.

#### Planned Tab

- View and filter planned media.
- View the next overall item in the stack.
- Mark the next item as completed or remove it.
- Filtering does not change the order of the stack.

#### Add Media Tab

- Select Book, Movie, or TV Show.
- Enter the required information.
- Optionally enter a rating between 0 and 5.
- Choose whether to add the item to Planned or Completed.
- Click Add Media to save the item.

Duplicate items of the same media type and title are not allowed. However, a book and movie with the same title can exist separately.

All changes are stored in memory and reset when the application is restarted.

## 4. Challenges

Some of the main challenges we faced during development included:

- Implementing custom data structures rather than relying entirely on Java's built-in collections.
- Handling hash collisions while preventing duplicate media items.
- Implementing recursive tree traversal for alphabetical ordering and partial-title searches.
- Maintaining consistency between the planned and completed collections.
- Integrating independently developed components into one application.
- Configuring JavaFX and JUnit across different computers.
- Managing Git branches and integrating different versions of the project.

## 5. Group Member Contributions

### Prisha Nair

- Designed and implemented the custom generic linked stack.
- Designed and implemented the custom hash map with collision chaining.
- Designed and implemented the binary search tree with recursive insertion, in-order traversal, and depth-first search.
- Developed JUnit tests for all three custom data structures.
- Contributed to project documentation and integration.

### Naaisha Agarwal

- Designed and implemented the Media, Book, Movie, and TVShow classes.
- Developed the shared interfaces and media behaviors.
- Implemented the Library class and its collection management functionality.
- Developed sorting and iteration functionality.
- Contributed to testing and application integration.

### Rddhima

- Designed and developed the graphical user interface.
- Implemented the Completed, Planned, and Add Media views.
- Developed the application's visual layout and styling.
- Connected user interactions to the underlying library functionality.
- Reviewed files in project to make formatting consistent for the Javadocs

## 6. Use of Artificial Intelligence

We used artificial intelligence tools, including ChatGPT, to assist with the development of our project.

AI was used to:

- Brainstorm project ideas and plan the program structure.
- Identify potential edge cases.
- Troubleshoot compilation errors, dependency configuration, and Git commands.
- Write the build scripts (run.ps1, run.sh, test.ps1, test.sh, build.ps1, build.sh)

## 7. External References

- [Sample Data](docs/SAMPLE_DATA.md) - Sources and descriptions of the sample books, movies, and TV shows included in the application.

## 8. Run Instructions

- Set JavaFX path using:  export JAVAFX_HOME="/path/to/javafx-sdk"
- Use ./run.sh to run from project root