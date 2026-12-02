# Student Expense Tracker

CSC 151 Java Final Project

Developer: Chinonso Daniel Chilakah

## Purpose
A desktop application for students to record income and expenses and track their remaining balance.

## Features
- Add income and expenses with a description and amount.
- View transaction history and automatic totals.
- Delete selected transactions.
- Save and reload transactions automatically.
- Display error messages for invalid inputs and file errors.

## Java concepts
- Classes and objects: Transaction encapsulates the description, type and amount. ExpenseTracker manages records. Main creates the Swing interface.
- Exception handling: try/catch handles invalid numeric input, validation errors and file I/O failures.
- Collections: ArrayList stores a variable number of Transaction objects.
- File I/O: Files.readAllLines and Files.write load and save records in transactions.txt.
- Additional: Swing graphical interface and event listeners; BigDecimal for precise monetary calculations.

## Setup and running
Requires JDK 11 or newer and a graphical desktop. No external dependencies.
Open a terminal in the folder containing the Java files and run:

```sh
javac Transaction.java ExpenseTracker.java Main.java
java Main
```

Enter a description and a positive amount (up to two decimal places), then click Add income or Add expense. Select a table row and click Delete selected to remove it. Data is stored in transactions.txt in the current working directory. Use the same directory each time. The folder must be writable.

## Source files
- Transaction.java: one financial record and validation.
- ExpenseTracker.java: collection, totals and persistent storage.
- Main.java: graphical interface and event handling.
- TrackerTest.java: automated tests of the tracker logic.

## Running tests

```sh
javac Transaction.java ExpenseTracker.java TrackerTest.java
java TrackerTest
```

## AI assistance
ChatGPT generated the initial implementation and documentation. The developer is responsible for reviewing, testing and explaining the code before submission.
