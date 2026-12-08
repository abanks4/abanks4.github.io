---
title: "Enhancement Three: Databases"
---

[Home](index.html) | [Code Review](code-review.html) | [Enhancement One](enhancement-one.html) | [Enhancement Two](enhancement-two.html)

# Enhancement Three: Databases

**Code:** [schema.sql](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/resources/schema.sql) | [setup.sql](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/database/setup.sql) | [RecordRepository](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/RecordRepository.java) | [MySqlContactRepository](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/MySqlContactRepository.java) | [MySqlAppointmentRepository](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/MySqlAppointmentRepository.java) | [RepositoryTest](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/test/java/test/RepositoryTest.java) | [ContactApiTest](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/test/java/test/ContactApiTest.java)

My artifact is the contact, task, and appointment services project I created in CS 320, Software Testing, Automation, and Quality Assurance. The project was written in Java. It allowed a user to add, update, and delete contacts, tasks, and appointments. It also checked each field against the client's requirements. This included rules such as an ID not being longer than 10 characters and a phone number being exactly 10 digits. The project contained six main classes and six JUnit test classes. All of the data was stored in memory and the services could only be used from Java code.

I chose this artifact for databases because storing data only in memory was one of its weaknesses. A real scheduling system has to keep its records when the server restarts, connect patients to their appointments, and keep a history of changes. For this enhancement, I moved the data into a MySQL database and connected it to the Spring Boot API from the first enhancement.

The first component that shows my database skills is linked tables with a foreign key. I created tables for contacts, tasks, and appointments. Each appointment can now belong to a contact through a contact_id column. The foreign key uses ON DELETE RESTRICT, so a contact cannot be deleted while it still has appointments (Oracle, n.d.). When I tried this through the API, MySQL blocked the delete, and the API returned 409 Conflict with a message. I also added constraints that matched my Java classes' rules, such as column lengths and a CHECK constraint that makes sure an appointment ends after it starts. I added indexes on appointment start times, contact IDs, and last names (Oracle, n.d.). The start time index is also UNIQUE, which backs up the Java rule that no two appointments can have the same start time.

I also created a view called appointment_schedule that joins each appointment with its contact's name and phone number (Oracle, n.d.), and a stored procedure called get_contact_appointments that returns one contact's appointments in order by start time (Oracle, n.d.). A new API endpoint, /contacts/{id}/appointments, calls the procedure. Three triggers write a row to an audit table every time an appointment is added, moved, or deleted. Every query in my Java code uses prepared statements through Spring's JdbcTemplate (VMware, n.d.-b), which keeps an attacker from changing what a query does (OWASP Foundation, n.d.). Finally, I moved storage into a repository interface with an in-memory version for unit tests and a MySQL version for the API (Fowler, 2002). The API tests run against a separate cs499_test database that is cleared before the tests start, so testing never touches the real data. After my instructor's feedback, I also went back through every class and added a comment above each method, field, and test so someone reading the code can tell what each part does without having to work it out.

In Module One, I planned for this enhancement to meet outcomes four and five. I met both outcomes and did not need to change my plan. It meets outcome four because I used tools and techniques, including MySQL, foreign keys, indexes, a view, a stored procedure, triggers, Spring's JdbcTemplate, and the repository pattern, to turn my project into a working system that saves its data. Spring Boot runs my schema.sql file every time the API starts, so the database is always set up the same way (VMware, n.d.-a). It meets outcome five because I designed it with security principles in mind. Prepared statements block SQL injection. The program logs in with its own MySQL user that can only use the project's two databases, which follows the principle of least privilege (OWASP Foundation, n.d.). The database password is read from an environment variable instead of being typed into the code, so it is never uploaded to GitHub. Database errors are turned into plain messages, so users never see SQL details. The audit table also creates a record of every appointment change.

The biggest thing I learned in the process of this enhancement is that a database does more than just store data. It can also protect it. Before this enhancement, all of my rules were in Java. Now rules like lengths and start times are enforced by MySQL as well. I also learned why separating storage from the rest of the program matters. By putting storage behind an interface, I could switch from a HashMap to MySQL without changing the scheduling logic.

I faced several challenges while developing this enhancement. I had to figure out how loading old data would work. My Appointment constructor rejects dates in the past, but an appointment saved last week is in the past now and still needs to be loaded. I solved this by adding a separate method used only when rebuilding an appointment from the database. Another challenge I faced was that Spring runs SQL files by splitting them at each semicolon, so I had to write my triggers and stored procedures as single statements. Setting up MySQL also caused some problems. At first the program could not log in because the MySQL user still had an old password, which I fixed by resetting it with ALTER USER. I also had issues with downloading the MySQL driver with Maven. I fixed this by reloading the Maven project and clearing out the broken downloads so Maven would download them again.

## References

Fowler, M. (2002). *Patterns of enterprise application architecture*. Addison-Wesley.

Oracle. (n.d.). *MySQL Developer Zone*. https://dev.mysql.com/

OWASP Foundation. (n.d.). *SQL injection prevention cheat sheet*. OWASP Cheat Sheet Series. https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html

VMware. (n.d.-a). *Spring Boot*. https://docs.spring.io/spring-boot/

VMware. (n.d.-b). *Spring Framework documentation*. https://docs.spring.io/spring-framework/reference/
