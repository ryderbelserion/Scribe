/*
* Copyright (c) 2026 Ryder Belserion
* SPDX-License-Identifier: MIT
*/
package com.ryderbelserion.scribe.objects.other;

/**
 * Creates a Note ot be used with logger methods.
 *
 * @author ryderbelserion
 */
public class Note {

    /**
     * Creates a {@link Note}.
     *
     * @param note the message
     * @return this {@link Note}
     */
    public static Note of(final String note) {
        return new Note(note);
    }

    private final String note;

    /**
     * Creates a {@link Note}.
     *
     * @param note the message
     */
    public Note(final String note) {
        this.note = note;
    }

    /**
     * Gets the note message.
     *
     * @return the note
     */
    public String getNote() {
        return this.note;
    }
}