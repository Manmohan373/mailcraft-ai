# MailCraft AI – AI-Powered Email Template Generator

MailCraft AI is a Spring Boot REST API that generates short, clear, and customer-friendly email templates using OpenAI.

The application accepts an email purpose, recipient name, and preferred tone, then generates a suitable email subject and body using an AI model.

## Features

- AI-powered email generation using OpenAI.
- Support for multiple email tones:
  - PROFESSIONAL
  - FRIENDLY
  - FORMAL
  - PERSUASIVE
  - APOLOGETIC
- Request validation using Jakarta Bean Validation.
- Centralized exception handling.
- Configurable AI model and API credentials through environment variables.
- AI response-time measurement and logging.
- Consistent API response structure.
- Modular controller, service, client, DTO, and configuration layers.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Web MVC | REST API development |
| Spring Validation | Request validation |
| Spring RestClient | OpenAI API communication |
| Jackson | JSON processing |
| Maven | Dependency management |
| OpenAI Responses API | AI-powered email generation |
| SLF4J | Application logging |

## Architecture

The application follows a layered architecture to maintain separation of concerns.

```text
Client (Postman / Frontend)
          |
          v
EmailTemplateController
          |
          v
EmailGenerationService
          |
          +----------------------+
          |                      |
          v                      v
EmailPromptBuilder          OpenAIClient
                                 |
                                 v
                         OpenAI Responses API
                                 |
                                 v
                         AI-generated content
                                 |
                                 v
                         JSON response parsing
                                 |
                                 v
                         API response returned
```

### Main Components

| Component | Responsibility |
|---|---|
| Controller | Exposes the email generation REST endpoint. |
| EmailGenerationService | Coordinates email generation and response processing. |
| EmailPromptBuilder | Constructs the prompt using the request details. |
| OpenAIClient | Communicates with the OpenAI API. |
| OpenAIConfig | Configures the HTTP client and API authentication. |
| DTOs | Defines request and response structures. |
| GlobalExceptionHandler | Handles application exceptions centrally. |

## Prerequisites

- Java 21 or later
- Maven
- OpenAI API key with available API credits
- Postman or any REST API client

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_GITHUB_USERNAME/mailcraft-ai.git
cd mailcraft-ai
```

Replace `YOUR_GITHUB_USERNAME` with your GitHub username.

### 2. Configure environment variables

The application reads the OpenAI API key from an environment variable to avoid hardcoding sensitive credentials.

**Windows CMD:**

```cmd
set OPENAI_API_KEY=your_openai_api_key
set OPENAI_MODEL=gpt-4.1-mini
```

These commands configure the variables for the current terminal session.

Alternatively, use `setx` to persist them for future terminal sessions:

```cmd
setx OPENAI_API_KEY "your_openai_api_key"
setx OPENAI_MODEL "gpt-4.1-mini"
```

Open a new terminal after using `setx`.

Never commit your actual API key to GitHub.

### 3. Configure application.yml

```yaml
spring:
  application:
    name: mailcraft-ai

server:
  port: 8080

openai:
  api:
    key: ${OPENAI_API_KEY}
    model: ${OPENAI_MODEL:gpt-4.1-mini}
    timeout: 30s

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      show-details: never
```

### 4. Run the application

Using Maven:

```bash
mvn spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

## API Documentation

### Generate Email

**Endpoint**

```http
POST /api/v1/emails/generate
```

**Full URL**

```text
http://localhost:8080/api/v1/emails/generate
```

**Request Headers**

```http
Content-Type: application/json
```

**Sample Request**

```json
{
  "purpose": "Follow up regarding the status of my job application after completing the technical interview",
  "recipient_name": "John",
  "tone": "PROFESSIONAL"
}
```

**Sample Successful Response**

HTTP Status: `200 OK`

```json
{
  "success": true,
  "message": "Email generated successfully",
  "data": {
    "recipientName": "John",
    "tone": "PROFESSIONAL",
    "subject": "Follow-up on Job Application",
    "emailBody": "Dear John,\n\nI hope you are doing well. I am writing to follow up on the status of my application after completing the technical interview. I would appreciate any updates you could share.\n\nBest regards",
    "aiResponseTimeMs": 1850
  },
  "timestamp": "2026-12-14T12:00:00Z"
}
```

*Note: The subject, email body, response time, and timestamp are illustrative. Actual generated content and response time will vary.*

### Request Parameters

| Field | Type | Required | Description |
|---|---|---|---|
| purpose | String | Yes | Purpose of the email |
| recipient_name | String | Yes | Name of the recipient |
| tone | Enum | Yes | Desired writing tone |

### Validation Rules

- Purpose must not be blank and cannot exceed 500 characters.
- Recipient name must not be blank and cannot exceed 100 characters.
- Tone is mandatory and must be one of the supported enum values.

### Sample Error Response

HTTP Status: `400 Bad Request`

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "purpose": "Purpose is required"
  },
  "timestamp": "2026-12-14T12:00:00Z"
}
```

### AI Service Error Response

If the external AI service is unavailable or cannot process the request:

```json
{
  "success": false,
  "message": "AI email generation service is currently unavailable",
  "errors": {},
  "timestamp": "2026-12-14T12:00:00Z"
}
```

## Health Check

The application exposes a Spring Boot Actuator health endpoint:

```http
GET /actuator/health
```

## AI Prompt Design

The prompt is constructed dynamically using the request parameters:

- Recipient name
- Email purpose
- Requested tone

The prompt instructs the AI model to:

1. Generate a relevant email subject.
2. Address the recipient by name.
3. Understand and reflect the supplied email purpose.
4. Maintain the requested writing tone.
5. Keep the email concise and customer-friendly.
6. Avoid inventing facts or commitments.
7. Return a JSON response containing `subject` and `emailBody`.

The generated JSON is parsed by the backend before constructing the final API response.

## Error Handling

The application uses centralized exception handling to provide consistent error responses.

It handles:

- Request validation failures.
- Invalid JSON or unsupported enum values.
- AI provider communication failures.
- Invalid or incomplete AI-generated responses.
- Unexpected application exceptions.

## Configuration and Security

- API credentials are injected through environment variables.
- Sensitive credentials are not stored in source code.
- AI provider communication is isolated in a dedicated client component.
- Application exceptions are handled centrally.

## Future Improvements

- Introduce a provider abstraction to support multiple AI providers.
- Add a mock AI provider for local testing without API credits.
- Add automated unit and integration tests.
- Improve structured AI output validation.
- Add API documentation using OpenAPI/Swagger.

## Author

**Manmohan Pattnaik**

Java Backend Developer

[GitHub](https://github.com/YOUR_GITHUB_USERNAME)

---

**Project:** MailCraft AI – AI-Powered Email Template Generator
