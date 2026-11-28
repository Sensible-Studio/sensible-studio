package io.sensible.studio.workflow.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import com.adobe.granite.workflow.PayloadMap;
import com.adobe.granite.workflow.exec.Workflow;

/**
 * Which content has a flow under way. Looked up when asked, among what runs or is paused: there are few
 * such flows at a time, and nothing is kept that could go stale. A system flow is a transient one.
 */
@Component(service = PayloadMap.class)
public class PayloadMapImpl implements PayloadMap {

    @Reference
    private WorkflowService service;

    @Override
    public boolean isInWorkflow(String path, boolean excludeSystemWorkflows) {
        try (ResourceResolver resolver = service.engineResolver()) {
            return !under(resolver, path, excludeSystemWorkflows).isEmpty();
        } catch (LoginException e) {
            return false;
        }
    }

    @Override
    public List<Workflow> getWorkflowInstances(String path, boolean excludeSystemWorkflows) {
        List<Workflow> out = new ArrayList<>();
        try (ResourceResolver resolver = service.engineResolver()) {
            for (Resource instance : under(resolver, path, excludeSystemWorkflows)) {
                out.add(new Detached(new Objects.WorkflowImpl(resolver, instance, Engine.modelOf(instance))));
            }
        } catch (LoginException e) {
            // none to tell of
        }
        return out;
    }

    private static List<Resource> under(ResourceResolver resolver, String path, boolean excludeSystem) {
        List<Resource> out = new ArrayList<>();
        if (path == null) {
            return out;
        }
        for (Resource instance : Instances.all(resolver)) {
            String status = instance.getValueMap().get("status", "");
            if (!Engine.STATUS_RUNNING.equals(status) && !Engine.STATUS_SUSPENDED.equals(status)) {
                continue;
            }
            if (excludeSystem && instance.getValueMap().get("transient", false)) {
                continue;
            }
            Resource data = instance.getChild("data");
            String payload = data == null ? "" : data.getValueMap().get("payload", "");
            if (payload.equals(path) || payload.equals(path + "/jcr:content")) {
                out.add(instance);
            }
        }
        return out;
    }

    /** What a flow was when it was asked for: the resolver that read it is closed by the time it is looked at. */
    private static final class Detached implements Workflow {
        private final String id;
        private final String state;
        private final String initiator;
        private final java.util.Date started;
        private final java.util.Date ended;
        private final com.adobe.granite.workflow.model.WorkflowModel model;
        private final com.adobe.granite.workflow.exec.WorkflowData data;
        private final com.adobe.granite.workflow.metadata.MetaDataMap meta;

        Detached(Workflow live) {
            id = live.getId();
            state = live.getState();
            initiator = live.getInitiator();
            started = live.getTimeStarted();
            ended = live.getTimeEnded();
            model = live.getWorkflowModel();
            Object payload = live.getWorkflowData().getPayload();
            data = new Objects.DataImpl(live.getWorkflowData().getPayloadType(), payload);
            data.getMetaDataMap().putAll(live.getWorkflowData().getMetaDataMap());
            meta = new Meta(live.getMetaDataMap());
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public List<com.adobe.granite.workflow.exec.WorkItem> getWorkItems() {
            return new ArrayList<>(); // ask a workflow session for the steps: they change
        }

        @Override
        public List<com.adobe.granite.workflow.exec.WorkItem> getWorkItems(com.adobe.granite.workflow.exec.filter.WorkItemFilter filter) {
            return new ArrayList<>();
        }

        @Override
        public com.adobe.granite.workflow.model.WorkflowModel getWorkflowModel() {
            return model;
        }

        @Override
        public boolean isActive() {
            return Engine.STATUS_RUNNING.equals(state);
        }

        @Override
        public String getState() {
            return state;
        }

        @Override
        public String getInitiator() {
            return initiator;
        }

        @Override
        public java.util.Date getTimeStarted() {
            return started;
        }

        @Override
        public java.util.Date getTimeEnded() {
            return ended;
        }

        @Override
        public com.adobe.granite.workflow.exec.WorkflowData getWorkflowData() {
            return data;
        }

        @Override
        public com.adobe.granite.workflow.metadata.MetaDataMap getMetaDataMap() {
            return meta;
        }
    }
}
