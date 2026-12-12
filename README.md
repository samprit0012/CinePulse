# CinePulse

CinePulse is a local OTT starter app with viewer and admin accounts, a searchable movie catalog, favorites, premium previews, and optional Razorpay checkout.

## How the parts fit together

- **MySQL** stores accounts, movies, favorites, preview usage, and subscription orders.
- **Spring Boot** is the backend. It serves the API and the website.
- **The browser frontend** is served by Spring Boot from the `web` folder.

You do **not** open `web\index.html` directly, and you do **not** start a separate frontend server. Start MySQL first, then start CinePulse, then visit the local website.

## Requirements

- Windows 10/11
- JDK 21 (`java -version` should show version 21)
- MySQL Server 8 or newer
- Internet access the first time you build/run, so Maven Wrapper can download Maven and dependencies

You do not need to install Maven separately; this project includes `mvnw.cmd`.

## 1. Install and start MySQL Server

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

## 2. Configure CinePulse

Open PowerShell in the project root:

```powershell
Set-Location "C:\Users\Samprit Majumdar\OneDrive\Desktop\CinePulse"
```

Set the connection details. Replace the password with the **actual MySQL root password** you chose during MySQL setup:

```powershell
$env:CINEPULSE_DB_URL = "jdbc:mysql://localhost:3306/cinepulse?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:CINEPULSE_DB_USERNAME = "root"
$env:CINEPULSE_DB_PASSWORD = "YOUR_ACTUAL_MYSQL_PASSWORD" //dev@password
```

Choose the first admin account now. Replace both examples with values of your own; use a unique password with at least 12 characters:

```powershell
$env:CINEPULSE_ADMIN_EMAIL = "admin@gmail.com"
$env:CINEPULSE_ADMIN_PASSWORD = "YOUR_OWN_UNIQUE_PASSWORD" //Admin@Passwd
```

Type only the commands inside each code block. Do not type the Markdown fence lines containing ` ```powershell ` or ` ``` `.

These environment variables apply to this PowerShell window. Keep using the same window to launch the app. The initial admin is created only if that email is not already in the database; changing these variables later does not reset an existing admin's password.

## 3. Start the backend and website

In the same PowerShell window, run:

```powershell
.\run.bat
```

Keep that window open. On the first run, Maven Wrapper downloads Maven and the project dependencies. Wait for Spring Boot to report that the application has started. Then open [http://localhost:8080](http://localhost:8080) in your browser.

If the startup command exits with an error, the website will not be available. Read the error in that PowerShell window and use the troubleshooting section below. The browser's `ERR_CONNECTION_REFUSED` message means nothing is listening on port 8080 yet; it is a symptom, not the underlying cause.

To stop CinePulse, press **Ctrl+C** in the PowerShell window. MySQL can keep running as a Windows service.

## Deploy to Railway

The GitHub repository stores the source code; it does not run the backend. Railway can deploy this Spring Boot app and provide a separate MySQL service. Review Railway's current plan and usage pricing before creating services.

1. In Railway, create a project with **Deploy from GitHub repo** and select `samprit0012/CinePulse`. Grant Railway access to the private repository if prompted. Railway detects the Java/Maven app from the repository.
2. Add a **MySQL** database service to the same Railway project. Keep the database private; the app connects to it internally.
3. In the app service's **Variables**, add the following. If you named the database service something other than `MySQL`, use its actual service name in the `${{...}}` references.

   ```text
   CINEPULSE_DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   CINEPULSE_DB_USERNAME=${{MySQL.MYSQLUSER}}
   CINEPULSE_DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
   CINEPULSE_ADMIN_EMAIL=your-admin-email@example.com
   CINEPULSE_ADMIN_PASSWORD=your-new-private-password-at-least-12-characters
   SERVER_SERVLET_SESSION_COOKIE_SECURE=true
   ```

   Use a new, unique admin password; never commit production credentials to GitHub. The admin is created in the Railway database at startup when that email is not already present.
4. Deploy the app service and check its deployment logs. In that service's **Settings → Networking**, generate a public domain for the app service only. Open the generated HTTPS URL after the deployment is healthy.
5. To publish later code changes, commit and push them to `main`; Railway can deploy new commits automatically.

Railway's Free plan has limited monthly resource credits; a running app plus database may use more than the included amount. Check the current billing page and configure spending limits before deploying. Enable database backups before relying on production data.

## Accounts and features

- Viewers can register, browse and search the catalog, save favorites, and play available titles.
- Admins sign in on the same page. Registration only creates viewer accounts. The first admin is bootstrapped from the two `CINEPULSE_ADMIN_*` environment variables above.
- Admin studio shows account and catalog totals, lets admins enable or disable viewer accounts, and add, edit, hide, or remove movies.
- Premium movies allow a 15-minute free preview per account and movie. Continuing requires an active subscription.
- The default price is ₹199 for 30 days. To change it, set `CINEPULSE_SUBSCRIPTION_PRICE_PAISE` before starting; for example, `29900` means ₹299.

## Razorpay payments (optional)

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

The sample catalog uses public demonstration videos. They are short, so they do not demonstrate the entire 15-minute preview. Add a longer HTTPS stream through Admin studio to test the preview limit, and only use media you have permission to stream.

This project is a local starter app, not production DRM or piracy protection. A commercial streaming service also needs licensed content, a hardened deployment, a managed streaming/CDN and DRM solution, payment-webhook reconciliation, monitoring, backups, and privacy/legal review.

## Original Java desktop demo

The earlier Swing demo is separate from the website and can be started on Windows with:

```powershell
.\run-desktop.bat
```
