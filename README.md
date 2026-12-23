# Android Inventory Tracking Application

An Android app for managing inventory items locally using SQLite, with user authentication and an SMS alert settings screen.

This project started in **CS 360: Mobile Architecture and Programming** and was later refactored to improve its code structure, performance, and security.

## Features
- **Local Inventory Management:** Add, update, and track inventory items using an on-device SQLite database.
- **SMS Settings & Permission Flow:** Configure a 10-digit phone number, toggle SMS alerts in `SharedPreferences`, and request/manage `SEND_SMS` runtime permissions (outgoing SMS dispatch is not yet wired up in `SmsSettingsActivity`).
- **Fast Search & Sorting:** Search items quickly in memory and sort your inventory list by item name or quantity.
- **User Authentication:** Login flow using SHA-256 hashing with per-user salts instead of plaintext storage.
- **Modern UI:** Updated screens built with Material Design 3 components.

## What I Improved (and Why)

### 1. Code Structure & UI
- Refactored the codebase using **Model-View-Controller (MVC)** to separate UI screens from app logic and data handling.
- Updated components to follow **Material Design 3** guidelines, including `activity_sms_settings.xml` and `SmsSettingsActivity`.

### 2. Performance & Sorting
- Added an in-memory **`InventoryCache`** backed by a `HashMap` to reduce repeated disk reads and support **O(1)** lookups.
- Built an **`InventorySorter`** class using a custom **QuickSort** algorithm (**O(n log n)** average time complexity) for sorting by name or quantity.

### 3. Database & Security
- Replaced plaintext password storage with **SHA-256 hashing** and unique **16-byte salts** generated with `SecureRandom`.
- Split database queries into dedicated DAOs (**`UserDao`** and **`InventoryDao`**).

## Tech Stack
- **Language:** Java
- **Platform:** Android Studio
- **Database:** SQLite, `SharedPreferences`
- **UI:** Material Design 3, ConstraintLayout
- **Architecture:** MVC, DAO pattern
- **Security:** SHA-256, `SecureRandom` (16-byte salted hashing), runtime permission checks
