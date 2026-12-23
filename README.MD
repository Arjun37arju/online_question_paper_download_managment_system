# Online Question Paper Download Management System

A web application for distributing exam question papers to college principals securely.
An Admin manages colleges, departments, subjects, principals and question papers.
A Principal signs in with a password and an emailed OTP, then downloads the paper inside a fixed time window.

## Features

**Admin**
- Manage colleges, department mappings, subjects and principals
- Approve principals (a password is emailed to them)
- Upload question papers and select the one to release
- Postpone exams and view download logs

**Principal**
- Login with Principal Code and password, followed by an email OTP (valid for 2 minutes)
- Download opens 60 minutes before the exam and closes 30 minutes after it starts
- Only subjects of the college's own departments (and common `ALL` subjects) can be downloaded
- Email notifications for downloads and exam changes

## Tech stack

Java (tested with 21), Spring Boot 4.0.1, Spring Security, Spring Data JPA, Thymeleaf, MySQL 8.4, Maven wrapper, Gmail SMTP.

## Requirements

- JDK 17 or newer
- MySQL 8
- A Gmail account with 2-Step Verification and an [App Password](https://myaccount.google.com/apppasswords)

## Setup

The commands below are for Windows PowerShell.

### 1. Get the code

```powershell
git clone <your-repository-url>
cd <repository-folder>
```

### 2. Create the database

Log in to MySQL as root and run (choose your own password):

```sql
CREATE DATABASE questionpaperdb;
CREATE USER 'questionpaper_app'@'localhost' IDENTIFIED BY 'choose-a-password';
GRANT ALL PRIVILEGES ON questionpaperdb.* TO 'questionpaper_app'@'localhost';
```

### 3. Set your credentials

No passwords are stored in this repository. Set them as environment variables in the window you will run the app from:

```powershell
$env:SPRING_DATASOURCE_USERNAME = "questionpaper_app"
$env:SPRING_DATASOURCE_PASSWORD = "your-database-password"
$env:SPRING_MAIL_USERNAME = "your-address@gmail.com"
$env:SPRING_MAIL_PASSWORD = "your-gmail-app-password"
```

These last only until the window is closed.

### 4. Run

```powershell
.\mvnw.cmd spring-boot:run "-Dmaven.test.skip=true"
```

Wait for `Started ...Application`. Tests are skipped because the test dependencies are not yet set up.

### 5. First-time data (only once)

The first run creates the tables. Then, in MySQL:

```sql
USE questionpaperdb;

INSERT INTO admin (admin_id, email, password)
VALUES ('ADMIN01', 'admin@example.com', '{noop}ChangeThisPassword');

INSERT INTO department_master (department_id, department_name) VALUES
('ALL', 'All Departments'),
('CS', 'Computer Science and Engineering'),
('EC', 'Electronics and Communication Engineering'),
('ME', 'Mechanical Engineering'),
('CE', 'Civil Engineering');
```

`{noop}` stores the Admin password as plain text. Use it for local testing only.

## How to use

| Page | Address |
|---|---|
| Admin login | http://localhost:8081/admin/login |
| Principal login | http://localhost:8081/principal/login |

The home page `/` has no page yet, so use the addresses above.

**As Admin**, in this order:
1. Add a college.
2. Map a department to the college.
3. Add a subject with its exam date and time.
4. Add a principal (each needs a unique code and mobile number) and click **Approve**.
5. Upload a question paper (PDF) and click **Select**.

**As Principal:**
1. Sign in with the Principal Code and the emailed password.
2. Enter the OTP sent to your email.
3. Open the download page and download when the countdown ends.

## Known limitations

- The Admin password is not encrypted.
- There is no limit on wrong password attempts.
- CSRF protection is disabled.
- Intended for learning and local use, not for real examinations.

## About this project

This was a college group project at Cauvery Polytechnic Gonikoppal.

**Team:** Jeevan V E, Arjun R, Vivek C R, Nithya N P, Krish K D

## Later updates (December 2026)

Arjun R restored the project on a fresh setup and improved it, with help from AI tools:

- Principal login checks a password before sending the OTP
- Fixed a flaw that allowed the OTP step to be skipped
- Principal passwords are stored encrypted and sent by email
- Login stops after 5 wrong OTPs
- Downloads are limited to the college's departments and the selected paper
- Removed email and database passwords from the current code
- Added setup instructions
