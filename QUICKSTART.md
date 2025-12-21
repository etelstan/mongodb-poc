# Quick Start Guide

## 1. Start MongoDB Docker Container

```bash
docker-compose up -d
```

Wait a few seconds for MongoDB to initialize.

## 2. Build the Application

```bash
./gradlew build
```

## 3. Run the Application

```bash
./gradlew bootRun
```

Application will be available at `http://localhost:8080`

## 4. Test an Endpoint

Create a document:
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "id": "doc-001",
    "content": {"title": "My Document"},
    "category": "sample",
    "tags": ["test"]
  }'
```

Retrieve by ID:
```bash
curl http://localhost:8080/api/documents/doc-001
```

Retrieve by category:
```bash
curl http://localhost:8080/api/documents/by-category/sample
```

Search by nested property (example):
```bash
curl "http://localhost:8080/api/documents/search?path=content.title&value=My%20Document"
```

Display data in a grid with paging (page 0, 10 items per page):
```bash
curl "http://localhost:8080/api/documents/grid?page=0&size=10"
```

Display data grid sorted by category (descending):
```bash
curl "http://localhost:8080/api/documents/grid?page=0&size=10&sort=-category"
```

Display data grid filtered by category:
```bash
curl "http://localhost:8080/api/documents/grid?page=0&size=10&filter=%7B%22category%22:%22sample%22%7D"
```

## 5. Stop Services

Stop MongoDB:
```bash
docker-compose stop
```

Stop Application:
Press `Ctrl+C` in the terminal running the application

## MongoDB Connection

- **URI**: mongodb://admin:password@localhost:27017/document_db?authSource=admin
- **Username**: admin
- **Password**: password

See DOCKER_SETUP.md for more detailed instructions and troubleshooting.
