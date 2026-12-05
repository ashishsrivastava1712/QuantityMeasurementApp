# Quantity Measurement Application

A comprehensive, production-grade Java 21 and Spring Boot 4 application engineered incrementally across 17 Use Cases (UC1 through UC17). The project evolves from foundational object-oriented value equality and unit conversion into a generic, type-safe measurement domain (`Quantity<U extends IMeasurable>`) and culminates in an enterprise N-tier Spring Boot RESTful microservice with multi-strategy persistence (In-Memory File-Backed Cache, Raw JDBC with HikariCP, and Spring Data JPA with MySQL), Jakarta Bean Validation, JSON/XML content negotiation, centralized exception handling, Swagger OpenAPI 3 documentation, Spring Boot Actuator monitoring, and a complete 1-to-1 automated JUnit 5 test suite (**395 passing tests across 31 test classes**).

---

## 1. Project Overview

In scientific, industrial, logistical, and commercial computing, representing multi-unit physical measurements (length, weight, volume, and temperature) with raw primitive floating-point numbers leads to unit-mismatch bugs, duplicated conversion formulas, rounding drift, and brittle coupling.

The **Quantity Measurement Application** solves these issues by modeling measurements as immutable domain value objects:

- **Dimensional Type Safety**: Comparisons and arithmetic operations are strictly enforced within compatible measurement categories (`LengthUnit`, `WeightUnit`, `VolumeUnit`, `TemperatureUnit`).
- **Base-Unit Normalization**: Every linear unit normalizes cleanly against its category's canonical base unit (`FEET`, `KILOGRAM`, `LITRE`) before equality checks, conversions, or arithmetic.
- **Non-Linear Temperature Isolation**: `TemperatureUnit` (`CELSIUS`, `FAHRENHEIT`, `KELVIN`) normalizes through Kelvin using non-linear formulas and explicitly rejects unsupported arithmetic (`ADD`, `SUBTRACT`, `DIVIDE`) via `SupportsArithmetic` and `validateOperationSupport`.
- **Enterprise N-Tier Service**: Exposes RESTful JSON/XML APIs under `/api/measurements` backed by configurable persistence strategies (`JPA`, `DATABASE`, or `CACHE`) with full audit-trail persistence for every operation.

---

## 2. Problem Statement & Motivation

Legacy systems performing unit math with raw `double` values and scattered conversion constants suffer from four recurring defects:

1. **Dimensional Incoherence**: Accidentally comparing or adding incompatible categories (e.g., `FEET` + `KILOGRAM` or `LITRE` == `CELSIUS`) without compile-time or runtime guards.
2. **Code Duplication (WET)**: Re-implementing conversion ratios across controllers, services, and helpers.
3. **Unsafe Temperature Arithmetic**: Treating absolute temperatures as additive ratio scales (e.g., adding `25°C + 10°C`) instead of prohibiting invalid operations.
4. **Tightly Coupled Persistence**: Binding business logic directly to a single storage engine without a repository contract or factory/adapter abstraction.

This project addresses all four challenges with:
- A shared polymorphic contract (`IMeasurable`, `SupportsArithmetic`) across unit enums.
- A generic immutable `Quantity<U extends IMeasurable>` value object with centralized arithmetic (`ADD`, `SUBTRACT`, `DIVIDE`).
- Clean N-tier separation (`Controller -> Service -> Repository`) with runtime storage selection via `RepositoryConfiguration` and `RepositoryFactory`.

---

## 3. Supported Measurement Categories & Units

| Category (`IMeasurable` Enum) | Supported Units | Base Reference Unit | Exact Conversion Rules (as implemented) | Arithmetic Supported |
| :--- | :--- | :--- | :--- | :--- |
| **Length** (`LengthUnit`) | `FEET`, `INCHES`, `YARDS`, `CENTIMETERS` | `FEET` (`1.0`) | `1 INCH = 1/12 FEET`, `1 YARD = 3.0 FEET`, `1 CM = 0.393701 / 12.0 FEET` | Yes (`ADD`, `SUBTRACT`, `DIVIDE`) |
| **Weight** (`WeightUnit`) | `KILOGRAM`, `GRAM`, `POUND` | `KILOGRAM` (`1.0`) | `1 GRAM = 0.001 KG`, `1 POUND = 0.453592 KG` | Yes (`ADD`, `SUBTRACT`, `DIVIDE`) |
| **Volume** (`VolumeUnit`) | `LITRE`, `MILLILITRE`, `GALLON` | `LITRE` (`1.0`) | `1 MILLILITRE = 0.001 LITRE`, `1 GALLON = 3.78541 LITRE` | Yes (`ADD`, `SUBTRACT`, `DIVIDE`) |
| **Temperature** (`TemperatureUnit`) | `CELSIUS`, `FAHRENHEIT`, `KELVIN` | `KELVIN` (`0°C = 273.15 K`) | Non-linear: `C -> K = C + 273.15`, `F -> C = (F - 32) * 5/9`, `K -> F = (K - 273.15) * 9/5 + 32` | No (throws `UnsupportedOperationException` / HTTP `400`) |

---

## 4. Use Case Evolution Roadmap (UC1 to UC17)

The repository reflects an incremental engineering progression across 17 use cases:

