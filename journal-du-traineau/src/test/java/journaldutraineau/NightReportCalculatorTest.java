package journaldutraineau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigInteger;
import java.util.List;
import org.junit.jupiter.api.Test;

class NightReportCalculatorTest {
    private final NightReportCalculator calculator = new NightReportCalculator();

    @Test
    void calculatesExampleTotalsWindowSidesRankingAndErrorCounts() {
        DeliveryFileReader.ReadSuccess input = assertInstanceOf(
                DeliveryFileReader.ReadSuccess.class,
                new DeliveryFileReader(new DeliveryLineParser())
                        .read(java.nio.file.Path.of("livraisons-exemple.csv")));

        NightReportCalculator.NightReport report = calculator.calculate(input);

        assertEquals(7, report.deliveryCount());
        assertEquals(BigInteger.valueOf(74), report.totalGifts());
        assertEquals(1, report.outsideWindow().earlyCount());
        assertEquals(2, report.outsideWindow().lateCount());
        assertEquals(5, report.errors().total());
        assertEquals(5, report.firstFiveChronologically().size());
        assertEquals(5, report.lastFiveChronologically().size());
        assertEquals("Paris", report.topCities().get(0).city());
        assertEquals(BigInteger.valueOf(20), report.topCities().get(0).gifts());
    }

    @Test
    void includesStartButExcludesEndOfWindowAndKeepsFileOrderOnTies() {
        DeliveryLineParser.Delivery atStart = delivery(2, "2026-12-24T18:00:00Z", "SLD-0001-A", "Zulu", 1);
        DeliveryLineParser.Delivery tiedLaterInFile = delivery(4, "2026-12-24T18:30:00Z", "SLD-0002-B", "Beta", 2);
        DeliveryLineParser.Delivery tiedEarlierInFile = delivery(3, "2026-12-24T18:30:00Z", "SLD-0003-C", "Alpha", 3);
        DeliveryLineParser.Delivery atEnd = delivery(5, "2026-12-25T06:00:00Z", "SLD-0004-D", "Edge", 4);
        DeliveryFileReader.ReadSuccess input = new DeliveryFileReader.ReadSuccess(
                List.of(atEnd, tiedLaterInFile, atStart, tiedEarlierInFile), List.of());

        NightReportCalculator.NightReport report = calculator.calculate(input);

        assertEquals(3, report.deliveryCount());
        assertEquals(List.of(2, 3, 4), report.firstFiveChronologically().stream()
                .map(DeliveryLineParser.Delivery::lineNumber).toList());
        assertEquals(1, report.outsideWindow().lateCount());
        assertEquals(0, report.outsideWindow().earlyCount());
    }

    private DeliveryLineParser.Delivery delivery(
            int lineNumber, String timestamp, String code, String city, long gifts) {
        return new DeliveryLineParser.Delivery(
                lineNumber,
                java.time.OffsetDateTime.parse(timestamp),
                code,
                city,
                BigInteger.valueOf(gifts));
    }
}
