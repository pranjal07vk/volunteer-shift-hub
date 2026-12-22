# Volunteer Shift Hub

A Spring Boot REST API for managing volunteer organizations and their volunteer shift listings.

## Overview

Volunteer Shift Hub allows organizations to register their profiles and publish volunteer opportunities. Each volunteer shift belongs to an existing organizer.

The application uses a layered architecture with:
- **Entities:** JPA-persisted OrganizerProfile and VolunteerShift.
- **Repositories:** Spring Data JPA for database operations.
- **Services:** Business logic, validation, and relationship management.
- **Controllers:** REST endpoints.
- **DTOs:** Separate request and response objects to maintain a clean API boundary.

## Tech Stack

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Jakarta Bean Validation
- JUnit and Mockito

## Data Model

### OrganizerProfile

| Field | Description |
|---|---|
| id | Generated primary key |
| organizationName | Organization name |
| email | Unique contact email |
| mission | Organization mission |
| causes | List of causes supported |

### VolunteerShift

| Field | Description |
|---|---|
| id | Generated primary key |
| title | Volunteer opportunity title |
| description | Opportunity description |
| tags | List of associated tags |
| ownerId | ID of the owning organizer |

**Relationship:** One OrganizerProfile can own multiple VolunteerShift records. Every shift must reference an existing organizer.

## Prerequisites

- Java 21
- PostgreSQL
- Git

## Setup and Installation

### 1. Clone the repository

```bash
git clone https://github.com/pranjal07vk/volunteer-shift-hub.git
cd volunteer-shift-hub
```

### 2. Create the PostgreSQL database

Create a database named:

```sql
CREATE DATABASE volunteershifthub_db;
```

Configure a PostgreSQL user with permission to access this database.

The application currently uses the following connection settings:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/volunteershifthub_db
spring.datasource.username=devconnect_c
spring.datasource.password=${DB_PASSWORD}
```

If you use a different PostgreSQL username, update the configuration accordingly.

### 3. Configure the database password

Set the `DB_PASSWORD` environment variable in your terminal:

```bash
export DB_PASSWORD='your_database_password'
```

Replace the placeholder with your actual PostgreSQL password.

Do not commit database credentials to the repository.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

### 5. Run tests

```bash
./mvnw clean test
```

## API Endpoints

Base URL: `http://localhost:8080`

### Organizer Profiles

Base path: `/api/profiles`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/profiles` | Create an organizer |
| GET | `/api/profiles` | Retrieve all organizers |
| GET | `/api/profiles/{id}` | Retrieve an organizer by ID |
| PUT | `/api/profiles/{id}` | Replace an organizer |
| PATCH | `/api/profiles/{id}` | Partially update an organizer |
| GET | `/api/profiles/search?tag={tag}` | Search organizers by cause |

Example request:

```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

### Volunteer Shift Listings

Base path: `/api/listings`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/listings` | Create a volunteer shift |
| GET | `/api/listings` | Retrieve all shifts |
| GET | `/api/listings/{id}` | Retrieve a shift by ID |
| PUT | `/api/listings/{id}` | Replace a shift |
| PATCH | `/api/listings/{id}` | Partially update a shift |
| GET | `/api/listings/search?tag={tag}` | Search shifts by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Retrieve shifts belonging to an organizer |

Example request:

```json
{
  "title": "Riverbank Cleanup Drive",
  "description": "Help remove waste from the riverbank",
  "tags": ["environment", "cleanup"],
  "ownerId": 1
}
```

## Update Semantics

### PUT

PUT performs a full resource replacement. All required fields must be supplied.

### PATCH

PATCH updates only the fields supplied in the request. Fields omitted from the request remain unchanged.

Explicit null handling:

| Field | Explicit null behavior |
|---|---|
| Organizer organizationName | Rejected |
| Organizer email | Rejected |
| Organizer causes | Rejected |
| Organizer mission | Clears the field |
| Shift title | Rejected |
| Shift tags | Rejected |
| Shift ownerId | Rejected |
| Shift description | Clears the field |

This distinction is implemented using supplied-field tracking in the PATCH request DTOs.

## Search Behavior

- Cause and tag searches are case-insensitive.
- Matching is exact, not substring-based.
- Search results are distinct.
- No matching results return an empty JSON array (`[]`).

## HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 400 | Invalid request or validation failure |
| 404 | Resource or referenced organizer not found |
| 409 | Duplicate organizer email |

An existing organizer with no volunteer shifts receives `200 OK` with an empty array. A nonexistent organizer receives `404 Not Found`.

## Testing and Verification

The project has been tested using automated service and controller tests, as well as manual HTTP integration checks.

Automated test results:

- 22 tests executed
- 0 failures
- 0 errors
- 0 skipped

Manual verification included:
- Creating and retrieving organizers and shifts.
- Updating resources through PUT and PATCH.
- Case-insensitive exact tag matching.
- Required-field and email validation.
- Explicit null handling.
- Duplicate email rejection.
- Missing organizer and shift handling.
- Empty search results and empty owner listings.
- Updating a shift's organizer association.
- Persistence across application restarts.

## Project Scope

This implementation focuses on organizer profiles and volunteer shift management.

Authentication, pagination, event publishing, volunteer signups, capacity management, and cancellation workflows are outside the scope of this assignment.
