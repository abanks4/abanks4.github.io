# CS 499 Enhanced Services

Austin Banks

## About the Project

This project is the contact, task, and appointment services project I created in CS 320, Software Testing, Automation, and Quality Assurance. The original project was written in Java. It allowed a user to add, update, and delete contacts, tasks, and appointments, and it checked each field against the client's requirements, such as an ID not being longer than 10 characters and a phone number being exactly 10 digits. All of the data was stored in memory, and the services could only be used from Java code.

For the CS 499 Computer Science Capstone, I enhanced this project in three categories: software design and engineering, algorithms and data structures, and databases. Each enhancement builds on the one before it. Together, they turn a simple in-memory program into a secure, tested, database-backed scheduling API, similar to the kind of system used to manage patients and appointments in healthcare.

## Enhancement One: Software Design and Engineering

In the original project, the contact, task, and appointment services repeated the same add, update, and delete code. I moved this shared code into one BaseService class, so each service only adds the update methods for its own fields. I also moved every field rule into one Validator class with named constants, so changing a rule means changing one line. Empty and blank values are now rejected, and each type of error has its own exception: ValidationException, NotFoundException, and DuplicateIdException. I made the model classes final so the validation cannot be skipped, and I replaced java.util.Date with LocalDateTime and an injectable Clock so dates can be tested exactly. Finally, I turned the project into a Spring Boot REST API, so other systems can use it over the web.

## Enhancement Two: Algorithms and Data Structures

For this enhancement, I turned the appointment service into a scheduler. I added a TreeMap that keeps appointments sorted by start time. Finding an appointment by time now takes O(log n) instead of O(n) for checking every appointment. Each appointment now has an end time, and if no end time is given, the appointment lasts 30 minutes. The scheduler prevents double-booking by comparing a new appointment with only the two neighboring appointments. It can also search for appointments between two dates, find the next appointment, and list the open blocks of time in a day. When an appointment is rescheduled, it cannot conflict with itself, and a failed change leaves the schedule exactly as it was.

## Enhancement Three: Databases

For this enhancement, I moved the data into a MySQL database so it is saved when the server restarts. I created tables for contacts, tasks, and appointments. Each appointment can belong to a contact through a foreign key, and the foreign key stops a contact from being deleted while it still has appointments. Constraints match the rules in my Java classes, and indexes speed up searches by start time, contact, and last name. I also created a view that joins each appointment with its contact's name and phone number, a stored procedure that returns one contact's appointments in order, and triggers that record every change to an appointment in an audit table.

Every query in the Java code uses prepared statements, which prevents SQL injection. The program connects to MySQL with its own user account that can only use the project's two databases, which follows the principle of least privilege. The database password is read from an environment variable instead of being stored in the code. I also added a repository layer, so the services work the same way whether the data is stored in memory for the unit tests or in MySQL for the API.

## How to Run the Project

This project requires JDK 21, MySQL 8, and IntelliJ IDEA. IntelliJ downloads everything else through Maven.

First, open the database/setup.sql file in MySQL Workbench, change the password, and run it while logged in as root. This creates the cs499 and cs499_test databases and the cs499_app user. Next, save the same password as an environment variable by running the command below in Command Prompt, then restart IntelliJ.

```
setx DB_PASSWORD "YourPasswordHere"
```

To start the API, open CS499Application.java and click the green run arrow. The API starts at http://localhost:8080. Spring Boot runs schema.sql every time the API starts, which creates the tables, view, stored procedure, and triggers if they do not already exist.

## How to Run the Tests

The project has automated JUnit tests. The unit tests check every field rule, the services, the scheduler, and the repository layer, and they do not need MySQL. The API tests send real requests to every endpoint and check the status codes and error messages. The API tests need MySQL to be running, and they use the separate cs499_test database, which is emptied at the start of every test run so the real data is never changed. To run all of the tests, right-click src/test/java in IntelliJ and choose Run 'All Tests'.

## API Endpoints

Contacts, tasks, and appointments each have the same five endpoints. For example, for contacts:

```
GET    /contacts                     returns every contact
GET    /contacts/{id}                returns one contact, or 404 if it does not exist
POST   /contacts                     creates a contact (201), or returns 400 or 409
PUT    /contacts/{id}                updates a contact, or returns 400 or 404
DELETE /contacts/{id}                deletes a contact (204), or returns 404 or 409
GET    /contacts/{id}/appointments   returns the contact's appointments in order
```

Appointments also have these scheduling endpoints:

```
GET /appointments?from=2026-12-01T00:00:00&to=2026-12-02T00:00:00   appointments in a date range
GET /appointments/next                                             the next upcoming appointment
GET /appointments/free-slots?date=2026-12-01                       open times between 9:00 and 17:00
```

Error responses explain what went wrong in plain language and never include internal details.

## Project Structure

The database folder holds setup.sql, which creates the databases and the user account. The src/main/java/main folder holds every application class, including the models, services, repositories, controllers, and exceptions. The src/main/resources folder holds application.properties and schema.sql. The src/test/java/test folder holds every JUnit test, and src/test/resources holds the test settings and reset.sql.