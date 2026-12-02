package library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import library.exception.InvalidInputException;

class SequentialIdGeneratorTest {

    @Test
    void nextId_returnsIncreasingIdsWithPrefix() {
        IdGenerator generator = new SequentialIdGenerator("L");
        assertEquals("L1", generator.nextId());
        assertEquals("L2", generator.nextId());
    }

    @Test
    void constructor_blankPrefix_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new SequentialIdGenerator(""));
    }
}
