package journaldutraineau;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ReportFormatterTest {
    @Test
    void formatsExampleReportWithExpectedSectionsAndUtcTimes() {
        DeliveryFileReader.ReadSuccess input = (DeliveryFileReader.ReadSuccess)
                new DeliveryFileReader(new DeliveryLineParser()).read(Path.of("livraisons-exemple.csv"));
        NightReportCalculator.NightReport report = new NightReportCalculator().calculate(input);

        String formatted = new ReportFormatter().format(report);

        assertTrue(formatted.contains("Livraisons de la nuit : 7"));
        assertTrue(formatted.contains("Total cadeaux : 74"));
        assertTrue(formatted.contains("Hors fenêtre : 1 en avance, 2 en retard"));
        assertTrue(formatted.contains("Erreurs : 5"));
        assertTrue(formatted.contains("2026-12-24T18:30:00Z"));
        assertTrue(formatted.contains("Top villes :"));
    }
}
