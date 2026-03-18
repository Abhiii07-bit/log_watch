# 🔍 LogWatch — Log Monitoring & Alert System

> A mini Splunk built with Java Spring Boot. Collects logs, detects error spikes, fires alerts, and shows a real-time dashboard.

## 🚀 Quick Start

### Option 1 — Docker (Recommended, no setup needed)
```bash
cd logwatch
docker-compose up --build
```
Open → **http://localhost:8080**

---

### Option 2 — Local Run (MySQL required)
**1. Create MySQL database:**
```sql
CREATE DATABASE logwatch_db;
```

**2. Update credentials in `src/main/resources/application.properties`:**
```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

**3. Run:**
```bash
cd logwatch
mvn spring-boot:run
```
Open → **http://localhost:8080**

---

### Option 3 — H2 In-Memory (No MySQL needed, data resets on restart)
In `application.properties`, comment out the MySQL block and uncomment the H2 block, then:
```bash
mvn spring-boot:run
```

---

## 🌐 REST API Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/logs` | Ingest a log entry |
| GET | `/api/logs` | Get logs (with filters) |
| GET | `/api/dashboard` | Dashboard stats |
| GET | `/api/alerts` | Alert history |
| GET | `/api/health` | Health check |

### POST /api/logs — Example
```bash
curl -X POST http://localhost:8080/api/logs \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "auth-service",
    "level": "ERROR",
    "message": "DB connection timeout",
    "host": "server-01"
  }'
```
Log levels: `DEBUG` | `INFO` | `WARN` | `ERROR`

### GET /api/logs — Filter Examples
```bash
# All logs
curl http://localhost:8080/api/logs

# Only ERRORs
curl "http://localhost:8080/api/logs?level=ERROR"

# By service
curl "http://localhost:8080/api/logs?service=auth-service"
```

### Trigger Alert (send 6+ errors in 1 minute)
```bash
for i in 1 2 3 4 5 6; do
  curl -X POST http://localhost:8080/api/logs \
    -H "Content-Type: application/json" \
    -d '{"serviceName":"payment-service","level":"ERROR","message":"Payment failed","host":"prod-01"}'
done
```
Wait up to 30 seconds → check console for `[ALERT]` output and dashboard alert panel.

---

## 🧩 Project Structure

```
logwatch/
├── src/main/java/com/logwatch/
│   ├── LogWatchApplication.java     ← Main entry point (@EnableScheduling)
│   ├── WebConfig.java               ← CORS configuration
│   ├── controller/
│   │   └── LogController.java       ← REST endpoints
│   ├── service/
│   │   ├── LogService.java          ← Log persistence & stats
│   │   └── AlertService.java        ← Error detection & alerts
│   ├── scheduler/
│   │   └── AlertScheduler.java      ← @Scheduled every 30s
│   ├── repository/
│   │   ├── LogRepository.java       ← JPA queries
│   │   └── AlertRepository.java     ← Alert history
│   ├── model/
│   │   ├── Log.java                 ← Log entity
│   │   ├── LogLevel.java            ← Enum: DEBUG/INFO/WARN/ERROR
│   │   └── Alert.java               ← Alert entity
│   └── dto/
│       ├── LogRequest.java          ← POST body DTO
│       └── DashboardStats.java      ← Dashboard response DTO
├── src/main/resources/
│   ├── application.properties       ← Config (DB, alert thresholds)
│   └── static/index.html            ← Live dashboard UI
├── Dockerfile
├── docker-compose.yml
└── init.sql
```

---

## ⚙️ Alert Configuration

Configurable in `application.properties` or via Docker env vars:

| Property | Default | Description |
|----------|---------|-------------|
| `alert.error.threshold` | `5` | Errors to trigger alert |
| `alert.window.minutes` | `1` | Time window to count errors |
| `alert.cooldown.minutes` | `5` | Cooldown between alerts per service |
| `alert.scheduler.interval` | `30000` | Check frequency (ms) |

---

## 🏗️ Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 + Spring Boot 3.2 | Backend framework |
| Spring Data JPA | ORM & database queries |
| MySQL 8 / H2 | Data persistence |
| Spring Scheduling | Alert polling every 30s |
| Lombok | Boilerplate reduction |
| HTML + Vanilla JS | Real-time dashboard |
| Docker Compose | One-command deployment |

---

## 📝 Resume Line

> Built a Java Spring Boot log monitoring and alert system that collects logs via REST API, detects error rate spikes with configurable thresholds, fires automated alerts, and displays service health on a real-time dashboard — demonstrating **observability**, **reliability engineering**, and **full software lifecycle** ownership.
