# Hospital Management System

A Spring Boot + Hibernate/JPA practice project built around a small hospital domain
(Departments, Doctors, Patients, Medicines, Prescriptions, Insurance). Its real purpose is to
demonstrate **30 core Hibernate/JPA concepts**, end to end, against a real PostgreSQL database —
every concept below is wired into an actual REST endpoint you can call, not just a code snippet.

- **Stack:** Java 17+, Spring Boot 4.1, Spring Data JPA (Hibernate 7), PostgreSQL, Bean Validation, Lombok
- **Run it:** `./mvnw spring-boot:run` (needs PostgreSQL reachable per `src/main/resources/application.properties`)
- **Test it:** see `docs/postman-test-data.md` for ready-to-paste sample requests, or run `scripts/api-flow-demo.sh` to auto-seed everything

---

## Table of Contents

1. [The 30 Concepts](#the-30-concepts) — what each one means and exactly where it lives in this codebase
2. [Package Guide](#package-guide) — what every package and class does

---

## The 30 Concepts

### Easy (1–10)

#### 1. Create your first Entity
Every table in this app is a JPA entity under `model/`. The cleanest one to start with is
**`model/Department.java`**:
```java
@Entity
@Table(name = "departments")
public class Department extends BaseEntity {
    @NotBlank @Column(nullable = false, unique = true)
    private String name;
    private String location;
    ...
}
```
It's mapped with `@Entity`/`@Table`, has a validated, unique `name` column, and extends
`BaseEntity` (see [Package Guide](#model) for what that gives it for free). All 6 entities
(`Department`, `Doctor`, `Insurance`, `Medicine`, `Patient`, `Prescription`) follow this pattern.

#### 2. Persist Data
`DepartmentService.create()` (`service/DepartmentService.java:24`) builds a `Department` from the
incoming DTO and calls `departmentRepository.save(department)` — Spring Data JPA turns that into an
`INSERT`. The same pattern repeats in every other `*Service.create(...)` method
(`DoctorService`, `MedicineService`, `PatientService`, `PrescriptionService`).

#### 3. Find by ID
Every service has a `findEntityById(Long id)` (or `getById`) that calls
`repository.findById(id).orElseThrow(() -> new EntityNotFoundException(...))` — e.g.
`DepartmentService.java:67`, `DoctorService.java:115`, `MedicineService.java:64`. The
`EntityNotFoundException` is caught centrally by `GlobalExceptionHandler` and turned into a clean
`404` instead of leaking a stack trace.

#### 4. Update Entity (dirty checking)
`DepartmentService.update()` (`service/DepartmentService.java:51`) loads the **managed** entity
inside a `@Transactional` method, mutates its fields, and returns — **no explicit `.save()` call**.
Hibernate's persistence context detects the field changes and issues the `UPDATE` automatically at
flush/commit time. Same pattern in `DoctorService.update()`, `PatientService.update()`,
`MedicineService.update()`.

#### 5. Delete Entity
`DepartmentService.delete()` calls `departmentRepository.delete(department)` like any JPA delete —
but because every entity carries `@SQLDelete`/`@SQLRestriction` (see
[Concept 24](#24-soft-delete)), this actually performs a **soft delete**, not a row removal. That's
the "correct" delete for this domain: hospital records shouldn't just vanish.

#### 6. Many-to-One Mapping
- `Doctor.department` (`model/Doctor.java:44`) — many doctors belong to one department.
- `Prescription.doctor` and `Prescription.patient` (`model/Prescription.java:31-37`) — a
  prescription belongs to exactly one doctor and one patient.

All three use `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn`.

#### 7. One-to-Many Mapping
The inverse side of every Many-to-One above:
- `Department.doctors` (`model/Department.java:30`), `mappedBy = "department"`
- `Doctor.prescriptions` (`model/Doctor.java:48`), `mappedBy = "doctor"`
- `Patient.prescriptions` (`model/Patient.java:43`), `mappedBy = "patient"`

All are `@JsonIgnore`d to avoid infinite JSON recursion back through the parent (this is also why
the API returns DTOs rather than these entities directly — see [Concept 18](#18-dto-projection)).

#### 8. Basic JPQL
- `MedicineRepository.findLowStock()` (`repository/MedicineRepository.java:14`):
  `SELECT m FROM Medicine m WHERE m.stockQuantity < :threshold`
- `PrescriptionRepository.findByDoctorId()` (`repository/PrescriptionRepository.java:20`):
  `SELECT p FROM Prescription p WHERE p.doctor.id = :doctorId` — joins through the `doctor`
  association using plain path navigation.

#### 9. Pagination
Every "list" endpoint accepts a Spring Data `Pageable` and returns a `Page<T>`:
`DoctorController.getAll()`, `MedicineController.getAll()`, `PatientController.getAll()`,
`PrescriptionController.summaries()`/`report()`. Defaults come from
`application.properties`: `spring.data.web.pageable.default-page-size=10`,
`max-page-size=100`. Example: `GET /api/doctors?page=0&size=5`.

#### 10. Sorting
Also carried by `Pageable` — Spring parses `?sort=field,direction` automatically, and it supports
**multiple** sort fields in one call, e.g.
`GET /api/doctors?sort=specialization,asc&sort=name,desc`
(see the comment on `DoctorController.getAll()`).

---

### Medium (11–20)

#### 11. One-to-One Mapping
`Patient.insurance` ↔ `Insurance.patient` (`model/Patient.java:39`, `model/Insurance.java:36`).
The owning side (`Patient`) holds `@JoinColumn(name = "insurance_id")`; `Insurance` has the
inverse `mappedBy = "patient"`.

#### 12. Many-to-Many Mapping
`Prescription.medicines` ↔ `Medicine.prescriptions` (`model/Prescription.java:39`,
`model/Medicine.java:39`), backed by a join table:
```java
@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(name = "prescription_medicine",
    joinColumns = @JoinColumn(name = "prescription_id"),
    inverseJoinColumns = @JoinColumn(name = "medicine_id"))
private Set<Medicine> medicines = new HashSet<>();
```

#### 13. Cascade Operations
- `Patient.insurance` — `cascade = CascadeType.ALL`: saving/deleting a patient cascades to their
  insurance record.
- `Patient.prescriptions` — `cascade = CascadeType.ALL`.
- `Department.doctors` / `Doctor.prescriptions` — `cascade = CascadeType.PERSIST` (a new doctor
  attached to a department, or a new prescription attached to a doctor, gets persisted along with
  the parent).

#### 14. Orphan Removal
`Patient.insurance` and `Patient.prescriptions` both set `orphanRemoval = true`. In practice:
`PatientService.attachInsurance()` (`service/PatientService.java:58`) does
`patient.setInsurance(newInsurance)` — the **previous** `Insurance` row, no longer referenced by
any patient, becomes an orphan and Hibernate deletes it automatically on flush. No manual delete
call needed.

#### 15. Lazy Loading
`DemoService.demonstrateLazyLoading()` (`service/DemoService.java:67`) fetches a `Doctor`
(1 query), then calls `doctor.getDepartment().getName()` — which fires a **second**, separate
`SELECT` only at that point, because `Doctor.department` is `FetchType.LAZY`. Watch
`GET /api/demo/lazy/{doctorId}` with `spring.jpa.show-sql=true` in the console to see the two
queries land one after another.

#### 16. Eager vs Lazy
`DemoService.compareEagerVsLazy()` (`service/DemoService.java:84`) runs the same doctor+department
lookup, but with an explicit `LEFT JOIN FETCH` via `EntityManager` — one query total, department
already populated, no second lazy hit. Call `GET /api/demo/eager/{doctorId}` right after
`/lazy/{doctorId}` to compare the SQL log side by side.

#### 17. Custom JPQL (multiple conditions)
- `DoctorRepository.searchDoctors()` (`repository/DoctorRepository.java:35`): optional
  `specialization` **and** optional `departmentId` filters in one query, each guarded by
  `(:param IS NULL OR ...)`.
- `PrescriptionRepository.findByPatientAndDateRange()` (`repository/PrescriptionRepository.java:25`):
  patient id **and** a date range (`BETWEEN`).

#### 18. DTO Projection
Two layers of this in the project:
- **Query-level projections**, built directly by JPQL constructor expressions — no entity ever
  loaded: `PrescriptionRepository.findSummaries()` → `PrescriptionSummaryDTO`, and
  `generateDoctorPrescriptionReport()` → `DoctorPrescriptionReportDTO`.
- **API-response DTOs** — every controller returns a `*ResponseDTO` (e.g.
  `MedicineResponseDTO`), never the raw entity, so callers never see internal-only fields like
  `deleted`, and lazy-association fields are flattened deliberately (a `Doctor`'s department comes
  back as `departmentId`/`departmentName`, not a nested lazy proxy). See
  [dto package](#dto) below for the full list.

#### 19. Transactions (with rollback)
`PrescriptionService.create()` (`service/PrescriptionService.java:44`) is `@Transactional`. It
loops over the requested `medicineIds`; if any id doesn't exist, or an existing medicine has
`stockQuantity <= 0`, it throws mid-loop. Because the whole method is one transaction, **nothing**
gets persisted — not even the medicines that were valid before the failing one. Try it by mixing a
valid and an invalid medicine id in one request.

#### 20. Validation
Bean Validation annotations everywhere:
- Entities: `@NotBlank` (`Department.name`, `Doctor.name`), `@Email` (`Doctor.email`), `@Past`
  (`Patient.dateOfBirth`), `@Positive`/`@PositiveOrZero` (`Insurance.coverageAmount`,
  `Medicine.price`/`stockQuantity`).
- Request DTOs: the same rules mirrored (e.g. `DoctorRequestDTO`, `PrescriptionRequestDTO`'s
  `@NotEmpty medicineIds`).
- Every controller create/update method takes `@Valid @RequestBody ...Dto`.
- `GlobalExceptionHandler.handleValidation()` catches `MethodArgumentNotValidException` and
  returns `400` with a `field -> message` map, instead of Spring's default verbose error body.

(Beyond bean validation, there's also **business-rule uniqueness** — duplicate email/phone/
department name/policy number — enforced in the service layer; see [exception](#exception) below.)

---

### Hard (21–30)

#### 21. N+1 Problem
`DemoService.reproduceNPlusOne()` (`service/DemoService.java:38`): `doctorRepository.findAll()`
(1 query), then for each doctor, `.getPrescriptions().size()` — because `Doctor.prescriptions` is
lazy, that's **one extra query per doctor**. For N doctors: `1 + N` SQL statements. Call
`GET /api/demo/n-plus-one` and count the `SELECT`s in the console log.

#### 22. Fetch Join
The fix for #21, applied in three places:
- `DemoService.fixWithFetchJoin()` → `DoctorRepository.findByDepartmentWithPrescriptionsFetchJoin()`
  (`LEFT JOIN FETCH d.prescriptions`) — one query instead of `1 + N`.
- `PrescriptionRepository.findByIdWithMedicines()` — `LEFT JOIN FETCH p.medicines`, used by
  `PrescriptionService.getByIdWithMedicines()` / `GET /api/prescriptions/{id}/with-medicines`.

#### 23. Optimistic Locking
`BaseEntity.version` (`@Version`) is on every entity. The demo:
`DoctorService.updateWithVersionCheck()` (`service/DoctorService.java:99`) takes an
`expectedVersion` from the client, compares it to the doctor's current `version`, and if they
differ, throws `ObjectOptimisticLockingFailureException` — meaning someone else updated the row in
between. `GlobalExceptionHandler` turns that into `409 Conflict`. Endpoint:
`PATCH /api/doctors/{id}/phone?expectedVersion=...&phone=...` — call it twice with the same
version and the second call 409s.

#### 24. Soft Delete
`BaseEntity.deleted` (a `boolean`, `@JsonIgnore`d) plus, on **every** entity:
```java
@SQLDelete(sql = "UPDATE <table> SET deleted = true WHERE id = ? AND version = ?")
@SQLRestriction("deleted = false")
```
`@SQLDelete` intercepts Hibernate's generated `DELETE` and rewrites it into an `UPDATE`.
`@SQLRestriction` silently appends `AND deleted = false` to **every** query Hibernate runs against
that entity, so soft-deleted rows never show up again — no repository code has to remember to
filter them out.

#### 25. Audit Fields
`BaseEntity` (`model/BaseEntity.java`) carries `createdAt`/`updatedAt`/`createdBy`/`updatedBy` via
`@CreatedDate`/`@LastModifiedDate`/`@CreatedBy`/`@LastModifiedBy` + `@EntityListeners
(AuditingEntityListener.class)`. `AuditorAwareConfig` (`config/AuditorAwareConfig.java`) supplies
the "who" (`"system-admin"`, hardcoded — there's no login system in this project). The listener only
actually fires with `@EnableJpaAuditing` on the main application class — that annotation was
**missing** originally (a real bug found and fixed in this project's history: audit fields were
silently always `null` until it was added).

#### 26. Batch Processing (≥ 10,000 records)
`DemoService.batchInsertMedicines()` (`service/DemoService.java:102`) inserts records one at a
time via `entityManager.persist()`, but calls `flush()` + `clear()` every 50 records — so the
persistence context never holds more than one batch's worth of entities in memory, keeping heap
usage flat even for very large inserts. Paired with `application.properties`:
`hibernate.jdbc.batch_size=50`, `order_inserts`/`order_updates=true`,
`batch_versioned_data=true` (needed because these entities use `@Version`). Endpoint:
`POST /api/demo/batch-insert?count=10000`.

#### 27. Named Queries
Declared declaratively on the entity, invoked by Spring Data method-name matching:
```java
// model/Doctor.java
@NamedQuery(name = "Doctor.findBySpecialization",
            query = "SELECT d FROM Doctor d WHERE d.specialization = :specialization")
```
`DoctorRepository.findBySpecialization(String)` has no `@Query` on it at all — Spring Data JPA
resolves it to the named query above purely by the `EntityName.methodName` convention. Endpoint:
`GET /api/doctors/by-specialization/{specialization}`.

#### 28. Entity Graph
An alternative, more declarative fix to the N+1 problem:
```java
// model/Doctor.java
@NamedEntityGraph(name = "Doctor.withPrescriptions",
                   attributeNodes = @NamedAttributeNode("prescriptions"))
```
```java
// repository/DoctorRepository.java
@EntityGraph(value = "Doctor.withPrescriptions", type = EntityGraph.EntityGraphType.LOAD)
List<Doctor> findAll();
```
This tells Hibernate to eagerly fetch `prescriptions` for this specific query only, without
changing the entity's default `FetchType.LAZY` mapping globally.

#### 29. Second-Level Cache
`Medicine` is annotated for it:
```java
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "com.odyssey.hospitalmanagementsystem.model.Medicine")
```
**Honest caveat:** the annotation alone doesn't activate anything. The actual cache provider is
currently **disabled** — `hibernate-jcache`/`ehcache` are commented out in `pom.xml`, and the
matching properties (`hibernate.cache.use_second_level_cache`,
`hibernate.cache.region.factory_class`, etc.) are commented out in `application.properties`. Right
now Hibernate just ignores the `@Cache` annotation at runtime. To actually turn this on: uncomment
both blocks (pom.xml's `hibernate-jcache`/`ehcache` dependencies, and the "Second-level cache"
block in `application.properties`), add an `ehcache.xml` on the classpath, and restart.

#### 30. Reporting Feature
`PrescriptionRepository.generateDoctorPrescriptionReport()`
(`repository/PrescriptionRepository.java:44`) — the most complex query in the project:
```java
SELECT new ...DoctorPrescriptionReportDTO(d.id, d.name, d.specialization, dept.name, COUNT(p.id))
FROM Doctor d LEFT JOIN d.department dept LEFT JOIN Prescription p ON p.doctor = d
GROUP BY d.id, d.name, d.specialization, dept.name
```
It joins across three entities (`Doctor`, `Department`, `Prescription`), groups and counts, and
projects straight into a DTO — then the repository method itself returns `Page<...>`, so
[pagination](#9-pagination) and [sorting](#10-sorting) apply to the *aggregated* report, not just a
raw table. Endpoint: `GET /api/prescriptions/report/by-doctor?page=0&size=10`.

---

## Package Guide

```
com.odyssey.hospitalmanagementsystem
├── model          entities — what's stored
├── dto             request/response shapes — what the API actually sends/receives
├── repository      Spring Data JPA interfaces — how entities are queried
├── service         business logic — transactions, validation, orchestration
├── controller      REST endpoints — thin, delegate everything to a service
├── exception       centralized error handling
└── config          cross-cutting infrastructure (currently: JPA auditing)
```

### `model`

**`BaseEntity`** is the common superclass every other entity extends — it's a `@MappedSuperclass`
(not a table of its own), so its columns get added directly onto each child's table:

| Attribute | Type | Purpose |
|---|---|---|
| `id` | `Long` | `@Id @GeneratedValue(IDENTITY)` — primary key |
| `version` | `Long` | `@Version` — powers [optimistic locking](#23-optimistic-locking) |
| `createdAt` / `updatedAt` | `LocalDateTime` | `@CreatedDate` / `@LastModifiedDate` — [audit fields](#25-audit-fields) |
| `createdBy` / `updatedBy` | `String` | `@CreatedBy` / `@LastModifiedBy` — who, via `AuditorAwareConfig` |
| `deleted` | `boolean` | `@JsonIgnore` — backs [soft delete](#24-soft-delete); never sent in API responses |

Every entity below is `Department`, `Doctor`, `Insurance`, `Medicine`, `Patient`, or
`Prescription` **extends BaseEntity**, and every one of them also carries
`@SQLDelete`/`@SQLRestriction` for soft delete.

| Entity | Own attributes | Relationships |
|---|---|---|
| **Department** | `name` (unique, required), `location` | `doctors` (1:N, inverse side) |
| **Doctor** | `name` (required), `specialization` (required), `email` (unique, `@Email`), `phone` (unique) | `department` (N:1), `prescriptions` (1:N, inverse side) |
| **Insurance** | `provider`, `policyNumber` (unique), `coverageAmount` (`@Positive`), `expiryDate` | `patient` (1:1, inverse side) |
| **Medicine** | `name` (required), `manufacturer`, `price`, `stockQuantity` (both `@PositiveOrZero`) | `prescriptions` (M:N, inverse side); also carries `@Cache` for [2nd-level cache](#29-second-level-cache) |
| **Patient** | `name` (required), `dateOfBirth` (`@Past`), `gender`, `phone` (unique), `address` | `insurance` (1:1, owning side, cascade ALL + orphan removal), `prescriptions` (1:N, cascade ALL + orphan removal) |
| **Prescription** | `diagnosis` (required), `prescriptionDate`, `notes` | `doctor` (N:1), `patient` (N:1), `medicines` (M:N, owning side via `prescription_medicine` join table) |

`Doctor` additionally declares the `@NamedQuery` (#27) and `@NamedEntityGraph` (#28) used by
`DoctorRepository`.

### `dto`

Two families, per resource:

- **`*RequestDTO`** — what a client sends on create/update (`DepartmentRequestDTO`,
  `DoctorRequestDTO`, `MedicineRequestDTO`, `PatientRequestDTO`, `InsuranceRequestDTO`,
  `PrescriptionRequestDTO`). These carry the Bean Validation annotations (#20) and reference
  related entities only by id (e.g. `DoctorRequestDTO.departmentId`), never by nested object.
- **`*ResponseDTO`** — what the API returns (`DepartmentResponseDTO`, `DoctorResponseDTO`,
  `MedicineResponseDTO`, `PatientResponseDTO`, `InsuranceResponseDTO`, `PrescriptionResponseDTO`).
  Each has a static `from(entity)` factory method that flattens relationships (e.g.
  `PrescriptionResponseDTO.from()` turns `prescription.getDoctor()` into flat `doctorId` +
  `doctorName` fields) and deliberately excludes `deleted` and the raw audit trail.
- **Query-projection DTOs** — `PrescriptionSummaryDTO` and `DoctorPrescriptionReportDTO` aren't
  mapped from an entity at all; they're populated directly by a JPQL constructor expression in
  `PrescriptionRepository` (#18), so the entity is never loaded in the first place.

### `repository`

Plain `JpaRepository<Entity, Long>` interfaces — Spring Data generates the implementation. Every
custom method beyond CRUD is one of the 30 concepts above:

| Interface | Custom methods |
|---|---|
| `DepartmentRepository` | `existsByName`, `existsByNameAndIdNot` — uniqueness checks |
| `DoctorRepository` | `findBySpecialization` (#27), `findByDepartmentWithPrescriptionsFetchJoin` (#22), `findAll()` with `@EntityGraph` (#28), `searchDoctors` (#17), `existsByEmail(...)`/`existsByPhone(...)` + `AndIdNot` variants — uniqueness checks |
| `MedicineRepository` | `findLowStock` (#8) |
| `PatientRepository` | `findByNameContainingIgnoreCase` (filtered pagination), `existsByPhone`/`existsByPhoneAndIdNot` — uniqueness check |
| `PrescriptionRepository` | `findByDoctorId` (#8), `findByPatientAndDateRange` (#17), `findSummaries` (#18), `findByIdWithMedicines` (#22), `generateDoctorPrescriptionReport` (#30) |
| `InsuranceRepository` | `existsByPolicyNumber` — uniqueness check |

### `service`

Each service is `@Transactional` at the class level (individual methods override with
`@Transactional(readOnly = true)` for reads). This is where entities and DTOs meet: services
accept `*RequestDTO`s, work with entities internally, and return `*ResponseDTO`s — controllers
never see an entity.

| Service | Responsibility |
|---|---|
| `DepartmentService` | CRUD + name-uniqueness check |
| `DoctorService` | CRUD, department linking, specialization search, optimistic-lock demo (#23), email/phone uniqueness checks |
| `MedicineService` | CRUD + low-stock query (#8) |
| `PatientService` | CRUD, insurance attach (#11/#13/#14) + policy-number uniqueness, phone uniqueness |
| `PrescriptionService` | Create with multi-entity validation + rollback (#19), fetch-join read (#22), summaries/report (#18/#30) |
| `DemoService` | No CRUD — pure teaching methods for #15, #16, #21, #22, #26 (called by `DemoController`, returns plain strings, not DTOs) |

### `controller`

Thin REST layer — one per resource, plus `DemoController`. Every method just validates
(`@Valid`) and delegates to the matching service; no business logic lives here. See
`docs/postman-test-data.md` for the full endpoint-by-endpoint request/response reference.

### `exception`

- **`GlobalExceptionHandler`** (`@RestControllerAdvice`) — the single place every exception
  becomes an HTTP response:
  - `MethodArgumentNotValidException` → `400` with a field-error map (#20)
  - `EntityNotFoundException` → `404`
  - `DuplicateResourceException` → `409` (uniqueness checks in the services above)
  - `ObjectOptimisticLockingFailureException` → `409` (#23)
  - `IllegalStateException` → `409` (the out-of-stock rollback case in #19)
  - `DataIntegrityViolationException` → `409`, a safety net for any DB-level unique-constraint
    hit that slips past a service-layer check (e.g. a race between two concurrent requests)
- **`DuplicateResourceException`** — a plain `RuntimeException` thrown by services before a
  duplicate email/phone/name/policy number would otherwise hit the database.

### `config`

- **`AuditorAwareConfig`** — supplies the `AuditorAware<String>` bean that `@CreatedBy`/
  `@LastModifiedBy` (#25) use to populate the "who" columns. Currently hardcoded to
  `"system-admin"` since there's no authentication layer in this project.
