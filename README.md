# WinWin — Test Task

## Run

**1. Build (Windows PowerShell):**
```powershell
mvn -f auth-api\pom.xml clean package -DskipTests
mvn -f data-api\pom.xml clean package -DskipTests
```

**2. Start:**
```bash
docker compose up -d --build
```

## Test

**Register:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"a@a.com","password":"pass"}'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"a@a.com","password":"pass"}'
```

**Process (use token from login):**
```bash
curl -X POST http://localhost:8080/api/process \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"text":"hello"}'
```

Expected: `{"result":"OLLEH"}`