- **UC1 (Feet Equality)**: Object-oriented equality comparison between two `Feet` measurements (`QuantityMeasurementApp.Feet` / `areFeetEqual`).
- **UC2 (Feet & Inches Equality)**: Cross-unit length equality verifying `1.0 FEET == 12.0 INCHES` (`QuantityMeasurementApp.Inches` / `areFeetAndInchesEqual`).
- **UC3 (DRY Principle)**: Refactored length representation into `QuantityLength` with shared base-unit normalization and hashCode consistency.
- **UC4 (Extended Length Support)**: Added `YARDS` and `CENTIMETERS` with transitive multi-unit equality (`1 YARD == 3 FEET == 36 INCHES`).
- **UC5 (Unit-to-Unit Conversion)**: Added static and instance conversion APIs (`QuantityLength.convert(...)` and `convertTo(...)`) with overflow and finite-value guards.
- **UC6 (Length Addition)**: Added same-unit and cross-unit length addition returning results in the first operand's unit.
- **UC7 (Target Unit Addition)**: Extended addition to accept an explicit destination `LengthUnit`.
- **UC8 (Refactoring Unit Enums)**: Extracted unit conversion responsibilities into standalone enums implementing `IMeasurable`.
- **UC9 (Weight Measurement)**: Introduced `WeightUnit` (`KILOGRAM`, `GRAM`, `POUND`) and `QuantityWeight` with equality, conversion, and addition.
- **UC10 (Generic Quantity Class)**: Unified measurement operations into the generic, type-safe `Quantity<U extends IMeasurable>` class.
- **UC11 (Volume Measurement)**: Added `VolumeUnit` (`LITRE`, `MILLILITRE`, `GALLON`) seamlessly through `Quantity<VolumeUnit>`.
- **UC12 (Subtraction & Division)**: Added `subtract(...)` (default and explicit target unit) and dimensionless ratio `divide(...)` with divide-by-zero protection.
- **UC13 (Centralized Arithmetic Logic)**: Consolidated arithmetic validation and dispatch inside `Quantity` and introduced the `@FunctionalInterface` `SupportsArithmetic`.
- **UC14 (Temperature Measurement)**: Integrated `TemperatureUnit` (`CELSIUS`, `FAHRENHEIT`, `KELVIN`) with non-linear Kelvin normalization while disabling arithmetic operations.
- **UC15 (N-Tier Architecture)**: Structured the application into `controller`, `service`, `dto`, `model`, `entity`, `exception`, and `repository` packages with `QuantityMeasurementCacheRepository`.
- **UC16 (JDBC Connectivity & Factory)**: Added `QuantityMeasurementDatabaseRepository`, `DatabaseSchemaInitializer`, HikariCP pooling, parameterized SQL, and `RepositoryFactory`.
- **UC17 (REST Web Service & JPA)**: Completed Spring Boot 4 REST API exposure, Spring Data JPA (`QuantityMeasurementJpaRepository`, `QuantityMeasurementJpaRepositoryAdapter`, `JpaQuantityMeasurementStore`), `RepositoryConfiguration`, `XmlConfiguration`, `GlobalExceptionHandler`, Swagger OpenAPI 3, and Actuator health/info endpoints.

---

## 5. Technology Stack

| Layer / Concern | Technology | Version / Details |
| :--- | :--- | :--- |
| **Language** | Java 21 LTS | Records, switch expressions, text blocks, generics |
| **Framework** | Spring Boot | `4.0.1` (`spring-boot-starter-parent`) |
| **Web / REST** | Spring Web MVC | REST endpoints (`/api/measurements`), JSON & XML content negotiation (`jackson-dataformat-xml`) |
| **ORM / Persistence** | Spring Data JPA & Hibernate | Hibernate ORM 7.x, JPA `@Entity` mapping (`quantity_measurements` table) |
| **Direct SQL / Pool** | Spring JDBC & HikariCP | Parameterized `PreparedStatement`, transactional commit/rollback, `DatabaseSchemaInitializer` |
| **Production Database** | MySQL | MySQL 8.0+ (`mysql-connector-j`) |
| **Test Database** | H2 Database | Embedded in-memory MySQL-compatible mode (`application-test.properties`) |
| **Validation** | Jakarta Bean Validation | `@Valid`, `@NotBlank`, `@AssertTrue` on DTOs and request records |
| **API Docs** | Springdoc OpenAPI / Swagger UI | `3.0.0` (`/swagger-ui/index.html`, `/v3/api-docs`) |
| **Monitoring** | Spring Boot Actuator | `/actuator/health` (with details), `/actuator/info` |
| **Build & Test** | Apache Maven Wrapper + JUnit 5 + Mockito + MockMvc | `mvnw.cmd` / `mvnw`, Surefire 3.5.4, 395 automated tests |

---

## 6. System Architecture

### 6.1 N-Tier Architecture Overview

