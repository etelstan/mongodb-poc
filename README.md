# Document Store API

A Spring Boot application with Gradle that provides REST endpoints for storing and retrieving JSON documents from MongoDB.

## Features

- **Store Documents**: POST endpoint to accept and store JSON documents in MongoDB
- **Retrieve by ID**: GET endpoint to retrieve a document by its primary key
- **Retrieve by Attribute**: GET endpoint to retrieve documents by a non-key attribute (category)
- **Retrieve All**: GET endpoint to fetch all documents
- **Delete Document**: DELETE endpoint to remove a document by ID

## Project Structure

```
├── build.gradle              # Gradle build configuration
├── settings.gradle           # Gradle settings
├── src/
│   ├── main/
│   │   ├── java/com/example/documentstore/
│   │   │   ├── DocumentStoreApplication.java    # Spring Boot main application
│   │   │   ├── controller/
│   │   │   │   └── DocumentController.java      # REST endpoints
│   │   │   ├── model/
│   │   │   │   └── Document.java                # Document entity
│   │   │   ├── repository/
│   │   │   │   └── DocumentRepository.java      # MongoDB repository
│   │   │   └── service/
│   │   │       └── DocumentService.java         # Business logic
│   │   └── resources/
│   │       └── application.yml                  # Spring Boot configuration
│   └── test/
│       └── java/com/example/documentstore/
│           └── DocumentStoreApplicationTests.java
```

## Prerequisites

- Java 21 or higher
- Gradle (or use the Gradle wrapper)
- Docker and Docker Compose (for MongoDB - see [DOCKER_SETUP.md](DOCKER_SETUP.md))
- MongoDB running (either in Docker container or standalone on localhost:27017)

## Building the Project

```bash
./gradlew build
```

## Running the Application

### Step 1: Start MongoDB in Docker

```bash
docker-compose up -d
```

See [DOCKER_SETUP.md](DOCKER_SETUP.md) for detailed Docker configuration and troubleshooting.

### Step 2: Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Store a Document (POST)

**Endpoint**: `POST /api/documents`

**Request Body**:
```json
{
  "id": "doc-001",
  "content": {
    "title": "Sample Document",
    "description": "A sample document for demonstration"
  },
  "category": "sample",
  "tags": ["demo", "sample"]
}
```

**Response**: 201 Created
```json
{
  "id": "doc-001",
  "content": {
    "title": "Sample Document",
    "description": "A sample document for demonstration"
  },
  "category": "sample",
  "tags": ["demo", "sample"]
}
```

### 2. Retrieve Document by ID (GET)

**Endpoint**: `GET /api/documents/{id}`

Example: `GET /api/documents/doc-001`

**Response**: 200 OK
```json
{
  "id": "doc-001",
  "content": {
    "title": "Sample Document",
    "description": "A sample document for demonstration"
  },
  "category": "sample",
  "tags": ["demo", "sample"]
}
```

**Response**: 404 Not Found (if document doesn't exist)

### 3. Retrieve Documents by Category (GET)

**Endpoint**: `GET /api/documents/by-category/{category}`

Example: `GET /api/documents/by-category/sample`

**Response**: 200 OK
```json
[
  {
    "id": "doc-001",
    "content": {
      "title": "Sample Document",
      "description": "A sample document for demonstration"
    },
    "category": "sample",
    "tags": ["demo", "sample"]
  }
]
```

### 4. Retrieve All Documents (GET)

**Endpoint**: `GET /api/documents`

**Response**: 200 OK
```json
[
  {
    "id": "doc-001",
    "content": {...},
    "category": "sample",
    "tags": [...]
  }
]
```

### 5. Delete Document (DELETE)

**Endpoint**: `DELETE /api/documents/{id}`

Example: `DELETE /api/documents/doc-001`

**Response**: 204 No Content

### 6. Search by Arbitrary Property (GET)

**Endpoint**: `GET /api/documents/search?path={dot.notation.path}&value={value}`

Example: `GET /api/documents/search?path=content.title&value=Sample Document`

This endpoint supports nested properties using dot notation (e.g. `content.meta.author`). It performs an equality match against the provided value.

## Testing with cURL

### Create a document:
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "id": "doc-001",
    "content": {"title": "Test Document"},
    "category": "test",
    "tags": ["test"]
  }'
```

### Retrieve by ID:
```bash
curl http://localhost:8080/api/documents/doc-001
```

### Retrieve by category:
```bash
curl http://localhost:8080/api/documents/by-category/test
```

### Retrieve all:
```bash
curl http://localhost:8080/api/documents
```

### Delete:
```bash
curl -X DELETE http://localhost:8080/api/documents/doc-001
```

## Configuration

Edit `src/main/resources/application.yml` to configure MongoDB connection:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://admin:password@localhost:27017/document_db?authSource=admin
```

The default configuration assumes MongoDB is running in Docker with:
- **Username**: admin
- **Password**: password
- **Database**: document_db

For detailed Docker setup instructions, see [DOCKER_SETUP.md](DOCKER_SETUP.md)

## Technologies Used

- Spring Boot 3.2.0
- Spring Data MongoDB
- Gradle
- Java 17
