package io.github.hl7express.message;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.SortedSet;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SparseTraversalTest {

    @Test
    void testFieldNumbers() {
        HL7Segment segment = HL7Segment.deserialize("PID|1||123~~456||DOWNEY^ROBERT^JOHN^JR");

        assertIterableEquals(List.of(1, 3, 5), segment.getFieldNumbers());
    }

    @Test
    void testComponentNumbers() {
        HL7Field field = HL7Field.deserialize("^ROBERT^^JR");

        assertIterableEquals(List.of(2, 4), field.getComponentNumbers());
    }

    @Test
    void testFieldNumbersAreLiveAndUnmodifiable() {
        HL7Segment segment = new HL7Segment("PID");
        SortedSet<Integer> numbers = segment.getFieldNumbers();
        assertTrue(numbers.isEmpty());

        segment.setField(5, HL7Field.deserialize("DOWNEY"));
        segment.setField(1, HL7Field.deserialize("1"));

        assertIterableEquals(List.of(1, 5), numbers);
        assertThrows(UnsupportedOperationException.class, () -> numbers.remove(1));
    }

    @Test
    void testComponentNumbersAreLiveAndUnmodifiable() {
        HL7Field field = new HL7Field();
        SortedSet<Integer> numbers = field.getComponentNumbers();
        assertTrue(numbers.isEmpty());

        field.set(3, "JOHN");
        field.set(1, "DOWNEY");

        assertIterableEquals(List.of(1, 3), numbers);
        assertThrows(UnsupportedOperationException.class, () -> numbers.remove(1));
    }
}
