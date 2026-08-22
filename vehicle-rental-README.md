# 🚗 Vehicle Rental Management System

A desktop vehicle rental application built in Java Swing — supports renting cars, buses, and trucks with type-specific pricing logic, customer management, payment processing, and an admin fleet-management panel.

---

## 📌 Overview

This project simulates a real-world vehicle rental service end-to-end: browsing available vehicles, renting them for a chosen number of days, processing payment (cash or card), returning vehicles, and — on the admin side — adding/removing fleet vehicles through a login-gated panel.

## 🛠️ Tech & Design

- **Language:** Java (Swing for GUI)
- **OOP Design:** Abstract `Vehicle` base class extended by `Car`, `Bus`, and `Truck`, each with its own rental cost calculation (e.g. AC surcharge for cars, capacity surcharge for buses, load surcharge for trucks)
- **Payment abstraction:** Abstract `Payment` class with `CashPayment` and `CardPayment` implementations (card numbers are masked for display)
- **Custom UI components:** Rounded panels, pill-style buttons, and a themed color palette built from scratch on top of Swing

## ✨ Features

- Browse available vehicles by type with live pricing
- Rent a vehicle for a custom number of days, with cost calculated per vehicle type's rules
- Process payment via cash or card (masked card number)
- Return rentals and track rental history
- **Admin panel:** authenticate, view the full fleet, add new vehicles (Car/Bus/Truck) with type-specific specs, and remove vehicles

## 📁 Structure

Single-file architecture (`Project.java`) containing domain classes (Vehicle hierarchy, Payment hierarchy, Customer, Rental), a rental manager, and the full Swing UI layer.

## 🚀 How to Run

```
javac Project.java
java Project
```

---

*Semester project — object-oriented design practice (COMSATS University Islamabad).*
