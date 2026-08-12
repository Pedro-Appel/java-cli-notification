package org.appel.homelab;

import jakarta.mail.MessagingException;
import org.appel.homelab.model.NotificationEvent;
import picocli.CommandLine;

import java.util.concurrent.Callable;


@CommandLine.Command(
        name = "home-lab-notifier",
        mixinStandardHelpOptions = true,
        version = "1.0.0",
        description = "Home Lab notification CLI."
)
public class HomeLabNotifierCommand implements Callable<Integer> {

    private final Notifier notifier;

    @CommandLine.Option(names = "--event", required = true, description = "Notification event: ${COMPLETION-CANDIDATES}")
    private NotificationEvent event;

    @CommandLine.Option(names = "--snapshot", description = "Restic snapshot identifier.")
    private String snapshot;

    @CommandLine.Option(names = "--duration", description = "Backup duration in seconds.")
    private Long duration;

    @CommandLine.Option(names = "--message", description = "Failure message.")
    private String message;

    HomeLabNotifierCommand(Notifier notifier) {
        this.notifier = notifier;
    }

    @Override
    public Integer call() throws MessagingException {

        notifier.setNotification(this);
        return 0;
    }

    public NotificationEvent getEvent() {
        return event;
    }

    public String getSnapshot() {
        return snapshot;
    }

    public Long getDuration() {
        return duration;
    }

    public String getMessage() {
        return message;
    }
}