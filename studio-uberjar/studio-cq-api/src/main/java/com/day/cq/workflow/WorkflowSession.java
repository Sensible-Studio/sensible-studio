/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.day.cq.workflow;

import java.util.List;
import java.util.Map;

import org.apache.sling.api.adapter.Adaptable;

import com.day.cq.workflow.exec.Route;
import com.day.cq.workflow.exec.WorkItem;
import com.day.cq.workflow.exec.Workflow;
import com.day.cq.workflow.exec.WorkflowData;
import com.day.cq.workflow.model.WorkflowModel;

/**
 * The workflow API as AEM had it before {@code com.adobe.granite.workflow}, which it mirrors: code written
 * against either runs here. New code uses the Granite one.
 *
 * <p>Entry point to workflows, obtained from {@link WorkflowService} or by adapting a {@code ResourceResolver}. It acts with the rights of the user the
 * resolver belongs to; adapt it to {@code ResourceResolver} or {@code javax.jcr.Session} to reach the repository.
 */
public interface WorkflowSession extends Adaptable {

    /** @return the deployed (runtime) workflow models */
    WorkflowModel[] getModels() throws WorkflowException;

    /** @param id the runtime model path, e.g. {@code /var/workflow/models/request_for_activation} */
    WorkflowModel getModel(String id) throws WorkflowException;

    Workflow startWorkflow(WorkflowModel model, WorkflowData data) throws WorkflowException;

    Workflow startWorkflow(WorkflowModel model, WorkflowData data, Map<String, Object> metaData) throws WorkflowException;

    /** @param payloadType {@code JCR_PATH} or {@code URL} */
    WorkflowData newWorkflowData(String payloadType, Object payload);

    Workflow getWorkflow(String id) throws WorkflowException;

    /** @param states e.g. {@code RUNNING}, {@code COMPLETED}, {@code ABORTED}, {@code SUSPENDED}; empty for all */
    Workflow[] getWorkflows(String[] states) throws WorkflowException;

    void terminateWorkflow(Workflow workflow) throws WorkflowException;

    void suspendWorkflow(Workflow workflow) throws WorkflowException;

    void resumeWorkflow(Workflow workflow) throws WorkflowException;

    /** The active work items assigned to the session's user or one of its groups. */
    WorkItem[] getActiveWorkItems() throws WorkflowException;

    WorkItem getWorkItem(String id) throws WorkflowException;

    /** The ways a work item can be completed; with {@code expand}, an OR split after it is resolved to its branches. */
    List<Route> getRoutes(WorkItem item, boolean expand) throws WorkflowException;

    /** Completes a work item and moves the workflow on along {@code route} (null: the default route). */
    void complete(WorkItem item, Route route) throws WorkflowException;

    void updateWorkflowData(Workflow workflow, WorkflowData data) throws WorkflowException;

    /** What happened in a workflow so far, oldest first. */
    List<com.day.cq.workflow.exec.HistoryItem> getHistory(Workflow workflow) throws WorkflowException;

    /** Gives a waiting step to somebody else. Whoever has the step may, and an administrator. */
    void delegateWorkItem(WorkItem item, org.apache.jackrabbit.api.security.user.Authorizable participant) throws WorkflowException;

    /** The users and groups a step can be given to. */
    List<org.apache.jackrabbit.api.security.user.Authorizable> getDelegatees(WorkItem item) throws WorkflowException;

    /** Every waiting step the session's user may see: all of them for an administrator. */
    WorkItem[] getAllWorkItems() throws WorkflowException;

    /** Every workflow the session's user may see. */
    Workflow[] getAllWorkflows() throws WorkflowException;

    /** Runs the failed steps of a workflow again. Administrators only. */
    void restartWorkflow(Workflow workflow) throws WorkflowException;

    /**
     * A new, empty flow model (start, end) with this title, ready to be started. Give it steps in the flow
     * editor, or in code: {@code createNode}, {@code createTransition}, then {@link #deployModel}.
     */
    WorkflowModel createNewModel(String title) throws WorkflowException;

    /** The same, named: {@code id} is the model's name or its full id under {@code /var/workflow/models}. */
    WorkflowModel createNewModel(String title, String id) throws WorkflowException;

