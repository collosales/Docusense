# DocuSense

*An AI-Enhanced Document Management System*

## 📖 Overview

DocuSense is a secure and modular document management system designed for internal use in organizations dealing with large volumes of digital documents. Built using Java Spring Boot, it facilitates efficient document uploads, workflow configuration, secure access, and future-ready AI integration. The system enforces strict Role-Based Access Control (RBAC), with mocked AI components for document classification, metadata extraction, and summarization.

## 🚀 Key Features

* 📄 **Document Upload**: Upload and manage diverse document formats with automatic file type detection.
* 🔒 **User Management & Authentication**: Secure login with JWT, password hashing, and admin-controlled access.
* 🔄 **Workflow Management**: Configurable workflows for document approval and status tracking.
* 🤖 **AI Integration (Mocked)**: Simulated document classification, metadata extraction, and semantic search.
* 📡 **REST API**: Exposes endpoints for document handling, workflow operations, and user management.
* 🐳 **Containerized Deployment**: Docker-ready setup ensuring consistent behavior across environments.

## 🏗️ Architecture

The system uses a microservices approach to ensure scalability and maintainability. Java Spring Boot powers the backend services, with plans to integrate Python-based AI components in the future. Deployment can be dockerized for easier management.

## 🛠️ Setup & Run

### Requirements:

* Java 21+ and Spring Boot
* Docker (optional)
* PostgreSQL or H2 (for development)

### Quick Start:

```bash
git clone https://gitlab.ewi.tudelft.nl/cse2000-software-project/2024-2025/cluster-g/08c/docusense-intelligent-document-management-with-ai-integration.git
cd docusense-intelligent-document-management-with-ai-integration
./mvnw spring-boot:run
```

### Access the API:

* **Base URL**: `http://localhost:8080/api`
* **H2 Console**: `http://localhost:8080/h2-console` (if enabled)

## 📑 API Highlights

* **`POST /users/register`**: Register new users.
* **`POST /users/login`**: Authenticate and receive tokens.
* **`GET /users`**: List all users (admin only).
* **`POST /documents/upload`**: Upload new documents.
* **`PUT /workflow/{docuId}/createByIds`**: Initiate workflow by user IDs.
* **`GET /documents/{id}`**: Retrieve document by ID.

For detailed API specs, refer to the OpenAPI.yaml file in the "docs" folder.


## Roadmap

* ✅ MVP (Minimum Viable Product): Document uploads, user authentication, role-based access, simulated AI services.
* ⏩ Future plans: Real AI integration, a complete frontend, cloud deployment, and extended workflow functionalities.

## 👥 Contributors

* Tudor Andrei Coman
* Harsh Mishra
* Marco Alexander Smidt
* Matei Alexandru Stanescu
* Maria Ruxanda Tudor