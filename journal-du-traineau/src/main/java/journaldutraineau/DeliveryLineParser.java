package journaldutraineau;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.regex.Pattern;

public final class DeliveryLineParser {
    private static final Pattern TIMESTAMP_FORMAT = Pattern.compile(
            "[0-9]{4}-[0-9]{2}-[0-9]{2}T(?:[01][0-9]|2[0-3]):[0-5][0-9]:[0-5][0-9](?:Z|[+-][0-9]{2}:[0-9]{2})");
    private static final Pattern SLED_CODE_FORMAT = Pattern.compile("SLD-[0-9]{4}-[A-Z]");
    private static final Pattern POSITIVE_INTEGER_FORMAT = Pattern.compile("[0-9]+");


    public sealed interface ParseResult permits ParsedDelivery, RejectedLine {
    }

    public record ParsedDelivery(Delivery delivery) implements ParseResult {
    }

    public record RejectedLine(ErrorReason reason) implements ParseResult {
    }

    public enum ErrorReason {
        FORMAT,
        HORODATAGE,
        CODE,
        CADEAUX
    }

    public record Delivery(
            int lineNumber,
            OffsetDateTime timestamp,
            String code,
            String city,
            BigInteger gifts) {
    }


    public ParseResult parse(int lineNumber, String line) {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            return new RejectedLine(ErrorReason.FORMAT);
        }

        Optional<OffsetDateTime> parsedTimestamp = parseTimestamp(fields[0]);
        if (parsedTimestamp.isEmpty()) {
            return new RejectedLine(ErrorReason.HORODATAGE);
        }
        OffsetDateTime timestamp = parsedTimestamp.orElseThrow();
        if (!SLED_CODE_FORMAT.matcher(fields[1]).matches()) {
            return new RejectedLine(ErrorReason.CODE);
        }
        if (!POSITIVE_INTEGER_FORMAT.matcher(fields[3]).matches()) {
            return new RejectedLine(ErrorReason.CADEAUX);
        }

        BigInteger gifts = new BigInteger(fields[3]);
        if (gifts.signum() <= 0) {
            return new RejectedLine(ErrorReason.CADEAUX);
        }

        return new ParsedDelivery(new Delivery(lineNumber, timestamp, fields[1], fields[2], gifts));
    }

    private Optional<OffsetDateTime> parseTimestamp(String value) {
        if (!TIMESTAMP_FORMAT.matcher(value).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OffsetDateTime.parse(value));
        } catch (DateTimeParseException exception) {
            return Optional.empty();
        }
    }
}
