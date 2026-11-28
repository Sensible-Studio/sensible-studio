package com.example.wfqa;

import java.util.Arrays;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;

/** Listens to the requests for mail the product posts, and remembers the last: no mail server is needed to see who would be told. */
@Component(service = EventHandler.class, property = EventConstants.EVENT_TOPIC + "=io/sensible/studio/mail/SEND")
public class MailSeen implements EventHandler {

    static volatile String last = "";

    @Override
    public void handleEvent(Event event) {
        Object to = event.getProperty("to");
        String[] sorted = to instanceof String[] ? ((String[]) to).clone() : new String[0];
        Arrays.sort(sorted);
        last = "to=" + String.join(",", sorted) + "\nsubject=" + event.getProperty("subject") + "\ntext="
                + String.valueOf(event.getProperty("text")).replace('\n', '|');
    }
}
