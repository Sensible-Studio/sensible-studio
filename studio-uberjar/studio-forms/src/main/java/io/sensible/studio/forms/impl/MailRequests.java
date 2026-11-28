package io.sensible.studio.forms.impl;

import java.io.IOException;
import java.util.Arrays;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Other parts of the product ask for a mail to be sent by posting an event ({@code to} String[],
 * {@code subject}, {@code text}): a flow telling who a step waits for, for one. They need not know this
 * bundle, and nothing happens where no mail is set up.
 */
@Component(service = EventHandler.class, property = EventConstants.EVENT_TOPIC + "=" + MailRequests.TOPIC)
public class MailRequests implements EventHandler {

    static final String TOPIC = "io/sensible/studio/mail/SEND";
    private static final Logger LOG = LoggerFactory.getLogger(MailRequests.class);

    @Reference
    private Mail mail;

    @Override
    public void handleEvent(Event event) {
        Object to = event.getProperty("to");
        if (!(to instanceof String[]) || ((String[]) to).length == 0) {
            return;
        }
        if (!mail.isConfigured()) {
            LOG.debug("No mail is set up: nothing sent to {}", Arrays.toString((String[]) to));
            return;
        }
        try {
            mail.send(Arrays.asList((String[]) to), String.valueOf(event.getProperty("subject")), String.valueOf(event.getProperty("text")));
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not send \"{}\" to {}: {}", event.getProperty("subject"), Arrays.toString((String[]) to), e.getMessage());
        }
    }
}
