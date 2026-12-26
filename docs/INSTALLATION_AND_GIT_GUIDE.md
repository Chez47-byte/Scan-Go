# Scan & Go — Installation, Run and Git Guide

This guide uses Windows PowerShell. The backend runs in Docker and the customer and staff frontends run separately with Expo.

## 1. Install the prerequisites

| Software | Purpose |
|---|---|
| Java 21 JDK | Compile and run the backend |
| Maven 3.9 or newer | Build the Java modules |
| Docker Desktop | Run the backend and its dependencies |
| Node.js and pnpm | Install and run the Expo apps |
| Git | Track changes and push to GitHub |

Open PowerShell and check the installations.

```powershell
java -version
mvn -version
docker --version
node --version
pnpm --version
git --version
```

Make sure Maven reports Java 21. Start Docker Desktop and wait for its engine to be ready.

## 2. Open the project

```powershell
cd "D:\chetan\projects\Scan & Go"
```

If the project is on another computer, clone your GitHub repository first and enter its folder.

```powershell
git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
cd "YOUR-REPOSITORY"
```

## 3. Prepare local settings

The backend uses `.env.local` from Docker Compose. If it already exists, keep your existing settings. For a fresh checkout, copy the example.

```powershell
Copy-Item .env.local.example .env.local
```

Open `.env.local` and fill in the values required for your environment. The example includes database, Redis, email, application keys, payment and file storage settings. Replace placeholder values with your own configuration. Payment and cloud file features require the corresponding provider settings.

Keep `.env.local` on your computer. Make sure `.gitignore` includes `.env.local` before committing. The example file can be tracked if it contains placeholders only.

## 4. Build and start the backend

Run from the project root.

```powershell
mvn -B clean package -DskipTests
docker compose up --build -d
docker compose ps
```

The Dockerfiles copy the JARs created by Maven. Rebuild the JARs and images after changing Java source.

The local services use these addresses.

| Service | Address |
|---|---|
| API gateway | http://localhost:8080 |
| Auth | http://localhost:8081 |
| Products | http://localhost:8082 |
| Cart | http://localhost:8083 |
| Billing | http://localhost:8084 |
| Local email inbox | http://localhost:8025 |

Check the gateway health endpoint.

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

For a broader local check, run the project helper.

```powershell
.\scripts\check-backend.ps1
```

To inspect a service's output, use its Compose name.

```powershell
docker compose logs --tail 100 gateway
docker compose logs --tail 100 billing-service
```

## 5. Start the customer frontend

Open a second PowerShell window.

```powershell
cd "D:\chetan\projects\Scan & Go\mobile\customer-app"
pnpm install
$env:EXPO_PUBLIC_API_URL="http://localhost:8080"
pnpm web
```

Open the URL shown by Expo. For mobile development, run `pnpm start` instead of `pnpm web`.

## 6. Start the admin and staff frontend

Open a third PowerShell window.

```powershell
cd "D:\chetan\projects\Scan & Go\mobile\admin-app"
pnpm install
$env:EXPO_PUBLIC_API_URL="http://localhost:8080"
pnpm web
```

Open the URL shown by Expo. If a port is already in use, accept the offered alternative. For a physical phone, set the API URL to the computer's LAN address, such as `http://192.168.1.20:8080`. The phone must be able to reach the computer.

For mobile development, use `pnpm start`. Native payment integration may require a development build containing the Razorpay native module.

## 7. Check the application

1. Confirm the Compose services are running.
2. Open both frontend URLs.
3. In the staff workspace, open Add inventory and enter a barcode and product details.
4. Save the product and check the inventory list and estimated price.
5. Open the sales screen and check the completed bills and totals when sales are available.

Some account screens and the staff directory still use placeholders or sample data. The full customer shopping and payment flow requires its remaining integrations and a configured payment environment.

## 8. Stop and restart

Press `Ctrl+C` in each Expo terminal to stop the frontend development servers.

From the project root, stop the backend.

```powershell
docker compose down
```

To start it again using the existing images, run `docker compose up -d`. After Java changes, repeat the Maven build and `docker compose up --build -d`.

## 9. Common startup issues

### Expo reports a missing metro runtime

In the affected app directory, run the installation again.

```powershell
pnpm install
pnpm web
```

The app's `package.json` should include `@expo/metro-runtime` with the version matching its Expo SDK. The admin app currently specifies `~3.2.3`.

### Docker cannot start

Open Docker Desktop and wait until the engine is ready. Run `docker compose ps` from the project root and inspect service logs for startup errors.

### Docker cannot find a JAR

Run the Maven package command from the root, then rebuild the Compose images.

### The frontend cannot reach the API

Check the gateway health endpoint and the API URL in the terminal that launched Expo. Restart Expo after changing the environment variable. A phone needs the computer's LAN address.

### Maven wrapper fails

Use the installed Maven command `mvn` as shown above. The backend runbook contains wrapper setup notes.

## 10. Push changes to GitHub

Run these commands from the project root.

```powershell
cd "D:\chetan\projects\Scan & Go"
git status
git diff
```

Review the changes. Stage the files you intend to publish. To stage all current changes after reviewing them, use `git add .`.

```powershell
git add .
git status
git commit -m "Update inventory and staff frontend"
git push
```

Change the commit message to describe your work. Check that `.env.local` and generated files are absent from the staged list. If you are using a new branch with no upstream, use `git push -u origin BRANCH-NAME` for its first push.

For future updates, repeat `git status`, review the changes, stage, commit and push. Open the repository on GitHub to see the new commit.

## 11. Related guides

- [Project architecture and flows](PROJECT_ARCHITECTURE.md)
- [Backend runbook](BACKEND_RUNBOOK.md)
- [Frontend structure](FRONTEND_STRUCTURE.md)
