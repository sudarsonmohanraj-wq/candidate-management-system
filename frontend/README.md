# Candidate Management System frontend

React frontend for the Candidate Spring Boot application. Docker builds the
frontend and packages it into Spring Boot so the app and API share port `8080`.

## Run locally

For the single-port Docker app, run this from the `Candidate` directory:

```powershell
docker compose up --build
```

Open `http://localhost:8080`.

For Vite hot reload during development, start Spring Boot from the `Candidate`
directory:

```powershell
.\gradlew.bat bootRun
```

Then in another terminal start Vite:

```powershell
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). Vite proxies
candidate API requests to Spring Boot at `http://localhost:8080`.

## Checks

```powershell
npm run lint
npm run build
```
