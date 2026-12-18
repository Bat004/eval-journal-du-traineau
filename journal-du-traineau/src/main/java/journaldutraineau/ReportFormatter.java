package journaldutraineau;

import java.util.List;
import java.util.stream.Collectors;

public final class ReportFormatter {
    public String format(NightReportCalculator.NightReport report) {
        return String.join("\n",
                formatNightDeliveries(report),
                formatCities(report.topCities()),
                "Total cadeaux : " + report.totalGifts(),
                formatOutsideWindow(report.outsideWindow()),
                formatErrors(report.errors()));
    }

    private String formatNightDeliveries(NightReportCalculator.NightReport report) {
        return "Livraisons de la nuit : " + report.deliveryCount() + "\n"
                + "  5 premières :\n"
                + formatDeliveryList(report.firstFiveChronologically()) + "\n"
                + "  5 dernières :\n"
                + formatDeliveryList(report.lastFiveChronologically());
    }

    private String formatDeliveryList(List<DeliveryLineParser.Delivery> deliveries) {
        if (deliveries.isEmpty()) {
            return "    (aucune)";
        }
        return deliveries.stream()
                .map(delivery -> "    ligne " + delivery.lineNumber()
                        + " | " + delivery.timestamp().toInstant()
                        + " | " + delivery.code()
                        + " | " + delivery.city()
                        + " | " + delivery.gifts() + " cadeaux")
                .collect(Collectors.joining("\n"));
    }

    private String formatCities(List<NightReportCalculator.CityTotal> cities) {
        String rows = cities.isEmpty()
                ? "  (aucune)"
                : cities.stream()
                        .map(city -> "  " + city.city() + " : " + city.gifts())
                        .collect(Collectors.joining("\n"));
        return "Top villes :\n" + rows;
    }

    private String formatOutsideWindow(NightReportCalculator.OutsideSummary outside) {
        String rows = outside.firstFive().isEmpty()
                ? "  (aucune)"
                : outside.firstFive().stream()
                        .map(delivery -> "  ligne " + delivery.lineNumber()
                                + " | " + delivery.city()
                                + " | " + delivery.side().name().toLowerCase())
                        .collect(Collectors.joining("\n"));
        return "Hors fenêtre : " + outside.earlyCount() + " en avance, "
                + outside.lateCount() + " en retard\n" + rows;
    }

    private String formatErrors(NightReportCalculator.ErrorSummary errors) {
        String counts = errors.counts().stream()
                .map(count -> "  " + count.reason().name().toLowerCase() + " : " + count.count())
                .collect(Collectors.joining("\n"));
        String rows = errors.firstFive().isEmpty()
                ? "  (aucune)"
                : errors.firstFive().stream()
                        .map(error -> "  ligne " + error.lineNumber()
                                + " | " + error.reason().name().toLowerCase())
                        .collect(Collectors.joining("\n"));
        return "Erreurs : " + errors.total() + "\n" + counts + "\n  5 premières :\n" + rows;
    }
}
