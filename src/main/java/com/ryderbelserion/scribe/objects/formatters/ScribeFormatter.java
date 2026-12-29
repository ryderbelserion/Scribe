package com.ryderbelserion.scribe.objects.formatters;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class ScribeFormatter extends Formatter {

    private static final String yellow = "\u001B[33m";
    private static final String reset = "\u001B[0m";
    private static final String red = "\u001B[31m";

    private final String prefix;

    public ScribeFormatter(final String prefix) {
        this.prefix = prefix;
    }

    @Override
    public String format(final LogRecord record) {
        final String level = record.getLevel().getLocalizedName();
        final String character = level.substring(0, 1).toUpperCase() + level.substring(1).toLowerCase();

        final Throwable throwable = record.getThrown();

        final Map<String, String> placeholders = new HashMap<>();

        if (throwable != null) {
            final StringWriter sw = new StringWriter();
            final PrintWriter pw = new PrintWriter(sw);

            throwable.printStackTrace(pw);

            pw.close();

            placeholders.putIfAbsent("{throwable}", sw.toString());
        }

        placeholders.putAll(Map.of(
                "{separator}", System.lineSeparator(),
                "{message}", record.getMessage(),
                "{level}", character,
                "{date}", DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault()).format(Instant.now()),
                "{prefix}", this.prefix,
                "{reset}", reset,
                "{color}", switch (level.toLowerCase()) {
                    case "warning" -> yellow;
                    case "severe" -> red;
                    default -> reset;
                }
        ));

        if (placeholders.containsKey("{throwable}")) {
            return replace("[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{separator}{throwable}{reset}", placeholders, record.getParameters());
        }

        return replace("[{date}] [{prefix}/{color}{level}{reset}]: {color}{message}{separator}{reset}", placeholders, record.getParameters());
    }

    /**
     * Replaces all values that match the placeholders on the message.
     *
     * @param message the message to replace
     * @param placeholders the placeholders to check for
     * @return the replaced message
     */
    private String replace(final String message, final Map<String, String> placeholders, final Object... parameters) {
        String safeMessage = message;

        if (placeholders.isEmpty()) {
            return MessageFormat.format(message, parameters);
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

        return MessageFormat.format(safeMessage, parameters);
    }

    /**
     * Replaces all values that match the placeholders on the message.
     *
     * @param message the message to replace
     * @return the replaced message
     */
    private String replace(final String message, final Object... parameters) {
        return replace(message, Map.of(), parameters);
    }
}