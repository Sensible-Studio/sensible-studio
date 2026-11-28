/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.model;

/**
 * Turns a model into text and back. An OSGi service; the one that comes with the product writes JSON
 * ({@code type=json}).
 */
public interface WorkflowModelSerializer {

    /** Service property: the serializer's type. */
    String TYPE = "type";

    /** Service property: the MIME type of what it writes. */
    String MIME_TYPE = "mimeType";

    String getType();

    String getMimeType();

    String serialize(WorkflowModel model) throws Exception;

    /** The model the text describes, not stored: {@code WorkflowSession.deployModel} makes it run. */
    WorkflowModel deserialize(String modelDefinition) throws Exception;
}
