# Login App — Java + Angular

Angular frontend + Java (Spring Boot 3.5.5) backend with **OAuth 2.0 / OpenID Connect (Google)** and **legacy email/password login**.

**Repository:** <https://github.com/Irfan-28/login-app-java-angular>

```bash
git clone https://github.com/Irfan-28/login-app-java-angular.git
cd login-app-java-angular
```

```
login-app-java-angular/
├── backend/    Spring Boot API           (port 8080)
└── frontend/   Angular 22 app             (port 4200)
```

## Features

✅ **OAuth 2.0 + OIDC** — Sign in with Google  
✅ **Legacy Login** — Email/password from `credentials.txt`  
✅ **Dual Session Strategies** — Cookie (stateful) or JWT (stateless)  
✅ **CSRF Protection** — Token-based for cookie mode  
✅ **CORS Enabled** — Configured for localhost:4200 ↔ localhost:8080  
✅ **No Database** — Credentials stored in plain text file

---

## Setup — Google OAuth

### Step 1: Create Google OAuth Credentials (15 min)

1. Go to **[console.cloud.google.com](https://console.cloud.google.com)**
2. **Create a new project:**
   - Click **Create Project**
   - Name: `Login App`
   - Click **Create**
3. **Enable OAuth:**
   - Left sidebar → **APIs & Services**
   - Click **OAuth consent screen**
   - Choose **External** (for testing)
   - Fill in:
     - **App name:** `Login App`
     - **User support email:** your email
     - Click **Save and Continue** through all screens
4. **Create OAuth client credentials:**
   - **APIs & Services** → **Credentials** → **+ Create Credentials** → **OAuth client ID**
   - Choose **Web application**
   - Under **Authorized redirect URIs**, add:
     ```
     http://localhost:8080/login/oauth2/code/google
     ```
   - Under **Authorized JavaScript origins**, add:
     ```
     http://localhost:4200
     ```
   - Click **Create**
   - Copy your **Client ID** and **Client Secret**
5. **Add yourself as a test user:**
   - Go back to **OAuth consent screen** → **Test users** → **+ Add users**
   - Enter your Google email address
   - Click **Add**

### Step 2: Set Environment Variables

Replace with your actual credentials from Step 1:

**PowerShell:**
```powershell
# Set Google OAuth credentials
$env:GOOGLE_CLIENT_ID = "YOUR_CLIENT_ID_HERE"
$env:GOOGLE_CLIENT_SECRET = "YOUR_CLIENT_SECRET_HERE"

# Generate JWT secret (run once and save it)
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
Write-Output "JWT_SECRET: $env:JWT_SECRET"
```

Keep the JWT_SECRET value — you'll need it if you restart.

### Step 3: Start Backend

```powershell
cd backend
mvn spring-boot:run
```

Backend runs on **http://localhost:8080**

### Step 4: Start Frontend

**In a new terminal:**

```powershell
cd frontend
npm install  # first time only
npm start
```

Frontend runs on **http://localhost:4200**

---

## Usage

Open **http://localhost:4200**

### Option 1: Google Sign-in
- Click **"Sign in with Google"**
- Authenticate at Google
- See callback page with step-by-step logging
- Redirected home with green "Login Successful" card
- Shows your real Google email

### Option 2: Legacy Email/Password
- Use demo credentials:
  ```
  admin@example.com / admin@123
  ```
- Shows same green success card

### Session Strategy

By default, the app uses **JWT mode** (stateless, token in sessionStorage).

To switch to **Cookie mode** (stateful, session cookie):

**Edit `backend/src/main/resources/application.properties`:**
```properties
oauth.session.strategy=cookie  # change from 'jwt' to 'cookie'
```

Then restart backend.

---

## Legacy Credentials File

**`backend/credentials.txt`** — one entry per line, `email:password`:

```
# comments and blank lines are ignored
admin@example.com:admin@123
john.doe@example.com:john@123
jane@example.com:jane@123
```

The file is re-read on **every login** — no restart needed to add/modify users.

Seeded demo accounts:

| Email                | Password  |
|----------------------|-----------|
| admin@example.com    | admin@123 |
| john.doe@example.com | john@123  |
| jane@example.com     | jane@123  |

---

## API Endpoints

### Authentication
- `POST /api/login` — Legacy email/password login
  ```json
  { "email": "admin@example.com", "password": "admin@123" }
  ```
  - `200` → `{ "success": true, "message": "...", "email": "..." }`
  - `401` → `{ "success": false, "message": "...", "email": null }`

- `GET /api/me` — Get authenticated user info
  ```json
  { "authenticated": true, "email": "user@gmail.com", "name": "User Name", "provider": "google" }
  ```
  - `200` if authenticated
  - `401` if not authenticated

- `POST /api/auth/exchange` — JWT mode: exchange code for token (internal)
  ```json
  { "code": "..." }
  ```
  - `200` → `{ "accessToken": "...", "expiresIn": 1800, "email": "...", "name": "..." }`
  - `401` if code expired/invalid

- `POST /api/logout` — Clear session / token

### Info
- `GET /api/health` → `{ "status": "UP" }`
- `GET /api/oauth/config` → Returns OAuth config (button label, strategy)

---

## Configuration

**`backend/src/main/resources/application.properties`:**

```properties
# OAuth 2.0 / OIDC (Google)
oauth.enabled=true
oauth.client-id=${GOOGLE_CLIENT_ID}
oauth.client-secret=${GOOGLE_CLIENT_SECRET}
oauth.redirect-uri=http://localhost:8080/login/oauth2/code/google
oauth.button-label=Sign in with Google

# Session strategy: cookie (stateful) or jwt (stateless)
oauth.session.strategy=jwt

# JWT configuration
oauth.jwt.secret=${JWT_SECRET}
oauth.jwt.ttl-seconds=1800
```

---

## Security Notes

✅ **Google secrets stored as env vars** — never in code  
✅ **JWT secret generated randomly** — 32+ bytes base64  
✅ **CSRF protection enabled** (cookie mode) — `X-XSRF-TOKEN` header  
✅ **CORS scoped to localhost:4200** — only dev mode  
✅ **Passwords not hashed** — credentials.txt is for demo only  
⚠️ **Not production-ready** — add hashing, rate limiting, audit logging before production

---

## Troubleshooting

### "redirect_uri_mismatch" from Google
- Ensure redirect URI in Google Console **exactly matches**:
  ```
  http://localhost:8080/login/oauth2/code/google
  ```
  No trailing slash, exact protocol/host/port.

### "Access blocked" from Google
- Add yourself as a test user in Google OAuth consent screen.
- Wait ~5 min for changes to propagate.

### Cookie not crossing ports
- Add to `application.properties`:
  ```properties
  server.servlet.session.cookie.same-site=none
  server.servlet.session.cookie.secure=false
  ```

### JWT token not validating
- Confirm `oauth.jwt.secret` is set and 32+ bytes base64
- Check token is in `sessionStorage` (DevTools → Application)
- Verify `Authorization: Bearer <token>` header sent with requests

### Java version error
- Requires **Java 21+**
- Check: `java -version`
- Or use: `& "$env:JAVA_HOME\bin\java.exe" -jar target\login-backend-1.0.0.jar`