```mermaid
flowchart TD
    Client["HTTP Client / Swagger UI / CLI"]

    subgraph Presentation["Presentation Layer (controller, dto, config, exception)"]
        Controller["QuantityMeasurementController (/api/measurements)"]
        DTO["QuantityDTO & Request Records (@Valid)"]
        XML["XmlConfiguration (JacksonXmlHttpMessageConverter)"]
        Advice["GlobalExceptionHandler (@RestControllerAdvice)"]
    end

    subgraph Business["Business Logic Layer (service, model, domain)"]
        Service["IQuantityMeasurementService / QuantityMeasurementServiceImpl (@Transactional)"]
        Model["QuantityModel<U>"]
        Domain["Quantity<U> / IMeasurable / SupportsArithmetic"]
        Units["LengthUnit | WeightUnit | VolumeUnit | TemperatureUnit"]
    end

    subgraph Persistence["Data Access Layer (config, repository, entity)"]
        RepoConfig["RepositoryConfiguration (app.repository.type)"]
        Factory["RepositoryFactory"]
        JpaAdapter["QuantityMeasurementJpaRepositoryAdapter"]
        JpaRepo["QuantityMeasurementJpaRepository & JpaQuantityMeasurementStore"]
        JdbcRepo["QuantityMeasurementDatabaseRepository & DatabaseSchemaInitializer"]
        CacheRepo["QuantityMeasurementCacheRepository (Singleton + Disk Serialization)"]
        Entity["QuantityMeasurementEntity (@Entity quantity_measurements)"]
    end

    subgraph Storage["Storage Backends"]
        MySQL[("MySQL / H2 Relational DB")]
        DatFile[("quantity-measurements.dat")]
    end

    Client -->|"POST / GET (JSON or XML)"| Controller
    Controller --> DTO
    Controller -.-> XML
    Controller -.-> Advice
    Controller --> Service
    Service --> Domain
    Service -.-> Model
    Domain --> Units
    Service --> RepoConfig
    RepoConfig -->|"JPA (default)"| JpaAdapter
    RepoConfig -->|"DATABASE / CACHE"| Factory
    JpaAdapter --> JpaRepo
    Factory -->|"DATABASE"| JdbcRepo
    Factory -->|"CACHE"| CacheRepo
    JpaRepo --> Entity
    JdbcRepo --> Entity
    CacheRepo --> Entity
    JpaRepo --> MySQL
    JdbcRepo --> MySQL
    CacheRepo --> DatFile
```

### 6.2 REST Calculation Sequence Diagram (`POST /api/measurements/calculate`)

```mermaid
sequenceDiagram
    participant Client
    participant Controller as QuantityMeasurementController
    participant Handler as GlobalExceptionHandler
    participant Service as QuantityMeasurementServiceImpl
    participant Domain as Quantity<U> & IMeasurable
    participant Repo as IQuantityMeasurementRepository
    participant DB as MySQL / H2 / Cache

    Client->>Controller: POST /api/measurements/calculate (JSON/XML)
    Controller->>Controller: Jakarta @Valid + validateRequest()
    alt Validation fails
        Controller-->>Handler: MethodArgumentNotValidException / QuantityMeasurementException
        Handler-->>Client: HTTP 400 Bad Request (structured error JSON)
    else Valid request
        Controller->>Service: calculate(first, second, operation)
        Service->>Domain: IMeasurable.getUnit(...) & category check
        Service->>Domain: new Quantity(...).add / subtract / divide
        alt Unsupported (e.g. Temperature arithmetic or / 0)
            Domain-->>Service: UnsupportedOperationException / ArithmeticException
            Service-->>Handler: QuantityMeasurementException
            Handler-->>Client: HTTP 400 Bad Request
        else Success
            Domain-->>Service: Result value & unit
            Service->>Repo: save(QuantityMeasurementEntity)
            Repo->>DB: Persist audit record
            DB-->>Repo: Saved
            Service-->>Controller: QuantityMeasurementEntity
            Controller-->>Client: HTTP 200 OK (QuantityMeasurementEntity)
        end
    end
```

### 6.3 Layer-by-Layer Breakdown

1. **Domain Core (`com.quantitymeasurement`)**:
   - `IMeasurable` & `SupportsArithmetic`: Define unit conversion contracts, static lookup (`getUnit`, `getMeasurementType`), and arithmetic capability guards.
   - `LengthUnit`, `WeightUnit`, `VolumeUnit`, `TemperatureUnit`: Enumerated unit definitions encapsulating exact conversion factors and formulas.
   - `Quantity<U extends IMeasurable>`: Immutable generic value object performing normalized equality, conversion, addition, subtraction, and ratio division with overflow/finiteness validation.
   - `QuantityLength`, `QuantityWeight`, `QuantityMeasurementApp`: Backward-compatible UC1–UC15 domain classes and CLI entry point.
   - `QuantitymeasurementappApplication`: Spring Boot entry point (`@SpringBootApplication`).
2. **Configuration (`com.quantitymeasurement.config`)**:
   - `RepositoryConfiguration`: Selects `JPA` (`QuantityMeasurementJpaRepositoryAdapter`), `DATABASE` (`QuantityMeasurementDatabaseRepository`), or `CACHE` (`QuantityMeasurementCacheRepository`) via `${app.repository.type:JPA}` and wires `QuantityMeasurementServiceImpl`.
   - `XmlConfiguration`: Registers `JacksonXmlHttpMessageConverter` for `application/xml` and `text/xml` content negotiation.
3. **Web & Validation (`com.quantitymeasurement.controller`, `dto`, `exception`)**:
   - `QuantityMeasurementController`: Exposes 5 REST endpoints (`convert`, `compare`, `calculate`, `getAll`, `getById`) using typed Java records (`ConversionRequest`, `ComparisonRequest`, `CalculationRequest`).
   - `QuantityDTO`: Input DTO with `@NotBlank` unit validation, `@AssertTrue` finite-value check, and automatic `measurementType` resolution.
   - `GlobalExceptionHandler` & `QuantityMeasurementException`: Translates domain errors (`400`), missing IDs (`404`), validation errors (`400` with `validationErrors` map), and unexpected exceptions (`500`) into uniform JSON payloads.
