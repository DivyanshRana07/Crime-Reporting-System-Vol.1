# 🚨 Crime Reporting System (Vol. 1)

A **console-based Java application** for reporting and managing crime cases with three roles:
**Citizen**, **Police Officer**, and **Admin**.

---

## ✨ Why this project?

This project simulates a basic digital policing workflow:
- Citizens can register/login and report cases
- Admins can review and assign cases
- Officers can view assigned cases and update status

It is designed as a learning project for **Core Java + OOP + file handling**.

---

## 🧩 Core Features

### 👤 Citizen Portal
- Citizen registration and login
- Report a new crime with:
  - Crime details
  - Suspect(s)
  - Victim(s)
  - Witness(es)
- View personal case history and full case details

### 👮 Police Officer Portal
- Officer login
- View assigned cases in summary table
- Open full case details by case ID
- Update status of assigned cases

### 🛡️ Admin Portal
- Admin login
- View all officers
- View all crime reports
- Assign case to officer
- Clear completed/resolved cases

---

## 🧠 Important Concepts Used

- **Object-Oriented Programming (OOP)**  
  Classes like `Citizen`, `PoliceOfficer`, `Admin`, `CrimeReports`, `Suspect`, `Victim`, `Witness`.

- **Inheritance & Abstraction**  
  `Admin` and `PoliceOfficer` extend abstract base class `User`.

- **Encapsulation**  
  Private fields with controlled access through constructors/getters/setters.

- **Role-based flow design**  
  Separate logic and menus for Citizen, Officer, and Admin portals.

- **Input validation**  
  Centralized checks in `InputValidator` for:
  - ID format
  - phone number
  - email
  - date
  - password

- **File-based persistence (no database)**  
  Data is stored in text files such as:
  - `Citizen_details.txt`
  - `Crime_Reports.txt`
  - `admins.txt`
  - `officers.txt`

- **String parsing & custom serialization**  
  Crime reports are serialized and parsed with the custom delimiter `|~|`.

---

## 🗂️ Project Structure

```text
Crime-Reporting-System-Vol.1/
├── CRS/
│   └── src/
│       ├── Admins/
│       │   └── Admin.java
│       ├── Citizens/
│       │   ├── Citizen.java
│       │   ├── CitizenFunctionalities.java
│       │   ├── CrimeReportingSystem.java   <-- Main class
│       │   ├── InputValidator.java
│       │   ├── Suspect.java
│       │   ├── Victim.java
│       │   └── Witness.java
│       ├── CrimeReports/
│       │   ├── CrimeReports.java
│       │   └── ReportsManager.java
│       ├── PoliceOfficers/
│       │   └── PoliceOfficer.java
│       └── User/
│           └── User.java
├── Citizen_details.txt
├── Crime_Reports.txt
├── admins.txt
└── officers.txt
```

---

## ⚙️ How to Run

### 1) Prerequisite
- Java JDK 8+ installed

### 2) Compile
From repository root:

```bash
cd CRS/src
javac Citizens/*.java Admins/*.java PoliceOfficers/*.java CrimeReports/*.java User/*.java
```

### 3) Run
```bash
java Citizens.CrimeReportingSystem
```

---

## 🔄 High-Level Workflow

1. User selects role (Citizen / Officer / Admin)
2. Authenticates with ID + password
3. Performs role actions:
   - Citizen → report crime
   - Admin → assign case
   - Officer → update status
4. Records are updated in text files

---

## 🚧 Current Limitations

- Text-file storage (no SQL/NoSQL database)
- Plain-text credential storage (for learning/demo use only)
- Single-machine local execution (no network API/UI)

---

## 🌱 Suggested Future Improvements

- Move storage to relational database (MySQL/PostgreSQL)
- Password hashing and stronger authentication
- GUI/Web interface
- Case priority/scoring automation
- Audit logs and analytics dashboard

---

## 👨‍💻 Author

Developed by contributors of this repository.

