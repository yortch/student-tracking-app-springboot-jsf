# Student-Tracking-Application
This is a demo project to learn how to integrate Spring Boot with JavaServer Faces (JSF). It shows how these two technologies can work together in a web application.

# Prerequisites
Before you begin, ensure you have met the following requirements:

* Java Development Kit (JDK) 8 or higher
* Apache Maven (for building the Spring Boot project)
* JavaServer Faces (JSF) Setup (configured in your IDE)

# Database Setup
**No database setup required!** This application uses an **H2 in-memory database** that is automatically initialized when the application starts.

* The database schema and initial data are loaded automatically from `schema.sql` and `data.sql` files
* All sample data is pre-loaded on startup
* The H2 console is available at: **http://localhost:8080/h2-console**
  * JDBC URL: `jdbc:h2:mem:student_tracker`
  * Username: `sa`
  * Password: (leave blank)

# Getting Started

1. Clone the Repository
   If you haven't cloned the repository yet, open your terminal and run:
   
   ``` bash
       git clone https://github.com/AbuZanouneh/student-tracking-app-springboot-jsf.git


2. Navigate to the Project Directory

   ``` bash
       cd student-tracking-app-springboot-jsf
   
3. Build and Run the Application

   ``` bash
       mvn spring-boot:run

4. Access the Application
   
You can access it at the following URL: **http://localhost:8080/ui/home.xhtml**

5. Login Credentials

To access the system, use the following credentials:

- **Username: admin** 
- **Password: admin123** 

# Technologies Used
  * Backend:
     * Spring Boot
     * Spring Data JPA
     * Spring Security
     * Maven
     * JavaServer Faces (JSF)
     * H2 In-Memory Database
  * Frontend:
     * JavaServer Faces (JSF)
     * Bootstrap 
  * Others:
     * Git

## Feel free to explore the application!

**Note:** Since this application uses an in-memory database, all data will be reset when the application restarts. This is perfect for development and testing purposes!