4. **Service & Internal Model (`com.quantitymeasurement.service`, `model`)**:
   - `IQuantityMeasurementService` / `QuantityMeasurementServiceImpl`: `@Transactional` orchestration of unit lookup, cross-category validation, calculation, exception wrapping, and repository persistence.
   - `QuantityModel<U>`: Lightweight typed internal measurement model exposing base-unit normalization and category inspection.
5. **Persistence (`com.quantitymeasurement.entity`, `repository`)**:
   - `QuantityMeasurementEntity`: JPA `@Entity` (`@Table(name = "quantity_measurements")`) & `Serializable` record capturing UUID, operands, operation, result, unit, and optional error message.
   - `IQuantityMeasurementRepository`: Storage contract (`save`, `findAll`, `findById`, `clear`).
   - `QuantityMeasurementJpaRepository`, `QuantityMeasurementJpaRepositoryAdapter`, `JpaQuantityMeasurementStore`: Spring Data JPA integration and adapter layer.
   - `QuantityMeasurementDatabaseRepository` & `DatabaseSchemaInitializer`: Raw JDBC implementation with auto-DDL table initialization and manual transaction commit/rollback.
   - `QuantityMeasurementCacheRepository`: Synchronized singleton in-memory repository with Java object serialization to `quantity-measurements.dat`.
   - `RepositoryFactory`: Static factory resolving `CACHE` and `DATABASE` repositories.

---

## 7. Complete Directory Structure

```text
QuantityMeasurementApp/
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
└── src/
    ├── main/
    │   ├── java/com/quantitymeasurement/                    (29 production classes)
    │   │   ├── IMeasurable.java
    │   │   ├── LengthUnit.java
    │   │   ├── Quantity.java
    │   │   ├── QuantityLength.java
    │   │   ├── QuantityMeasurementApp.java
    │   │   ├── QuantityWeight.java
    │   │   ├── QuantitymeasurementappApplication.java
    │   │   ├── SupportsArithmetic.java
    │   │   ├── TemperatureUnit.java
    │   │   ├── VolumeUnit.java
    │   │   ├── WeightUnit.java
    │   │   ├── config/
    │   │   │   ├── RepositoryConfiguration.java
    │   │   │   └── XmlConfiguration.java
    │   │   ├── controller/
    │   │   │   └── QuantityMeasurementController.java
    │   │   ├── dto/
    │   │   │   └── QuantityDTO.java
    │   │   ├── entity/
    │   │   │   └── QuantityMeasurementEntity.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── QuantityMeasurementException.java
    │   │   ├── model/
    │   │   │   └── QuantityModel.java
    │   │   ├── repository/
    │   │   │   ├── DatabaseSchemaInitializer.java
    │   │   │   ├── IQuantityMeasurementRepository.java
    │   │   │   ├── JpaQuantityMeasurementStore.java
    │   │   │   ├── QuantityMeasurementCacheRepository.java
    │   │   │   ├── QuantityMeasurementDatabaseRepository.java
    │   │   │   ├── QuantityMeasurementJpaRepository.java
    │   │   │   ├── QuantityMeasurementJpaRepositoryAdapter.java
    │   │   │   └── RepositoryFactory.java
    │   │   └── service/
    │   │       ├── IQuantityMeasurementService.java
    │   │       └── QuantityMeasurementServiceImpl.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/quantitymeasurement/                    (32 test files: 29 1-to-1 + 3 extra)
        │   ├── IMeasurableTest.java
        │   ├── LengthUnitTest.java
        │   ├── QuantityLengthTest.java
        │   ├── QuantityMeasurementAppTest.java
        │   ├── QuantityMeasurementIntegrationTest.java
        │   ├── QuantityTest.java
        │   ├── QuantityWeightTest.java
        │   ├── QuantitymeasurementappApplicationTests.java
        │   ├── SupportsArithmeticTest.java
        │   ├── TemperatureUnitTest.java
        │   ├── VolumeUnitTest.java
        │   ├── WeightUnitTest.java
        │   ├── Service/                                     (package com.quantitymeasurement.service)
        │   │   ├── IQuantityMeasurementServiceTest.java
        │   │   └── QuantityMeasurementServiceImplTest.java
        │   ├── config/
        │   │   ├── RepositoryConfigurationTest.java
        │   │   └── XmlConfigurationTest.java
        │   ├── controller/
        │   │   └── QuantityMeasurementControllerTest.java
        │   ├── dto/
        │   │   └── QuantityDTOTest.java
        │   ├── entity/
        │   │   └── QuantityMeasurementEntityTest.java
        │   ├── exception/
        │   │   ├── GlobalExceptionHandlerTest.java
        │   │   └── QuantityMeasurementExceptionTest.java
        │   ├── model/
        │   │   └── QuantityModelTest.java
        │   └── repository/
        │       ├── DatabaseSchemaInitializerTest.java
        │       ├── IQuantityMeasurementRepositoryTest.java
        │       ├── JpaQuantityMeasurementStoreTest.java
        │       ├── MySQLPersistenceVerification.java        (Standalone live-MySQL CLI check)
        │       ├── QuantityMeasurementCacheRepositoryTest.java
        │       ├── QuantityMeasurementDatabaseRepositoryTest.java
        │       ├── QuantityMeasurementJpaRepositoryAdapterTest.java
        │       ├── QuantityMeasurementJpaRepositoryTest.java
        │       ├── RepositoryCacheProfileTest.java
        │       └── RepositoryFactoryTest.java
        └── resources/
            └── application-test.properties
```

