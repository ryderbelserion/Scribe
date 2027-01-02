/*
* Copyright (c) 2026 Ryder Belserion
* SPDX-License-Identifier: MIT
*/
package com.ryderbelserion.scribe.objects;

import com.ryderbelserion.scribe.objects.formatters.PlainFormatter;
import com.ryderbelserion.scribe.objects.formatters.ScribeFormatter;
import com.ryderbelserion.scribe.objects.other.Note;
import com.ryderbelserion.scribe.objects.other.Pen;
import org.jspecify.annotations.Nullable;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Extends {@link Logger} by adding child loggers, custom formatting, and automatic file rollover.
 *
 * @author ryderbelserion
 */
public class ScribeLogger extends Logger {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());
    private final Map<String, ScribeLogger> children = new HashMap<>();
    private final String prefix;
    private final Pen pen;

    /**
     * Constructs a custom {@link ScribeLogger} instance.
     *
     * @param name   the name of the logger
     * @param prefix the prefix prepended to log messages
     */
    public ScribeLogger(final String name, final String prefix, final Pen pen) {
        super(name, null);

        for (final Handler handler : getHandlers()) { // remove all handlers.
            removeHandler(handler);
        }

        setUseParentHandlers(false);
        setLevel(Level.ALL);

        final ScribeFormatter formatter = new ScribeFormatter(this.prefix = prefix, pen.getConsoleFormat(), getName());

        final ConsoleHandler handler = new ConsoleHandler() {{
            setOutputStream(System.out);
        }};

        handler.setFormatter(formatter);
        handler.setLevel(Level.ALL);

        addHandler(handler);

        this.pen = pen;
    }

    /**
     * Logs an informational message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void info(final Note note, final Throwable throwable, final Object... args) {
        if (!isLoggable(Level.INFO)) return;

        log(record(Level.INFO, note, throwable, args));
    }

    /**
     * Logs a warning message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void warn(final Note note, final Throwable throwable, final Object... args) {
        if (!isLoggable(Level.WARNING)) return;

        log(record(Level.WARNING, note, throwable, args));
    }

    /**
     * Logs a severe error message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void error(final Note note, final Throwable throwable, final Object... args) {
        if (!isLoggable(Level.SEVERE)) return;

        log(record(Level.SEVERE, note, throwable, args));
    }

    /**
     * Logs an informational message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void info(final String note, final Throwable throwable, final Object... args) {
        info(Note.of(note), throwable, args);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void info(final Note note, final Object... args) {
        info(note, null, args);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void info(final String note, final Object... args) {
        info(Note.of(note), args);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void info(final Note note, final Throwable throwable) {
        info(note, throwable, (Object[]) null);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void info(final String note, final Throwable throwable) {
        info(Note.of(note), throwable, (Object[]) null);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     */
    public void info(final Note note) {
        info(note, (Object[]) null);
    }

    /**
     * Logs an informational message.
     *
     * @param note the log message
     */
    public void info(final String note) {
        info(Note.of(note), (Object[]) null);
    }

    /**
     * Logs a warning message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void warn(final String note, final Throwable throwable, final Object... args) {
        warn(Note.of(note), throwable, args);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void warn(final Note note, final Object... args) {
        warn(note, null, args);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void warn(final String note, final Object... args) {
        warn(Note.of(note), args);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void warn(final Note note, final Throwable throwable) {
        warn(note, throwable, (Object[]) null);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void warn(final String note, final Throwable throwable) {
        warn(Note.of(note), throwable, (Object[]) null);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     */
    public void warn(final Note note) {
        warn(note, (Object[]) null);
    }

    /**
     * Logs a warning message.
     *
     * @param note the log message
     */
    public void warn(final String note) {
        warn(Note.of(note), (Object[]) null);
    }

    /**
     * Logs a severe error message with an associated throwable.
     *
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     */
    public void error(final String note, final Throwable throwable, final Object... args) {
        error(Note.of(note), throwable, args);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void error(final Note note, final Object... args) {
        error(note, null, args);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     * @param args optional arguments used to format the message
     */
    public void error(final String note, final Object... args) {
        error(Note.of(note), args);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void error(final Note note, final Throwable throwable) {
        error(note, throwable, (Object[]) null);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     * @param throwable the associated exception or error, or {@code null} if none
     */
    public void error(final String note, final Throwable throwable) {
        error(Note.of(note), throwable, (Object[]) null);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     */
    public void error(final Note note) {
        error(note, (Object[]) null);
    }

    /**
     * Logs a severe error message.
     *
     * @param note the log message
     */
    public void error(final String note) {
        error(Note.of(note), (Object[]) null);
    }

    /**
     * Configures file logging with automatic rollover when the log file exceeds the size limit.
     *
     * @param disk    the path to the log file
     * @param ceiling the maximum file size in bytes before rolling over
     * @param append  {@code true} to append to an existing file, {@code false} to overwrite
     * @return this {@link ScribeLogger} instance for chaining
     */
    public ScribeLogger withFileHandler(final Path disk, final long ceiling, final boolean append) {
        return withFileHandler(disk, ceiling, append, false);
    }

    /**
     * Configures file logging with automatic rollover based on file size or a forced flag.
     *
     * @param disk       the path to the log file
     * @param ceiling    the maximum file size in bytes before rolling over
     * @param append     {@code true} to append to an existing file, {@code false} to overwrite
     * @param isRollover {@code true} to force immediate rollover into a compressed archive
     * @return this {@link ScribeLogger} instance for chaining
     */
    public ScribeLogger withFileHandler(final Path disk, final long ceiling, final boolean append, final boolean isRollover) {
        final Path parent = disk.getParent();

        if (!Files.exists(parent)) {
            try {
                Files.createDirectories(parent);
            } catch (final IOException exception) {
                exception.printStackTrace();
            }
        }

        if (Files.exists(disk)) { // only run if file exists.
            try {
                final double bytes = Files.size(disk) / 1024.0;
                final double size = ceiling / 1024.0;

                if (isRollover || bytes >= 0 && bytes >= size) { // only zip if isRollover is true, or if the second conditions match.
                    int count = 1;

                    try (final DirectoryStream<Path> stream = Files.newDirectoryStream(parent, "*.log.gz")) {
                        for (final Path ignored : stream) {
                            count++;
                        }
                    }

                    final String time = formatter.format(Instant.now());
                    final Path zip = parent.resolve("%s-%s.log.gz".formatted(time, count));

                    try (final ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(zip))) {
                        output.setLevel(Deflater.BEST_SPEED);

                        final ZipEntry entry = new ZipEntry(disk.getFileName().toString());

                        output.putNextEntry(entry);

                        Files.copy(disk, output);

                        output.closeEntry();
                    } catch (final Exception exception) {
                        exception.printStackTrace();
                    }

                    Files.deleteIfExists(disk);
                }
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }

        try {
            final FileHandler fileHandler = new FileHandler(disk.toAbsolutePath().toString(), append);

            fileHandler.setFormatter(new PlainFormatter(new ScribeFormatter(this.prefix, this.pen.getFileFormat(), getName())));

            addHandler(fileHandler);
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return this;
    }

    /**
     * Closes all attached handlers and removes all registered child loggers.
     *
     * @return this {@link ScribeLogger} instance for chaining
     */
    public ScribeLogger close() {
        for (final Handler handler : getHandlers()) {
            handler.close();
        }

        purgeChildren();

        return this;
    }

    /**
     * Registers a child logger under the given name if not already present.
     *
     * @param value  the unique name of the child logger
     * @param logger the {@link ScribeLogger} instance to register
     */
    public void addChild(final String value, final ScribeLogger logger) {
        this.children.putIfAbsent(value, logger);
    }

    /**
     * Unregisters a child logger by name.
     *
     * @param value the name of the child logger to remove
     */
    public void removeChild(final String value) {
        this.children.remove(value);
    }

    /**
     * Retrieves a registered child logger by name.
     *
     * @param value the name of the child logger
     * @return the matching {@link ScribeLogger}, or {@code null} if not found
     */
    public ScribeLogger getChild(final String value) {
        return this.children.get(value);
    }

    /**
     * Removes all registered child loggers.
     */
    public void purgeChildren() {
        this.children.clear();
    }

    /**
     * Fetches the logger prefix.
     *
     * @return the logger prefix
     */
    public String getPrefix() {
        return this.prefix;
    }

    /**
     * Creates a custom log record.
     *
     * @param level     the logging level
     * @param note      the log message
     * @param throwable the associated exception or error, or {@code null} if none
     * @param args      optional arguments used to format the message
     * @return a newly created {@link LogRecord}
     */
    private LogRecord record(final Level level, final Note note, @Nullable final Throwable throwable, final Object... args) {
        final LogRecord record = new LogRecord(level, note.getNote());

        record.setSourceClassName("");
        record.setSourceMethodName("");

        if (throwable != null) {
            record.setThrown(throwable);
        }

        if (args != null && args.length > 0) {
            record.setParameters(args);
        }

        return record;
    }

    /**
     * Creates a custom log record without an associated throwable.
     *
     * @param level the logging level
     * @param note  the log message
     * @param args  optional arguments used to format the message
     * @return a newly created {@link LogRecord}
     */
    private LogRecord record(final Level level, final Note note, final Object... args) {
        return record(level, note, null, args);
    }
}