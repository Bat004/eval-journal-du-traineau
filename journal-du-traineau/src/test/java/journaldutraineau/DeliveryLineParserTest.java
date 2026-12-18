package journaldutraineau;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.time.OffsetDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DeliveryLineParserTest {
    private final DeliveryLineParser parser = new DeliveryLineParser();

    @Test
    void parsesValidDeliveryAndPreservesLineNumberAndOffset() {
        DeliveryLineParser.ParsedDelivery parsed = assertInstanceOf(
                DeliveryLineParser.ParsedDelivery.class,
                parser.parse(42, "2026-12-24T23:30:00+01:00;SLD-0042-A;Dijon;12"));

        assertEquals(42, parsed.delivery().lineNumber());
        assertEquals(OffsetDateTime.parse("2026-12-24T23:30:00+01:00"), parsed.delivery().timestamp());
        assertEquals("SLD-0042-A", parsed.delivery().code());
        assertEquals("Dijon", parsed.delivery().city());
        assertEquals("12", parsed.delivery().gifts().toString());
    }

    @ParameterizedTest
    @MethodSource("invalidLines")
    void rejectsInvalidLinesWithTheFirstApplicableReason(String line, DeliveryLineParser.ErrorReason reason) {
        DeliveryLineParser.RejectedLine rejected = assertInstanceOf(
                DeliveryLineParser.RejectedLine.class,
                parser.parse(2, line));
        assertEquals(reason, rejected.reason());
    }

    private static Stream<Arguments> invalidLines() {
        return Stream.of(
                Arguments.of("a;b;c", DeliveryLineParser.ErrorReason.FORMAT),
                Arguments.of("bad;sld-0001-a;ville;0", DeliveryLineParser.ErrorReason.HORODATAGE),
                Arguments.of("2026-12-24T25:00:00Z;sld-0001-a;ville;0", DeliveryLineParser.ErrorReason.HORODATAGE),
                Arguments.of("2026-02-30T10:00:00Z;sld-0001-a;ville;0", DeliveryLineParser.ErrorReason.HORODATAGE),
                Arguments.of("2026-12-24T10:00:00;sld-0001-a;ville;0", DeliveryLineParser.ErrorReason.HORODATAGE),
                Arguments.of("2026-12-24T10:00:00+01:00;sld-0001-a;ville;0", DeliveryLineParser.ErrorReason.CODE),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-001-A;ville;0", DeliveryLineParser.ErrorReason.CODE),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-a;ville;0", DeliveryLineParser.ErrorReason.CODE),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-A;ville;", DeliveryLineParser.ErrorReason.CADEAUX),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-A;ville;0", DeliveryLineParser.ErrorReason.CADEAUX),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-A;ville;-2", DeliveryLineParser.ErrorReason.CADEAUX),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-A;ville;3.5", DeliveryLineParser.ErrorReason.CADEAUX),
                Arguments.of("2026-12-24T10:00:00+01:00;SLD-0001-A;ville;1e2", DeliveryLineParser.ErrorReason.CADEAUX));
    }
}
