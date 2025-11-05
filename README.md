# Energy Management System – Distributed Request–Reply Architecture

**Faculty of Automation and Computer Science**  
**Distributed Systems – Assignment 1 (Request–Reply Communication)**  
**Academic Year:** 2025-2026  

---

## Project Overview
This project implements an **Energy Management System (EMS)** built on a **Request–Reply communication paradigm** and a **distributed microservice architecture**.  
It allows authenticated users to access, monitor, and manage smart energy devices through independent containerized services deployed with **Docker** and orchestrated by **Traefik** (reverse proxy + API gateway).

The platform defines two roles:

- **Administrator** — CRUD on Users and Devices; assign/unassign devices to users.  
- **Client** — login and view the devices assigned to their account.

---

## Components

| Component | Description                                                      |
| --- |------------------------------------------------------------------|
| **Frontend (React)** | Role-based UI for login and CRUD pages.                          |
| **Auth Microservice** | Login, register, adminCreate, JWT generation & verification.     |
| **User Microservice** | CRUD for users.                                                  |
| **Device Microservice** | CRUD for devices & mapping devices to users.                     |
| **Traefik Gateway** | Reverse proxy & API gateway; validates requests via ForwardAuth. |
| **PostgreSQL Databases** | Dedicated DB per microservice (auth/user/device).                |

---

## Technologies

- **Backend:** Java 21, Spring Boot 3.x, Spring Security, Spring Data JPA  
- **Frontend:** React 
- **Gateway:** Traefik  
- **Auth:** JWT (stateless)  
- **Docs:** Swagger / OpenAPI 3  
- **Deployment:** Docker & Docker Compose


## Repository Structure

```
backend/
 ├── Auth/        # Authentication microservice
 ├── User/        # User management microservice
 ├── Device/      # Device management microservice
frontend/
 └── energy-ui/   # React app (Vite)
docker-compose.yml
```

---

## Build & Run

### 1) Clone
```bash
git clone https://gitlab.com/<ds_2025_30242_bojan_carina>/DS2025_30242_Bojan_Carina_Assignment_1.git
cd DS2025_30242_Bojan_Carina_Assignment_1
```

### 2) Backend env files
Each service has its own `.env`. Example for **device.env**:
```
SPRING_DATASOURCE_URL=jdbc:postgresql://db_device:5432/device_db
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# Swagger behind Traefik (/devices prefix)
SPRINGDOC_SWAGGER_UI_URLS_0_NAME=Device Service API
SPRINGDOC_SWAGGER_UI_URLS_0_URL=/devices/v3/api-docs
SPRINGDOC_SWAGGER_UI_CONFIG_URL=/devices/v3/api-docs/swagger-config
```

### 3) Start everything with Docker
```bash
docker-compose up --build
```
When the containers are up:

| Service | URL |
| --- | --- |
| Frontend UI | http://localhost |
| Auth Swagger | http://localhost/auth/swagger-ui/index.html |
| User Swagger | http://localhost/users/swagger-ui/index.html |
| Device Swagger | http://localhost/devices/swagger-ui/index.html |
| Traefik Dashboard | http://localhost:80 |

> Traefik routing and ForwardAuth are defined in `docker-compose.yml`.


## Authentication Flow

1. The user logs in via **Auth** (`POST /auth/login`) or registers (`POST /auth/register`).  
2. The Auth service returns a **JWT**.  
3. The frontend stores the token (e.g., `localStorage`) and adds it to the `Authorization: Bearer <token>` header.  
4. **Traefik** validates each request via `forwardAuth` to `auth-micro:8083/auth/jwt-verification`.  
5. If valid, the request is forwarded to the target microservice.

---

## API Summary

### Auth
| Method | Path | Description |
| --- | --- | --- |
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Authenticate & get JWT |
| POST | `/auth/createAdmin` | Create admin & get JWT
| GET | `/auth/jwt-verification` | Validate JWT (used by Traefik) |

### Users
| Method | Path | Description |
| --- | --- | --- |
| GET | `/users` | List users (Admin) |
| GET | `/users/{id}` | Get user |
| POST | `/users` | Create user |
| PUT | `/users/{id}` | Update user |
| DELETE | `/users/{id}` | Delete user |

### Devices
| Method | Path | Description                  |
|--------| --- |------------------------------|
| GET    | `/devices` | List devices (Admin)         |
| GET    | `/devices/mine` | Devices for current client   |
| POST   | `/devices` | Create device                |
| PUT    | `/devices/{id}` | Update device, Assign Device |
| DELETE | `/devices/{id}` | Delete device                |

> Minimal device fields: **id**, **name**, **maxConsumption**, **userId**, **description**.  
> Minimal user fields: **id**, **username**, **email**, **role**, **fullName**, **age**.

---

## Swagger / OpenAPI

Each service exposes Swagger UI and the OpenAPI spec:

| Service | Swagger UI |
| --- | --- |
| Auth | `/auth/swagger-ui/index.html` |
| User | `/users/swagger-ui/index.html` |
| Device | `/devices/swagger-ui/index.html` |

The UI fetches `/…/v3/api-docs` through Traefik using the configured prefixes (e.g., `/devices/v3/api-docs`).

---

## Traefik (in docker-compose)

Example label snippets you’ll see (already set up):

```yaml
- "traefik.http.routers.device-swagger.rule=PathPrefix(`/devices/swagger-ui`) || PathPrefix(`/devices/v3/api-docs`)"
- "traefik.http.routers.device-swagger.middlewares=device-docs-strip@docker"
- "traefik.http.middlewares.device-docs-strip.stripprefix.prefixes=/devices"

- "traefik.http.routers.device.rule=PathPrefix(`/api/devices`)"
- "traefik.http.routers.device.middlewares=device-stripprefix@docker,auth-forward@docker"
- "traefik.http.middlewares.device-stripprefix.stripprefix.prefixes=/api"

- "traefik.http.middlewares.auth-forward.forwardauth.address=http://auth-micro:8083/auth/jwt-verification"
- "traefik.http.middlewares.auth-forward.forwardauth.authRequestHeaders=Authorization"
- "traefik.http.middlewares.auth-forward.forwardauth.authResponseHeaders=Id,Role"
```

---

## Author

**Name:** Bojan Carina  
**Group:** _DS2025 – Group 30242  
**Course:** Distributed Systems

