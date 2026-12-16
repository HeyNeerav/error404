# Error 404: Reality Not Found

> *Because reality has bugs too.*

A Java desktop application for reporting bugs in everyday reality — as if the universe were a badly maintained software system. Built as a college OOP assignment demonstrating Java Swing, SQLite, and JDBC.

---

## Screenshots

### Home
![Home](screenshots/home.png)

### Error Reports
![Error Reports Table](screenshots/table.png)

### Filing a New Report
![Add Report Form](screenshots/add.png)

### Editing a Report
![Edit Report Form](screenshots/edit.png)

### Deleting a Report
![Delete Report Confirmation](screenshots/delete.png)

---

## Features

- **Dashboard** — live counts of total, unresolved, and critical bugs, with the three most recently filed reports and a Random Bug button
- **Report table** — all reports in a searchable, filterable JTable
- **Search** — by title or error code
- **Filter** — by severity and/or status
- **Add / Edit / Delete** — full CRUD with retro-style confirmation dialogs
- **Activity history** — per-report event log (created, updated, status changed)
- **Random bug** — picks a random report, shows a humorous suggested fix, and lets you cycle through more with Next
- **Persistent storage** — SQLite database file, survives restarts
- **Sample data** — 3 pre-loaded reality bugs on first run

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| GUI | Java Swing (system look and feel) |
| Database | SQLite |
| DB connectivity | JDBC (`sqlite-jdbc`) |
| Build tool | Maven |

---

## Project Structure

```
src/main/java/com/error404/
├── Main.java
├── model/
│   ├── Category.java
│   ├── ErrorReport.java
│   └── ErrorActivity.java
├── database/
│   └── Database.java
├── repository/
│   ├── CategoryRepository.java
│   ├── ErrorReportRepository.java
│   └── ErrorActivityRepository.java
├── service/
│   └── ErrorReportService.java
└── ui/
    ├── Theme.java
    ├── MainFrame.java
    ├── DashboardPanel.java
    ├── ErrorReportsPanel.java
    ├── ErrorReportForm.java
    ├── RetroDialog.java
    └── TitleBar.java
```

---

## Prerequisites

- **Java 21** or later — [download](https://adoptium.net/)
- **Maven 3.8+** — [download](https://maven.apache.org/download.cgi)

Verify your installation:

```bash
java -version
mvn -version
```

---

## Setup & Run

### 1. Clone the repository

```bash
git clone https://github.com/HeyNeerav/error404.git
cd error404
```

### 2. Build

```bash
mvn package -q
```

This downloads dependencies, compiles all sources, and produces a fat JAR at `target/error404-1.0-SNAPSHOT.jar`.

### 3. Run

```bash
java -jar target/error404-1.0-SNAPSHOT.jar
```

The application creates `reality.db` in the current directory on first run and seeds it with 3 sample reports automatically.

### Alternative: run directly with Maven

```bash
mvn compile exec:java
```

---

## Database

The SQLite database file `reality.db` is created automatically in the working directory. It contains three tables:

| Table | Purpose |
|-------|---------|
| `categories` | Lookup table of error categories |
| `error_reports` | One row per filed bug report |
| `error_activity` | Append-only event history per report |

The database file is excluded from version control via `.gitignore`. To start fresh, delete `reality.db` and relaunch.