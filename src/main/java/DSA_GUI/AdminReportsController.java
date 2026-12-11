package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reports and analytics: summary numbers, two bar charts and a fare table. */
public class AdminReportsController {

    @FXML private Label lblRoutes;
    @FXML private Label lblStops;
    @FXML private Label lblLongest;
    @FXML private Label lblAverage;
    @FXML private BarChart<String, Number> chartStops;
    @FXML private BarChart<String, Number> chartDistance;
    @FXML private ListView<String> lstFareTable;

    @FXML
    private void initialize() {
        List<String> names = RouteService.getRouteNames();
        XYChart.Series<String, Number> stopSeries = new XYChart.Series<>();
        XYChart.Series<String, Number> distSeries = new XYChart.Series<>();
        Set<String> used = new HashSet<>();

        String longestName = "-";
        double longest = 0;
        for (String name : names) {
            List<RouteService.Stop> stops = RouteService.getStops(name);
            int n = stops == null ? 0 : stops.size();
            double km = RouteStats.routeLength(stops);
            String label = shortName(name, used);
            stopSeries.getData().add(new XYChart.Data<>(label, n));
            distSeries.getData().add(new XYChart.Data<>(label, km));
            if (km > longest) {
                longest = km;
                longestName = label;
            }
        }
        chartStops.getData().setAll(stopSeries);
        chartDistance.getData().setAll(distSeries);

        int routes = RouteService.getRouteCount();
        int stops = RouteService.getTotalStopCount();
        lblRoutes.setText(String.valueOf(routes));
        lblStops.setText(String.valueOf(stops));
        lblLongest.setText(longest > 0 ? String.format("%.1f km", longest) : "-");
        lblAverage.setText(routes == 0 ? "-" : String.format("%.1f", (double) stops / routes));

        double[] sample = {2, 4, 6, 8, 10, 15, 20, 30};
        for (double d : sample) {
            lstFareTable.getItems().add(String.format("%5.0f km   \u2192   PHP %.2f", d, RouteService.calculateFare(d)));
        }
        if (longest > 0) {
            lstFareTable.getItems().add(String.format("Longest route (%s)   \u2192   PHP %.2f",
                    longestName, RouteService.calculateFare(longest)));
        }
    }

    private String shortName(String full, Set<String> used) {
        int colon = full.indexOf(':');
        String s = colon > 0 ? full.substring(0, colon).trim() : full;
        if (!used.add(s)) {
            s = full;
            used.add(s);
        }
        return s;
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
        } catch (IOException ignored) {
        }
    }
}
