# Magnus – Java Full Stack Web Application

A Java Spring Boot web application inspired by the Magnus application by JALA Academy. This project demonstrates employee management, authentication, CRUD operations, user management, application settings, and interactive UI components.

## Project Overview

Magnus is a web-based employee management application developed to demonstrate full-stack development skills using Java, Spring Boot, MySQL, Thymeleaf, and Spring Security.

## Features

### 1. Employee Management
- Add new employees.
- View employee records.
- Update employee details.
- Delete employee records.
- Search employees by name and mobile number.
- Clear search filters.
- Manage employee details such as name, email, mobile number, date of birth, gender, address, country, city, and skills.

### 2. More Menu
- Multiple Tabs
- Menu
- Autocomplete
- Collapsible Content
- Images
- Slider
- Tooltips
- Popups
- Links
- CSS Properties
- iFrames

### 3. Settings
- Profile Settings
- Change Password
- General Settings
- User Management

### 4. Authentication and Security
- Login and logout.
- Forgot Password functionality.
- Password hashing using BCrypt.
- Role-based access control.
- User account status handling.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot 4.0.10 | Backend framework |
| Spring MVC | Web application development |
| Spring Data JPA | Database operations |
| Spring Security | Authentication and authorization |
| MySQL 8 | Database |
| Thymeleaf | Frontend templating |
| HTML5, CSS3 | User interface |
| JavaScript | Client-side interactions |
| Maven | Build and dependency management |
| Eclipse IDE | Development environment |

## Project Structure

```text
magnus-java-fullstack/
│
├── src/
│   ├── main/
│   │   ├── java/com/magnus/magnus/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── MagnusApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       ├── application.properties
│   │       └── messages*.properties
│   │
│   └── test/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java JDK 17 or compatible runtime.
- MySQL 8.
- Maven (or use the included Maven Wrapper).
- Eclipse IDE or another Java IDE.

## Database Configuration

Create a MySQL database:

```sql
CREATE DATABASE magnus_db;
```

Configure the following environment variables before starting the application:

```text
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
MAGNUS_ADMIN_EMAIL=your_admin_email
MAGNUS_ADMIN_PASSWORD=your_admin_password
MAGNUS_ADMIN_MOBILE=your_admin_mobile
MAGNUS_ADMIN_NAME=your_admin_name
```

The application reads these values from environment variables. Do not commit real passwords or credentials to GitHub.

## How to Run the Project

1. Clone the repository:

```bash
git clone https://github.com/Naziya129/magnus-java-fullstack.git
```

2. Open the project folder in Eclipse or your preferred IDE.

3. Configure the database and environment variables.

4. Run the application using the Maven Wrapper:

Windows:

```cmd
mvnw.cmd spring-boot:run
```

Or run `MagnusApplication.java` as a Spring Boot application from Eclipse.

5. Open the application in your browser:

```text
http://localhost:8082
```

## Application Testing

The following features have been manually tested:

- Login and logout
- Employee Create, Read, Update, and Delete
- Employee search and clear
- All 11 More Menu options
- Profile Settings
- Change Password
- General Settings
- User Management
- Forgot Password flow

## Learning Outcomes

Through this project, I gained practical experience in:

- Java-based backend development.
- Building REST-style MVC web applications.
- Database integration using MySQL and Spring Data JPA.
- Implementing CRUD operations.
- Authentication and authorization using Spring Security.
- Form validation and exception handling.
- Frontend integration using Thymeleaf, HTML, CSS, and JavaScript.
- Managing source code using Git and GitHub.

## Developer

**Naziya Begum**

GitHub: [Naziya129](https://github.com/Naziya129)

Project Repository: [magnus-java-fullstack](https://github.com/Naziya129/magnus-java-fullstack)

---

*Developed as a Full Stack Development practice project inspired by JALA Academy's Magnus application.*