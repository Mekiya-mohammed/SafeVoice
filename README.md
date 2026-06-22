# SafeVoice: Anonymous Campus Reporting System

> **Mission:** SafeVoice empowers students to report campus incidents—bullying, harassment, cheating, and facility issues—without revealing their identity. Every submission receives a unique ticket ID, administrators manage cases through a secure dashboard, and all system events are auditable through structured file logging.

[![Java](https://img.shields.io/badge/Java-17%2B-orange)](https://openjdk.org/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)](https://openjfx.io/)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-blue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-Academic-green)](#)

**Course Project Repository:** [github.com/Mekiya-mohammed/SafeVoice](https://github.com/Mekiya-mohammed/SafeVoice.git)

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [System Architecture & Flow](#system-architecture--flow)
3. [Technology Stack](#technology-stack)
4. [Database Schema](#database-schema)
5. [Project Structure](#project-structure)
6. [Installation & Setup](#installation--setup)
7. [Build & Run](#build--run)
8. [Default Credentials](#default-credentials)
9. [Team Contribution Breakdown](#team-contribution-breakdown)
10. [Features](#features)

---

## Project Overview

SafeVoice is a desktop application built with **JavaFX 21**, **JDBC**, and **MySQL** following the **Model–View–Controller (MVC)** pattern. Students submit anonymous reports through a guided form; the system persists data in MySQL, generates sequential ticket IDs (`R001`, `R002`, …), and allows administrators to filter, search, and update case status flags (`Pending`, `In Progress`, `Resolved`).

Supporting infrastructure includes:

- **Buffered file logging** to `logs.txt` for every submission and status change
- **Evidence streaming** into the `uploads/` directory via Java NIO
- **Streams API** filtering and sorting in the Service layer for the Admin Dashboard
- **Custom exceptions** (`DatabaseException`, `InvalidReportException`) surfaced through JavaFX `Alert` dialogs

---

## System Architecture & Flow

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           SAFEVOICE SYSTEM FLOW                             │
└─────────────────────────────────────────────────────────────────────────────┘

  [Student — JavaFX View]
         │
         │  Submit Report Form (FXML + Controller)
         ▼
  [Service Layer — ReportService]
         │  • ValidationService validates input
         │  • FileHandler copies evidence → /uploads
         │  • FileHandler appends audit entry → logs.txt
         ▼
  [Repository Layer — ReportDAO via JDBC]
         │  • INSERT INTO reports (...)
         │  • Generates sequential report_id (R001…)
         ▼
  [MySQL Database — safevoice]
         │  Tables: reports, admin
         │
         │  ◄──── Admin Login (AdminDAO.authenticate)
         │
  [Admin Dashboard — JavaFX Controller]
         │  • ReportService.getAllReports()
         │  • Streams API filter/sort by category, priority, status, ID
         │  • LogService.filterLogs() reads logs.txt via Streams
         ▼
  [Admin Action — Update Status]
         │  • ReportDAO.updateStatus(Pending | In Progress | Resolved)
         │  • FileHandler.logEvent("Status updated: R00X → …")
         ▼
  [Student Track Report View]
         └── Fetches report + admin_notes by Report ID
```

### Layer Responsibilities

| Layer | Package | Responsibility |
|-------|---------|----------------|
| **Model** | `com.safevoice.model` | Domain entities (`Report`, `Admin`) and enums |
| **Repository** | `com.safevoice.repository` | JDBC connection pooling singleton, DAO SQL execution |
| **Service** | `com.safevoice.service` | Business rules, validation, file I/O, Streams filtering |
| **Controller** | `com.safevoice.controller` | JavaFX event handlers, Alert error dialogs |
| **View** | `com.safevoice.view` + `resources/fxml` | Scene navigation, FXML layouts, CSS styling |
| **Exception** | `com.safevoice.exception` | Typed errors for database and validation failures |
| **Util** | `com.safevoice.util` | Database bootstrap, shared services, alert helpers |

---

## Technology Stack

| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 17+ | Language runtime |
| JavaFX | 21.0.2 | Desktop UI (FXML + CSS) |
| MySQL Connector/J | 8.3.0 | JDBC database driver |
| MySQL / MariaDB | 8.x / 12.x | Relational persistence |
| Maven | 3.8+ | Build & dependency management |

---

## Database Schema

### Database: `safevoice`

#### Table: `reports`

| Column | Data Type | Constraints | Description |
|--------|-----------|-------------|-------------|
| `report_id` | `VARCHAR(10)` | **PRIMARY KEY** | Unique ticket ID (e.g. `R001`) |
| `title` | `VARCHAR(255)` | NOT NULL | Brief summary |
| `description` | `TEXT` | NOT NULL | Detailed incident description |
| `category` | `VARCHAR(50)` | NOT NULL, CHECK | Bullying, Harassment, Cheating, Facility Issue |
| `priority` | `VARCHAR(20)` | NOT NULL, CHECK | Low, Medium, High, Critical |
| `status` | `VARCHAR(20)` | NOT NULL, DEFAULT `'Pending'`, CHECK | Pending, In Progress, Resolved |
| `evidence_file` | `VARCHAR(500)` | NULL | Path to uploaded evidence |
| `admin_notes` | `TEXT` | NULL | Administrator response visible to user |
| `date_created` | `DATETIME` | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Submission timestamp |

#### Table: `admin`

| Column | Data Type | Constraints | Description |
|--------|-----------|-------------|-------------|
| `admin_id` | `INT` | **PRIMARY KEY**, AUTO_INCREMENT | Internal admin identifier |
| `username` | `VARCHAR(100)` | NOT NULL, UNIQUE | Login username |
| `password` | `VARCHAR(255)` | NOT NULL | Login password |

> **Initialization script:** `src/main/resources/sql/init.sql`  
> **Auto-bootstrap:** `DatabaseInitializer` creates the schema on first launch if tables are missing.

---

## Project Structure

```
safeVoice/
├── pom.xml                          # Maven build (JavaFX, MySQL, shade/assembly)
├── README.md
├── run.bat                          # Windows quick-launch script
├── scripts/
│   ├── setup-database.ps1           # Manual DB initialization
│   └── start-database.bat           # Start MariaDB/MySQL server
└── src/main/
    ├── java/com/safevoice/
    │   ├── SafeVoiceApp.java        # Application entry point
    │   ├── Launcher.java            # Shaded JAR entry point
    │   ├── controller/              # 6 JavaFX controllers
    │   ├── exception/               # DatabaseException, InvalidReportException
    │   ├── model/                   # Report, Admin, enums
    │   ├── repository/              # DatabaseConnection, ReportDAO, AdminDAO
    │   ├── service/                 # ReportService, AdminService, LogService, FileHandler
    │   ├── util/                    # DatabaseInitializer, ServiceFactory, AlertHelper
    │   └── view/                    # SceneNavigator, ViewPath
    └── resources/
        ├── application.properties   # JDBC connection settings
        ├── css/styles.css           # Global dark-theme stylesheet
        ├── fxml/                    # 6 FXML view definitions
        └── sql/init.sql             # Database DDL + seed admin account
```

---

## Installation & Setup

### Prerequisites

- **JDK 17 or higher** (JDK 21 recommended)
- **Maven 3.8+**
- **MySQL 8.x** or **MariaDB 12.x** running on port `3306`

### Step 1 — Clone the Repository

```bash
git clone https://github.com/Mekiya-mohammed/SafeVoice.git
cd SafeVoice
```

### Step 2 — Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/safevoice?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=YOUR_PASSWORD
```

> Leave `db.password` empty if your local MySQL/MariaDB root account has no password.

### Step 3 — Initialize the Database

**Option A — Automatic (recommended):** Launch the app; `DatabaseInitializer` creates the database and tables.

**Option B — Manual SQL:**

```bash
mysql -u root -p < src/main/resources/sql/init.sql
```

**Option C — PowerShell script (Windows):**

```powershell
.\scripts\setup-database.ps1 -Password "YOUR_PASSWORD"
```

### Step 4 — Start MySQL/MariaDB (if not running)

```powershell
# Windows — MariaDB example
.\scripts\start-database.bat
```

---

## Build & Run

### Development Mode (recommended)

```bash
mvn clean javafx:run
```

### Compile Only

```bash
mvn clean compile
```

### Package Executable Artifacts

```bash
mvn clean package
```

This produces:

| Artifact | Location | Description |
|----------|----------|-------------|
| Standard JAR | `target/safevoice-1.0.0.jar` | Compiled classes |
| Shaded JAR | `target/safevoice-1.0.0-executable.jar` | Fat JAR with MySQL driver |
| Assembly bundle | `target/safevoice-1.0.0-bundle.jar` | JAR with all dependencies |

Run the shaded JAR (JavaFX requires module path for full UI — use `javafx:run` for development):

```bash
java -jar target/safevoice-1.0.0-executable.jar
```

### Windows Quick Launch

Double-click `run.bat` or run:

```cmd
run.bat
```

---

## Default Credentials

| Portal | Username | Password |
|--------|----------|----------|
| **Admin Dashboard** | `admin` | `admin123` |

Student submissions require **no login**. Users track reports using their assigned Report ID.

---

## Team Contribution Breakdown

| Developer | Focus Area | Key Deliverables |
|-----------|------------|------------------|
| **Developer 1** | Models & Exceptions | `Report`, `Admin`, enums, `DatabaseException`, `InvalidReportException` |
| **Developer 2** | JDBC / Repository Layer | `DatabaseConnection`, `ReportDAO`, `AdminDAO`, SQL init script |
| **Developer 3** | Business Services | `ReportService`, `AdminService`, `ValidationService`, `ServiceFactory` |
| **Developer 4** | Streams & File I/O | `FileHandler`, `LogService`, `logs.txt` audit trail, `uploads/` evidence |
| **Developer 5** | JavaFX UI Integration | FXML views, 6 controllers, `SceneNavigator`, `styles.css`, `AlertHelper` |

---

## Features

| Feature | Description |
|---------|-------------|
| **Anonymous Submission** | Category, title, description, priority, optional evidence attachment |
| **Ticket Generation** | Sequential Report IDs with clipboard copy |
| **Track Report** | Lookup status and admin notes by Report ID |
| **Admin Authentication** | JDBC credential verification against `admin` table |
| **Case Management Dashboard** | Filterable `TableView`, ID search, status updates |
| **Audit Trail Panel** | Streams-filtered view of `logs.txt` in Admin Dashboard |
| **Error Handling** | Custom exceptions displayed via JavaFX `Alert(AlertType.ERROR)` |
| **Auto Database Bootstrap** | First-run schema creation via `DatabaseInitializer` |

---

## Runtime Artifacts

| File / Directory | Purpose |
|------------------|---------|
| `logs.txt` | Timestamped audit log of submissions and status changes |
| `uploads/` | Stored evidence file copies |

---

## License

Academic course project — BTS / SafeVoice Team, 2026.
"# SafeVoice" 
