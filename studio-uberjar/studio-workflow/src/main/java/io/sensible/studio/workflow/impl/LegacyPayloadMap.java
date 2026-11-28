package io.sensible.studio.workflow.impl;

import java.util.ArrayList;
import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/** {@code com.day.cq.workflow.PayloadMap}: the Granite one under the older names. */
@Component(service = com.day.cq.workflow.PayloadMap.class)
public class LegacyPayloadMap implements com.day.cq.workflow.PayloadMap {

    @Reference
    private com.adobe.granite.workflow.PayloadMap map;

    @Override
    public boolean isInWorkflow(String path, boolean excludeSystemWorkflows) {
        return map.isInWorkflow(path, excludeSystemWorkflows);
    }

    @Override
    public List<com.day.cq.workflow.exec.Workflow> getWorkflowInstances(String path, boolean excludeSystemWorkflows) {
        List<com.day.cq.workflow.exec.Workflow> out = new ArrayList<>();
        for (com.adobe.granite.workflow.exec.Workflow w : map.getWorkflowInstances(path, excludeSystemWorkflows)) {
            out.add(Legacy.old(w, com.day.cq.workflow.exec.Workflow.class));
        }
        return out;
    }
}
