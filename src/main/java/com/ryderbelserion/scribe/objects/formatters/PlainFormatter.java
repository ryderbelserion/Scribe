/*
* Copyright (c) 2026 Ryder Belserion
* SPDX-License-Identifier: MIT
*/
package com.ryderbelserion.scribe.objects.formatters;

import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.regex.Pattern;

/**
 * Extends {@link Formatter} and strips ansi colors when logging to file.
 *
 * @author ryderbelserion
 */
public class PlainFormatter extends Formatter {

    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;\\d]*m");

    private final Formatter delegate;

    /**
     * Builds a formatter.
     *
     * @param delegate the delegate formatter
     */
    public PlainFormatter(final Formatter delegate) {
        this.delegate = delegate;
    }

    /**
     * Formats the message and strips the ANSI colors when logging to file.
     *
     * @param record the log record to be formatted.
     * @return the stripped log record string
     */
    @Override
    public String format(final LogRecord record) {
        return ANSI_PATTERN.matcher(this.delegate.format(record)).replaceAll("");
    }
}