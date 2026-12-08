# Login App — Java + Angular

Angular frontend + Java (Spring Boot) backend. Credentials live in a plain
`.txt` file — no database.

**Repository:** <https://github.com/Irfan-28/login-app-java-angular>

```bash
git clone https://github.com/Irfan-28/login-app-java-angular.git
cd login-app-java-angular
```

```
login-app-java-angular/
├── backend/    Spring Boot API  (port 8080)
└── frontend/   Angular app      (port 4200)
```

## Credentials file

`backend/credentials.txt` — one entry per line, `email:password`:

```
# comments and blank lines are ignored
admin@example.com:admin@123
john.doe@example.com:john@123
jane@example.com:jane@123
```

The file is re-read on **every login**, so you can add or change a user and
the change takes effect immediately — no restart needed.

Seeded accounts:

| Email                | Password  |
|----------------------|-----------|
| admin@example.com    | admin@123 |
| john.doe@example.com | john@123  |
| jane@example.com     | jane@123  |

## Run it

**1. Backend** (needs Java 21 + Maven)

```powershell
cd backend
mvn spring-boot:run
```

**2. Frontend** (needs Node)

```powershell
cd frontend
npm install
npm start
```

Then open <http://localhost:4200>, enter any seeded email/password and click
**Login**. A green card with *Login Successful* appears on success; a red
message appears for bad credentials.

## API

`POST http://localhost:8080/api/login`

```json
{ "email": "admin@example.com", "password": "admin@123" }
```

- `200` → `{ "success": true,  "message": "Login successful", "email": "..." }`
- `401` → `{ "success": false, "message": "Invalid email or password", "email": null }`

`GET http://localhost:8080/api/health` → `{ "status": "UP" }`

## Troubleshooting

**`java -jar` exits immediately with no output.** On this machine `java.exe` on
`PATH` (`C:\Program Files\Common Files\Oracle\Java\javapath\java.exe`) is a
broken shim that fails with exit code `0xC0000409`. `mvn spring-boot:run` is
unaffected because it reads `JAVA_HOME` — prefer it. To run the jar directly,
call the JDK explicitly:

```powershell
& "$env:JAVA_HOME\bin\java.exe" -jar target\login-backend-1.0.0.jar
```

## Notes

- CORS currently allows all origins for local development. Tighten
  `CorsConfig.java` before deploying anywhere shared.
- Passwords are stored in plain text, which only makes sense for this kind of
  demo. Real applications must hash passwords (bcrypt/argon2) and store them
  in a database.
