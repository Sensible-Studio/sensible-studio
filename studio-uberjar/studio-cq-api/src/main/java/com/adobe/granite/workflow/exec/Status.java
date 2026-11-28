/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.exec;

/** Where an Inbox item stands. */
public enum Status {
    /** It waits for somebody, or runs. */
    ACTIVE,
    /** It was completed. */
    COMPLETE,
    /** It was ended without being completed: its flow was terminated, it failed and was retried. */
    TERMINATED
}
