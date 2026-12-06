package com.trackit.controller.report;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Shared UTF-8 file persistence utility for all ReportGenerator implementations.
 * Eliminates duplicated try-with-resources file-writing boilerplate and System.err calls.
 */
public final class ReportFileHelper {

    private ReportFileHelper() {
        // Utility class
    }

    /**
     * Writes generated report content to disk using UTF-8 encoding and structured Logger warnings.
     *
     * @param filepath    Destination path
     * @param content     Report body text
     * @param logger      Caller logger
     * @param reportLabel Descriptive label for error logs
     * @return true if saved cleanly, false if path is invalid or I/O fails
     */
    public static boolean writeUtf8File(String filepath, String content, Logger logger, String reportLabel) {
        if (filepath == null || filepath.trim().isEmpty()) {
            if (logger != null) {
                logger.log(Level.WARNING, "Cannot save {0}: filepath is null or empty.", reportLabel);
            }
            return false;
        }
        String safeContent = content != null ? content : "";
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filepath), StandardCharsets.UTF_8))) {
            writer.write(safeContent);
            return true;
        } catch (IOException e) {
            if (logger != null) {
                logger.log(Level.WARNING, "Error saving " + reportLabel + " to " + filepath + ": " + e.getMessage(), e);
            }
            return false;
        }
    }
}
