package journaldutraineau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DeliveryFileReaderTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void skipsHeaderAndBlankRowsAndRetainsPhysicalLineNumbers() throws IOException {
        Path file = temporaryDirectory.resolve("deliveries.csv");
        Files.writeString(file,
                "horodatage;code;ville;cadeaux\n"
                        + "2026-12-24T18:00:00Z;SLD-0001-A;Paris;2\n"
                        + "\n"
                        + "bad;SLD-0002-B;Lyon;3\n");

        DeliveryFileReader.ReadSuccess result = assertInstanceOf(
                DeliveryFileReader.ReadSuccess.class,
                new DeliveryFileReader(new DeliveryLineParser()).read(file));

        assertEquals(1, result.deliveries().size());
        assertEquals(2, result.deliveries().get(0).lineNumber());
        assertEquals(1, result.errors().size());
        assertEquals(4, result.errors().get(0).lineNumber());
        assertEquals(DeliveryLineParser.ErrorReason.HORODATAGE, result.errors().get(0).reason());
    }

    @Test
    void returnsFailureWhenFileDoesNotExist() {
        Path missing = temporaryDirectory.resolve("missing.csv");

        DeliveryFileReader.ReadFailure result = assertInstanceOf(
                DeliveryFileReader.ReadFailure.class,
                new DeliveryFileReader(new DeliveryLineParser()).read(missing));

        assertEquals(DeliveryFileReader.ReadError.IO_ERROR, result.reason());
    }
}
