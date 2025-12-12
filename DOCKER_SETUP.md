# Docker Setup Guide

This project includes Docker Compose configuration to run MongoDB in a container.

## Prerequisites

- Docker and Docker Compose installed and running
- Java 21 (for building the Spring Boot application)
- Gradle (or use the Gradle wrapper)

## Quick Start

### 1. Start MongoDB Container

```bash
docker-compose up -d
```

This will:
- Pull the MongoDB 7.0 image (if not already available)
- Create a container named `document-store-mongodb`
- Initialize the `document_db` database
- Create a `documents` collection
- Set up authentication with username: `admin`, password: `password`

### 2. Build the Spring Boot Application

```bash
./gradlew build
```

### 3. Run the Spring Boot Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## MongoDB Connection Details

- **Host**: localhost
- **Port**: 27017
- **Database**: document_db
- **Username**: admin
- **Password**: password
- **Auth Source**: admin

## Docker Compose Services

### MongoDB Service

- **Image**: mongo:7.0
- **Container Name**: document-store-mongodb
- **Ports**: 27017:27017
- **Volume**: `mongodb_data` (persistent storage)
- **Health Check**: Enabled with 10s interval

## Useful Docker Commands

### Check MongoDB Container Status

```bash
docker-compose ps
```

### View MongoDB Logs

```bash
docker-compose logs mongodb
```

### Stop MongoDB

```bash
docker-compose stop
```

### Start MongoDB Again

```bash
docker-compose start
```

### Remove MongoDB Container and Data

```bash
docker-compose down -v
```

Note: The `-v` flag removes volumes, deleting all stored data.

## Connecting to MongoDB from Command Line

### Using mongosh (MongoDB Shell)

```bash
docker-compose exec mongodb mongosh -u admin -p password --authenticationDatabase admin
```

Then in the MongoDB shell:

```javascript
use document_db
db.documents.find()
```

## Running Spring Boot in Docker (Optional)

If you want to run the Spring Boot application in a Docker container as well:

### 1. Build the Spring Boot Docker Image

```bash
./gradlew build
docker build -t document-store:latest .
```

### 2. Update docker-compose.yml

Add the application service to `docker-compose.yml`:

```yaml
services:
  app:
    build: .
    container_name: document-store-app
    ports:
      - "8080:8080"
    depends_on:
      - mongodb
    environment:
      SPRING_DATA_MONGODB_URI: mongodb://admin:password@mongodb:27017/document_db?authSource=admin
    networks:
      - document-store-network
```

Then run both services:

```bash
docker-compose up -d
```

## API Testing

See the main README.md for detailed API endpoint documentation and cURL examples.

## Troubleshooting

### MongoDB connection refused

- Ensure MongoDB container is running: `docker-compose ps`
- Wait a few seconds for MongoDB to fully initialize
- Check logs: `docker-compose logs mongodb`

### Permission denied errors

- Ensure Docker daemon is running
- On macOS with Docker Desktop, ensure the application has Docker socket access

### Data persistence

- MongoDB data is stored in the `mongodb_data` Docker volume
- This volume persists even if the container is stopped
- To delete all data: `docker-compose down -v`

## Environment-Specific Configuration

You can override the MongoDB connection URI using environment variables:

```bash
SPRING_DATA_MONGODB_URI=mongodb://admin:password@mongodb:27017/document_db?authSource=admin ./gradlew bootRun
```
