/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.exec;

import java.util.Date;

/** What an Inbox shows: here, the steps of flows. */
public interface InboxItem {

    /** How pressing an item is. */
    enum Priority {
        LOW(0), MEDIUM(100), HIGH(200);

        private final long value;

        Priority(long value) {
            this.value = value;
        }

        public long getPriorityValue() {
            return value;
        }

        /** The priority a number stands for: the highest one not above it. */
        public static final Priority getPriority(long value) {
            return value >= HIGH.value ? HIGH : value >= MEDIUM.value ? MEDIUM : LOW;
        }
    }

    String getId();

    String getCurrentAssignee();

    Date getTimeStarted();

    Date getTimeEnded();

    /** When the item is due, when it has a timeout. */
    Date getDueTime();

    /** From when the item is meant to be worked on; none unless set. */
    Date getProgressBeginTime();

    Status getStatus();

    /** The kind of step: {@code PROCESS}, {@code PARTICIPANT} or {@code DYNAMIC_PARTICIPANT}. */
    String getItemType();

    /** A finer kind a step may name in its {@code subType}; mostly none. */
    String getItemSubType();

    /** The payload's path, when the payload is one. */
    String getContentPath();

    Priority getPriority();
}
