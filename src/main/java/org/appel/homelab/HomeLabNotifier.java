package org.appel.homelab;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Properties;

public class HomeLabNotifier {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HomeLabNotifier.class);

    static void main(String[] args) {

        try {
            Properties properties = new Properties();
            properties.load(
                    HomeLabNotifier.class
                            .getClassLoader()
                            .getResourceAsStream("application.properties"));
            properties.forEach((k, v) -> LOGGER.debug("{}={}", k, v));

            var command = new HomeLabNotifierCommand(new Notifier(properties));

            int exitCode = new picocli.CommandLine(command).execute(args);

            LOGGER.info("Application finished with exit code {}", exitCode);

            System.exit(exitCode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}