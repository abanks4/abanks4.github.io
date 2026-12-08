---
title: Home
---

# CS 499 ePortfolio

**Austin Banks** | Southern New Hampshire University | B.S. in Computer Science

## Contents

- [Professional Self-Assessment](#professional-self-assessment)
- [Code Review](code-review.html)
- [Enhancement One: Software Design and Engineering](enhancement-one.html)
- [Enhancement Two: Algorithms and Data Structures](enhancement-two.html)
- [Enhancement Three: Databases](enhancement-three.html)
- [Original CS 320 Code](https://github.com/abanks4/abanks4.github.io/tree/main/CS_320_Original)
- [Enhanced CS 499 Code](https://github.com/abanks4/abanks4.github.io/tree/main/CS_499_Project)

---

## Professional Self-Assessment

When I started the Computer Science program at Southern New Hampshire University in March of 2025, I had no programming background. I had spent 7 years working in healthcare as an exercise physiologist in cardiopulmonary rehab at Vandalia Health CAMC. In that role, I used the electronic health record every day to document patient encounters and view patient information. I trusted that it stored and showed the correct information but never thought about how it worked. Over the course of this program, I learned how systems like that are designed, built, tested, and secured. Completing my coursework and building this ePortfolio has shown me where my strengths are and has prepared me for my goal of working in healthcare IT.

Prior to this program, my experience with teamwork happened in a hospital, where I worked with physicians, nurses, and other staff with the goal of providing care for the patients. I learned that a team works best when everyone follows a process and understands each other's role in the team. This program showed me how software teams work in a similar manner. In my courses, I wrote software design documents, such as the one for the fictional company, Travlr Getaways, full stack application in CS 465, so that other developers and stakeholders could understand a project before any code was written. In CS 499, I recorded a code review video that walks through my code the way a teammate would. I also learned to write clear comments and consistent code so that someone else on my team could pick up my work if needed.

Communicating clearly with stakeholders is a skill I somewhat brought with me from healthcare. In cardiac rehab, I explained heart health to patients with varied backgrounds, and led education classes that matched guidelines from the American College of Sports Medicine. That taught me to adjust my message to my audience. In computer science, the same skill applies to technical and non-technical stakeholders. In CS 320, I turned a client's written requirements into working code and tests that proved each requirement was met. In CS 255, I used an interview transcript from a client to translate it into a software design for a DMV training system.

In Data Structures and Algorithms, I learned that storing data is about more than just keeping the information. How the data is organized decides how quickly a program can find, sort, and update it. I compared structures such as vectors, hash tables, and binary search trees. I also learned to use Big-O notation to predict how each would perform as the amount of data grew. In my capstone, my original appointment service would have had to check every appointment one at a time to determine when the next appointment was, which is O(n). I replaced this approach with a TreeMap, a balanced binary search tree that keeps appointments sorted by time and finds them in O(log n). Using the TreeMap, I built a double booking check that compares the two neighboring appointments, and a free-time finder that moves through the day's schedule in a single pass without sorting.

This program taught me to design software that is organized, reusable, and easy to test. I learned object-oriented principles such as encapsulation, inheritance, and abstraction. I used these principles to turn three services with repeated code into one shared base service. I built a REST API with Spring Boot, and in CS 465 I worked with the MEAN stack (MongoDB, Express, Angular, and Node.js) to build a full stack web application. For databases, I learned both document databases like MongoDB and relational databases like MySQL. In my capstone, I designed MySQL tables with foreign keys, constraints, indexes, a view, a stored procedure, and triggers that keep an audit history of every appointment change. I also learned how much testing matters. My final project has 223 automated JUnit tests, covering aspects from single fields to API requests.

Security became one of the most important parts of how I think about software, especially because healthcare data is protected by HIPAA. In CS 405, I wrote a security policy for the fictional company Green Pace, including coding standards based on the SEI CERT C++ guidelines. I applied that mindset throughout my capstone. Every input is validated before it enters the system and every database query uses prepared statements to prevent SQL injection. The program connects to MySQL with its own user account that can only reach the project's databases, which follows the principle of least privilege. Passwords are never stored in the code, and error messages never reveal internal details. An audit table records every change to an appointment, which is similar to the change history that is kept in an electronic health record.

This program changed how I see my experience in healthcare. I now understand the systems I used every day, understand the importance of looking through the lens of every team member who will be using an application, and I know that I want to help build and support those systems. My clinical background helps me understand what healthcare workers and patients need from software while my computer science education gives me the technical skills to deliver it. I value software that is accurate, secure, and easy for people to use.

My ePortfolio is built around one artifact that I enhanced in three ways. The artifact is the contact, task, and appointment services project I created in CS 320. I chose to enhance this one project because it shows how a small project can grow into a complete system. For Software Design and Engineering, I redesigned the original code so that shared logic was only written once, all field rules live in one Validator class, and errors use specific exception types. I then turned the project into a Spring Boot REST API, so other systems can use it over the web.

For Algorithms and Data Structures, I turned the appointment service into a scheduler that prevents double booking, searches by date range, finds the next appointment, and lists open blocks of time in a day. All of these use a TreeMap, which keeps the searches fast as the schedule grows. For Databases, I moved the data into MySQL so it is saved permanently. Appointments are linked to contacts through a foreign key, triggers record every appointment change in an audit table, and a stored procedure and view return each contact's schedule. Every query uses prepared statements.

Together, these three enhancements turn a simple in-memory program into a secure, tested, database-backed scheduling API, similar to the kind of system used to manage patients and appointments in healthcare. My ePortfolio also includes a code review video that walks through the original code and my plans for each enhancement, and a narrative for each enhancement that explains my decisions, what I learned, and the challenges I faced. I hope this ePortfolio shows both my technical skills and ability to apply them to real problems in the healthcare field.

---

## Artifacts

| Category | Narrative | Key Code |
|---|---|---|
| Software Design and Engineering | [Enhancement One](enhancement-one.html) | [BaseService](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/BaseService.java), [Validator](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/Validator.java), [Controllers](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/ContactController.java) |
| Algorithms and Data Structures | [Enhancement Two](enhancement-two.html) | [AppointmentService](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/AppointmentService.java), [AppointmentScheduleTest](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/test/java/test/AppointmentScheduleTest.java) |
| Databases | [Enhancement Three](enhancement-three.html) | [schema.sql](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/resources/schema.sql), [MySqlAppointmentRepository](https://github.com/abanks4/abanks4.github.io/blob/main/CS_499_Project/src/main/java/main/MySqlAppointmentRepository.java) |

- **Original CS 320 code:** [CS_320_Original](https://github.com/abanks4/abanks4.github.io/tree/main/CS_320_Original)
- **Enhanced CS 499 code:** [CS_499_Project](https://github.com/abanks4/abanks4.github.io/tree/main/CS_499_Project)
