# Bus Route Management and Distance-Based Fare Estimation System

A role-based Java desktop application for managing bus routes and stops and estimating distance-based fares. Administrators maintain routes, stops, and the fare rule. Commuters browse routes, search by keyword, and choose a boarding stop and drop-off stop to get the travelled distance and estimated fare.

Final project for **CIT10333P – Data Structures and Algorithms**
College of Information Technology, University of Negros Occidental – Recoletos
Authors: Cataluna, Ruth Ann D. · Cruz, Chad Ethan C. · Estilo, Richard D. (BSIT K21)
Instructor: Maxil S. Urocay, MSCS Candidate

---

## Features

**Administrator**
- Register and log in with role-based access
- Dashboard with route, stop, administrator, and commuter counts and the current fare rule
- Add, rename, and delete routes
- Manage stops: add a stop at the end, edit a stop's distance, delete a stop
- Insert a stop at the start, middle, or end of a route
- Edit the fare rule (base fare, base distance, rate per kilometre)
- View all routes and stops, view reports, change the theme colour

**Commuter**
- Dashboard with route summaries and the current fare rule
- View all routes and stops
- Keyword search across route and stop names (not case sensitive)
- Route and Fare Search: pick a route, a boarding stop, and a later drop-off stop to see the distance and estimated fare
- View the fare rule

## Data Structures and Algorithms

| Component | Used for | Complexity |
|---|---|---|
| `LinkedHashMap<String, List<Stop>>` | Routes stored by name, in creation order | Lookup by name: O(1) expected |
| `ArrayList<Stop>` | Stops of one route in travel order, each with its distance from the previous stop | Index access: O(1); middle insert/delete: O(n) |
| Sequential search | Duplicate stop check, username check, login, keyword search | O(n) |
| Index-range filtering | Boarding list and drop-off list (drop-off only after the boarding stop) | O(n) |
| Cumulative distance traversal | Sums segment distances from the boarding stop to the drop-off stop | O(k) for k segments |
| Conditional fare computation | Base fare, plus extra kilometres × rate beyond the base distance | O(1) |
| Insertion and deletion with distance bridging | Keeps route distances correct when stops change | O(n) |
| Flat-file persistence | Saves and loads the whole structure in one pass | O(n) |

The logic is in `RouteService.java` (routes, stops, distance, fare, files) and `UserService.java` (accounts).

**Example.** On route *Libertad - Ma-ao*, boarding at *Tangub Crossing* and dropping off at *Calumangan* gives 3.00 + 1.10 + 1.50 + 1.50 + 4.00 = **11.10 km**. With a fare rule of ₱12.00 for the first 1 km and ₱1.00 per extra km, the fare is 12.00 + (11.10 − 1.00) × 1.00 = **₱22.10**.

---

## Requirements

- **JDK 25** (the version configured in `pom.xml`). JDK 21 also works if you change `<source>` and `<target>` in `pom.xml` from `25` to `21`.
- **Apache Maven**, or the included Maven Wrapper (`mvnw` / `mvnw.cmd`).
- Internet access on the first build, so Maven can download JavaFX 21.0.6 and the plugins.
- IntelliJ IDEA is recommended. Scene Builder is needed only to edit the FXML files.

## Running the System

### 1. Fix the main class (one time)

In `pom.xml`, the `javafx-maven-plugin` points to a class that does not exist. Change

```xml
<mainClass>com.example.demo/DSA_GUI.HelloApplication</mainClass>
```

to

```xml
<mainClass>com.example.sourceCode/DSA_GUI.MainScene</mainClass>
```

### 2. Run from the command line

Open a terminal **in the project folder (the one containing `pom.xml`)**, because `users.txt` is read from the current working directory.

```bash
# Windows
mvnw.cmd clean compile
mvnw.cmd javafx:run

# macOS / Linux
chmod +x mvnw
./mvnw clean compile
./mvnw javafx:run
```

### 3. Or run in IntelliJ IDEA

1. Choose **File → Open**, select the project folder, and load it as a Maven project.
2. Set the Project SDK to JDK 25 (or JDK 21 after changing `pom.xml`), then wait for Maven to import.
3. Run the Maven goal `javafx:run`, or run `DSA_GUI.Launcher` (it starts `MainScene`).

### First use

1. On the login screen, click **Register**.
2. Create an **Admin** account and a **Commuter** account (choose the role in the form).
3. Log in with each account to see its dashboard.

If no saved route data exists, the program starts with sample routes and a default fare rule of ₱13.00 for the first 4 km plus ₱2.00 per extra km. Administrators can change the fare rule in **Edit Fare**.

---

## Where Data Is Saved

| File | Location | Content |
|---|---|---|
| `users.txt` | Working directory (the project folder) | `username,password,role` per line |
| `routes_data.txt` | `.busroutesystem` folder in your user home directory | `ROUTE\|name` and `STOP\|name\|distance` lines |
| `fare_data.txt` | same `.busroutesystem` folder | `FARE\|baseFare\|baseDistance\|rate` |
| `theme.txt` | same `.busroutesystem` folder | Selected theme colour |

To reset routes, fare rule, and theme to the defaults, close the app and delete the `.busroutesystem` folder in your home directory. Delete or edit `users.txt` to reset accounts.

## Project Structure

```
sourceCode/
├── pom.xml                  Maven build file
├── mvnw, mvnw.cmd           Maven Wrapper scripts
├── users.txt                Account records
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── DSA_GUI/         Launcher, MainScene, SceneNavigator, ThemeManager, Session,
    │                        RouteStats, RouteService, UserService, and the screen controllers
    └── resources/DSA_GUI/   FXML screens and theme.css
```

## Troubleshooting

| Problem | Fix |
|---|---|
| `HelloApplication` not found | Apply the `mainClass` fix in step 1 above. |
| "JavaFX runtime components are missing" | Run through Maven (`javafx:run`) or IntelliJ, not with a plain `java` command. |
| Accounts are not found or not saved | Start the app from the folder that contains `users.txt` and `pom.xml`. |
| Build fails with a Java version error | Use JDK 25, or change `<source>` and `<target>` to your JDK version (21 or higher). |

## Known Limitations

- Data is stored in plain text, and passwords are not encrypted.
- Do not use commas in usernames or passwords, or the `|` character in route or stop names. These are used as file separators and can corrupt saved records.
- Route names are case sensitive; stop names are not.
- All routes share one fare rule, and a trip must stay on a single route (no transfers).
- The project declares JUnit but contains no test classes.
