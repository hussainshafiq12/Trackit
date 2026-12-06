package com.trackit.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DataPersistenceException Unit Tests")
class DataPersistenceExceptionTest {

    @Test
    @DisplayName("Should preserve message and optional cause and extend TrackitException")
    void testExceptionConstructorsAndHierarchy() {
        DataPersistenceException msgOnly = new DataPersistenceException("Disk write error");
        assertEquals("Disk write error", msgOnly.getMessage());
        assertNull(msgOnly.getCause());
        assertTrue(msgOnly instanceof TrackitException);

        IOException rootCause = new IOException("Permission denied");
        DataPersistenceException withCause = new DataPersistenceException("Failed to serialize", rootCause);
        assertEquals("Failed to serialize", withCause.getMessage());
        assertSame(rootCause, withCause.getCause());
    }
}
