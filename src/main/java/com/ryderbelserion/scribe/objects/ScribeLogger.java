package com.ryderbelserion.scribe.objects;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Stream;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * This class extends {@link Logger}, and builds on it by adding child loggers, formatting changes, and automatic rollover.
 *
 * @author ryderbelserion
 */
public class ScribeLogger extends Logger {

    private final Map<String, ScribeLogger> children = new HashMap<>();
    private final String prefix;

    /**
     * Builds a custom {@link Logger} object.
     *
     * @param name the name of the logger
     * @param prefix the prefix of the logger
     */
    public ScribeLogger(final String name, final String prefix) {
        super(name, null);

        this.prefix = prefix;

        for (final Handler handler : getHandlers()) { // remove the pre-defined handlers.
            removeHandler(handler);
        }

        buildHandler(Level.INFO, System.out);
        buildHandler(Level.SEVERE, System.err);
        buildHandler(Level.WARNING, System.err);

        setUseParentHandlers(false);

        withFormatter();
    }

    private ConsoleHandler handler;

    /**
     * Customizes the formatter for this instance of Logger.
     *
     * @param format the optional format to define how the messages look.
     * @return {@link ScribeLogger}
     */
    public ScribeLogger withFormatter(final String format) {
        this.handler = new ConsoleHandler();

        this.handler.setFormatter(new Formatter() {
            @Override
            public String format(final LogRecord record) {
                return replace(format.isEmpty() ? "[{date}] [{prefix}/{level}]: {message}" : format, Map.of(
                        "{message}", record.getMessage(),
                        "{level}", record.getLevel().getName(),
                        "{date}", DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault()).format(Instant.now()),
                        "{prefix}", prefix
                )) + "\n";
            }
        });

        return this;
    }

    /**
     * Cleans up all children, and custom handlers.
     *
     * @return {@link ScribeLogger}
     */
    public ScribeLogger close() {
        for (final Handler handler : getHandlers()) {
            handler.close();
        }

        purgeChildren();

        return this;
    }

    /**
     * Adds the ability to log messages to file using a FileAppender with automatic rollover based on file size.
     *
     * @param disk the location of your log file
     * @param ceiling the max size of the file
     * @param append whether to append to the file or not
     * @return {@link ScribeLogger}
     */
    public ScribeLogger withFileHandler(final Path disk, final long ceiling, final boolean append) {
        return withFileHandler(disk, ceiling, append, false);
    }

    /**
     * Adds the ability to log messages to file using a FileAppender with automatic rollover based on file size.
     *
     * @param disk the location of your log file
     * @param ceiling the max size of the file
     * @param append whether to append to the file or not
     * @param isRollover automatically rolls over file if true
     * @return {@link ScribeLogger}
     */
    public ScribeLogger withFileHandler(final Path disk, final long ceiling, final boolean append, final boolean isRollover) {
        final Path parent = disk.getParent();

        if (!Files.exists(parent)) {
            try {
                Files.createDirectory(parent);
            } catch (final IOException exception) {
                exception.printStackTrace();
            }
        }

        if (Files.exists(disk)) { // only run if file exists.
            try {
                final double bytes = Files.size(disk) / 1024.0;
                final double size = ceiling / 1024.0;

                if (isRollover || bytes >= 0 && bytes >= size) { // only zip if isRollover is true, or if the second conditions match.
                    int count;

                    try (final Stream<Path> paths = Files.list(parent).filter(target -> !target.endsWith(".gz"))) {
                        count = paths.toList().size();
                    }

                    final String time = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault()).format(Instant.now());
                    final Path zip = parent.resolve("%s-%s.log.gz".formatted(time, count));

                    try (final ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(zip))) {
                        output.setLevel(Deflater.BEST_SPEED);

                        final ZipEntry entry = new ZipEntry(disk.getFileName().toString());

                        output.putNextEntry(entry);

                        Files.copy(zip, disk, StandardCopyOption.REPLACE_EXISTING);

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

            fileHandler.setFormatter(this.handler.getFormatter());

            addHandler(fileHandler);
        } catch (final IOException exception) {
            exception.printStackTrace();
        }

        return this;
    }

    /**
     * Adds a child logger to the parent logger.
     *
     * @param value the name of the child logger
     * @param logger the instance of the child logger
     */
    public void addChild(final String value, final ScribeLogger logger) {
        this.children.putIfAbsent(value, logger);
    }

    /**
     * Removes a child logger from the parent logger.
     *
     * @param value the name of the child logger
     */
    public void removeChild(final String value) {
        this.children.remove(value);
    }

    /**
     * Fetches a child logger from the parent logger.
     *
     * @param value the name of the children logger
     * @return {@link ScribeLogger}
     */
    public ScribeLogger getChild(final String value) {
        return this.children.get(value);
    }

    /**
     * Purges all children!
     */
    public void purgeChildren() {
        this.children.clear();
    }

    /**
     * Adds the formatter without a custom format supplied.
     *
     * @return {@link ScribeLogger}
     */
    public ScribeLogger withFormatter() {
        return withFormatter("");
    }

    /**
     * Builds the handlers.
     *
     * @return {@link ScribeLogger}
     */
    public ScribeLogger build() {
        if (this.handler == null) {
            return this;
        }

        addHandler(this.handler);

        return this;
    }

    /**
     * Gets the parent logger prefix.
     *
     * @return the parent logger prefix
     */
    public String getPrefix() {
        return this.prefix;
    }

    /**
     * Builds a handler to be able to change the System.out, and log level
     *
     * @param level the log level
     * @param output the System.out or System.err output
     * @return {@link ConsoleHandler}
     */
    private ConsoleHandler buildHandler(final Level level, final PrintStream output) {
        return new ConsoleHandler() {
            {
                setOutputStream(output);
                setLevel(level);
            }
        };
    }

    /**
     * Replaces all values that match the placeholders on the message.
     *
     * @param message the message to replace
     * @param placeholders the placeholders to check for
     * @return the replaced message
     */
    private String replace(final String message, final Map<String, String> placeholders) {
        String safeMessage = message;

        if (placeholders.isEmpty()) {
            return safeMessage;
        }

        for (final Map.Entry<String, String> key : placeholders.entrySet()) {
            if (key == null) {
                continue;
            }

            final String placeholder = key.getKey();

            if (placeholder.isEmpty()) {
                continue;
            }

            final String value = key.getValue();

            if (value.isEmpty()) {
                continue;
            }

            safeMessage = safeMessage.replace(placeholder, value).replace(placeholder.toLowerCase(), value);
        }

        return safeMessage;
    }
}