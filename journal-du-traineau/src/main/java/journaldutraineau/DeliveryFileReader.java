package journaldutraineau;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DeliveryFileReader {
    public sealed interface ReadResult permits ReadSuccess, ReadFailure {
    }

    public record ReadSuccess(List<DeliveryLineParser.Delivery> deliveries,
                              List<LineError> errors) implements ReadResult {
        public ReadSuccess {
            deliveries = List.copyOf(deliveries);
            errors = List.copyOf(errors);
        }
    }

    public record ReadFailure(ReadError reason) implements ReadResult {
    }

    public enum ReadError {
        IO_ERROR,
        ACCESS_DENIED
    }

    public record LineError(int lineNumber, DeliveryLineParser.ErrorReason reason) {
    }

    private final DeliveryLineParser parser;

    public DeliveryFileReader(DeliveryLineParser parser) {
        this.parser = parser;
    }

    public ReadResult read(Path path) {
        List<DeliveryLineParser.Delivery> deliveries = new ArrayList<>();
        List<LineError> errors = new ArrayList<>();
        int lineNumber = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 || line.isBlank()) {
                    continue;
                }
                DeliveryLineParser.ParseResult result = parser.parse(lineNumber, line);
                if (result instanceof DeliveryLineParser.ParsedDelivery parsed) {
                    deliveries.add(parsed.delivery());
                } else if (result instanceof DeliveryLineParser.RejectedLine rejected) {
                    errors.add(new LineError(lineNumber, rejected.reason()));
                }
            }
            return new ReadSuccess(deliveries, errors);
        } catch (AccessDeniedException | SecurityException exception) {
            return new ReadFailure(ReadError.ACCESS_DENIED);
        } catch (IOException exception) {
            return new ReadFailure(ReadError.IO_ERROR);
        }
    }
}
