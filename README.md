# Job Portal Application

A modern job portal application built with Spring Boot, MongoDB, Kafka, and Thymeleaf. This application allows users to post jobs, subscribe to job alerts, and receive email notifications.

## Features

- **Job Posting**: Create, read, update, and delete job listings
- **Job Search**: Search jobs with various filters (location, skills, employment type, etc.)
- **Email Subscriptions**: Users can subscribe to job alerts
- **Email Notifications**: Get notified about new job postings
- **Daily/Weekly Digests**: Receive job digests based on preferences
- **Responsive UI**: Built with Thymeleaf and Bootstrap

## Prerequisites

- Java 17 or higher
- Maven 3.8.4 or higher
- Docker and Docker Compose
- MongoDB (included in Docker Compose)
- Kafka (included in Docker Compose)

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd portal
```

### 2. Build the application

```bash
mvn clean install
```

### 3. Run with Docker Compose

This will start all required services:
- MongoDB
- MongoDB Express (Web UI at http://localhost:8081)
- Zookeeper
- Kafka
- MailHog (Email testing at http://localhost:8025)
- Job Portal Application (http://localhost:8080)

```bash
docker-compose up --build
```

### 4. Access the application

- **Job Portal**: http://localhost:8080
- **MongoDB Express**: http://localhost:8081
- **MailHog (Email Testing)**: http://localhost:8025

## Configuration

### Environment Variables

Create a `.env` file in the root directory with the following variables:

```env
# Email Configuration
SPRING_MAIL_USERNAME=your-email@gmail.com
SPRING_MAIL_PASSWORD=your-app-specific-password

# Application Configuration
SPRING_PROFILES_ACTIVE=dev
```

### Application Properties

Main configuration file: `src/main/resources/application.yml`

## API Documentation

Once the application is running, you can access the API documentation at:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI Docs: http://localhost:8080/v3/api-docs

## Project Structure

```
src/main/java/com/job/portal/
├── config/           # Configuration classes
├── controller/       # REST controllers
├── dto/              # Data Transfer Objects
├── event/            # Application events
├── exception/        # Custom exceptions
├── kafka/            # Kafka producers and consumers
├── model/            # Domain models (entities)
├── repository/       # Data access layer
├── service/          # Business logic
│   └── impl/         # Service implementations
└── JobPortalApplication.java  # Main application class
```

## Development

### Running Tests

```bash
mvn test
```

### Code Style

This project uses Google Java Format. You can format the code using:

```bash
mvn spotless:apply
```

## Deployment

### Building a Docker Image

```bash
docker build -t job-portal:latest .
```

### Running in Production

1. Update the `docker-compose.yml` file with production settings
2. Set up environment variables for production
3. Run with Docker Compose:

```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