---

## 8. Test Folders, Packages & Complete File-by-File Test Suite Inventory

Every single one of the **29 production `.java` classes** under `src/main/java/com/quantitymeasurement` has a dedicated 1-to-1 JUnit 5 test class in the matching package under `src/test/java/com/quantitymeasurement` (**29/29 = 100% 1-to-1 class coverage, 0 missing**), supplemented by **2 Spring integration/profile tests** and **1 standalone live-MySQL CLI verification runner**.

### 8.1 Test Package Summary

| Test Folder Path | Java Package | Test Files | Executed JUnit Classes | Verified Passing Tests |
| :--- | :--- | :---: | :---: | :---: |
| `src/test/java/com/quantitymeasurement/` | `com.quantitymeasurement` | 12 | 12 | 295 |
| `src/test/java/com/quantitymeasurement/config/` | `com.quantitymeasurement.config` | 2 | 2 | 9 |
| `src/test/java/com/quantitymeasurement/controller/` | `com.quantitymeasurement.controller` | 1 | 1 | 2 |
| `src/test/java/com/quantitymeasurement/dto/` | `com.quantitymeasurement.dto` | 1 | 1 | 14 |
| `src/test/java/com/quantitymeasurement/entity/` | `com.quantitymeasurement.entity` | 1 | 1 | 6 |
| `src/test/java/com/quantitymeasurement/exception/` | `com.quantitymeasurement.exception` | 2 | 2 | 7 |
| `src/test/java/com/quantitymeasurement/model/` | `com.quantitymeasurement.model` | 1 | 1 | 5 |
| `src/test/java/com/quantitymeasurement/repository/` | `com.quantitymeasurement.repository` | 10 | 9 (+1 CLI) | 41 |
| `src/test/java/com/quantitymeasurement/Service/` | `com.quantitymeasurement.service` | 2 | 2 | 16 |
| **Total** | **9 Packages** | **32 Files** | **31 JUnit Classes** | **395 Tests (0 Failures, 0 Errors, 0 Skipped)** |

### 8.2 Complete 1-to-1 Production-to-Test Mapping (29 Production Classes)

