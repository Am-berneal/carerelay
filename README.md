# CareRelay: Smart Nurse Shift Handoff and Patient Care System

UCS553 Enterprise Web Application mini project, TIET Patiala.
Team: Amberneal Singh (1024030617), Ishaan Garg (1024030604), Subgroup 3C44.
Guide: Vikramjit Singh Bhathal, Assistant Professor.

CareRelay gives every ward patient a live digital chart, calculates the NEWS2 early warning
score from every set of vitals, tracks the medicine round dose by dose, and turns every shift
change into a structured SBAR handoff that the next nurse must acknowledge.

## Run it

Needs Java 17 or newer and Maven.

```
mvn spring-boot:run
```

Open http://localhost:8080. A demo ward (Ward 3B, 12 beds) is loaded on every start.

| Login | Role | Password |
| --- | --- | --- |
| anjali@carerelay.in | Nurse (outgoing) | care123 |
| priya@carerelay.in | Nurse (incoming) | care123 |
| kuldeep@carerelay.in | Head Nurse | care123 |
| mehta@carerelay.in | Doctor | care123 |
| admin@carerelay.in | Admin | care123 |

MySQL instead of the built-in H2 database:

```
mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

Optional AI summary: set the environment variable `GEMINI_API_KEY`. Without it the app writes
its own short summary.

## Tests

```
mvn test
```

## Tech stack

Java 17, Spring Boot 3, Spring MVC, Spring Data JPA (Hibernate), Spring Security (BCrypt),
Thymeleaf, H2 / MySQL, OpenPDF, JUnit 5, Maven, Docker.
