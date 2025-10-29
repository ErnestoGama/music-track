# Music Track Frontend - React + TypeScript

Modern React application for managing music track metadata from Spotify API.

## Prerequisites

- Node.js 16+
- npm or yarn
- Backend API running on http://localhost:8080

## Setup

### 1. Install Dependencies

```bash
npm install
```

### 2. Configure Environment Variables (Optional)

Create `.env` file if you need to change the API URL:

```bash
cp env.template .env
```

Edit `.env`:
```properties
VITE_API_BASE_URL=http://localhost:8080
```

Default is `http://localhost:8080` if not set.

### 3. Run Development Server

```bash
npm run dev
```

Application starts on http://localhost:3000

## Build for Production

```bash
npm run build
```

Output in `dist/` folder.

## Features

- **Create Track** - Fetch metadata from Spotify using ISRC codes
- **Search Track** - View previously stored tracks
- **Track Display** - See metadata with cover images
- **Authentication** - Secure API access with credentials
- **Responsive Design** - Works on all devices

## Default Credentials

- Username: `admin`
- Password: `password123`

## Sample ISRC Codes

- `USMC18620549`
- `GBUM71029604`
- `USUM71703861`

## Technology Stack

- React 18
- TypeScript 5
- Material-UI 5
- React Router 6
- Axios
- Vite