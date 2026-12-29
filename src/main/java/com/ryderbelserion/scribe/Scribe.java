package com.ryderbelserion.scribe;

import com.ryderbelserion.scribe.objects.ScribeLogger;
import java.util.HashMap;
import java.util.Map;

/**
 * This class handles the core functionality of all custom loggers.
 *
 * @author ryderbelserion
 */
public class Scribe {

    private static final Map<String, ScribeLogger> values = new HashMap<>();

    /**
     * Adds a logger to the map.
     *
     * @param value the name of the logger
     * @param logger the {@link ScribeLogger} instance
     */
    public static void add(final String value, final ScribeLogger logger) {
        values.putIfAbsent(value, logger);
    }

    /**
     * Gets a logger by the name.
     *
     * @param value the name of the logger
     * @return {@link ScribeLogger}
     */
    public static ScribeLogger get(final String value) {
        return values.get(value);
    }

    /**
     * Gets the default logger.
     *
     * @return {@link ScribeLogger}
     */
    public static ScribeLogger get() {
        return get("default");
    }

    /**
     * Removes a logger. (the default logger cannot be removed)
     *
     * @param value the name of the logger
     */
    public static void remove(final String value) {
        if (value.equalsIgnoreCase("default")) {
            get().warning("Cannot remove default logger!");

            return;
        }

        values.remove(value);
    }
}