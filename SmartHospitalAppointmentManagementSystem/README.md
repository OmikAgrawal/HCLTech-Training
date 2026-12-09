# Smart Hospital Appointment Management System

A console-based Java application for managing doctors, patients, and appointments.

## Requirements

- Java 25 or any Java version that supports text blocks, records, sealed interfaces, and switch expressions

## Run

From the repository root:

```bash
javac SmartHospitalAppointmentManagementSystem/SmartHospitalAppointmentManagementSystem.java
java -cp . SmartHospitalAppointmentManagementSystem.SmartHospitalAppointmentManagementSystem
```

## Features

- Display all doctors
- Search doctors by specialization
- Search patients by ID
- Book appointments
- Display appointments
- Search appointments by ID
- Cancel appointments
- Display today's appointments
- Generate the hospital report
- Generate the asynchronous report
- Filter doctors with fees above Rs.600
- Sort doctors by consultation fee

The application prevents duplicate bookings for the same doctor, date, and time.
