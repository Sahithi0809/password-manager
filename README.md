# Password Manager

A secure and modern Password Manager built using Java, MySQL, HTML, CSS, and JavaScript.

## Features

- User Registration and Login
- Save Passwords Securely
- Edit Saved Passwords
- Delete Passwords
- Search Passwords
- Copy Password to Clipboard
- Password Strength Indicator
- Dark Mode / Light Mode
- Responsive Professional UI

## Technologies Used

### Frontend
- HTML
- CSS
- JavaScript

### Backend
- Java
- HTTP Server

### Database
- MySQL

## Project Structure

```text
password-manager/
│
├── backend/
│   ├── Main.java
│   ├── DBConnection.java
│   └── mysql-connector-j-9.7.0.jar
│
├── frontend/
│   ├── index.html
│   ├── register.html
│   ├── dashboard.html
│   ├── style.css
│   └── script.js
│
└── README.md
```

## How to Run

1. Start MySQL server
2. Create database and tables
3. Run backend server:

```bash
javac Main.java
java Main
```

4. Open `index.html` in browser

## Future Improvements

- AES Password Encryption
- OTP Verification
- Password Generator
- Auto Logout Session
- Cloud Sync

## Author

Sahithi