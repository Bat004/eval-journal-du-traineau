package journaldutraineau;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class CsvReaderTest {
    @Test
    void canBeInstantiated() {
        assertNotNull(new CsvReader());
    }
}