    /** Removes a model made here, design and runtime. Models that came with the product stay. */
    void deleteModel(String id) throws WorkflowException;

    /**
     * Makes the model what flows run on. A model changed in code is written as it is, and is from then on a
     * model without a design: listed and started like the others, not opened in the flow editor. An unchanged
     * one is written anew from its design, which is what Sync does in the editor.
     */
    void deployModel(WorkflowModel model) throws WorkflowException;

    /** The model, when {@code version} is its current version; older versions are not kept apart. */
    WorkflowModel getModel(String id, String version) throws WorkflowException;

    /**
     * The earlier steps of a flow a waiting step can be sent back to: the participant steps already
     * completed, the latest first. Completing the item along one of them makes that step wait again.
     */
    List<Route> getBackRoutes(WorkItem item, boolean expand) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<WorkItem> getActiveWorkItems(long start, long limit) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<WorkItem> getAllWorkItems(long start, long limit) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<Workflow> getWorkflows(String[] states, long start, long limit) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<WorkflowModel> getModels(long start, long limit) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<WorkItem> getActiveWorkItems(long start, long limit,
            com.day.cq.workflow.exec.filter.WorkItemFilter filter) throws WorkflowException;

    WorkflowModel[] getModels(com.day.cq.workflow.model.WorkflowModelFilter filter) throws WorkflowException;

    com.day.cq.workflow.collection.util.ResultSet<WorkflowModel> getModels(long start, long limit,
            com.day.cq.workflow.model.WorkflowModelFilter filter) throws WorkflowException;

    /** The waiting items of the session's user, one page of them. */
    com.day.cq.workflow.collection.util.ResultSet<com.day.cq.workflow.exec.InboxItem> getActiveInboxItems(long start, long limit,
            com.day.cq.workflow.exec.filter.InboxItemFilter filter) throws WorkflowException;

    /** The same, of one sub type only. */
    com.day.cq.workflow.collection.util.ResultSet<com.day.cq.workflow.exec.InboxItem> getActiveInboxItems(long start, long limit,
            String itemSubType, com.day.cq.workflow.exec.filter.InboxItemFilter filter) throws WorkflowException;

    /** Shows a waiting item to these users too: it is in their Inbox, and one of them may take it with {@link #lock}. */
    void share(com.day.cq.workflow.exec.InboxItem item, java.util.Set<String> userIds) throws WorkflowException;

    /** Takes an item that is shared with the session's user (or given to one of their groups): it is theirs from then on. */
    void lock(com.day.cq.workflow.exec.InboxItem item) throws WorkflowException;

    /** Gives an item back to who had it before it was taken or handed on. */
    void returnItem(com.day.cq.workflow.exec.InboxItem item) throws WorkflowException;

    /** Who shares items with the session's user; {@code null} when nobody does. */
    java.util.Set<String> getUsersExplicitlySharingItems();

    /** Who shares their whole Inbox with the session's user; {@code null} when nobody does (there is no such setting here). */
    java.util.Set<String> getUsersSharingInbox();

    /** Whether the session's user is an administrator of workflows. */
    boolean isSuperuser();

    /** Nothing to release here: the session ends with the resolver it was adapted from. */
    void logout();
    /** The ways a work item can be completed, an OR split after it not resolved. */
    List<Route> getRoutes(WorkItem item) throws WorkflowException;

    /** The earlier steps a waiting step can be sent back to. */
    List<Route> getBackRoutes(WorkItem item) throws WorkflowException;

    /** Whether a rule (see the OR split) holds for this data. */
    boolean evaluate(WorkflowData data, String rule);

    /** @deprecated the metadata as a map: {@link #startWorkflow(WorkflowModel, WorkflowData, Map)} */
    @Deprecated
    Workflow startWorkflow(WorkflowModel model, WorkflowData data, java.util.Dictionary<String, String> metaData) throws WorkflowException;

    /** The user this session acts as. */
    org.apache.jackrabbit.api.security.user.Authorizable getUser();

    /** The JCR session this workflow session works with. */
    javax.jcr.Session getSession();

    /** The service this session came from. */
    WorkflowService getWorkflowService();
}
