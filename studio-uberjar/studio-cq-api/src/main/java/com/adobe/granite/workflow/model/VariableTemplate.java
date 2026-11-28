/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.model;

import java.util.Map;

/**
 * A variable of a flow model: its name, what kind of value it holds, and the value it starts with. A flow
 * started from the model has each variable in its metadata under the variable's name, with the default
 * value unless it was started with another.
 */
public interface VariableTemplate {

    String getName();

    void setName(String name);

    /** The kind of value, as a Java class name ({@code java.lang.String}, {@code java.lang.Long}, …). */
    String getType();

    void setType(String type);

    /** For a collection: the kind of its elements. */
    String getSubType();

    void setSubType(String subType);

    String getDescription();

    void setDescription(String description);

    Object getDefaultValue();

    void setDefaultValue(Object defaultValue);

    Map<String, String> getAdditionalProperties();
}
