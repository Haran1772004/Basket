# 🍎 AI-Powered Fruit Box Subscription Platform

A full-stack web application for managing fruit and vegetable subscription services with secure authentication, cloud deployment, and AI-based recommendation concepts.

---

# 🚀 Features

* User Registration & Login
* JWT-Based Authentication
* Role-Based Authorization
* Fruit Subscription Management
* Order Management System
* Admin Dashboard APIs
* RESTful API Architecture
* AWS Cloud Deployment
* Secure Frontend-Backend Communication
* AI-Based Personalized Fruit Recommendation Concept

---

# 🛠️ Tech Stack

## Frontend

* React.js
* Axios
* Vite

## Backend

* Java
* Spring Boot
* Spring Security
* Spring Data JPA
* Maven

## Database

* MySQL
* AWS RDS

## Cloud & Deployment

* AWS EC2
* AWS S3
* AWS CloudFront
* Nginx

## Authentication

* JWT (JSON Web Token)

---

# ☁️ Deployment Architecture

```text
User
  ↓
CloudFront + S3 (Frontend)
  ↓
Nginx Reverse Proxy
  ↓
Spring Boot Application (EC2)
  ↓
AWS RDS MySQL
```

---

# 📌 Project Objective

The goal of this project is to simplify healthy fruit and vegetable subscription management through a scalable cloud-based platform where users can subscribe to customized fruit boxes and manage deliveries efficiently.

---

# 🤖 AI Recommendation Concept

Currently working on integrating an AI-powered recommendation feature that suggests personalized fruit boxes based on:

* User preferences
* Nutrition goals
* Budget
* Health requirements

---

# 🔐 Security Features

* JWT Authentication
* Password Encryption
* Role-Based Access Control
* Secure REST APIs
* CORS Configuration

---

# 📂 Backend Setup

## Clone Repository

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
```

## Navigate to Project

```bash
cd fruitbox-backend
```

## Configure Environment Variables

Create `.env.local`

```env
DB_URL=jdbc:mysql://YOUR_RDS_ENDPOINT:3306/fruitbox_db
DB_USERNAME=your_username
DB_PASSWORD=your_password

JWT_SECRET=your_secret_key
```

## Run Application

```bash
mvn clean spring-boot:run
```

---

# 🌐 Frontend Setup

```bash
npm install
npm run dev
```

For production build:

```bash
npm run build
```

---

# 📷 Screenshots

Add screenshots here later:

* Login Page
* Dashboard
* Subscription Page
* Admin Panel

---

# 📈 Future Enhancements

* AI Recommendation Engine
* Payment Gateway Integration
* Email Notifications
* Order Tracking
* CI/CD Pipeline
* Docker Deployment

---

# 👨‍💻 Author

Haris

Aspiring Java Backend Developer focused on building scalable cloud-based applications using Spring Boot and AWS.
