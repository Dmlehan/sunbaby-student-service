# Sun Baby Student Service (`sunbaby-student-service`)

**Student, Auth & Attendance Microservice** for the **Sun Baby English Student Management System** (ITS 2130 – Enterprise Cloud Architecture).

## Role in Architecture
- **Parent Repository:** `sunbaby-backend-services` (Git submodule)
- **Port:** `8081`
- **Database:** MySQL 8.0 (`db_student`) + Google Cloud Storage (profile photos)
- **Stack:** Java 25, Spring Boot, Spring Data JPA, Spring Security (JWT), Spring Cloud Eureka & Config Client
- **Responsibilities:** User authentication & RBAC, student registration & management, guardian linkage, academic levels & class batches, and attendance management.

## Status
Repository structure initialized. Application implementation pending design approval.
