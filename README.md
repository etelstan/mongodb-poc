# Document Store API

A Spring Boot application with Gradle that provides REST endpoints for storing and retrieving JSON documents from MongoDB with support for document grouping.

## Features

- **Store Documents**: POST endpoint to accept and store JSON documents in MongoDB
- **Document Groups**: Create and manage groups to organize documents hierarchically
- **Retrieve by ID**: GET endpoint to retrieve a document by its primary key
- **Retrieve by Attribute**: GET endpoint to retrieve documents by a non-key attribute (category or group)
- **Tag-Based Search**: Query documents by tags with flexible multi-tag matching
- **Partial Updates**: PATCH endpoint for atomic server-side document updates
- **Arbitrary Property Search**: Search documents by any nested property path
- **Retrieve All**: GET endpoint to fetch all documents or groups
- **Delete Document/Group**: DELETE endpoint to remove documents or groups by ID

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

### Document Group Endpoints

#### 1. Create a Document Group (POST)

**Endpoint**: `POST /api/groups`

**Request Body**:
```json
{
  "id": "group-001",
  "name": "Engineering",
  "description": "Documents for the engineering team"
}
```

**Response**: 201 Created
```json
{
  "id": "group-001",
  "name": "Engineering",
  "description": "Documents for the engineering team",
  "createdAt": "2025-12-21T10:30:00",
  "updatedAt": "2025-12-21T10:30:00"
}
```

#### 2. Retrieve a Group by ID (GET)

**Endpoint**: `GET /api/groups/{id}`

Example: `GET /api/groups/group-001`

**Response**: 200 OK

#### 3. Retrieve All Groups (GET)

**Endpoint**: `GET /api/groups`

**Response**: 200 OK
```json
[
  {
    "id": "group-001",
    "name": "Engineering",
    "description": "Documents for the engineering team",
    "createdAt": "2025-12-21T10:30:00",
    "updatedAt": "2025-12-21T10:30:00"
  }
]
```

#### 4. Retrieve Groups by Name (GET)

**Endpoint**: `GET /api/groups/by-name/{name}`

Example: `GET /api/groups/by-name/Engineering`

**Response**: 200 OK

#### 5. Update a Group (PATCH)

**Endpoint**: `PATCH /api/groups/{id}`

Example: `PATCH /api/groups/group-001`

**Request Body**:
```json
{
  "name": "Updated Group Name",
  "description": "Updated description"
}
```

**Response**: 200 OK (returns updated group)

#### 6. Delete a Group (DELETE)

**Endpoint**: `DELETE /api/groups/{id}`

Example: `DELETE /api/groups/group-001`

**Response**: 204 No Content

### Document Endpoints

#### 1. Store a Document (POST)

**Endpoint**: `POST /api/documents`

**Request Body** (with standard fields):
```json
{
  "id": "doc-001",
  "content": {
    "title": "Sample Document",
    "description": "A sample document for demonstration"
  },
  "category": "sample",
  "tags": ["demo", "sample"],
  "group": "group-001"
}
```

**Request Body** (with arbitrary top-level properties):
```json
{
  "id": "doc-001",
  "content": {
    "title": "Sample Document"
  },
  "category": "sample",
  "tags": ["demo"],
  "author": "John Doe",
  "version": 2,
  "metadata": {
    "created": "2025-12-12",
    "status": "active"
  }
}
```

The document supports arbitrary top-level properties in addition to the standard `id`, `content`, `category`, and `tags` fields. These extra properties will be stored and retrieved alongside the standard fields.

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

### 3b. Retrieve Documents by Group (GET)

**Endpoint**: `GET /api/documents/by-category/{groupId}`

Documents can be filtered by their group ID by querying with the group ID as the category (use the group ID you created).

Example: `GET /api/documents/by-category/group-001`

**Response**: 200 OK - Returns all documents in the specified group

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

### 7. Retrieve Documents by Tag(s) (GET)

**Endpoint**: `GET /api/documents/by-tags?tags={tag1,tag2,...}`

Example: `GET /api/documents/by-tags?tags=demo,sample`

This endpoint searches for documents where the `tags` array contains any of the specified tags. Multiple tags can be provided as a comma-separated list. Returns all documents that have at least one matching tag.

**Response**: 200 OK
```json
[
  {
    "id": "doc-001",
    "content": {
      "title": "Sample Document"
    },
    "category": "sample",
    "tags": ["demo", "sample"]
  }
]
```

### 8. Partially Update Document (PATCH)

**Endpoint**: `PATCH /api/documents/{id}`

Example: `PATCH /api/documents/doc-001`

This endpoint performs server-side atomic partial updates without requiring a full read-modify-write cycle. Only the fields you send are updated, all others remain unchanged.

**Request Body** (update specific fields):
```json
{
  "category": "new-category",
  "content.title": "Updated Title",
  "author": "New Author"
}
```

**Response**: 204 No Content (on success)

**Response**: 404 Not Found (if document doesn't exist)

**Notes:**
- Use dot notation to update nested fields (e.g., `content.title`, `content.meta.author`)
- To remove/unset a field, pass `null` as the value
- This is more efficient than GET + PUT for large documents since MongoDB handles the update atomically server-side
- Only modified fields are transmitted over the network

## Testing with cURL

### Create a document group:
```bash
curl -X POST http://localhost:8080/api/groups \
  -H "Content-Type: application/json" \
  -d '{
    "id": "group-001",
    "name": "Engineering",
    "description": "Engineering team documents"
  }'
```

### Retrieve a group:
```bash
curl http://localhost:8080/api/groups/group-001
```

### Retrieve all groups:
```bash
curl http://localhost:8080/api/groups
```

### Update a group:
```bash
curl -X PATCH http://localhost:8080/api/groups/group-001 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Group Name"
  }'
```

### Delete a group:
```bash
curl -X DELETE http://localhost:8080/api/groups/group-001
```

### Create a document (with group reference):
```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "id": "doc-001",
    "content": {"title": "Test Document"},
    "category": "test",
    "tags": ["test"],
    "group": "group-001"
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

### Retrieve by tag(s):
```bash
curl "http://localhost:8080/api/documents/by-tags?tags=test"
```

Or with multiple tags:
```bash
curl "http://localhost:8080/api/documents/by-tags?tags=test,demo"
```

### Partial update (PATCH):
```bash
curl -X PATCH http://localhost:8080/api/documents/doc-001 \
  -H "Content-Type: application/json" \
  -d '{
    "category": "updated-category",
    "content.title": "New Title"
  }'
```

### Search by property:
```bash
curl "http://localhost:8080/api/documents/search?path=content.title&value=Test%20Document"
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
