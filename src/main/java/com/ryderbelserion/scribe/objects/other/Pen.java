/*
* Copyright (c) 2026 Ryder Belserion
* SPDX-License-Identifier: MIT
*/
package com.ryderbelserion.scribe.objects.other;

/**
 * Stores all information related the formats for console/file
 *
 * @author ryderbelserion
 */
public class Pen {

    /**
     * Ease of use method to create an instance of {@link Pen}
     *
     * @return {@link Pen}
     */
    public static Pen of() {
        return new Pen();
    }

    private String consoleFormat = "[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{reset}{separator}";
    private String fileFormat = "";

    /**
     * Sets the format for when logging to console.
     *
     * @param format the format to log to console
     * @return {@link Pen}
     */
    public Pen withConsole(final String format) {
        this.consoleFormat = format;

        return this;
    }

    /**
     * Sets the format for when logging to file.
     *
     * @param format the format to log to file
     * @return {@link Pen}
     */
    public Pen withFile(final String format) {
        this.fileFormat = format;

        return this;
    }

    /**
     * Gets the console format.
     *
     * @return the console format
     */
    public String getConsoleFormat() {
        return this.consoleFormat;
    }

    /**
     * Gets the file format, and if the variable is blank. we will default to console format.
     *
     * @return the file format, or console format if blank
     */
    public String getFileFormat() {
        if (this.fileFormat.isBlank()) {
            return this.consoleFormat;
        }

        return this.fileFormat;
    }
}