| # | Package | Production Class (`src/main/java/...`) | 1-to-1 Test Class (`src/test/java/...`) | Tests | Coverage Focus |
| :-: | :--- | :--- | :--- | :-: | :--- |
| 1 | `com.quantitymeasurement` | `IMeasurable.java` | `IMeasurableTest.java` | 26 | Default arithmetic methods, `getUnit`/`getMeasurementType` across all 13 units, case/trim handling, null/blank/invalid rejection |
| 2 | `com.quantitymeasurement` | `SupportsArithmetic.java` | `SupportsArithmeticTest.java` | 5 | `@FunctionalInterface` contract, lambda/method-reference bindings, `DEFAULT_ARITHMETIC_SUPPORT` |
| 3 | `com.quantitymeasurement` | `LengthUnit.java` | `LengthUnitTest.java` | 16 | All 4 length constants, exact conversion factors, base/from-base conversions, zero/negative/round-trip precision, arithmetic flags |
| 4 | `com.quantitymeasurement` | `WeightUnit.java` | `WeightUnitTest.java` | 10 | All 3 weight constants (`KILOGRAM`, `GRAM`, `POUND`), factors, base/from-base & round-trip conversions, arithmetic flags |
| 5 | `com.quantitymeasurement` | `VolumeUnit.java` | `VolumeUnitTest.java` | 10 | All 3 volume constants (`LITRE`, `MILLILITRE`, `GALLON`), factors, base/from-base & round-trip conversions, arithmetic flags |
| 6 | `com.quantitymeasurement` | `TemperatureUnit.java` | `TemperatureUnitTest.java` | 13 | All 3 temperature scales (`CELSIUS`, `FAHRENHEIT`, `KELVIN`), freezing/boiling/absolute-zero/-40° crossover, round-trip, unsupported arithmetic exceptions |
| 7 | `com.quantitymeasurement` | `Quantity.java` | `QuantityTest.java` | 63 | Generic equality, cross-category isolation, conversion, add/subtract/divide, immutability, temperature restrictions |
| 8 | `com.quantitymeasurement` | `QuantityLength.java` | `QuantityLengthTest.java` | 8 | Constructor validation, static & instance conversion, equals/hashCode transitivity, all 4 `add` overloads, overflow guards |
| 9 | `com.quantitymeasurement` | `QuantityWeight.java` | `QuantityWeightTest.java` | 7 | Constructor validation, `convertTo` & immutability, equals/hashCode, all 4 `add` overloads, overflow guards |
| 10 | `com.quantitymeasurement` | `QuantityMeasurementApp.java` | `QuantityMeasurementAppTest.java` | 134 | Legacy UC1–UC9 compatibility (`Feet`, `Inches`, `QuantityLength`, `QuantityWeight`, demonstration helpers) |
| 11 | `com.quantitymeasurement` | `QuantitymeasurementappApplication.java` | `QuantitymeasurementappApplicationTests.java` | 2 | Spring Boot context load & default JPA repository adapter injection under `test` profile |
| 12 | `com.quantitymeasurement.config` | `RepositoryConfiguration.java` | `config/RepositoryConfigurationTest.java` | 6 | `JPA`/`CACHE`/`DATABASE` bean creation, case-insensitive selection, invalid type error, service bean wiring |
| 13 | `com.quantitymeasurement.config` | `XmlConfiguration.java` | `config/XmlConfigurationTest.java` | 3 | `JacksonXmlHttpMessageConverter` bean creation, `application/xml` & `text/xml` read/write capability |
| 14 | `com.quantitymeasurement.controller` | `QuantityMeasurementController.java` | `controller/QuantityMeasurementControllerTest.java` | 2 | MockMvc REST `POST /api/measurements/convert` success (`200`) and Jakarta validation failure (`400`) |
| 15 | `com.quantitymeasurement.dto` | `QuantityDTO.java` | `dto/QuantityDTOTest.java` | 14 | All constructors, auto `measurementType` resolution, `isValueFinite()`, Jakarta Bean Validation (`@NotBlank`, `@AssertTrue`), `toString` |
| 16 | `com.quantitymeasurement.entity` | `QuantityMeasurementEntity.java` | `entity/QuantityMeasurementEntityTest.java` | 6 | Single-operand, conversion, arithmetic, and error constructors, UUID uniqueness, `isSuccessful()`, `toString()` |
| 17 | `com.quantitymeasurement.exception` | `GlobalExceptionHandler.java` | `exception/GlobalExceptionHandlerTest.java` | 4 | HTTP `400` (`QuantityMeasurementException`), `404` (`NoSuchElementException`), `400` field validation errors, `500` generic safe error |
| 18 | `com.quantitymeasurement.exception` | `QuantityMeasurementException.java` | `exception/QuantityMeasurementExceptionTest.java` | 3 | Message-only and message+cause constructors, `RuntimeException` inheritance |
| 19 | `com.quantitymeasurement.model` | `QuantityModel.java` | `model/QuantityModelTest.java` | 5 | Typed value/unit storage, linear & non-linear `getBaseValue()`, `getMeasurementType()`, null unit validation |
| 20 | `com.quantitymeasurement.repository` | `DatabaseSchemaInitializer.java` | `repository/DatabaseSchemaInitializerTest.java` | 4 | Null `DataSource` guard, H2 table creation + DML check, idempotency, `SQLException` -> `IllegalStateException` wrapping |
| 21 | `com.quantitymeasurement.repository` | `IQuantityMeasurementRepository.java` | `repository/IQuantityMeasurementRepositoryTest.java` | 2 | Shared CRUD & error-entity contract verified against both Cache and JDBC H2 implementations |
| 22 | `com.quantitymeasurement.repository` | `JpaQuantityMeasurementStore.java` | `repository/JpaQuantityMeasurementStoreTest.java` | 4 | Mockito delegation tests for `save`, `findAll`, `findById`, and `deleteAll` |
| 23 | `com.quantitymeasurement.repository` | `QuantityMeasurementCacheRepository.java` | `repository/QuantityMeasurementCacheRepositoryTest.java` | 8 | Singleton check, isolated `@TempDir` save/find/clear, defensive copy, disk serialization reload, null rejection |
| 24 | `com.quantitymeasurement.repository` | `QuantityMeasurementDatabaseRepository.java` | `repository/QuantityMeasurementDatabaseRepositoryTest.java` | 6 | H2 JDBC CRUD, error record persistence, SQL injection resistance via parameterized queries |
| 25 | `com.quantitymeasurement.repository` | `QuantityMeasurementJpaRepository.java` | `repository/QuantityMeasurementJpaRepositoryTest.java` | 3 | Spring Data JPA persistence against H2 (`save`, `findById`, `findAll`, `deleteAll`) |
| 26 | `com.quantitymeasurement.repository` | `QuantityMeasurementJpaRepositoryAdapter.java` | `repository/QuantityMeasurementJpaRepositoryAdapterTest.java` | 6 | Adapter contract verification, `Optional` unwrapping to entity/`null`, delegation to `JpaRepository` |
| 27 | `com.quantitymeasurement.repository` | `RepositoryFactory.java` | `repository/RepositoryFactoryTest.java` | 7 | `CACHE` & `DATABASE` factory selection, trimming/case-insensitivity, null/blank/invalid & null-`DataSource` errors |
| 28 | `com.quantitymeasurement.service` | `IQuantityMeasurementService.java` | `Service/IQuantityMeasurementServiceTest.java` | 7 | Full service contract across all 4 categories, compare, add/subtract/divide, division-by-zero, temperature arithmetic rejection, validation |
| 29 | `com.quantitymeasurement.service` | `QuantityMeasurementServiceImpl.java` | `Service/QuantityMeasurementServiceImplTest.java` | 9 | Service business logic, incompatible types, unsupported operations, null checks, repository persistence |

### 8.3 Additional Integration & Verification Test Files (3 Files)

