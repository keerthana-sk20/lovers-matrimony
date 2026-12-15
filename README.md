# Lovers Matrimony ❤️

“Two Hearts. One Connection. Endless Possibilities.”

A responsive React website and Spring Boot REST API for adults (18+) to build profiles, discover members, send connection requests, match mutually, and message after matching. MongoDB stores account and connection data.

The public demo website is hosted on GitHub Pages at **https://keerthana-sk20.github.io/lovers-matrimony/**. The `gh-pages` branch contains its generated static files.

## Project structure

```text
index.html
src/                         React + Vite frontend
  App.jsx                    Landing page, auth forms, discovery and profile preview
  main.jsx                   React entry point
  styles.css                 Responsive styling and motion
backend/
  pom.xml                    Spring Boot / Java dependencies
  src/main/java/...          REST API, validation, security and MongoDB models
  src/main/resources/
    application.properties  MongoDB, JWT, mail and upload configuration
```

## Requirements

- Node.js 20.19+ or 22.12+
- Java 21
- Maven 3.9+
- MongoDB running locally (or provide a MongoDB-compatible URI)

## Run locally

Start MongoDB, then open a PowerShell terminal in `backend` and configure the local API:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/lovers_matrimony"
$bytes = New-Object byte[] 48
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:MAIL_MODE = "console"
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. In a second terminal at the project root:

```powershell
npm install
Copy-Item .env.example .env.local
npm run dev
```

Open the Vite URL (usually `http://localhost:5173`). The GitHub Pages site and local preview without an API use visibly labeled sample profiles; those profiles cannot receive connection requests. To connect a local backend, make sure `.env.local` contains `VITE_API_BASE_URL=http://localhost:8080/api`. The static public website does not make the MongoDB API publicly available.

Build and test:

```powershell
npm run build
Set-Location backend
mvn test
```

To republish the website after frontend changes, run `npm run build:pages`, then publish the contents of `dist` to the `gh-pages` branch. The frontend source and backend remain in `main`.

## Deploy the demo on Render

The root `render.yaml` defines a free Render static site for the demo. Connect this GitHub repository from the [Render Blueprint dashboard](https://dashboard.render.com/blueprints/new), select `main`, review the service, and click **Deploy Blueprint**. Render will show the new `onrender.com` URL after deployment. This deploys the frontend demo only; the API still needs a separately hosted service and MongoDB-compatible database before real accounts can work.

## API overview

- `POST /api/auth/register`, `GET /api/auth/verify`, `POST /api/auth/resend-verification`
- `POST /api/auth/login`, `POST /api/auth/forgot-password`, `POST /api/auth/reset-password`
- `GET/PUT /api/users/me`, `POST /api/users/me/profile-picture`
- `GET /api/discovery?minAge=18&maxAge=35&gender=Woman&location=Chennai&interest=Travel`
- `POST /api/connections/{userId}`, `GET /api/connections/requests`, `PATCH /api/connections/{requestId}`
- `GET /api/matches`, `GET/POST /api/matches/{userId}/messages`
- `POST/DELETE /api/users/{userId}/block`, `POST /api/users/{userId}/report`
- Admin-only: `GET /api/admin/users`, `GET /api/admin/reports`, and moderation `PATCH` endpoints

Send the JWT returned from login as `Authorization: Bearer <token>` for protected endpoints. Public profiles never include email addresses. Registration and discovery enforce the 18+ rule on the server; passwords use BCrypt, and unverified or suspended accounts cannot authenticate. Chats require accepted connection requests in both directions and are blocked after either member blocks the other.

## Email, images, and production

`MAIL_MODE=console` is a development-only email adapter: verification and password-reset links are written to the API log. For real accounts, use `MAIL_MODE=smtp` and configure `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, and `MAIL_SMTP_STARTTLS`. Never use console mail mode in production.

Profile images can be uploaded as JPEG or PNG up to 5 MB; local files are stored under `backend/uploads` by default. Configure `UPLOAD_DIR` and `PUBLIC_BASE_URL` as appropriate for the deployment. Use private object storage/CDN for a production deployment.

The first account is not an administrator. Grant an administrator role through a trusted, access-controlled MongoDB operations workflow; public registration cannot assign roles.

GitHub Pages hosts only the demo frontend, not the Spring Boot API or MongoDB. Before enabling real registrations, deploy the API and MongoDB to a secure hosting provider, configure `VITE_API_BASE_URL` as a GitHub Actions variable, and restrict `WEB_ORIGIN` to the actual website URL. Add and verify production SMTP, TLS/HTTPS, rate limiting, abuse monitoring, managed image storage, database backups, deployment secrets, a reviewed privacy policy and terms, and operational procedures. The current chat API stores private messages and timestamps but does not implement realtime delivery. The website is an MVP, not a fully audited production service. Replace the contact email composer with Subasri M.'s confirmed company email before publication.
