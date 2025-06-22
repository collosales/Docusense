# 📚 DocuSense
**_An AI-Enhanced Document Management System_**

---

## 📖 Overview

**DocuSense** is a secure and modular document management system designed for internal use in organizations that handle large volumes of digital documents. Built using **Java Spring Boot**, it facilitates:

- Efficient document uploads
- Workflow configuration
- Secure access
- Future-ready AI integration (currently mocked)

The system enforces strict **Role-Based Access Control (RBAC)** and includes mocked AI components for:

- Document classification
- Metadata extraction
- Summarization

---

## 🚀 Key Features

- 📄 **Document Upload**  
  Upload and manage diverse document formats with automatic file type detection.

- 🔒 **User Management & Authentication**  
  Secure login via JWT, password hashing, and admin-controlled access.

- 🔄 **Workflow Management**  
  Configurable workflows for document approval and status tracking.

- 🤖 **AI Integration**  
  Document classification, categorization.

- 📡 **REST API**  
  Exposes endpoints for documents, workflows, and user operations.

- 🐳 **Containerized Deployment**  
  Docker-ready setup for consistent deployment across environments.

---

## 🏗️ Architecture

The system adopts a **microservices-friendly architecture** for scalability and maintainability.
- **Backend**: Java Spring Boot
- **Microservices**: AI microservice (categorization and summary) and Docusense application microservice
- **Database**: PostgreSQL or H2
- **Deployment**: Docker-compatible, supports both local and cloud environments

---

## 🛠️ Setup & Run

### ✅ Requirements

- Java 21+
- Spring Boot
- Docker (optional)
- PostgreSQL or H2 (for development)

### ⚡ Quick Start

```bash
git clone https://gitlab.ewi.tudelft.nl/cse2000-software-project/2024-2025/cluster-g/08c/docusense-intelligent-document-management-with-ai-integration.git
cd docusense-intelligent-document-management-with-ai-integration
./mvnw spring-boot:run
```

### 🌐 Access the API

- **Base URL**: `http://localhost:8080/api`
- **H2 Console** (if enabled): `http://localhost:8080/h2-console`

---

## 📑 API Highlights

| Method | Endpoint                          | Description                       |
|--------|-----------------------------------|-----------------------------------|
| POST   | `/users/register`                 | Register new users                |
| POST   | `/users/login`                    | Authenticate and receive tokens   |
| GET    | `/users`                          | List all users (admin only)       |
| POST   | `/documents/upload`              | Upload new documents              |
| PUT    | `/workflow/{docuId}/createByIds` | Initiate workflow by user IDs     |
| GET    | `/documents/{id}`                | Retrieve document by ID           |

> 🔍 For full specs, refer to the `OpenAPI.yaml` file in the `docs` folder.

---

## 🚢 Deployment Instructions

1. Create a Docker Hub account.
2. Start Docker application locally.
3. Update `application.properties`:

```properties
spring.datasource.url=yourclouddatabaseurl
spring.datasource.username=yourcloudusername
spring.datasource.password=yourcloudpassword
```

4. Run the following Docker commands:

```bash
docker build -t docusenseapplication .
docker tag docusenseapplication yourusername/docusenseapplication:latest
docker push yourusername/docusenseapplication:latest
```

---

## 🛣️ Roadmap

- ✅ **MVP**:
    - Document uploads
    - User authentication
    - Role-based access
    - Separated AI services
  
- ✅ **Extra features**:
    - Custom Workflows
    - Document versioning
    - Notifications (email)
    - Signing documents in front-end
    - Google address login
  

- ⏩ **Future Plans**:
    - More AI models integration
    - Extended workflow functionality
    - Encryption algorithms
    - Deployment on original domain
    - Make preview for all document types work

---

## 👥 Contributors

- **Tudor Andrei Coman**
- **Harsh Mishra**
- **Marco Alexander Smidt**
- **Matei Alexandru Stanescu**
- **Maria Ruxanda Tudor**