| File | Package | Tests | Purpose |
| :--- | :--- | :---: | :--- |
| `QuantityMeasurementIntegrationTest.java` | `com.quantitymeasurement` | 1 | End-to-end Spring Boot integration test (`@SpringBootTest`, `@ActiveProfiles("test")`) verifying controller -> service -> JPA/H2 persistence & lookup |
| `repository/RepositoryCacheProfileTest.java` | `com.quantitymeasurement.repository` | 1 | Spring Boot profile test verifying `app.repository.type=CACHE` injects `QuantityMeasurementCacheRepository` |
| `repository/MySQLPersistenceVerification.java` | `com.quantitymeasurement.repository` | CLI (`main`) | Standalone live-MySQL JDBC verification utility (requires running MySQL + `DB_PASSWORD`; not invoked by JUnit Surefire) |

---

## 9. REST API Reference

Base URL: `http://localhost:8080/api/measurements`  
Content Negotiation: Supports both `application/json` and `application/xml` (`Accept` / `Content-Type` headers).

### 9.1 Convert Quantity
- **Endpoint**: `POST /api/measurements/convert`
- **Request Body** (`ConversionRequest`):
```json
{
  "source": {
    "value": 5.0,
    "unit": "FEET"
  },
  "targetUnit": "INCHES"
}
```
- **Response (`200 OK`, `QuantityMeasurementEntity`)**:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "firstValue": 5.0,
  "firstUnit": "FEET",
  "secondValue": null,
  "secondUnit": null,
  "operation": "CONVERSION",
  "result": 60.0,
  "resultUnit": "INCHES",
  "errorMessage": null,
  "successful": true
}
```

### 9.2 Compare Quantities
- **Endpoint**: `POST /api/measurements/compare`
- **Request Body** (`ComparisonRequest`):
```json
{
  "first": {
    "value": 1.0,
    "unit": "FEET"
  },
  "second": {
    "value": 12.0,
    "unit": "INCHES"
  }
}
```
- **Response (`200 OK`)**: Returns `QuantityMeasurementEntity` with `"operation": "COMPARE"`, `"result": 1.0` (equal) or `0.0` (not equal), and `"resultUnit": "BOOLEAN"`.

### 9.3 Calculate (`ADD`, `SUBTRACT`, `DIVIDE`)
- **Endpoint**: `POST /api/measurements/calculate`
- **Request Body** (`CalculationRequest`):
```json
{
  "first": {
    "value": 2.0,
    "unit": "FEET"
  },
  "second": {
    "value": 12.0,
    "unit": "INCHES"
  },
  "operation": "ADD"
}
```
- **Response (`200 OK`)**: Returns `QuantityMeasurementEntity` with `"result": 3.0`, `"resultUnit": "FEET"` (for `ADD`/`SUBTRACT`, result is expressed in `first.unit`; for `DIVIDE`, `"resultUnit": "RATIO"`).

### 9.4 Retrieve All Measurement Records
- **Endpoint**: `GET /api/measurements`
- **Response (`200 OK`)**: JSON/XML array of all persisted `QuantityMeasurementEntity` records.

### 9.5 Retrieve Measurement Record by ID
- **Endpoint**: `GET /api/measurements/{id}`
- **Response (`200 OK`)**: Matching `QuantityMeasurementEntity`, or `404 Not Found` if absent.

### 9.6 Standardized Error Responses (`GlobalExceptionHandler`)
- **Validation Error (`400 Bad Request`)**:
```json
{
  "timestamp": "2026-12-05T05:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "validationErrors": {
    "source.unit": "Measurement unit cannot be empty"
  }
}
```
- **Domain / Business Error (`400 Bad Request`)**: Returned for `QuantityMeasurementException` (incompatible types, unsupported operation, division by zero, temperature arithmetic).
- **Resource Not Found (`404 Not Found`)**: Returned for `NoSuchElementException`.
- **Unexpected Error (`500 Internal Server Error`)**: Returns generic safe message without leaking internal stack traces.

---

## 10. Setup, Execution & Testing Instructions

### Prerequisites
- **Java Development Kit (JDK)**: Java 21 LTS (or newer compatible JDK)
- **MySQL Server**: 8.0+ (required only when running the live production app with `JPA` or `DATABASE` mode; automated tests use embedded H2)
- **Git** & **Maven Wrapper** (`.\mvnw.cmd` on Windows, `./mvnw` on Linux/macOS)

### Database Configuration (Production)
1. Create the MySQL schema:
```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement_db;
```
2. Set environment variables (or configure `src/main/resources/application.properties`):
```powershell
$env:APP_REPOSITORY_TYPE = "JPA"   # Options: JPA | DATABASE | CACHE
$env:DB_URL = "jdbc:mysql://localhost:3306/quantity_measurement_db"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
```

### Build & Run Application
```powershell
# Clean compile
.\mvnw.cmd clean compile

# Start Spring Boot application on port 8080
.\mvnw.cmd spring-boot:run
```
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`
- **Actuator Health**: `http://localhost:8080/actuator/health`
- **Actuator Info**: `http://localhost:8080/actuator/info`

### Running the Full Automated Test Suite
All 31 JUnit 5 test classes (395 tests) run completely self-contained against an embedded H2 database (`@ActiveProfiles("test")`) without requiring a live MySQL instance:
```powershell
# Run all 395 unit and integration tests
.\mvnw.cmd test
```

### Optional Live MySQL JDBC Verification
To verify direct JDBC writes against a live local MySQL server:
```powershell
$env:DB_PASSWORD = "your_mysql_password"
.\mvnw.cmd test-compile exec:java -Dexec.classpathScope=test -Dexec.mainClass="com.quantitymeasurement.repository.MySQLPersistenceVerification"
```

