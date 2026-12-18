package journaldutraineau;

import java.math.BigInteger;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class NightReportCalculator {
    private static final Instant WINDOW_START = Instant.parse("2026-12-24T18:00:00Z");
    private static final Instant WINDOW_END = Instant.parse("2026-12-25T06:00:00Z");
    private static final int PREVIEW_SIZE = 5;

    public enum WindowSide {
        AVANCE,
        RETARD
    }

    public record CityTotal(String city, BigInteger gifts) {
    }

    public record OutsideDelivery(int lineNumber, String city, WindowSide side) {
    }

    public record ErrorCount(DeliveryLineParser.ErrorReason reason, long count) {
    }

    public record ErrorSummary(List<ErrorCount> counts, long total, List<DeliveryFileReader.LineError> firstFive) {
        public ErrorSummary {
            counts = List.copyOf(counts);
            firstFive = List.copyOf(firstFive);
        }
    }

    public record OutsideSummary(long earlyCount, long lateCount, List<OutsideDelivery> firstFive) {
        public OutsideSummary {
            firstFive = List.copyOf(firstFive);
        }
    }

    public record NightReport(
            int deliveryCount,
            List<DeliveryLineParser.Delivery> firstFiveChronologically,
            List<DeliveryLineParser.Delivery> lastFiveChronologically,
            List<CityTotal> topCities,
            BigInteger totalGifts,
            OutsideSummary outsideWindow,
            ErrorSummary errors) {
        public NightReport {
            firstFiveChronologically = List.copyOf(firstFiveChronologically);
            lastFiveChronologically = List.copyOf(lastFiveChronologically);
            topCities = List.copyOf(topCities);
        }
    }

    public NightReport calculate(DeliveryFileReader.ReadSuccess input) {
        List<DeliveryLineParser.Delivery> inWindow = input.deliveries().stream()
                .filter(delivery -> isInWindow(delivery.timestamp().toInstant()))
                .toList();

        List<DeliveryLineParser.Delivery> chronological = inWindow.stream()
                .sorted(Comparator.comparing((DeliveryLineParser.Delivery delivery) -> delivery.timestamp().toInstant())
                        .thenComparingInt(DeliveryLineParser.Delivery::lineNumber))
                .toList();

        BigInteger totalGifts = inWindow.stream()
                .map(DeliveryLineParser.Delivery::gifts)
                .reduce(BigInteger.ZERO, BigInteger::add);

        List<CityTotal> cityTotals = inWindow.stream()
                .collect(Collectors.groupingBy(
                        DeliveryLineParser.Delivery::city,
                        TreeMap::new,
                        Collectors.reducing(BigInteger.ZERO, DeliveryLineParser.Delivery::gifts, BigInteger::add)))
                .entrySet().stream()
                .map(entry -> new CityTotal(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CityTotal::gifts).reversed().thenComparing(CityTotal::city))
                .limit(10)
                .toList();

        List<OutsideDelivery> outside = input.deliveries().stream()
                .filter(delivery -> !isInWindow(delivery.timestamp().toInstant()))
                .sorted(Comparator.comparingInt(DeliveryLineParser.Delivery::lineNumber))
                .map(delivery -> new OutsideDelivery(
                        delivery.lineNumber(),
                        delivery.city(),
                        delivery.timestamp().toInstant().isBefore(WINDOW_START) ? WindowSide.AVANCE : WindowSide.RETARD))
                .toList();

        long earlyCount = outside.stream().filter(delivery -> delivery.side() == WindowSide.AVANCE).count();
        long lateCount = outside.stream().filter(delivery -> delivery.side() == WindowSide.RETARD).count();

        List<ErrorCount> errorCounts = List.of(DeliveryLineParser.ErrorReason.values()).stream()
                .map(reason -> new ErrorCount(reason, input.errors().stream().filter(error -> error.reason() == reason).count()))
                .toList();
        long totalErrors = input.errors().size();

        return new NightReport(
                chronological.size(),
                firstFive(chronological),
                lastFive(chronological),
                cityTotals,
                totalGifts,
                new OutsideSummary(earlyCount, lateCount, firstFive(outside)),
                new ErrorSummary(errorCounts, totalErrors, firstFive(input.errors())));
    }

    private boolean isInWindow(Instant instant) {
        return !instant.isBefore(WINDOW_START) && instant.isBefore(WINDOW_END);
    }

    private <T> List<T> firstFive(List<T> values) {
        return List.copyOf(values.subList(0, Math.min(PREVIEW_SIZE, values.size())));
    }

    private <T> List<T> lastFive(List<T> values) {
        return List.copyOf(values.subList(Math.max(0, values.size() - PREVIEW_SIZE), values.size()));
    }
}
