/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.model;

import com.adobe.granite.workflow.WorkflowException;

/** A version of a model that is not kept, or cannot be. */
public class VersionException extends WorkflowException {

    private static final long serialVersionUID = 1L;

    public VersionException(String message) {
        super(message);
    }

    public VersionException(String message, Throwable cause) {
        super(message, cause);
    }
}
