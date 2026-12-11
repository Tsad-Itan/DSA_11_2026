package DSA_GUI;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * This class is BusRouteSystem.java's logic, unchanged, with its console
 * shell removed. Every method below traces back to a specific method in
 * the original file:
 *
 *   Original (console)         ->  Here (GUI-callable)
 *   ------------------------------------------------------------
 *   searchRoute(Scanner)        ->  calculateDistance(), calculateFare()
 *                                   (kept public; the dropdown-selection
 *                                   part becomes ComboBox selection in
 *                                   SearchController, not a method here)
 *   searchByKeyword(Scanner)    ->  searchByKeyword(String)
 *   viewAllRoutes()             ->  getAllRoutesFlattened()
 *   addRoute(Scanner)           ->  addRoute(String)
 *   editRoute(Scanner)          ->  renameRoute(String, String)
 *   deleteRoute(Scanner)        ->  deleteRoute(String)  (Y/N confirm is
 *                                   now a JavaFX confirmation Alert in
 *                                   the controller, not this method)
 *   addStop(Scanner)            ->  addStop(String, String, Double)
 *   addStopBetween(Scanner)     ->  insertStopBetween(...)
 *   deleteStop(Scanner)         ->  deleteStop(String, int)
 *   calculateDistance(...)      ->  unchanged, made public
 *   calculateFare(double)       ->  unchanged logic; BASE_FARE etc. made
 *                                   mutable so "Edit Fare" can work (see
 *                                   note on those fields below)
 *   saveRoutesToFile() /
 *   loadRoutesFromFile()        ->  same file format, now with atomic
 *                                   writes + a fixed save location (see
 *                                   PERSISTENCE LOCATIONS note below)
 *   (fare persistence)          ->  new: saveFareToFile()/loadFareFromFile()
 *                                   — the original never persisted fare
 *                                   data at all
 *
 * addStop / insertStopBetween / deleteStop / searchByKeyword are kept
 * fully working here even though no FXML screen currently calls them —
 * per the conversion brief, existing functionality is not deleted just
 * because a screen for it wasn't requested yet.
 */
public class RouteService {

    // Same HashMap (LinkedHashMap) + ArrayList structure as the original.
    private static final Map<String, List<Stop>> routeStops = new LinkedHashMap<>();

    // NOTE ON THESE THREE FIELDS:
    // In the original BusRouteSystem.java these were `private static final`
    // (true constants — the console program never changed them at runtime).
    // The provided AdminDashboard.fxml mockup includes an "Edit Fare" button,
    // which has no equivalent in the original code (there is no per-route
    // fare, only this one global rule). To support that button, these three
    // are changed from `final` to mutable, with validated setters below.
    // The calculateFare() formula itself is 100% unchanged.
    private static double BASE_FARE = 13.00;
    private static double BASE_DISTANCE_KM = 4.0;
    private static double RATE_PER_KM = 2.00;

    // ---------------------------------------------------------------
    // PERSISTENCE LOCATIONS.
    //
    // BUG FIX: the previous version used bare relative filenames
    // ("routes_data.txt"), which resolve against whatever directory the
    // JVM happens to be started from. That's different between an IDE
    // "Run" button, a packaged jar double-clicked from a folder, and a
    // terminal launch — so a file saved during one run could easily be
    // invisible to loadRoutesFromFile() on the next run. That single
    // inconsistency explains every symptom that was reported: routes
    // "disappearing" after a restart, and previously-saved routes being
    // wiped out the next time something new was saved (because the
    // load silently failed to find them, so they were never back in
    // memory to be re-written).
    //
    // Fix: anchor both data files to a fixed, predictable folder in the
    // user's home directory, so the exact same file is read and written
    // every single run regardless of how the app is launched.
    // ---------------------------------------------------------------
    private static final Path DATA_DIR = Paths.get(System.getProperty("user.home"), ".busroutesystem");
    private static final Path ROUTES_FILE = DATA_DIR.resolve("routes_data.txt");
    private static final Path FARE_FILE = DATA_DIR.resolve("fare_data.txt");

