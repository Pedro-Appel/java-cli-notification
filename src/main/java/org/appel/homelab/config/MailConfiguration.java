package org.appel.homelab.config;

public class MailConfiguration {

    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String originatorAddress;
    private final String destinationAddress;

    public MailConfiguration(String host, int port, String username, String password, String originatorAddress, String destinationAddress) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.originatorAddress = originatorAddress;
        this.destinationAddress = destinationAddress;
    }

    @Override
    public String toString() {
        return "MailConfiguration{" +
                "host='" + host + '\'' +
                ", port=" + port +
                ", username='" + username + '\'' +
                ", password='" + "*".repeat(password.length()) + '\'' +
                ", originatorAddress='" + originatorAddress + '\'' +
                ", destinationAddress='" + destinationAddress + '\'' +
                '}';
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getOriginatorAddress() {
        return originatorAddress;
    }

    public String getDestinationAddress() {
        return destinationAddress;
    }
}