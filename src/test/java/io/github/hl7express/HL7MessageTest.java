package io.github.hl7express;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HL7MessageTest {

    static Stream<Path> messages() throws IOException {
        return Files.list(Path.of("src/test/resources/messages"))
                .filter(Files::isRegularFile) // excludes directories
                .filter(path -> path.toString().endsWith(".hl7"))
                .sorted();
    }

    @ParameterizedTest
    @MethodSource("messages")
    void testRoundTrip(Path path) throws IOException {
        // Test resources use LF. HL7 uses CR as the segment terminator.
        String input = Files.readString(path).replace('\n', '\r');

        HL7Message message = HL7Message.deserialize(input);
        String output = message.serialize();

        assertEquals(input, output);
    }
}
