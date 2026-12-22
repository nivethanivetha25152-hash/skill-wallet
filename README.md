# Skill Wallet – Java Full Stack Project

A starter full-stack skill exchange platform built with Java 21, Spring Boot 3.4.2, Spring Data JPA, Spring Security, Google OAuth2, MySQL, HTML, CSS and JavaScript.

## Included features
- Email/password registration and login
- Google OAuth2 sign-in (requires your own Google OAuth credentials)
- User profile and teach/learn skill fields
- Publish and search skills
- Send learning requests; teacher can accept or decline
- Personal chat is available only after a request is accepted
- Chat supports questions about topics, timings, resources and the learning process
- Session booking with optional Google Meet / Zoom link
- Learning points wallet (starter balance and adjustment API)
- Notifications for new requests and request status
- Responsive dashboard UI

## Requirements
- JDK 21
- Maven 3.9+
- MySQL 8+

## Run locally
1. Create a database (or allow the app to create it):
   ```sql
   CREATE DATABASE skill_wallet;
   ```
2. Open the project folder in VS Code or IntelliJ.
3. Set MySQL credentials. Default is `root` with an empty password. Better use environment variables:
   - Windows PowerShell:
     ```powershell
     $env:DB_USERNAME="root"
     $env:DB_PASSWORD="your_mysql_password"
     ```
4. Run:
   ```bash
   mvn spring-boot:run
   ```
5. Open http://localhost:8080

## Configure Continue with Google
Google sign-in cannot work until you create OAuth credentials for your own application:
1. Open Google Cloud Console: https://console.cloud.google.com/
2. Create/select a project and configure the OAuth consent screen.
3. Create an OAuth Client ID with application type **Web application**.
4. Add this authorized redirect URI exactly:
   `http://localhost:8080/login/oauth2/code/google`
5. Set environment variables before starting Spring Boot:
   - `GOOGLE_CLIENT_ID`
   - `GOOGLE_CLIENT_SECRET`
6. Restart the app and click **Continue with Google**.

Never commit your client secret to GitHub. For deployment, add your deployed callback URL in Google Cloud Console too.

## Main API endpoints
- `POST /api/auth/register` – `{ "name":"...", "email":"...", "password":"..." }`
- `POST /api/auth/login` – `{ "email":"...", "password":"..." }`
- `GET /api/skills` and `GET /api/skills?q=java`
- `POST /api/skills` – teacherId, title, category, level, description
- `POST /api/requests` – learnerId, skillId, note
- `GET /api/requests/user/{userId}`
- `PUT /api/requests/{requestId}/ACCEPTED` (or REJECTED / COMPLETED)
- `GET /api/chat/{requestId}`
- `POST /api/chat/{requestId}` – senderId, message (accepted requests only)
- `POST /api/sessions` – requestId, scheduledAt (ISO local date-time), meetingLink
- `GET /api/wallet/{userId}`
- `GET /api/notifications/{userId}`

## Important development notes
This is a runnable learning-project foundation, not a production-ready identity/payment system. The starter UI keeps the current user ID in browser local storage and the demo email/password API is intentionally simple. Before public deployment, add server-side authenticated user sessions/JWT, ownership checks on every endpoint, validation, rate limiting, message authorization, wallet transaction ledger and tests. Google OAuth login uses Spring Security's OAuth2 flow, but the UI's local demo user selection should be connected to a secure server-side session in the next hardening step.

The wallet currently starts with 10 points and exposes a basic adjustment endpoint for development. Do not treat points as money or enable real payments without a proper ledger and safeguards.
