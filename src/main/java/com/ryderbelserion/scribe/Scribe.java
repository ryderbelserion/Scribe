/*
* Copyright (c) 2026 Ryder Belserion
* SPDX-License-Identifier: MIT
*/
package com.ryderbelserion.scribe;

import com.ryderbelserion.scribe.objects.ScribeLogger;
import com.ryderbelserion.scribe.objects.other.Pen;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * This class handles the core functionality of all custom loggers.
 *
 * @author ryderbelserion
 */
public class Scribe {

    private final Map<String, ScribeLogger> values = new HashMap<>();

    /**
     * Builds the scribe object.
     *
     * @param name the name of the default scribe
     * @param prefix the prefix of the default scribe
     * @param path the path of the default scribe for where logs are written to
     * @param ceiling the size limit of the default scribe log files
     * @param append this will append to the log file if true
     * @param isRollover this will roll over files immediately if true
     */
    public Scribe(
            final String name,
            final String prefix,
            final Pen pen,
            final Path path,
            final int ceiling,
            final boolean append,
            final boolean isRollover
    ) {
        this.values.put("default", new ScribeLogger(name, prefix, pen).withFileHandler(
                path,
                ceiling, // 4kb limit before rolling over.
                append,
                isRollover
        ));
    }

    /**
     * Builds the scribe object.
     *
     * @param name the name of the default scribe
     * @param prefix the prefix of the default scribe
     * @param path the path of the default scribe for where logs are written to
     * @param ceiling the size limit of the default scribe log files
     * @param append this will append to the log file if true
     */
    public Scribe(final String name, final String prefix, final Pen pen, final Path path, final int ceiling, final boolean append) {
        this(name, prefix, pen, path, ceiling, append, false);
    }

    /**
     * Builds the scribe object.
     *
     * @param name the name of the default scribe
     * @param prefix the prefix of the default scribe
     * @param path the path of the default scribe for where logs are written to
     * @param ceiling the size limit of the default scribe log files
     */
    public Scribe(final String name, final String prefix, final Pen pen, final Path path, final int ceiling) {
        this(name, prefix, pen, path, ceiling, true, false);
    }

    /**
     * Builds the scribe object.
     *
     * @param name the name of the default scribe
     * @param prefix the prefix of the default scribe
     * @param path the path of the default scribe for where logs are written to
     */
    public Scribe(final String name, final String prefix, final Pen pen, final Path path) {
        this(name, prefix, pen, path, 4000, true, false);
    }

    /**
     * Adds a logger to the map.
     *
     * @param value the name of the logger
     * @param logger the {@link ScribeLogger} instance
     */
    public void add(final String value, final ScribeLogger logger) {
        this.values.putIfAbsent(value, logger);
    }

    /**
     * Gets a logger by the name.
     *
     * @param value the name of the logger
     * @return {@link ScribeLogger}
     */
    public ScribeLogger get(final String value) {
        return this.values.get(value);
    }

    /**
     * Purges all scribe loggers, and cleans it up.
     */
    public void purge() {
        for (final ScribeLogger logger : this.values.values()) {
            logger.close();
        }

        this.values.clear();
    }

    /**
     * Gets the default logger.
     *
     * @return {@link ScribeLogger}
     */
    public ScribeLogger get() {
        return get("default");
    }

    /**
     * Removes a logger. (the default logger cannot be removed)
     *
     * @param value the name of the logger
     */
    public void remove(final String value) {
        if (value.equalsIgnoreCase("default")) {
            get().warning("Cannot remove default logger!");

            return;
        }

        this.values.remove(value);
    }
}