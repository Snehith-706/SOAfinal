# ScholarSphere – Digital Knowledge Platform

**A Microservices-Based Digital Content Management and Access Control Platform**

[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-blue)](https://www.postgresql.org/)
[![Architecture](https://img.shields.io/badge/Architecture-Microservices-purple)](https://microservices.io/)

---

## 1. Project Overview

ScholarSphere is a Digital Knowledge Platform developed using Spring Boot and Microservices Architecture.

The platform provides digital books, academic journals, research documents, and other educational resources to users through a centralized application.

It provides secure authentication, content management, access permission management, and usage tracking.

The system uses JWT-based authentication, API Gateway routing, and Eureka Service Discovery to support secure communication between microservices.

## 2. Problem Statement

The company ScholarSphere Digital requires an online publishing and access control platform to deliver digital books, academic journals, and research documents to subscription-based users.

The platform must:

- Enforce granular digital access rights.
- Track reading history and user engagement.
- Prevent unauthorized content access.
- Provide secure authentication and authorization.
- Manage digital content efficiently.
- Support independent and scalable microservices.

## 3. Project Objectives

- Develop a microservices-based digital knowledge platform.
- Implement secure authentication using JWT.
- Manage digital content through REST APIs.
- Control user permissions and content access.
- Record user activity and usage information.
- Implement API Gateway routing.
- Enable service registration and discovery using Eureka.
- Perform unit, integration, and API testing.

## 4. System Architecture

The project follows Microservices Architecture, where each service is responsible for a specific business function.

### Architecture Components

1. Auth Service – Handles user registration, login, and JWT authentication.
2. Content Service – Manages digital content.
3. Access Service – Manages user access permissions.
4. Usage Service – Records user activity and usage information.
5. API Gateway – Provides centralized API routing.
6. Eureka Server – Provides service registration and discovery.

### Architecture Diagram

```text
                    CLIENT
                      |
                      v
                API GATEWAY
                  Port 8000
                      |
          +-----------+-----------+
          |           |           |
          v           v           v
      AUTH SERVICE CONTENT SERVICE ACCESS SERVICE
          |           |           |
          +-----------+-----------+
                      |
                      v
                 USAGE SERVICE

             EUREKA SERVER
                Port 8761
          Service Registration
             and Discovery

             POSTGRESQL
             Database Layer
```

*Conceptual architecture diagram. Actual service ports and database connections should be configured according to the application properties.*

## 5. Microservices Description

### 5.1 Auth Service

**Responsibility:** Authentication and authorization.

Features:
- User registration.
- User login.
- Password encryption.
- JWT token generation.
- JWT token validation.
- Role-based authentication.

### 5.2 Content Service

**Responsibility:** Digital content management.

Features:
- Create digital content.
- Retrieve all content.
- Retrieve content by ID.
- Update content.
- Delete content.
- Validate content information.

### 5.3 Access Service

**Responsibility:** User content permission management.

Features:
- Grant content access.
- Check user access permissions.
- Retrieve access information by user.
- Retrieve access information by content.
- Revoke content access.
- Manage access status.

### 5.4 Usage Service

**Responsibility:** User activity and usage tracking.

Features:
- Record content usage.
- Retrieve usage information by user.
- Retrieve usage information by content.
- Retrieve usage information by user and content.
- Maintain user engagement information.

### 5.5 API Gateway

**Responsibility:** Centralized request routing.

Features:
- Routes client requests to appropriate microservices.
- Provides a single entry point for the application.
- Supports integration with service discovery.
- Helps centralize request handling.

### 5.6 Eureka Server

**Responsibility:** Microservice registration and discovery.

Features:
- Registers microservices.
- Maintains service instances.
- Enables service discovery.
- Supports dynamic service communication.

## 6. Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| Architecture | Microservices |
| API Style | REST APIs |
| Authentication | JWT |
| Security | Spring Security |
| Service Discovery | Netflix Eureka |
| API Routing | Spring Cloud Gateway |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, AssertJ |
| Integration Testing | Spring Boot Test, H2 |
| API Testing | Postman / REST Client |
| Version Control | Git and GitHub |
| Containerization | Docker (deployment implementation pending) |
| Infrastructure as Code | Terraform (implementation pending) |
| Cloud Platform | AWS (deployment pending) |

## 7. Database Design

The application uses PostgreSQL for persistent data storage.

The project maintains data for different business functions:

- User information and authentication.
- Digital content information.
- User content access permissions.
- Content usage and activity records.

The Access Service uses an access control entity with fields such as:

| Field | Description |
|---|---|
| accessId | Unique access record ID |
| userId | User identifier |
| contentId | Content identifier |
| accessStatus | Current access status |

The Content Service uses a content entity with fields such as:

| Field | Description |
|---|---|
| contentId | Unique content ID |
| title | Content title |
| type | Content type |
| author | Content author |
| description | Content description |
| resourceUrl | Content resource URL |

## 8. Security Implementation

ScholarSphere uses Spring Security and JSON Web Tokens (JWT) to protect application endpoints.

### Authentication Workflow

1. User registers through Auth Service.
2. User logs in using credentials.
3. Auth Service verifies the credentials.
4. A JWT token is generated.
5. The client sends the token in the Authorization header.
6. Protected services validate the token.
7. Authorized requests are processed.

Example Authorization header:

```http
Authorization: Bearer <JWT_TOKEN>
```

### Role-Based Authorization

The application uses roles such as:

- USER
- ADMIN

Administrative operations are restricted to authorized users.

## 9. REST API Endpoints

### Content Service

Base path: `/contents`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/contents` | Create content |
| GET | `/contents` | Retrieve all content |
| GET | `/contents/{id}` | Retrieve content by ID |
| PUT | `/contents/{id}` | Update content |
| DELETE | `/contents/{id}` | Delete content |

### Access Service

Base path: `/access`

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/access/grant/{userId}/{contentId}` | Grant access |
| GET | `/access/check/{userId}/{contentId}` | Check access |
| GET | `/access/user/{userId}` | Get access by user |
| GET | `/access/content/{contentId}` | Get access by content |
| PUT | `/access/revoke/{userId}/{contentId}` | Revoke access |

### Auth Service

Authentication endpoints:

- `/auth/signup`
- `/auth/signin`

### Usage Service

Usage Service provides operations for:

- Recording content usage.
- Retrieving usage by user.
- Retrieving usage by content.
- Retrieving usage by user and content.

Refer to the respective controller classes for the exact HTTP methods and endpoint paths.

## 10. Testing Implementation

Testing is performed to verify application functionality, database operations, REST API behavior, and security.

### Testing Tools

- JUnit 5
- Mockito
- AssertJ
- Spring Boot Test
- Spring Data JPA Test
- MockMvc
- H2 Database
- Spring Security Test

### Implemented Test Results

| Service | Test Category | Test Cases |
|---|---|---:|
| Access Service | Unit Testing | 10 |
| Access Service | Repository Testing | 5 |
| Access Service | Controller and Security Testing | 10 |
| Content Service | Unit Testing | 7 |
| Content Service | Repository Testing | 5 |
| Content Service | Controller and Security Testing | 10 |
| **Total** | **Passing Tests** | **47** |

All 47 listed tests passed during the recorded test runs.

### Testing Types

**Unit Testing**
- Tests individual service methods.
- Uses Mockito to mock dependencies.
- Uses AssertJ to verify expected results.

**Repository Integration Testing**
- Tests database operations.
- Uses Spring Data JPA testing.
- Uses H2 in-memory database for tests.

**Controller Testing**
- Tests REST API endpoints using MockMvc.
- Verifies HTTP responses.
- Checks role-based authorization.

**Further Testing Work**
- Authentication-specific tests.
- Additional request validation tests.
- Contract testing between communicating services.
- Complete end-to-end testing through API Gateway.
- Code coverage reporting.

## 11. Project Folder Structure

```text
SOAfinal/
│
├── access-service/
│
├── api-gateway/
│
├── auth-service/
│
├── content-service/
│
├── eureka-server/
│
├── usage-service/
│
└── README.md
```

## 12. Prerequisites

To run the project locally, install:

- Java 21 or a compatible supported Java version.
- Maven.
- PostgreSQL.
- Git.
- Spring Tool Suite or IntelliJ IDEA.

Docker and Terraform will be used in the cloud deployment stage.

## 13. Running the Project Locally

### Step 1: Clone the repository

```bash
git clone https://github.com/Snehith-706/SOAfinal.git
```

### Step 2: Open the project

Open the required microservice folders in Spring Tool Suite or IntelliJ IDEA.

### Step 3: Configure the database

Configure the PostgreSQL connection details in the respective application configuration files.

Use environment variables or local configuration files for credentials. Do not commit passwords or secret keys.

### Step 4: Start Eureka Server

Run the Eureka Server application.

Eureka Dashboard:

```text
http://localhost:8761
```

### Step 5: Start the microservices

Start the following services using their Spring Boot application classes:

1. Auth Service
2. Content Service
3. Access Service
4. Usage Service

### Step 6: Start API Gateway

Run the API Gateway application.

The Gateway is configured to provide centralized access to the microservices.

### Step 7: Test the APIs

Use Postman or a REST client to test the endpoints.

**Note:** Configure the database, service ports, Eureka registration and Gateway routes according to the respective application properties before starting the services.

## 14. Docker Implementation

Docker will be used to package the Spring Boot microservices into containers.

Planned implementation:

- Dockerfiles for individual microservices.
- Docker images for application services.
- Docker Compose for managing multiple containers.
- Container networking for service communication.
- Persistent database storage.

**Status:** Docker containerization and full application deployment are in progress.

## 15. Terraform and Cloud Infrastructure

Terraform will be used to provision cloud infrastructure using Infrastructure as Code (IaC).

Planned infrastructure:

- AWS VPC.
- Public subnet.
- Security Groups.
- EC2 instance.
- IAM configuration.
- Application deployment environment.

**Status:** Terraform implementation and cloud infrastructure provisioning are pending.

## 16. Cloud Deployment

The application is planned for deployment on AWS.

The deployment will include:

- Containerized Spring Boot microservices.
- API Gateway.
- Eureka Server.
- Database connectivity.
- Public application access.
- Application monitoring and logging.

### Deployment URL
http://ec2-3-14-69-120.us-east-2.compute.amazonaws.com:6006/swagger-ui/index.html

###Github URL
https://github.com/Snehith-706/SOAfinal.git


The public deployment URL will be added after successful cloud deployment and verification.

## 17. Team Members and Individual Contributions

This project was developed collaboratively by a team of three members.

| Name | Student ID | Role |
|---|---|---|
| E. Snehith | 2400030706 | Team Lead |
| B. Sivasai | 2400030662 | Team Member |
| R. Sai Krishna | 2400033071 | Team Member |

### E. Snehith – Team Lead

- Led and coordinated project development.
- Contributed to Auth Service and Content Service.
- Worked on overall microservices architecture and integration.
- Coordinated testing and project documentation.

### B. Sivasai – Team Member

- Developed Access Service.
- Developed Usage Service.
- Implemented content access permission management.
- Worked on user activity and usage tracking.

### R. Sai Krishna – Team Member

- Worked on API Gateway configuration.
- Contributed to microservice integration.
- Worked on application testing.
- Tested API endpoints and application functionality.

All team members collaborated on the development and integration of the ScholarSphere Digital Knowledge Platform.

## 18. Future Enhancements

- Complete Docker containerization.
- Implement Terraform-based AWS infrastructure provisioning.
- Complete cloud deployment with a public URL.
- Expand authentication and validation test coverage.
- Implement contract testing for service communication.
- Add end-to-end automated testing.
- Generate JaCoCo code coverage reports.
- Improve monitoring and application observability.

## 19. GitHub Repository

Source Code:

https://github.com/Snehith-706/SOAfinal

The repository contains the six microservice project directories and project source code.

## 20. Conclusion

ScholarSphere Digital Knowledge Platform demonstrates the use of Spring Boot Microservices Architecture to develop a secure and modular digital content management system.

The project implements authentication, content management, access permission management, usage tracking, API Gateway routing, and Eureka service discovery.

Automated testing is used to verify important service, repository, controller, and security functionality.

The project is being extended with Docker, Terraform, and cloud deployment to provide a complete cloud-hosted digital knowledge platform.

---

**Developed as an academic team project by:**

E. Snehith | B. Sivasai | R. Sai Krishna