    // The old relative-path location, kept only so a routes_data.txt
    // saved by the previous version of this app isn't silently lost —
    // it gets migrated into the new location once, on first run.
    private static final Path LEGACY_ROUTES_FILE = Paths.get("routes_data.txt");

    // Same seed data as the original static block.
    static {
        List<Stop> routeA = new ArrayList<>(Arrays.asList(
                new Stop("Libertad Terminal", 0),
                new Stop("Sum ag", 5.0),
                new Stop("Bago City", 4.0),
                new Stop("Barangay Road", 6.0),
                new Stop("Ma-ao Terminal", 7.5)));

        List<Stop> routeB = new ArrayList<>(Arrays.asList(
                new Stop("Ma-ao Terminal", 0),
                new Stop("Bago City", 7.5),
                new Stop("Bacolod Libertad", 5.0)));

        routeStops.put("Route A: Libertad - Ma-ao", routeA);
        routeStops.put("Route B: Ma-ao - Libertad", routeB);
    }

    /**
     * Call once when the JavaFX application starts (from MainApp).
     * Replaces the explicit loadRoutesFromFile() call that used to sit
     * at the top of main(). Now also loads the persisted fare rule, and
     * makes sure the data folder exists and any pre-existing
     * routes_data.txt from the old (relative-path) location is carried
     * forward instead of silently ignored.
     */
    public static void initialize() {
        ensureDataDirectoryExists();
        migrateLegacyRoutesFileIfNeeded();
        loadRoutesFromFile();
        loadFareFromFile();
    }

