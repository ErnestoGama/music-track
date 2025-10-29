# Music Track API - Backend

REST API for fetching and storing music track metadata from Spotify.

## Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Spotify API credentials

## Setup

### 1. Get Spotify Credentials

1. Go to https://developer.spotify.com/dashboard
2. Create an app
3. Copy your Client ID and Client Secret

### 2. Configure Environment Variables

Create `.env` file from template:

```bash
cp env.template .env
```

Edit `.env` and add your Spotify credentials:
```properties
SPOTIFY_CLIENT_ID=your-actual-client-id
SPOTIFY_CLIENT_SECRET=your-actual-client-secret
DB_HOST=localhost
DB_PORT=5432
DB_NAME=musictrackdb
DB_USER=postgres
DB_PASSWORD=postgres
API_USERNAME=admin
API_PASSWORD=password123
SERVER_PORT=8080
```

### 3. Start Database

```bash
# From project root
docker-compose up -d
```

This starts PostgreSQL on port 5432.

### 4. Run Application

```bash
# Load environment variables (Linux/Mac)
export $(cat .env | xargs)

# Windows PowerShell
Get-Content .env | ForEach-Object {
    if ($_ -match '^([^=]+)=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1], $matches[2])
    }
}

# Run
mvn spring-boot:run
```

Application starts on http://localhost:8080

## API Endpoints

All endpoints require HTTP Basic Authentication (username: `admin`, password: `password123`)

### Create Track
```http
POST /codechallenge/createTrack?isrc=USMC18620549
```

### Get Track Metadata
```http
GET /codechallenge/getTrackMetadata?isrc=USMC18620549
```

### Get Cover Image
```http
GET /codechallenge/getCover?isrc=USMC18620549
```

## API Documentation

Swagger UI: http://localhost:8080/swagger-ui.html

## Testing with cURL

```bash
# Create track
curl -X POST "http://localhost:8080/codechallenge/createTrack?isrc=USMC18620549" \
  -u admin:password123

# Get metadata
curl -X GET "http://localhost:8080/codechallenge/getTrackMetadata?isrc=USMC18620549" \
  -u admin:password123

# Get cover image
curl -X GET "http://localhost:8080/codechallenge/getCover?isrc=USMC18620549" \
  -u admin:password123 \
  --output cover.jpg
```

## Sample ISRC Codes

- `USMC18620549`
- `GBUM71029604`
- `USUM71703861`

## Database Access

Connect to PostgreSQL:
```bash
docker exec -it music-track-db psql -U postgres -d musictrackdb
```

## Database Migrations

This project uses **Liquibase** for database schema management. Migrations are automatically applied on application startup.

**Location:** `src/main/resources/db/changelog/`

**Add a new migration:**
1. Create a new file: `src/main/resources/db/changelog/changes/00X-description.yaml`
2. Include it in `db-changelog-master.yaml`
3. Restart the application

**View migration history:**
```bash
docker exec music-track-db psql -U postgres -d musictrackdb \
  -c "SELECT id, author, filename, dateexecuted FROM databasechangelog;"
```

## Stop Database

```bash
docker-compose down
```

To remove data:
```bash
docker-compose down -v
```

## Technology Stack

- Spring Boot 3.2.0
- Spring Security (HTTP Basic Auth)
- Spring Data JPA
- PostgreSQL
- Liquibase (Database Migrations)
- Spotify Web API
- SpringDoc OpenAPI (Swagger)