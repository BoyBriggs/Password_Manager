# Project Lockness - Password Vault
### Team: 
Scott Schuster, Noah Reimer, Jonah Russell, Sam Brigham, Megan Wulf, Miles Heiss

## Overview
Project Lockness is a secure, JavaFX-based password vault designed to store, manage, and generate a user's passwords safely. The README summarizes the system's functional and non-functional requirements to guide development and testing.

## Requirements Summary

### Functional Requirements
**Authentication**
* **FN-IN-01:** Support account creation using a username and password.
* **FN-IN-02:** Require successful login to access the password vault.

**Account & Credential Management**
* **FN-IN-03:** 
  * Display filtered usernames after proper authentication.
  * Provide a _Forgot Password_ recovery mechanism.
  
**Password Storage / Vault Management**
* **FN-IN-04:** Allow users to **add**, **update**, and **delete** stored passwords.

**Password Generation**
* **FN-IN-05:** Provide a password generator with customizable criteria:
  * Length
  * Symbols
  * Numbers
  * Uppercase and lowercase letters

**Security**
* **FN-IN-06:** Encrypt the user's master password.

### Non-Functional Requirements
**User Experience**
* **NFN-IN-01:** Interface must be intuitive and require little to no training.

**Security**
* **NFN-IN-02:** Passwords must never be stored in plaintext.

**Availability & Performance**
* **NFN-IN-03:** Application must allow access while offline.
* **NFN-IN-04:** Provide **99.9% uptime**.
* **NFN-IN-06:** Vault should open **within 5 seconds** of request.

**Capacity**
* **NFN-IN-05:** Should support storage of at least **100 credentials**.

**Technology Standards**
* **NFN-IN-07:** Application shall be built in **JavaFX** and follow general best-practice coding standards.

## Installation
This program requires the installation of compatible versions of Java SDK and JavaFX. For example, if using Java JDK-21,
use JavaFX-21 as well. If using JavaFX 25, then you will need Java JDK-23. If these do not match, an error similar to
"Unsupported major.minor version 67.0" will display, and this is the most common error. 

The Gitlab repository should have all files in the correct structure to just clone the directory and run the program.
If you are unsure, or there is an issue, follow the project structure shown below in your choice of IDE:

LockNess/

├── src/com/lockness/

│   ├── main/Main.java

│   ├── auth/

    │   ├── User.java
    │   └── UserManager.java

│   ├── security/

    │   └── CryptoMgr.java         

│   ├── storage/

    ├── JsonStorageManager.java     
    └── UserStorageManager.java     

│   ├── model/

       │   ├── PasswordEntry.java
       │   └── PasswordVault.java

│   ├── utils/PasswordGenerator.java

│   └── ui/

       │  ├── PasswordGeneratorUI.java
       │  ├── AddNewUnPw.java
       │  ├── ViewPasswordsUI.java
       │  └── ImportPasswordsUI.java    

├── resources/images/

       │   └── LockNess_Team_Logo.jpg

└── vault_data/                     ← (Created Once Run)

       ├── users.json                      
       └── alice_vault.json                

## Usage
Use examples liberally, and show the expected output if you can. It's helpful to have inline the smallest example of usage that you can demonstrate, while providing links to more sophisticated examples if they are too long to reasonably include in the README.