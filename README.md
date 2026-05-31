# Smart Travel Planner Platform

## How to Run the Application

This is a standalone Java Desktop Application. No external libraries (like Maven or Gradle) are required.
You can compile and run it directly using the standard `javac` and `java` commands from your terminal.

### 1. Running from Source Code
1. Open your terminal or Command Prompt.
2. Navigate to the root directory of the project (`Smart-Travel-Planner-Platform`).
3. Compile the code:
   ```bash
   javac models/*.java util/*.java repository/*.java patterns/**/*.java view/*.java Main.java
   ```
4. Run the application:
   ```bash
   java Main
   ```

### 2. Running the Packaged `.jar` File (Fat Jar)
If you have generated the executable `.jar` file, you can run it on any machine with Java installed, without needing to compile the code.
Run the following command in the directory containing the jar file:
```bash
java -jar SmartTravelPlanner.jar
```

## Application Features
- **Dynamic Sorting and Filtering:** Filter cities by weather dynamically and sort them by Name, Population, or Area.
- **Hierarchical Travel Planner:** Build comprehensive trip itineraries using nested composite nodes (Folders) and leaf nodes (Activities).
- **Custom Activities:** Extensible activity catalog allowing users to add custom activities on the fly.
- **Live Weather Dashboard:** Automatically updates temperatures and weather distributions every 3 seconds, visualized via dynamic Bar and Pie charts.
- **Robust Undo/Redo System:** Any alteration to the Travel Tree can be effortlessly reverted or restored.
