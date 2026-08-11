package org.appel.homelab;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.appel.homelab.config.MailConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Properties;


public class Notifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(Notifier.class);
    public static final String SUBJECT = "Homelab - Backup run status %s";
    private MailConfiguration configuration;
    private Properties properties;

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

            message.setSubject(SUBJECT.formatted(homeLabNotifierCommand.getEvent()), StandardCharsets.UTF_8.name());
            message.setText(homeLabNotifierCommand.getMessage(), StandardCharsets.UTF_8.name());
            Transport.send(message);

        } catch (Exception e) {
            throw new MessagingException("Error sending email", e);
        }
    }
}
