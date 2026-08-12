package org.appel.homelab;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.appel.homelab.config.MailConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Properties;


public class Notifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(Notifier.class);
    public static final String START_SUBJECT = "Homelab - %s Starting Backup";
    public static final String SUCCESS_SUBJECT = "Homelab - %s Backup run successfully";
    public static final String FAILURE_SUBJECT = "Homelab - %s Backup run failed";
    private final MailConfiguration configuration;
    private final Properties properties;

    public Notifier(Properties properties) {
        this.properties = properties;
        this.configuration = new MailConfiguration(
                properties.getProperty("mail.smtp.host"),
                Integer.parseInt(properties.getProperty("mail.smtp.port")),
                properties.getProperty("mail.username"),
                properties.getProperty("mail.password"),
                properties.getProperty("smtp.from"),
                properties.getProperty("smtp.to")
        );

        LOGGER.info("Notifier initialized with configuration: {}", configuration);
    }

    public void setNotification(HomeLabNotifierCommand homeLabNotifierCommand) throws MessagingException {
        LOGGER.info("Home Lab Notifier started");
        LOGGER.debug(homeLabNotifierCommand.getMessage());
        LOGGER.debug(homeLabNotifierCommand.getSnapshot());
        LOGGER.debug("{}", homeLabNotifierCommand.getDuration());
        LOGGER.debug("{}", homeLabNotifierCommand.getEvent());
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(
                                configuration.getUsername(),
                                configuration.getPassword()
                        );
                    }
                }
        );
        MimeMessage message = new MimeMessage(session);

        try {
            message.setFrom(new InternetAddress(configuration.getOriginatorAddress()));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(configuration.getDestinationAddress())
            );

            switch (homeLabNotifierCommand.getEvent().name()) {
                case "START" -> sendStartNotification(message);
                case "SUCCESS" -> sendSuccessNotification(homeLabNotifierCommand, message);
                case "FAILURE" -> sendFailureNotification(homeLabNotifierCommand, message);
                default -> LOGGER.warn("Unknown event type: {}", homeLabNotifierCommand.getEvent());
            }
        } catch (Exception e) {
            throw new MessagingException("Error sending email", e);
        }
    }

    private void sendStartNotification(MimeMessage message) throws MessagingException {

        message.setSubject(START_SUBJECT.formatted(LocalDate.now().toString()), StandardCharsets.UTF_8.name());
        message.setContent("""
                <html>
                  <body>
                    <h2>Starting backup...</h2>
                    <p><strong>Date Time:</strong> %s</p>
                  </body>
                </html>
                """.formatted(LocalDateTime.now().toString()), "text/html;charset=UTF-8");
        Transport.send(message);
    }

    private void sendSuccessNotification(HomeLabNotifierCommand homeLabNotifierCommand, MimeMessage message) throws MessagingException {

        message.setSubject(SUCCESS_SUBJECT.formatted(LocalDate.now().toString()), StandardCharsets.UTF_8.name());
        message.setContent("""
                <html>
                  <body>
                    <h2>Backup completed successfully</h2>
                    <p><strong>Date Time:</strong> %s</p>
                    <p><strong>Snapshot ID:</strong> %s</p>
                    <p><strong>Duration:</strong> %ss</p>
                  </body>
                </html>
                """.formatted(LocalDateTime.now().toString(), homeLabNotifierCommand.getSnapshot(), homeLabNotifierCommand.getDuration()), "text/html;charset=UTF-8");
        Transport.send(message);
    }

    private void sendFailureNotification(HomeLabNotifierCommand homeLabNotifierCommand, MimeMessage message) throws MessagingException {

        message.setSubject(FAILURE_SUBJECT.formatted(LocalDate.now().toString()), StandardCharsets.UTF_8.name());
        message.setContent("""
                <html>
                  <body>
                    <h2>Backup failed</h2>
                    <p><strong>Error:</strong> %s</p>
                  </body>
                </html>
                """.formatted(homeLabNotifierCommand.getMessage()), "text/html;charset=UTF-8");
        Transport.send(message);
    }
}
