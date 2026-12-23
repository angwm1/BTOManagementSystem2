# BTO Management System

A command‐line Java application for managing Build-To-Order (BTO) flat applications, officer registrations, and project lifecycle for HDB staff and applicants.

This system was built for the SC2002 Object‐Oriented Design & Programming course at Nanyang Technological University (Semester 2, 2024/2025).

---

## Table of Contents

1. [Features](#features)  
2. [Prerequisites](#prerequisites)  
3. [Setup & Build](#setup)  
4. [Running the Application](#running-the-application)  
5. [Javadoc](#javadoc)  

---

## Features

- **Multi‐role login**: Applicants, HDB Officers, and Managers each have tailored menus and workflows.  
- **Applicant capabilities**: View/apply/withdraw from projects, manage enquiries, view application status, and book a flat when successful.  
- **Officer capabilities**: Everything an applicant can do, plus register to handle projects, view/respond to project enquiries, and process bookings.  
- **Manager capabilities**: Create/edit/delete BTO projects, toggle visibility, approve/reject applications & withdrawals, manage officer registrations, reply to enquiries, and generate summary reports.  
- **Project filtering**: Applicants can filter by neighborhood or flat type; eligibility constraints enforced (age, marital status).  
- **Persistence via Excel**: Loads initial users and projects from `.xlsx` files using Apache POI—no database required.  
- **Clean CLI**: Interactive menus based on role, all in a terminal-based interface.

---

## Booking Rules

- Singles aged 35 and above can apply for 2-Room flats only. Married applicants aged 21 and above can apply for any flat type.
- A manager cannot approve more applications than there are units, or more officers than there are slots.
- Only an officer approved for the project can book a flat, and only for the flat type the applicant applied for.
- A withdrawal is a request. When the manager approves it, a booked flat goes back to the project.

---

## Prerequisites

- **Java 17** (JDK)  
- **Maven 3+**  
- A terminal (Windows CMD/PowerShell, macOS Terminal, Linux shell)

---

## Setup

Build the project and run the tests:

```bash
mvn test
```

---

## Running the Application

Run `edu.ntu.bto.Main` from your IDE, with the project folder as the working directory so it can find `data/`. Sample logins are in the Excel files in `data/`. Type `exit` at the NRIC prompt to quit.

---

## Javadoc

Run `mvn javadoc:javadoc`. The pages are written under `target/`.
