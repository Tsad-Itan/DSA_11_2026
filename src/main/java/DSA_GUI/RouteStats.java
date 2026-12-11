package DSA_GUI;

import java.util.ArrayList;
import java.util.List;

/** Read-only helpers shared by the dashboards and the reports screen. */
public final class RouteStats {
    private RouteStats() { }

    /** Length of a whole route in km (0 when it has fewer than two stops). */
    public static double routeLength(List<RouteService.Stop> stops) {
        if (stops == null || stops.size() < 2) {
            return 0;
        }
        return RouteService.calculateDistance(stops, 0, stops.size() - 1);
    }

    /** One display line per route: name, stop count, length. */
    public static List<String> describeRoutes() {
        List<String> rows = new ArrayList<>();
        for (String name : RouteService.getRouteNames()) {
            List<RouteService.Stop> stops = RouteService.getStops(name);
            int n = stops == null ? 0 : stops.size();
            if (n < 2) {
                rows.add(name + "  \u00B7  " + n + (n == 1 ? " stop" : " stops"));
            } else {
                rows.add(String.format("%s  \u00B7  %d stops  \u00B7  %.2f km", name, n, routeLength(stops)));
            }
        }
        return rows;
    }
}
