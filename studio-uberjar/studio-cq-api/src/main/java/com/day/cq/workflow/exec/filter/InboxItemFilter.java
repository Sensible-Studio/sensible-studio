/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.day.cq.workflow.exec.filter;

import com.day.cq.workflow.exec.InboxItem;

/** Says which Inbox items of a list are wanted. */
public interface InboxItemFilter {

    boolean doInclude(InboxItem inboxItem);
}
