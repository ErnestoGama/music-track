# Music Track Metadata Application

Full-stack application for managing music track metadata from Spotify API.

## Features

- Fetch track metadata from Spotify API using ISRC codes
- Store tracks with cover images in PostgreSQL database
- Secure REST API with HTTP Basic Authentication
- Modern React + TypeScript frontend
- Docker Compose for easy database setup

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.6+
- Node.js 16+
- Docker & Docker Compose
- Spotify API credentials

### 1. Get Spotify Credentials

1. Go to https://developer.spotify.com/dashboard
2. Create an app
3. Copy your Client ID and Client Secret

### 2. Start Database

```bash
docker-compose up -d
```

### 3. Setup Backend

```bash
cd music-track-api

# Create .env file
cp env.template .env
# Edit .env and add your Spotify credentials

# Linux/Mac - Load environment variables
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

Backend starts on http://localhost:8080

### 4. Setup Frontend

```bash
cd music-track-frontend

npm install
npm run dev
```

Frontend starts on http://localhost:3000

## API Documentation

Swagger UI: http://localhost:8080/swagger-ui.html

## Default Credentials

- Username: `admin`
- Password: `password123`

## Sample ISRC Codes

- `USMC18620549`
- `GBUM71029604`
- `USUM71703861`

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

## Database Access

```bash
# Connect to PostgreSQL
docker exec -it music-track-db psql -U postgres -d musictrackdb

# Stop database
docker-compose down

# Stop and remove data
docker-compose down -v
```

## Technology Stack

### Backend
- Spring Boot 3.2.0
- Spring Security (HTTP Basic Auth)
- Spring Data JPA
- PostgreSQL
- Spotify Web API
- SpringDoc OpenAPI

### Frontend
- React 18
- TypeScript 5
- Material-UI 5
- React Router 6
- Axios
- Vite

## Project Structure

```
music-track-metadata/
├── docker-compose.yml           # PostgreSQL setup
├── music-track-api/             # Spring Boot backend
│   ├── .env.example
│   ├── pom.xml
│   └── src/
└── music-track-frontend/        # React TypeScript frontend
    ├── .env.example
    ├── package.json
    └── src/
```

## Documentation

- Backend: [music-track-api/README.md](music-track-api/README.md)
- Frontend: [music-track-frontend/README.md](music-track-frontend/README.md)