/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow;

import java.util.List;

import com.adobe.granite.workflow.exec.Workflow;

/** Which content has a flow under way. An OSGi service. */
public interface PayloadMap {

    String TYPE_JCR_PATH = "JCR_PATH";
    String TYPE_JCR_UUID = "JCR_UUID";

    /** Whether a flow runs (or is paused) on this path. System flows are the transient ones. */
    boolean isInWorkflow(String path, boolean excludeSystemWorkflows);

    /** The flows under way on this path; none: an empty list. */
    List<Workflow> getWorkflowInstances(String path, boolean excludeSystemWorkflows);
}
