/*
 * Licensed under the Apache License, Version 2.0. Clean-room Sensible Studio implementation.
 */
package com.adobe.granite.workflow.exec.filter;

import com.adobe.granite.workflow.exec.InboxItem;

/** Says which Inbox items of a list are wanted. */
public interface InboxItemFilter {

    boolean doInclude(InboxItem inboxItem);
}