    private static void ensureDataDirectoryExists() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException e) {
            System.err.println("Warning: could not create data folder '" + DATA_DIR
                    + "' (" + e.getMessage() + "). Routes/fare may not save correctly.");
        }
    }

    private static void migrateLegacyRoutesFileIfNeeded() {
        try {
            if (!Files.exists(ROUTES_FILE) && Files.exists(LEGACY_ROUTES_FILE)) {
                Files.copy(LEGACY_ROUTES_FILE, ROUTES_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Warning: could not migrate existing routes_data.txt (" + e.getMessage() + ").");
        }
    }

    /** Thrown for any validation failure — mirrors the original program's
     *  println() error messages, just surfaced as a catchable message a
     *  controller can put in a JavaFX Alert. */
    public static class ServiceException extends Exception {
        public ServiceException(String message) {
            super(message);
        }
    }

    /**
     * Represents a single stop on a route. Same fields as the original
     * (private) Stop class; made public (with getters, for TableView /
     * PropertyValueFactory use) since GUI classes outside this file now
     * need to read stop data directly.
     */
    public static class Stop {
        private final String name;
        private double distanceFromPrevious;

        public Stop(String name, double distanceFromPrevious) {
            this.name = name;
            this.distanceFromPrevious = distanceFromPrevious;
        }

        public String getName() {
            return name;
        }

        public double getDistanceFromPrevious() {
            return distanceFromPrevious;
        }
    }

    /** One flattened row for a TableView: which route, which position, which stop, what distance. */
    public static class RouteStopRow {
        private final String routeName;
        private final int position;
        private final String stopName;
        private final double distanceFromPrevious;

        public RouteStopRow(String routeName, int position, String stopName, double distanceFromPrevious) {
            this.routeName = routeName;
            this.position = position;
            this.stopName = stopName;
            this.distanceFromPrevious = distanceFromPrevious;
        }

        public String getRouteName() { return routeName; }
        public int getPosition() { return position; }
        public String getStopName() { return stopName; }
        public double getDistanceFromPrevious() { return distanceFromPrevious; }
    }

    /** One match from a keyword search — either a route or a stop. */
    public static class KeywordMatch {
        private final String type;   // "Route" or "Stop"
        private final String label;  // display text
        public KeywordMatch(String type, String label) {
            this.type = type;
            this.label = label;
        }
        public String getType() { return type; }
        public String getLabel() { return label; }
    }

    // =================================================================
    // Read-only access (used by View Routes screens, Search screen, and
    // dashboard summary counts). Returns the SAME live List<Stop>
    // reference the rest of this class mutates, so admin edits are
    // immediately visible to any commuter screen reading the same data —
    // this satisfies "Data Synchronization" without maintaining two
    // copies of route data.
    // =================================================================

    public static List<String> getRouteNames() {
        return new ArrayList<>(routeStops.keySet());
    }

    public static List<Stop> getStops(String routeName) {
        return routeStops.get(routeName);
    }

    public static boolean routeExists(String name) {
        return routeStops.containsKey(name);
    }

    public static int getRouteCount() {
        return routeStops.size();
    }

    /**
     * New: total number of stops across every route, computed live from
     * the same in-memory data that gets saved to routes_data.txt — not
     * a separately-tracked counter that could drift out of sync or
     * reset on its own. This is what "Registered Stops" on the
     * dashboards now displays.
     */
    public static int getTotalStopCount() {
        int total = 0;
        for (List<Stop> stops : routeStops.values()) {
            total += stops.size();
        }
        return total;
    }

    /** Flattens routeStops into TableView-friendly rows. Same traversal as the original viewAllRoutes(). */
    public static List<RouteStopRow> getAllRoutesFlattened() {
        List<RouteStopRow> rows = new ArrayList<>();
        for (Map.Entry<String, List<Stop>> entry : routeStops.entrySet()) {
            List<Stop> stops = entry.getValue();
            for (int i = 0; i < stops.size(); i++) {
                Stop s = stops.get(i);
                rows.add(new RouteStopRow(entry.getKey(), i + 1, s.getName(), s.getDistanceFromPrevious()));
            }
        }
        return rows;
    }

    // ---------------------------------------------------------------
    // 4. Add Route — same containsKey duplicate check + put(), same
    //    saveRoutesToFile() call as the original addRoute(Scanner).
    // ---------------------------------------------------------------
    public static void addRoute(String name) throws ServiceException {
        name = (name == null) ? "" : name.trim();

        if (name.isEmpty()) {
            throw new ServiceException("Route name cannot be empty.");
        }
        if (routeStops.containsKey(name)) {
            throw new ServiceException("A route named '" + name + "' already exists.");
        }

        routeStops.put(name, new ArrayList<Stop>());
        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // Edit Route (rename) — same remove-then-put key swap as the
    // original editRoute(Scanner).
    // ---------------------------------------------------------------
    public static void renameRoute(String oldName, String newName) throws ServiceException {
        newName = (newName == null) ? "" : newName.trim();

        if (!routeStops.containsKey(oldName)) {
            throw new ServiceException("Route '" + oldName + "' no longer exists.");
        }
        if (newName.isEmpty()) {
            throw new ServiceException("Route name cannot be empty.");
        }
        if (newName.equalsIgnoreCase(oldName)) {
            throw new ServiceException("New name is the same as the current name. No changes made.");
        }
        if (routeStops.containsKey(newName)) {
            throw new ServiceException("A route named '" + newName + "' already exists.");
        }

        List<Stop> stops = routeStops.remove(oldName);
        routeStops.put(newName, stops);
        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // Delete Route — the Y/N console prompt is replaced by a JavaFX
    // confirmation Alert in the controller; by the time this method is
    // called, the user has already confirmed. The removal itself is
    // identical to the original deleteRoute(Scanner).
    // ---------------------------------------------------------------
    public static void deleteRoute(String routeName) throws ServiceException {
        if (!routeStops.containsKey(routeName)) {
            throw new ServiceException("Route '" + routeName + "' no longer exists.");
        }
        routeStops.remove(routeName);
        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // 5. Add Stop — same duplicate-stop check + append-at-end logic as
    //    the original addStop(Scanner). distance may be null only when
    //    this is the route's first stop (matches the original: the
    //    first stop needs no distance prompt).
    // ---------------------------------------------------------------
    public static void addStop(String routeName, String stopName, Double distance) throws ServiceException {
        List<Stop> stops = routeStops.get(routeName);
        if (stops == null) {
            throw new ServiceException("Route '" + routeName + "' no longer exists.");
        }

        stopName = (stopName == null) ? "" : stopName.trim();
        if (stopName.isEmpty()) {
            throw new ServiceException("Stop name cannot be empty.");
        }
        if (containsStop(stops, stopName)) {
            throw new ServiceException("'" + stopName + "' is already a stop on this route.");
        }

        double distanceValue = 0;
        if (!stops.isEmpty()) {
            if (distance == null || distance <= 0) {
                throw new ServiceException("Please enter a positive distance from the previous stop.");
            }
            distanceValue = distance;
        }

        stops.add(new Stop(stopName, distanceValue));
        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // Insert Stop In Between — same three-way branch (insert at start /
    // insert at end / insert in the middle) and the same "bridge the
    // distance" logic as the original addStopBetween(Scanner).
    // afterPosition uses the same convention as the console version:
    // 0 = insert before stop #1; stops.size() = insert after the last stop.
    // ---------------------------------------------------------------
    public static void insertStopBetween(String routeName, String stopName, int afterPosition,
                                         Double distanceFromPrevious, Double distanceToNext) throws ServiceException {
        List<Stop> stops = routeStops.get(routeName);
        if (stops == null) {
            throw new ServiceException("Route '" + routeName + "' no longer exists.");
        }

        stopName = (stopName == null) ? "" : stopName.trim();
        if (stopName.isEmpty()) {
            throw new ServiceException("Stop name cannot be empty.");
        }
        if (containsStop(stops, stopName)) {
            throw new ServiceException("'" + stopName + "' is already a stop on this route.");
        }

        if (stops.isEmpty()) {
            stops.add(new Stop(stopName, 0));
            saveRoutesToFile();
            return;
        }

        if (afterPosition < 0 || afterPosition > stops.size()) {
            throw new ServiceException("Invalid insertion position.");
        }
        int insertIndex = afterPosition;

        if (insertIndex == 0) {
            Stop oldFirstStop = stops.get(0);
            if (distanceToNext == null || distanceToNext <= 0) {
                throw new ServiceException("Please enter a positive distance to the current first stop.");
            }
            stops.add(0, new Stop(stopName, 0));
            oldFirstStop.distanceFromPrevious = distanceToNext;

        } else if (insertIndex == stops.size()) {
            if (distanceFromPrevious == null || distanceFromPrevious <= 0) {
                throw new ServiceException("Please enter a positive distance from the last stop.");
            }
            stops.add(new Stop(stopName, distanceFromPrevious));

        } else {
            Stop nextStop = stops.get(insertIndex);
            if (distanceFromPrevious == null || distanceFromPrevious <= 0
                    || distanceToNext == null || distanceToNext <= 0) {
                throw new ServiceException("Please enter positive distances on both sides of the new stop.");
            }
            stops.add(insertIndex, new Stop(stopName, distanceFromPrevious));
            nextStop.distanceFromPrevious = distanceToNext;
        }

        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // 6. Delete Stop — same ArrayList.remove(index) + distance-bridging
    //    logic as the original deleteStop(Scanner).
    // ---------------------------------------------------------------
    public static void deleteStop(String routeName, int index) throws ServiceException {
        List<Stop> stops = routeStops.get(routeName);
        if (stops == null) {
            throw new ServiceException("Route '" + routeName + "' no longer exists.");
        }
        if (index < 0 || index >= stops.size()) {
            throw new ServiceException("Invalid stop selection.");
        }

        Stop removed = stops.remove(index);

        if (index < stops.size()) {
            Stop nextStop = stops.get(index);
            if (index == 0) {
                nextStop.distanceFromPrevious = 0;
            } else {
                nextStop.distanceFromPrevious += removed.distanceFromPrevious;
            }
        }

        saveRoutesToFile();
    }

    // ---------------------------------------------------------------
    // CUMULATIVE DISTANCE TRAVERSAL — unchanged from the original.
    // ---------------------------------------------------------------
    public static double calculateDistance(List<Stop> stops, int startIndex, int dropIndex) {
        double totalDistance = 0;
        for (int i = startIndex + 1; i <= dropIndex; i++) {
            totalDistance += stops.get(i).getDistanceFromPrevious();
        }
        return totalDistance;
    }

    // ---------------------------------------------------------------
    // CONDITIONAL FARE COMPUTATION — same formula as the original.
    // ---------------------------------------------------------------
    public static double calculateFare(double distanceKm) {
        if (distanceKm <= BASE_DISTANCE_KM) {
            return BASE_FARE;
        }
        double extraDistance = distanceKm - BASE_DISTANCE_KM;
        return BASE_FARE + (extraDistance * RATE_PER_KM);
    }

    // ---------------------------------------------------------------
    // Fare rule accessors — new (see class-level note). Same positive-
    // value validation style as the original readValidDistance().
    // ---------------------------------------------------------------
    public static double getBaseFare() { return BASE_FARE; }
    public static double getBaseDistanceKm() { return BASE_DISTANCE_KM; }
    public static double getRatePerKm() { return RATE_PER_KM; }

    public static void setFareRule(double baseFare, double baseDistanceKm, double ratePerKm) throws ServiceException {
        if (baseFare <= 0 || baseDistanceKm <= 0 || ratePerKm <= 0) {
            throw new ServiceException("All fare values must be positive numbers.");
        }
        BASE_FARE = baseFare;
        BASE_DISTANCE_KM = baseDistanceKm;
        RATE_PER_KM = ratePerKm;
        saveFareToFile();
    }

    // ---------------------------------------------------------------
    // 2. Search Route/Stop by Keyword — same linear scan as the
    //    original searchByKeyword(Scanner), returning matches instead
    //    of printing them.
    // ---------------------------------------------------------------
    public static List<KeywordMatch> searchByKeyword(String keyword) throws ServiceException {
        keyword = (keyword == null) ? "" : keyword.trim().toLowerCase();
        if (keyword.isEmpty()) {
            throw new ServiceException("Keyword cannot be empty.");
        }

        List<KeywordMatch> results = new ArrayList<>();

        for (String routeName : routeStops.keySet()) {
            if (routeName.toLowerCase().contains(keyword)) {
                results.add(new KeywordMatch("Route", routeName));
            }
        }

        for (Map.Entry<String, List<Stop>> entry : routeStops.entrySet()) {
            List<Stop> stops = entry.getValue();
            for (int i = 0; i < stops.size(); i++) {
                if (stops.get(i).getName().toLowerCase().contains(keyword)) {
                    results.add(new KeywordMatch("Stop",
                            stops.get(i).getName() + "  (on " + entry.getKey() + ", position " + (i + 1) + ")"));
                }
            }
        }

        return results;
    }

    // ---------------------------------------------------------------
    // Basic File Handling — same file format as the original
    // (ROUTE|name / STOP|name|distance), no database involved. Two
    // robustness fixes vs. the original:
    //   1. Writes go to a temp file first, then replace the real file
    //      only once the write fully succeeded — so the app closing
    //      or crashing mid-save can never leave a half-written,
    //      unreadable data file behind.
    //   2. A single malformed line is skipped with a warning instead
    //      of throwing an uncaught exception that would abort loading
    //      every other already-saved route/stop.
    // ---------------------------------------------------------------

    private static void saveRoutesToFile() {
        try {
            ensureDataDirectoryExists();
            Path tempFile = DATA_DIR.resolve("routes_data.txt.tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                for (Map.Entry<String, List<Stop>> entry : routeStops.entrySet()) {
                    writer.write("ROUTE|" + entry.getKey());
                    writer.newLine();
                    for (Stop s : entry.getValue()) {
                        writer.write("STOP|" + s.getName() + "|" + s.getDistanceFromPrevious());
                        writer.newLine();
                    }
                }
            }

            Files.move(tempFile, ROUTES_FILE, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            System.err.println("Warning: could not save route data to '" + ROUTES_FILE + "' (" + e.getMessage() + ").");
        }
    }

    private static void loadRoutesFromFile() {
        if (!Files.exists(ROUTES_FILE)) {
            return; // Nothing saved yet — keep the seed data.
        }

        Map<String, List<Stop>> loadedRoutes = new LinkedHashMap<>();
        String currentRoute = null;

        try (BufferedReader reader = Files.newBufferedReader(ROUTES_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("ROUTE|")) {
                    currentRoute = line.substring("ROUTE|".length());
                    loadedRoutes.put(currentRoute, new ArrayList<Stop>());
                } else if (line.startsWith("STOP|") && currentRoute != null) {
                    String[] parts = line.substring("STOP|".length()).split("\\|", -1);
                    if (parts.length == 2) {
                        try {
                            String stopName = parts[0];
                            double distance = Double.parseDouble(parts[1]);
                            loadedRoutes.get(currentRoute).add(new Stop(stopName, distance));
                        } catch (NumberFormatException badDistance) {
                            System.err.println("Warning: skipped an unreadable stop line: " + line);
                        }
                    }
                }
            }
            routeStops.clear();
            routeStops.putAll(loadedRoutes);
        } catch (IOException e) {
            System.err.println("Warning: could not read '" + ROUTES_FILE + "' (" + e.getMessage()
                    + "). Using default seed data instead.");
        }
    }

    // ---------------------------------------------------------------
    // Fare persistence — new. The original program never saved fare
    // data anywhere (it was a compile-time constant), so there was
    // nothing to "fix" here beyond adding it: setFareRule() now writes
    // fare_data.txt the same safe (temp-file-then-replace) way
    // saveRoutesToFile() does, and initialize() loads it back before
    // any screen is shown.
    // ---------------------------------------------------------------

    private static void saveFareToFile() {
        try {
            ensureDataDirectoryExists();
            Path tempFile = DATA_DIR.resolve("fare_data.txt.tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                writer.write("FARE|" + BASE_FARE + "|" + BASE_DISTANCE_KM + "|" + RATE_PER_KM);
                writer.newLine();
            }

            Files.move(tempFile, FARE_FILE, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            System.err.println("Warning: could not save fare data to '" + FARE_FILE + "' (" + e.getMessage() + ").");
        }
    }

    private static void loadFareFromFile() {
        if (!Files.exists(FARE_FILE)) {
            return; // Not saved yet — keep the built-in defaults.
        }

        try (BufferedReader reader = Files.newBufferedReader(FARE_FILE, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line != null && line.startsWith("FARE|")) {
                String[] parts = line.substring("FARE|".length()).split("\\|");
                if (parts.length == 3) {
                    BASE_FARE = Double.parseDouble(parts[0]);
                    BASE_DISTANCE_KM = Double.parseDouble(parts[1]);
                    RATE_PER_KM = Double.parseDouble(parts[2]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Warning: could not read '" + FARE_FILE + "' (" + e.getMessage()
                    + "). Using default fare rule instead.");
        }
    }

    // ---------------------------------------------------------------
    // Shared helper — same sequential search as the original containsStop().
    // ---------------------------------------------------------------
    private static boolean containsStop(List<Stop> stops, String stopName) {
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).getName().equalsIgnoreCase(stopName)) {
                return true;
            }
        }
        return false;
    }


    // ---------------------------------------------------------------
    // Edit a stop's distance from its previous stop (index-based).
    // ---------------------------------------------------------------
    public static void setStopDistance(String routeName, int index, double distance) throws ServiceException {
        List<Stop> stops = routeStops.get(routeName);
        if (stops == null) {
            throw new ServiceException("Route '" + routeName + "' no longer exists.");
        }
        if (index < 0 || index >= stops.size()) {
            throw new ServiceException("Invalid stop selection.");
        }
        if (index == 0) {
            throw new ServiceException("The first stop is the start of the route and has no distance.");
        }
        if (distance <= 0) {
            throw new ServiceException("Distance must be a positive number.");
        }
        stops.get(index).distanceFromPrevious = distance;
        saveRoutesToFile();
    }
}