#  Zoo Management System

A console-based Zoo Management System written in **Java**, built around core Object-Oriented Programming concepts. It manages animals, staff, enclosures, feeding and food stock, vet records, and ticket sales, with role-based access and file-based (CSV) data storage.

---

## Table of Contents

- [Features](#features)
- [User Roles & Permissions](#user-roles--permissions)
- [OOP Concepts Used](#oop-concepts-used)
- [Project Structure](#project-structure)
- [Data Files](#data-files)
- [Getting Started](#getting-started)
- [Default Login](#default-login)
- [Validation Rules](#validation-rules)
- [Advantages](#advantages)
- [Limitations](#limitations)
- [Future Work](#future-work)
- [Team Members](#team-members)

---

## Features

### 🐾 Animal Management
- Add, view, search, update, and remove animals
- Three animal types: **Mammal**, **Bird**, **Reptile**
- Each animal has a default sound (polymorphism) and an optional custom sound
- Auto-generated unique IDs (`ANM-101`, `ANM-102`, ...)
- Enclosure capacity check before adding or moving an animal

### 👨‍🔧 Staff & Enclosure Management
- Add, view, search, and remove staff (**Keeper** / **Vet**)
- Staff are registered with an NID or Passport number
- Add, rename, update capacity, remove, and view enclosures
- Assign a Keeper to an enclosure
- Enclosure overview showing which animals live in each enclosure
- Cannot delete an enclosure that still has animals, and cannot reduce capacity below the current animal count

### 🍖 Feeding & Health Tracking
- Feed one animal or all animals at once
- Food stock for Meat, Fruits, Seeds, and Plants
- Low-stock alerts, estimated days of food remaining, and expiry warnings
- Stock entry and expiry history
- Feeding records and vet checkup records

### 🎟️ Ticket Sales & Reports
- Sell Adult (200 Tk) and Child (100 Tk) tickets
- Today's tickets and revenue, all-time revenue, daily report, and report search by date

### 🔐 Authentication & Safety
- Login and registration system
- Passwords are stored as **SHA-256 hashes**
- Staff can only register if an Admin has already added them
- Automatic background backup every 30 seconds, plus a backup on exit
- Corrupted or duplicate CSV rows are skipped safely when loading

---

## User Roles & Permissions

|                           Feature         | Admin | Keeper | Vet |
|-------------------------------------------|:----: |:------:|:---:|
| Add / Update / Remove Animal              | ✅    | ❌    | ❌ |
| View / Search Animal, Hear Sound          | ✅    | ✅    | ✅ |
| Staff & Enclosure Management              | ✅    | ❌    | ❌ |
| Feed animals, Food stock, Feeding records | ✅    | ✅    | ❌ |
| Vet checkup, Vet records                  | ✅    | ❌    | ✅ |
| Ticket Sales & Reports                    | ✅    | ❌    | ❌ |

---

## OOP Concepts Used

- **Abstraction:** `Animal` and `Person` are abstract classes
- **Inheritance:** `Mammal`, `Bird`, `Reptile` extend `Animal`; `Zookeeper` extends `Person`
- **Polymorphism:** each animal type overrides `defaultSound()`
- **Encapsulation:** private fields with getters and setters
- **Inner class:** `Enclosure.EnvironmentStatus`
- **Custom exception:** `InvalidInputException`
- **Multithreading:** a daemon thread performs automatic backups
- **Collections:** `ArrayList` and `HashMap`
- **File handling:** CSV read/write with `java.io` and `java.nio`

---

## Project Structure

Everything is in a single file, `Main.java`, organized into these sections:

```
Main.java
├── Model Classes     Animal, Mammal, Bird, Reptile, Person, Zookeeper,
│                     Enclosure, FeedingSchedule
├── Util Classes      InvalidInputException, CsvUtil, PasswordUtil, Validator,
│                     IdGenerator, InputReader, FileHandler
├── Service Classes   AuthService, AnimalManager, ZookeeperManager,
│                     EnclosureManager, FeedingService, ReportService
└── Menu & Main       Menu (console UI), Main (entry point + backup thread)
```

---

## Data Files

The program creates these CSV files automatically in the working directory:

| File | Purpose |
|---|---|
| `users.csv` | Login accounts (hashed passwords) |
| `zoo_animals.csv` | Animals |
| `staff.csv` | Staff and verification documents |
| `enclosures.csv` | Enclosures |
| `food_stock.csv` | Current food stock and expiry dates |
| `food_history.csv` | Food stock entry history |
| `feeding_records.csv` | Feeding records |
| `vet_records.csv` | Vet checkup records |
| `revenue.csv` | Daily tickets and revenue |
| `id_counters.csv` | ID counters for animals and staff |

Backups are saved in `backup/<yyyyMMdd_HHmmss>/`.

> ⚠️ **Note:** `staff.csv` and `users.csv` contain personal data. It is recommended to add all `*.csv` files and the `backup/` folder to `.gitignore` before pushing to GitHub.

---

## Getting Started

### Requirements
- **JDK 14 or higher** (the code uses switch expressions; JDK 17+ recommended)

### Compile & Run

```bash
git clone https://github.com
cd Zoo-Management-System

javac Main.java
java Main

```

---

## Default Login

On first run, a default Admin account is created:

| Username | Password  |
|----------|-----------|
| `admin`  | `admin123`|

**Keeper / Vet registration:**
1. Log in as Admin and add the staff member (Staff & Enclosure Management → Add Staff). A Staff ID such as `STF-101` is generated.
2. On the login screen choose **Register**, then enter a username, a password, and that Staff ID.

---

## Validation Rules

- **NID:** 10, 13, or 17 digits
- **Passport:** 1–2 letters followed by 6–8 digits (e.g. `A1234567`, `AB123456`)
- **Role:** `Keeper` or `Vet`
- **Diet / Food type:** `Meat`, `Fruits`, `Seeds`, or `Plants`
- **Dates:** `YYYY-MM-DD`
- Names and text fields cannot be empty; ages, capacities, and quantities must be positive

---

## Advantages

- **Role-based access:** Admin, Keeper, and Vet each see only the menus they are allowed to use
- **Persistent data:** everything is saved in CSV files, so data survives restarts
- **Automatic backup:** a background thread backs up all data every 30 seconds and on exit
- **Safe password storage:** passwords are stored as SHA-256 hashes, never as plain text
- **Strong input validation:** invalid numbers, dates, roles, diets, and NID/Passport formats are rejected with clear messages
- **Data integrity checks:** duplicate IDs, full enclosures, and corrupted CSV rows are detected and skipped
- **Smart stock monitoring:** low-stock alerts, expiry warnings, and estimated days of food remaining
- **Clean OOP design:** abstraction, inheritance, polymorphism, and encapsulation make the code easy to extend
- **No external dependencies:** runs with plain Java, no libraries or database setup needed

---

## Limitations

- **Console only:** there is no graphical or web interface
- **CSV storage:** not suitable for large data or multiple users working at the same time
- **Single-user:** only one person can use the program at a time
- **Format-only ID check:** NID/Passport numbers are checked for format, not verified as genuine
- **Basic password security:** SHA-256 without salt, and the default Admin password is publicly known until changed
- **No password reset or change option** after registration
- **Fixed ticket prices:** Adult 200 Tk and Child 100 Tk are hard-coded in the source
- **Limited editing:** staff details cannot be edited (only added or removed), and one food expiry date is stored per food type
- **Commas are replaced:** commas in names and notes are converted to semicolons because of the CSV format
- **Single source file:** all classes are in `Main.java`, which makes a large project harder to maintain

---

## Future Work

- **NID / Passport verification for staff:** currently the system only checks that the NID or Passport number has a valid *format*. In a future version, staff identity will be properly verified, for example by checking the number against an official database or API, or by document upload and Admin approval, before the staff member is added.
- Replace CSV files with a proper database (MySQL / SQLite)
- Add a graphical user interface (JavaFX / Swing) or a web interface
- Stronger password security (salted hashing such as bcrypt) and a forced change of the default Admin password
- Split `Main.java` into separate files and packages
- Support for more animal categories and ticket types

---

## Team Members & Contributions

| Name | Student ID | Contributions |
|---|---|---|
| Abida Yeasmin Asifa | 20255103182 | Domain models, animal management, CSV file handling, and report writing |
| Sanjidah Afrin | 20255103185 | Staff & enclosure management, feeding/vet tracking, revenue reporting, and testing |
| Humayra Hossan Jeba | 20255103166 | Input validation, custom exceptions, console menu system, and auto-backup thread |

Developed as a university OOP course project.


Developed as a university OOP course project.
