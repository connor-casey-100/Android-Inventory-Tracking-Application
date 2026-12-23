# Android Inventory Tracking Application

This is an Android app I first built for **CS 360 (Mobile Architecture and Programming)** and later upgraded as a personal project. At first, it was just a basic local tracker with SQLite and SMS alerts when stock hit zero. Now it's split up better, faster to search and sort, and safer with logins.

## What It Does

* Lets users sign up and log in with local accounts.
* Shows inventory items in a grid where you can add new items, bump quantities up or down, and delete items.
* Supports SMS out-of-stock alerts (when enabled and permitted on the device).
* Lets you search and sort items on the screen instead of digging through everything manually.

## What Changed in the Capstone Upgrades

* **Software Engineering & Design:** Moved logic out of large Activity files toward an MVC setup and updated the UI to Material Design 3.
* **Data Structures & Algorithms:** Added an `InventoryCache` (using a `HashMap`) for fast *O*(1) lookups and an `InventorySorter` (using QuickSort, roughly *O*(*n* log *n*) on average) to sort by name or quantity.
* **Databases & Security:** Switched away from plain-text passwords to SHA-256 hashing with a random 16-byte salt (`SecureRandom`), and split database calls into `UserDao` and `InventoryDao`.

## Tech Stack

* Android (Java)
* SQLite
* RecyclerView & Material Design 3

## How to Run It

1. Clone the repo and open it in Android Studio.
2. Let Gradle sync.
3. Run it on an emulator or Android device.