---

## How to Clone, Set Up & Run (For Other Users)

Anyone cloning this repository onto a new machine (reviewers, teammates, or contributors) can get up and running in a few minutes:

### 1. Check Prerequisites
- **Git** (`git --version`)
- **JDK 21 LTS** (`java -version`)
- **MySQL 8.0+** running on `localhost:3306` *(optional for running tests — all 395 unit & H2 tests run offline without MySQL!)*
- *(Maven is bundled via `./mvnw` / `.\mvnw.cmd` — no separate Maven install required.)*

### 2. Clone the Repository
```bash
# Option A: HTTPS (recommended for quick cloning)
git clone https://github.com/ashishsrivastava1712/QuantityMeasurementApp.git
cd QuantityMeasurementApp

# Option B: SSH (if you have GitHub SSH keys configured)
git clone git@github.com:ashishsrivastava1712/QuantityMeasurementApp.git
cd QuantityMeasurementApp
```
*(If you plan to submit changes via Pull Request, click **Fork** on GitHub first and clone your forked repository URL instead.)*

### 3. Switch to the Code Branch (`dev`)
> **Important:** The default `main` branch contains only the project documentation (`README.md`). All application source code and automated tests live on the **`dev`** branch.

```bash
git fetch --all
git checkout dev
```

### 4. Configure Your Local Machine
1. Create the local MySQL schema on your machine:
   ```sql
   CREATE DATABASE IF NOT EXISTS quantity_measurement_db;
   ```
2. Export **your own** MySQL password as an environment variable before running the server:
   ```powershell
   # Windows PowerShell
   $env:DB_PASSWORD = "<YOUR_MYSQL_PASSWORD>"
   # Optional overrides: $env:DB_USERNAME = "root"; $env:APP_REPOSITORY_TYPE = "JPA"
   ```
   ```bash
   # macOS / Linux
   export DB_PASSWORD="<YOUR_MYSQL_PASSWORD>"
   ```

### 5. Run Tests & Start the Application
```bash
# 1. Run all 395 automated unit & H2 integration tests
# Windows
.\mvnw.cmd test
# macOS / Linux
./mvnw test

# 2. Start the Spring Boot server on http://localhost:8080
# Windows
.\mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
**IDE Setup (IntelliJ IDEA / Eclipse / VS Code):** Import as a Maven project (`pom.xml`), select JDK 21, set `DB_PASSWORD` in your Run Configuration, and run `com.quantitymeasurement.QuantitymeasurementappApplication`.

**Verify:** Visit `http://localhost:8080/actuator/health` (`{"status":"UP"}`) or Swagger UI at `http://localhost:8080/swagger-ui.html`.

### 6. Common First-Time Setup Tips
- **Don't see `src/` after cloning?** Run `git checkout dev` — you are still on the documentation-only `main` branch.
- **Port conflict (`8080` or `5173` already in use)?** Stop the process occupying the port or override the port locally before starting.
- **Permission error on `./mvnw` (macOS/Linux)?** Run `chmod +x mvnw` once before executing `./mvnw`.

---

## How to Start the Application

Follow these step-by-step instructions to start **Quantity Measurement Application** locally:

### Step 1: Clone & Switch to the Code Branch (`dev`)
```bash
git clone https://github.com/ashishsrivastava1712/QuantityMeasurementApp.git
cd QuantityMeasurementApp
git checkout dev
```

### Step 2: Prepare Database & Environment Variables
Ensure MySQL 8+ is running on `localhost:3306`, then create the database:
```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement_db;
```
Set your MySQL password environment variable before starting (defaults: `DB_URL=jdbc:mysql://localhost:3306/quantity_measurement_db`, `DB_USERNAME=root`, `APP_REPOSITORY_TYPE=JPA`):
```powershell
# Windows PowerShell
$env:DB_PASSWORD = "your_mysql_password"
# Optional: $env:APP_REPOSITORY_TYPE = "JPA"   # JPA | DATABASE | CACHE
```
```bash
# macOS / Linux
export DB_PASSWORD="your_mysql_password"
```

### Step 3: Start the Spring Boot Application
**Option A — Using Maven Wrapper (Recommended):**
```bash
# Windows (PowerShell / Command Prompt)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

**Option B — Build & Run Executable JAR:**
```bash
./mvnw clean package -DskipTests
java -jar target/QuantityMeasurementApp-0.0.1-SNAPSHOT.jar
```

**Option C — From IntelliJ IDEA:**
Configure `DB_PASSWORD` in Run Configurations, then run `src/main/java/com/quantitymeasurement/QuantitymeasurementappApplication.java`.

### Step 4: Verify the Application is Running
The server starts on **`http://localhost:8080`**:
- **Health Check:** `http://localhost:8080/actuator/health` → `{"status":"UP"}`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Quick API Check:**
  ```bash
  curl http://localhost:8080/actuator/health
  ```

---

## 11. Author

**Ashish Srivastava**  
GitHub: [https://github.com/ashishsrivastava1712](https://github.com/ashishsrivastava1712)  
Email: isroasaws@gmail.com  
Repository: [https://github.com/ashishsrivastava1712/QuantityMeasurementApp](https://github.com/ashishsrivastava1712/QuantityMeasurementApp)
