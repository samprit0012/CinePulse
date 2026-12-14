# 🎬 CinePulse

### Discover stories. Save favorites. Preview premium films.

CinePulse is a movie-streaming **demonstration project** with viewer and admin accounts, a searchable catalog, favorites, premium previews, and optional Razorpay checkout.

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?logo=springboot&logoColor=white)
![Frontend](https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JavaScript-E34F26?logo=html5&logoColor=white)
![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20TiDB-4479A1?logo=mysql&logoColor=white)

> [!IMPORTANT]
> This is a learning/demo project, not a commercial streaming service. Use only video and artwork you have permission to publish. Premium access in the app demonstrates subscription gating; it does not provide DRM or content licensing.

## ✨ Highlights

- 🎞️ Browse and search a curated movie catalog.
- ⭐ Save favorites and manage your viewer profile.
- 🔐 Register, sign in, update passwords, and request email password-reset links.
- 👑 Explore premium previews with subscription access controls.
- 🛠️ Manage movies and viewer accounts with the admin studio.
- 💳 Optionally configure Razorpay checkout.
- 🖥️ Run the separate Java Swing desktop demo.

## 📚 On this page

- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Run locally](#run-locally)
- [Deploy a free demo](#deploy-a-free-demo)
- [Email password recovery](#email-password-recovery)
- [Accounts and features](#accounts-and-features)
- [Optional Razorpay payments](#optional-razorpay-payments)
- [Troubleshooting](#troubleshooting)
- [Sample movies and limitations](#sample-movies-and-production-limitations)
- [Desktop demo](#desktop-demo)

## Tech stack

| Area | Technologies |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java 21, Spring Boot 3.4.5, Spring MVC, Spring Security |
| Database | Local MySQL or MySQL-compatible TiDB Cloud Starter; Spring Data JPA/Hibernate |
| Build and testing | Maven Wrapper, JUnit 5, Mockito |
| Email recovery | Brevo HTTPS API |
| Payments | Razorpay Checkout API |
| Deployment | Docker, Render Web Service |
| Desktop demo | Java 21, Java Swing |

## Project structure

```text
CinePulse/
|-- web/
|   |-- index.html       # Frontend page structure
|   |-- styles.css       # Frontend styling and animations
|   `-- app.js           # Frontend API calls and UI behavior
|-- src/
|   |-- com/cinepulse/web/         # Spring Boot website/backend
|   |   |-- api/                  # REST controllers and DTOs
|   |   |-- config/               # Security and startup configuration
|   |   |-- domain/               # JPA database entities
|   |   |-- repository/           # Database repositories
|   |   `-- service/              # Movies, payments, playback, and reset email
|   |-- com/cinepulse/            # Separate Java desktop demo
|   `-- test/java/                # JUnit and Mockito tests
|-- pom.xml              # Maven dependencies and build configuration
|-- Dockerfile           # Production container build
|-- run.bat              # Starts the website locally on Windows
`-- run-desktop.bat      # Starts the separate Swing desktop demo
```

## How the parts fit together

- **HTML, CSS, and JavaScript** implement the browser frontend.
- **Java and Spring Boot** implement the backend REST API and serve the frontend.
- **Spring Data JPA/Hibernate** connects the backend to MySQL or TiDB.
- **TiDB Cloud or local MySQL** stores accounts, movies, favorites, preview usage, and subscription orders.

You do **not** open `web\index.html` directly, and you do **not** start a separate frontend server. Start MySQL first, then start CinePulse, then visit the local website.

## Requirements

- Windows 10/11
- JDK 21 (`java -version` should show version 21)
- MySQL Server 8 or newer
- Internet access the first time you build/run, so Maven Wrapper can download Maven and dependencies

You do not need to install Maven separately; this project includes `mvnw.cmd`.

## Run locally

### 1. Install and start MySQL Server

If MySQL is not installed yet:

1. Download MySQL Installer from the [official MySQL Windows downloads page](https://dev.mysql.com/downloads/installer/).
2. Install **MySQL Server**. MySQL Workbench is optional.
3. During configuration, keep port **3306**, configure the server as a Windows service, and set a root password that you can remember.
4. Finish the setup and make sure the service is started.

To check whether Windows can see the service, open PowerShell:

```powershell
Get-Service *mysql*
```

If the service is named `MySQL80` and its status is `Stopped`, open PowerShell **as Administrator** and start it:

```powershell
Start-Service MySQL80
```

The service name may differ on your computer. Use the exact name shown by `Get-Service *mysql*`. You can also press **Win+R**, enter `services.msc`, find the MySQL service, and choose **Start**.

Confirm that MySQL is listening on the default port:

```powershell
Test-NetConnection 127.0.0.1 -Port 3306
```

Look for `TcpTestSucceeded : True`. If `Get-Service *mysql*` returns no service, install MySQL Server first.

### 2. Configure CinePulse

Open PowerShell in the project root:

```powershell
Set-Location "C:\path\to\CinePulse"
```

Set the connection details. Replace the placeholders with your local MySQL settings.

> [!WARNING]
> Never commit real passwords, API keys, database hosts, or production credentials. Keep deployment secrets in Render's Environment settings and local secrets in your own shell environment.

```powershell
$env:CINEPULSE_DB_URL = "jdbc:mysql://localhost:3306/cinepulse?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:CINEPULSE_DB_USERNAME = "root"
$env:CINEPULSE_DB_PASSWORD = "YOUR_MYSQL_ROOT_PASSWORD"
```

Choose the first admin account now. Replace both examples with values of your own; use a unique password with at least 12 characters:

```powershell
$env:CINEPULSE_ADMIN_EMAIL = "admin@example.com"
$env:CINEPULSE_ADMIN_PASSWORD = "YOUR_OWN_UNIQUE_ADMIN_PASSWORD"
```

Type only the commands inside each code block. Do not type the Markdown fence lines containing ` ```powershell ` or ` ``` `.

These environment variables apply to this PowerShell window. Keep using the same window to launch the app. The initial admin is created only if that email is not already in the database; changing these variables later does not reset an existing admin's password.

### 3. Start the backend and website

In the same PowerShell window, run:

```powershell
.\run.bat
```

Keep that window open. On the first run, Maven Wrapper downloads Maven and the project dependencies. Wait for Spring Boot to report that the application has started. Then open [http://localhost:8080](http://localhost:8080) in your browser.

If the startup command exits with an error, the website will not be available. Read the error in that PowerShell window and use the troubleshooting section below. The browser's `ERR_CONNECTION_REFUSED` message means nothing is listening on port 8080 yet; it is a symptom, not the underlying cause.

To stop CinePulse, press **Ctrl+C** in the PowerShell window. MySQL can keep running as a Windows service.

## Deploy a free demo

The GitHub repository stores source code; it does not run the backend. For a no-cost demo, Render can host the web app on its Free instance and TiDB Cloud Starter can provide a MySQL-compatible database within its free quota. Free hosting has limits: Render sleeps after 15 minutes without traffic and can take about a minute to wake; TiDB Cloud Starter restricts usage when its free quota is reached. This setup is for demos, not production.

The root `Dockerfile` builds and runs the Spring Boot app on Java 21. In Render, create a **Web Service** from the GitHub repository, choose **Docker** as the runtime and **Free** as the instance type. Render can access a private repository after you authorize it.

Create a **MySQL-compatible TiDB Cloud Starter** instance (not its PostgreSQL-compatible preview), then create a database named `cinepulse`. From the TiDB Cloud **Connect** dialog, copy the host, port, username, and generated password. Keep those credentials private.

In the Render service's **Environment** settings, add these placeholders and replace them there with your own private values:

```text
PORT=10000
CINEPULSE_DB_URL=jdbc:mysql://YOUR_TIDB_HOST:YOUR_TIDB_PORT/cinepulse?sslMode=VERIFY_IDENTITY&serverTimezone=UTC
CINEPULSE_DB_USERNAME=YOUR_TIDB_USERNAME
CINEPULSE_DB_PASSWORD=YOUR_TIDB_PASSWORD
CINEPULSE_ADMIN_EMAIL=your-admin-email@example.com
CINEPULSE_ADMIN_PASSWORD=your-new-private-password-at-least-12-characters
SERVER_SERVLET_SESSION_COOKIE_SECURE=true
```

Replace the TiDB values with those from its Connect dialog. TiDB Cloud Starter requires TLS. Choose Render's **Free** instance, deploy, and generate a public URL from the service's **Settings**. The first admin is created in the TiDB database during app startup if that email is not already registered.

Do not add a payment method if you want to avoid accidental charges. Render may suspend free services when included usage limits are exceeded; TiDB Cloud Starter denies new connections when its free quota is reached. Check the providers' current free-tier limits before deployment.

### Email password recovery

Password reset is email-only. Mobile numbers are optional profile details and are not used for recovery because the app does not verify phone ownership. SMS gateways generally require paid credits; no SMS provider is included.

The app sends reset emails through Brevo's HTTPS API rather than SMTP. This works on Render Free, which blocks outbound SMTP ports. Create a Brevo account, verify a sender address, and create an API key. A sender using a public email domain such as Gmail can be verified by email, but authenticating a domain you own is recommended for better deliverability.

In Render's **Environment** settings, add:

```text
CINEPULSE_MAIL_ENABLED=true
CINEPULSE_BREVO_API_KEY=YOUR_BREVO_API_KEY
CINEPULSE_MAIL_FROM=the-sender-address-verified-in-brevo@example.com
CINEPULSE_APP_BASE_URL=https://your-cinepulse-service.onrender.com
```

Save and redeploy after adding the variables. Do not use SMTP host, port, username, or password settings; the app no longer uses SMTP. Keep the Brevo API key private and never commit it or paste it into chat. Until the API key and verified sender are configured, password-reset requests return an explicit configuration message. Reset links expire after 20 minutes, are single-use, and requests are limited to one per account per minute.

## Accounts and features

- Viewers can register with an optional mobile number and preferred language, browse and search the catalog, save favorites, and play available titles.
- The signed-in Profile page lets viewers and admins update their display name, mobile number, language, and password. Email remains read-only because it is the sign-in and recovery address.
- Forgot-password requests send a time-limited, single-use email link after the Brevo API is configured. The response does not reveal whether an email address has an account.
- Admins sign in on the same page. Registration only creates viewer accounts. The first admin is bootstrapped from the two `CINEPULSE_ADMIN_*` environment variables above.
- Admin studio shows account and catalog totals, lets admins enable or disable viewer accounts, and add, edit, hide, or remove movies. Add optional HTTPS poster and backdrop image URLs for each title.
- Premium movies allow a 15-minute free preview per account and movie. Continuing requires an active subscription.
- Use only video streams, posters, and backdrops you have permission to publish and stream. Latest-release shelves sort by release year.
- The default price is ₹199 for 30 days. To change it, set `CINEPULSE_SUBSCRIPTION_PRICE_PAISE` before starting; for example, `29900` means ₹299.

## Optional Razorpay payments

The app can start without Razorpay credentials, but checkout will remain unavailable. To enable real checkout, set your own Razorpay API keys in the same PowerShell window before starting CinePulse:

```powershell
$env:RAZORPAY_KEY_ID = "YOUR_RAZORPAY_KEY_ID"
$env:RAZORPAY_KEY_SECRET = "YOUR_RAZORPAY_KEY_SECRET"
```

Keep the secret private and never commit it. The server creates payment orders and verifies the Razorpay signature before activating a subscription.

## Troubleshooting

| What you see | What to check |
| --- | --- |
| Browser says `ERR_CONNECTION_REFUSED` at `localhost:8080` | Look at the PowerShell window where `.\run.bat` was started. The backend did not finish starting. |
| `Communications link failure` or cannot connect to MySQL | Start the MySQL Windows service and confirm `Test-NetConnection 127.0.0.1 -Port 3306` succeeds. |
| `Access denied for user 'root'` | Correct `CINEPULSE_DB_USERNAME` / `CINEPULSE_DB_PASSWORD` and rerun from the same PowerShell window. |
| Database creation or permission error | The configured MySQL account needs permission to create the `cinepulse` database. Create it in MySQL or use an account with that permission. |
| Port 8080 is already in use | Set `$env:CINEPULSE_PORT = "8081"` before `.\run.bat`, then visit `http://localhost:8081`. |
| Maven download fails | Check your internet connection, then run `.\run.bat` again. The wrapper can resume downloading dependencies. |

## Sample movies and production limitations

The starter catalog includes open Blender Foundation films and CC BY 3.0 archival films from Internet Archive, with source links in their descriptions. It also includes public-domain silent films from Internet Archive; selected feature-length classics are marked Premium to demonstrate the 15-minute preview. Bengali films from publisher YouTube channels play in YouTube's embedded player and are Free-only. Missing starter titles are added on startup without overwriting titles already in the database. Some archival titles are silent-era films; only use media you have permission to stream.

This project is a local starter app, not production DRM or piracy protection. A commercial streaming service also needs licensed content, a hardened deployment, a managed streaming/CDN and DRM solution, payment-webhook reconciliation, monitoring, backups, and privacy/legal review.

## Desktop demo

The earlier Swing demo is separate from the website and can be started on Windows with:

```powershell
.\run-desktop.bat
```
