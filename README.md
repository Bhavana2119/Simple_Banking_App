# Simple Banking Application

A console-based banking application written in Java that supports account registration, secure authentication, core banking transactions, and persistent file storage.

## Features
Account Registration & Login:Create accounts (usernames 3–20 characters, passwords 6+ characters) with salted SHA-256 password hashing and a 3-attempt login lockout.
Core Banking Operations:Deposit funds, withdraw funds, and check current account balances in real time.
Persistent Transaction History: Automatically timestamps and logs every deposit and withdrawal, saving account state and history to `bank-data.txt` across sessions.
Input Validation:Rejects non-numeric amounts, negative/zero values, invalid menu selections, and overdraft attempts.

## Project Structure
Simple_Banking_App/
├── src/
│   ├── Main.java          # Console UI, menu navigation, and user input handling
│   ├── Bank.java          # Account management, authentication, and file persistence
│   ├── Account.java       # Account balance operations and transaction tracking
│   └── Transaction.java   # Timestamped transaction model
├── .gitignore             # Ignores compiled classes (out/) and local data (bank-data.txt)
└── README.md

    mkdir -p out && javac -d out src/*.java
    java -cp out Main

