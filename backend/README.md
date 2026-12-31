# CareRelay backend

The Spring Boot application: every rule, permission check, database save, alert and CareChain block happens here. It also renders the pages with Thymeleaf. See the [main README](../README.md#backend) for what each part does.

```bash
cd backend
mvn spring-boot:run      # http://localhost:8080, password care123 for every demo account
mvn test                 # 16 JUnit tests: ward rules and CareChain
```

| Folder | What's there |
| --- | --- |
| `src/main/java/com/carerelay/core/` | Plain-Java rules: NEWS2, dose window, handoff timing, shifts, SBAR, and `HashChain` (CareChain) |
| `src/main/java/com/carerelay/model/` | 8 entity classes (including `LedgerBlock`) and 5 enums |
| `src/main/java/com/carerelay/repository/` | 8 Spring Data repositories |
| `src/main/java/com/carerelay/service/` | Business logic, alerts, audit, `LedgerService`, PDF, summary |
| `src/main/java/com/carerelay/web/` | 8 controllers and the global advice |
| `src/main/java/com/carerelay/scheduler/` | `AlertJobs`, every 60 seconds |
| `src/main/java/com/carerelay/config/` | Security, password encoder, demo ward data |
| `src/main/resources/templates/` | Thymeleaf pages |
| `src/main/resources/static/` | `app.css`, `motion.js`, logo |
| `src/test/java/` | `CoreRulesTest`, `HashChainTest` |
