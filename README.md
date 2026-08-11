# Home Lab Notifier

A lightweight Java notification service for Home Lab automation.

The goal of this project is to provide a simple CLI application capable of sending email notifications for automation tasks such as backups, scheduled jobs and system events.

Version 1 intentionally focuses on a single use case: notifying the start and completion of the weekly Nextcloud backup.

---

# Motivation

The backup system is orchestrated by a Bash application running on Linux through systemd.

While Bash is excellent for orchestration and interacting with Linux tools, implementing SMTP, templating and future notification channels becomes difficult to maintain.

This project moves notification responsibilities into Java while keeping the backup process itself unchanged.

---

# Technology Stack

- Java 25 (LTS)
- Maven
- Jakarta Mail
- SLF4J
- Logback
- JUnit 5

---

# Requirements

## Functional

- Send notification when a backup starts.
- Send notification when a backup finishes successfully.
- Send notification when a backup fails.
- Support SMTP authentication.
- Read configuration from a properties file.
- Return proper exit codes for automation scripts.

## Non-functional

- No external database.
- No web server.
- No daemon/service.
- No scheduling.
- No retry mechanism.
- Cross-platform (Linux, Windows and macOS).
- Runnable as a single executable JAR.

---

# Architecture

```
systemd
    │
backup.sh
    │
    ├── Nextcloud
    ├── Restic
    └── home-lab-notifier.jar
```

The Bash script remains responsible for:

- backup orchestration
- Nextcloud
- Restic
- logging

The Java application is responsible for:

- SMTP
- email formatting
- notification generation
- configuration management

---

# CLI

## Backup Started

```bash
java -jar home-lab-notifier.jar \
    --event start
```

---

## Backup Success

```bash
java -jar home-lab-notifier.jar \
    --event success \
    --snapshot abc123 \
    --duration 1275
```

---

## Backup Failure

```bash
java -jar home-lab-notifier.jar \
    --event failure \
    --message "Nextcloud export timed out"
```

---

# Configuration

The application will load its configuration from:

```
application.properties
```

Example:

```properties
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587

mail.username=
mail.password=

mail.from=
mail.to=

hostname=mecha-rat
```

To configure gmail smtp password you need to:
- Enable 2-step verification in your google account.
- create an [app password](https://myaccount.google.com/u/1/apppasswords?continue=https%3A%2F%2Fmyaccount.google.com%2Fu%2F1%2Fsecurity%3Frapt%3DAEjHL4Nea9lh_DxJ4MYtBcCcVFptOMcrz01nhJI8bOhSWCfdUj2bLKXzbkx0PnqmzwegzNwf-6v2cg1wf_YLkhx_C-5CyGW-oaBlMD9XIZLcMAw0zqXpUIE%26authuser%3D1) in your google account.
---

# Email Templates

## START

Subject

```
🟡 Home Lab Backup Started
```

Information

- Host
- Date
- Time

---

## SUCCESS

Subject

```
🟢 Home Lab Backup Completed
```

Information

- Host
- Snapshot ID
- Duration
- Finish time

---

## FAILURE

Subject

```
🔴 Home Lab Backup Failed
```

Information

- Host
- Time
- Error message

---

# Project Structure

```
home-lab-notifier
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.homelab.notifier
│   │   │       ├── Main.java
│   │   │       ├── cli
│   │   │       ├── config
│   │   │       ├── mail
│   │   │       ├── model
│   │   │       └── service
│   │   │
│   │   └── resources
│   │       ├── application.properties
│   │       └── logback.xml
│   │
│   └── test
│
├── pom.xml
└── README.md
```

---