# Spring Boot Hands-on Tutorial (ei project diye)

Sohoj Banglay, tomar nijer `demo` project diye. Prottek lesson e age bujhbe, tarpor nije code korbe, tarpor check korbe.

> **VS Code e sundor kore porte:** ei file khule `Ctrl+Shift+V` chapo. Link e click korle file khule jabe.

---

## Ei tutorial kivabe use korbe

Prottek lesson e 5 ta ongsho:

| Chinho | Mane |
|---|---|
| 📖 **Bujhi** | concept ta sohoj kothay |
| 🔍 **Project e dekhi** | tomar project er kon file e eta ase |
| 🛠️ **Nije kori** | tomar kaj (code likhbe) |
| ✅ **Check** | thik hoyeche kina kivabe bujhbe |
| 💡 **Solution** | atke gele dekho. **Age nije 15-20 minute try koro!** |

**Shekhar 4 ta niyom:**
1. Copy-paste na kore **nije type koro**. Hat diye likhle mone thake.
2. Error asle ghabrabe na. Console e sobcheye **nicher `Caused by:`** line ta poro, asol karon okhane thake.
3. Prottek lesson shesh e **git commit** koro (`git add .` → `git commit -m "lesson 2"`). Kichu venge gele purono jaygay fera jabe.
4. **Venge dekho.** "Eta muche dile ki hoy?" Ei proshno theke sobcheye beshi shekha hoy.

| # | Lesson | Ki banabe |
|---|---|---|
| 0 | Ready hou | app chalano, tools |
| 1 | Spring Boot ki, app kivabe chalu hoy | `/hello/{name}`, `/greet` |
| 2 | Controller → Service → Repository | `GET /users`, `GET /users/{id}` |
| 3 | Entity r Database | user er `phone` column |
| 4 | Repository te query | `GET /users/search?name=` |
| 5 | Input validation | vul input atkano |
| 6 | Error handling | duplicate email 409, sundor error |
| 7 | `@Transactional` | rollback experiment |
| 8 | Event | payment hole "SMS" |
| 9 | MongoDB | `GET /payment-logs?loanId=` |
| 10 | Redis cache | loan cache + cache muche fela |
| 11 | Spring Batch | job er time log, batch table |
| 12 | Test likha | controller r service test |
| 13 | Docker | Docker e chalano |
| 14 | Erpor ki | challenge r porer topic |
| A, B | Appendix | error dekhle ki korbo, annotation list |

---

## Lesson 0: Ready hou

**1. Database gulo cholche kina:** tomar PC te 3 ta lage, sob Windows e auto chalu hoy.

| Ki | Kothay | Kivabe dekhbe |
|---|---|---|
| PostgreSQL | `localhost:5432`, database `mamun` | pgAdmin |
| MongoDB | `localhost:27017` | Compass → `mongodb://localhost:27017` |
| Redis (Memurai) | `localhost:6379` | `& "C:\Program Files\Memurai\memurai-cli.exe"` |

**2. Docker er app bondho rakho.** Docker er app r VS Code er app duitai port 8080 chay. Terminal e:
```
docker compose down
```

**3. App chalao.** Duitar jekono ekta:
- VS Code e [DemoApplication.java](src/main/java/com/example/demo/DemoApplication.java) khulo, `main` er upore **Run** e click koro.
- Ba terminal e: `.\mvnw spring-boot:run`

Console e ei line ta asle app ready:
```
Started DemoApplication in 6.5 seconds
```

**4. Browser e check koro:**
- http://localhost:8080/hello → `Hello, World!`
- http://localhost:8080/swagger-ui.html → sob API er list. Ekhan thekei API call kora jay (**Try it out** → **Execute**).

**5. Code bodlale app restart korte hoy:** Stop (laal ■) → abar Run.

---

## Lesson 1: Spring Boot ki, app kivabe chalu hoy

### 📖 Bujhi

**Spring Boot** holo Java te API banano sohoj korar framework. Server (Tomcat), JSON banano, database connection, egula sob ready kore dey. Tomake shudhu nijer kaj likhte hoy.

Shuru hoy 3 ta file diye:

| File | Kaj |
|---|---|
| [pom.xml](pom.xml) | ki ki library lagbe. `spring-boot-starter-...` = ek packet e sob jinish |
| [application.properties](src/main/resources/application.properties) | setting: database er address, port, password |
| [DemoApplication.java](src/main/java/com/example/demo/DemoApplication.java) | `main()`: app ekhan theke chalu hoy |

`@SpringBootApplication` ekai 3 ta kaj kore:
1. Eta ekta configuration class.
2. **Auto-configuration**: pom e `data-jpa` ase dekhe nije database connection banay, `data-redis` ase dekhe Redis connection banay.
3. **Component scan**: `com.example.demo` r tar nicher **sob folder** e `@RestController`, `@Service`, `@Component` khuje ber kore. Tai sob class `com.example.demo` er vitore rakhte hoy.

```
main()  →  SpringApplication.run()
   ├─ application.properties pore
   ├─ com.example.demo er niche sob @RestController/@Service/@Component khuje object banay  (egula ke "bean" bole)
   ├─ PostgreSQL, MongoDB, Redis er connection banay
   └─ Tomcat server chalu kore port 8080 e
```

**Bean r Dependency Injection (DI):** Spring nije object banay r je chay take dey. [UserController](src/main/java/com/example/demo/user/UserController.java) er constructor e `UserService` chaoa ase, Spring sheta diye dey. Tumi kokhono `new UserService()` likho na.

**URL theke value neyar 2 upay:**

| | URL | Code |
|---|---|---|
| `@PathVariable` | `/hello/Rahim` | `@GetMapping("/hello/{name}")` + `@PathVariable String name` |
| `@RequestParam` | `/greet?name=Rahim` | `@RequestParam String name` |

### 🔍 Project e dekhi
[HelloController.java](src/main/java/com/example/demo/HelloController.java): `@RestController` mane ei class er method gulo je return kore, seta sorasori response hoye jay. `@GetMapping("/hello")` mane `GET /hello` ashle ei method chole.

### 🛠️ Nije kori
`HelloController` e 2 ta notun API banao:
1. `GET /hello/{name}` → `Hello, Rahim!`
2. `GET /greet?name=Rahim&lang=bn` → `Kemon acho, Rahim?`
   - `lang` na dile (`/greet?name=Rahim`) → `Hello, Rahim!`
   - Hint: `@RequestParam(defaultValue = "en") String lang`

### ✅ Check
- http://localhost:8080/hello/Rahim → `Hello, Rahim!`
- http://localhost:8080/greet?name=Rahim&lang=bn → `Kemon acho, Rahim?`
- http://localhost:8080/greet → **400 Bad Request**. Keno? `@RequestParam` default e **dorkari** (required).

### 🧪 Venge dekho
`HelloController` er upor theke `@RestController` muche dao, restart koro, `/hello` e jao. **404** asbe. Keno? Spring r class ta khuje pay na, karon `@RestController` chara component scan eta ke chene na. Tarpor abar boshiye dao.

<details>
<summary>💡 Solution</summary>

```java
package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "Hello, World!";
    }

    // GET /hello/Rahim  ->  Hello, Rahim!
    @GetMapping("/hello/{name}")
    public String helloName(@PathVariable String name) {
        return "Hello, " + name + "!";
    }

    // GET /greet?name=Rahim          ->  Hello, Rahim!
    // GET /greet?name=Rahim&lang=bn  ->  Kemon acho, Rahim?
    @GetMapping("/greet")
    public String greet(@RequestParam String name,
                        @RequestParam(defaultValue = "en") String lang) {
        if (lang.equals("bn")) {
            return "Kemon acho, " + name + "?";
        }
        return "Hello, " + name + "!";
    }
}
```
</details>

---

## Lesson 2: Request er jatra: Controller → Service → Repository

### 📖 Bujhi

Prottek feature 3 ta layer e bhag kora:

| Layer | Kaj | Example |
|---|---|---|
| **Controller** | HTTP request nay, response dey. Kono hisab-nikash na | [UserController](src/main/java/com/example/demo/user/UserController.java) |
| **Service** | asol kaj r niyom (rule) | [UserService](src/main/java/com/example/demo/user/UserService.java) |
| **Repository** | database er sathe kotha bole | [UserRepository](src/main/java/com/example/demo/user/UserRepository.java) |
| Entity (model) | database table er Java rup | [User](src/main/java/com/example/demo/model/User.java) |
| DTO | request/response er JSON er shape | [UserRequest](src/main/java/com/example/demo/user/dto/UserRequest.java), [UserResponse](src/main/java/com/example/demo/user/dto/UserResponse.java) |

`POST /users` er jatra:
```
Postman/Swagger
   │  {"name":"Rahim","email":"rahim@example.com"}
   ▼
UserController.createUser(UserRequest)      ← JSON theke UserRequest banay
   ▼
UserService.createUser()                    ← User object banay
   ▼
UserRepository.save(user)                   ← INSERT INTO users ...
   ▼
PostgreSQL  →  id = 5
   ▲
UserResponse.from(saved)  →  {"id":5,"name":"Rahim",...}
```

**DTO keno?** Entity sorasori return korle table er sob field bahire chole jay (password thakle seta o!). DTO diye thik kori bahire ki jabe.

**`JpaRepository` e free method:** `save()`, `findById()`, `findAll()`, `deleteById()`, `count()`, `existsById()`. Kono code likhte hoy na, Spring nije banay.

### 🔍 Debugger diye jatra ta chokhe dekho (khub kajer!)
1. [UserService.java](src/main/java/com/example/demo/user/UserService.java) e `User user = new User();` line er **bam pashe** (line number er bame) click koro. Ekta laal dot hobe (**breakpoint**).
2. App cholle age bondho koro. Tarpor `DemoApplication` e **Run** er bodole **Debug** e click koro.
3. Swagger theke `POST /users` pathao.
4. VS Code oi line e thame. Bam dike **Variables** e `request` er value dekho.
5. **F10** = ek line samne, **F11** = method er vitore dhuko, **F5** = cholte dao.

Kono bug bujhte na parle ei vabe line by line dekho.

### 🛠️ Nije kori
2 ta API banao:
1. `GET /users` → sob user er list
2. `GET /users/{id}` → ekta user. Na pele **404** `"User 99 not found"`

Hint:
- `userRepository.findAll()` r `userRepository.findById(id)`
- `findById` `Optional` dey: `.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "..."))`
- Example dekho: [LoanService.getLoan()](src/main/java/com/example/demo/loan/LoanService.java)

### ✅ Check
- `GET /users` → `[{"id":1,"name":"Rahim",...}, ...]`
- `GET /users/1` → ek jon user
- `GET /users/99999` → `{"detail":"User 99999 not found","status":404,"title":"Not Found"}`

<details>
<summary>💡 Solution</summary>

`UserService.java` e jog koro (import: `java.util.List`, `org.springframework.http.HttpStatus`, `org.springframework.web.server.ResponseStatusException`):
```java
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    public UserResponse getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + id + " not found"));
        return UserResponse.from(user);
    }
```

`UserController.java` e jog koro (import: `java.util.List`):
```java
    // GET /users
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    // GET /users/5
    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }
```
</details>

> **Mone rakho:** Excel import korle hajar hajar user thakte pare. Tokhon `GET /users` sob ek sathe pathay, ja dhire hoy. Thik upay holo **pagination**: ek bar e ek page (jemon 20 jon). Project e ekhon eta ase: `GET /users?page=0&size=20`. Dekho [UserService.getUsers()](src/main/java/com/example/demo/user/UserService.java) ar [PageResponse.java](src/main/java/com/example/demo/common/PageResponse.java).

---

## Lesson 3: Entity r Database

### 📖 Bujhi

| Annotation | Mane |
|---|---|
| `@Entity` | ei class = ekta database table |
| `@Table(name = "users")` | table er naam |
| `@Id` | primary key |
| `@GeneratedValue(strategy = IDENTITY)` | id database nije banay (1, 2, 3...) |
| `@Column(length = 20)` | column er setting |
| `@ManyToOne` + `@JoinColumn` | onno table er sathe somporko (foreign key) |

**`spring.jpa.hibernate.ddl-auto=update`** ([application.properties](src/main/resources/application.properties)): app chalu holei Java class dekhe table banay, notun field thakle column jog kore. Kintu column **muche na**, naam o **bodlay na**. Boro project e er bodole Flyway use hoy (Lesson 14).

**`spring.jpa.show-sql=true`**: console e asol SQL dekhay. Shekhar jonno khub kajer.

### 🔍 Project e dekhi
[Loan.java](src/main/java/com/example/demo/model/Loan.java):
- `@ManyToOne` + `@JoinColumn(name = "user_id")`: ek user er onek loan → `loans.user_id` column.
- Takar jonno `BigDecimal`, `double` na. `double` e `0.1 + 0.2 = 0.30000000000000004` hoy!

### 🛠️ Nije kori
User er sathe **phone** number rakho (optional, na dileo cholbe):
1. [User.java](src/main/java/com/example/demo/model/User.java) e `phone` field + getter/setter. `@Column(length = 20)`
2. [UserRequest](src/main/java/com/example/demo/user/dto/UserRequest.java) e `phone`
3. [UserResponse](src/main/java/com/example/demo/user/dto/UserResponse.java) e `phone`, `from()` e o
4. `UserService.createUser()` e `user.setPhone(request.phone());`

### ✅ Check
- Restart er por console e emon ekta line: `alter table if exists users add column phone varchar(20)`
- pgAdmin e:
  ```sql
  SELECT column_name, data_type FROM information_schema.columns WHERE table_name = 'users';
  ```
- `POST /users` `{"name":"Rahim","email":"rahim@example.com","phone":"01712345678"}` → response e `"phone":"01712345678"`
- Purono user der `phone` = `null`

<details>
<summary>💡 Solution</summary>

`User.java` e:
```java
    @Column(length = 20)
    private String phone;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
```

`UserRequest.java`:
```java
public record UserRequest(String name, String email, String phone) {
}
```

`UserResponse.java`:
```java
public record UserResponse(Long id, String name, String email, String phone) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone());
    }
}
```

`UserService.createUser()` e `setEmail` er niche:
```java
        user.setPhone(request.phone());
```
</details>

---

## Lesson 4: Repository: method er naam diye query

### 📖 Bujhi
Spring Data method er **naam pore** nije SQL banay. Tumi shudhu interface e method likho:

| Method | SQL (moto) |
|---|---|
| `findByEmail(String email)` | `WHERE email = ?` |
| `findByNameContainingIgnoreCase(String s)` | `WHERE upper(name) LIKE upper('%s%')` |
| `existsByEmail(String email)` | ase kina → `true/false` |
| `countByStatus(LoanStatus s)` | `SELECT COUNT(*) ... WHERE status = ?` |
| `findByUserIdAndStatus(Long id, LoanStatus s)` | `WHERE user_id = ? AND status = ?` |
| `findByAmountGreaterThan(BigDecimal a)` | `WHERE amount > ?` |
| `findByLoanIdOrderByPaymentDateAsc(Long id)` | `WHERE loan_id = ? ORDER BY payment_date ASC` |

Naam diye na hole `@Query` diye nije likha jay.

### 🔍 Project e dekhi
- [LoanRepository](src/main/java/com/example/demo/loan/LoanRepository.java): `existsByUserIdAndStatus`, `findByUserIdAndStatus`
- [EmiPaymentRepository](src/main/java/com/example/demo/payment/EmiPaymentRepository.java): `existsByLoanIdAndPaymentDate`
- [UserRepository](src/main/java/com/example/demo/user/UserRepository.java): `@Query` diye `findByIdForUpdate`

### 🛠️ Nije kori
1. `GET /users/search?name=ra` → naam e "ra" ase emon sob user. Choto/boro hater okkhor same dhorbe (Rahim, KARIM, rana).
2. `UserRepository` e `boolean existsByEmail(String email);` o jog koro, Lesson 6 e lagbe.

### ✅ Check
- `GET /users/search?name=RA` → Rahim ase
- Console e SQL: `where upper(u1_0.name) like upper(?) escape '\'` er moto

<details>
<summary>💡 Solution</summary>

`UserRepository.java` (import: `java.util.List`):
```java
    // naam er moddhe ei lekha ase (choto/boro hater okkhor matter kore na)
    List<User> findByNameContainingIgnoreCase(String name);

    // ei email age theke ase kina
    boolean existsByEmail(String email);
```

`UserService.java`:
```java
    public List<UserResponse> searchByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name).stream()
                .map(UserResponse::from)
                .toList();
    }
```

`UserController.java`:
```java
    // GET /users/search?name=ra
    @GetMapping("/search")
    public List<UserResponse> search(@RequestParam String name) {
        return userService.searchByName(name);
    }
```
</details>

> **Mone rakho:** `/users/search` r `/users/{id}` dui-i ase. Spring age **fixed lekha** (`/search`) mile kina dekhe, tai gondogol hoy na.

---

## Lesson 5: Input validation

### 📖 Bujhi
Ekhon `POST /users` e `{"name":"","email":"abc"}` dile-o save hoye jay! Vul data database e dhukche. Validation diye eta atkate hoy:

1. pom e `spring-boot-starter-validation`
2. DTO er field e niyom (annotation)
3. Controller e `@Valid`

| Annotation | Niyom |
|---|---|
| `@NotBlank` | khali na, shudhu space o na |
| `@NotNull` | null na |
| `@Email` | email er moto |
| `@Size(min = 3, max = 50)` | lekhar length |
| `@Positive`, `@Min(1)`, `@Max(100)` | number er niyom |
| `@Pattern(regexp = "...")` | nijer format |

### 🛠️ Nije kori
1. [pom.xml](pom.xml) e `spring-boot-starter-webmvc` er niche jog koro:
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-validation</artifactId>
   </dependency>
   ```
2. `UserRequest` e niyom:
   - `name`: khali na
   - `email`: khali na + email er moto
   - `phone`: na dileo cholbe, dile `01` diye shuru 11 digit (`01712345678`)
3. `UserController.createUser` e `@Valid @RequestBody UserRequest request`

### ✅ Check
`POST /users` `{"name":"","email":"rahim-at-example","phone":"12345"}` → **400**, save hoy na.

Kintu response e shudhu `"Invalid request content."` lekha, kon field e vul bole na! Eta thik korbo porer lesson e.

<details>
<summary>💡 Solution</summary>

```java
package com.example.demo.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UserRequest(

        @NotBlank(message = "name is required")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email is not valid")
        String email,

        // phone na dileo cholbe (null), dile 01 diye shuru 11 digit
        @Pattern(regexp = "01[3-9]\\d{8}", message = "phone must be like 01712345678")
        String phone) {
}
```

`UserController.java` (import: `jakarta.validation.Valid`):
```java
    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserRequest request) {
        return userService.createUser(request);
    }
```
</details>

> **Note:** Loan r EMI request eo annotation diye validation ase ([CreateLoanRequest.java](src/main/java/com/example/demo/loan/dto/CreateLoanRequest.java), [EmiPaymentRequest.java](src/main/java/com/example/demo/payment/dto/EmiPaymentRequest.java)). Niyom: simple niyom (ase kina, 0 er beshi kina) annotation e. Duita field mile niyom (`emiAmount <= amount`) ba DB dekhte hoy emon niyom (user ase kina) service e.

---

## Lesson 6: Error handling

### 📖 Bujhi

Error hole sothik **HTTP status** dite hoy:

| Status | Mane | Project e kokhon |
|---|---|---|
| 200 OK | thik ase | GET |
| 201 Created | notun banano hoyeche | loan, EMI pay |
| 202 Accepted | nilam, background e hobe | Excel import |
| 400 Bad Request | tomar input vul | amount 0 |
| 404 Not Found | pai nai | loan nai |
| 409 Conflict | niyomer sathe songhat | ekoi din e 2 bar EMI |
| 500 | server er vul (bug) | |
| 503 | ekta service bondho | Redis bondho |

Project e error dewar 2 upay:
- **`ResponseStatusException`**: `throw new ResponseStatusException(HttpStatus.CONFLICT, "message")`. Project e onek jaygay ase.
- **`@RestControllerAdvice` + `@ExceptionHandler`**: sob controller er ekta nirdishto error **ek jaygay** dhora.

`spring.mvc.problemdetails.enabled=true` thakay error er JSON ek rokom (**ProblemDetail**):
```json
{"detail":"User 99 not found","status":404,"title":"Not Found"}
```

### 🛠️ Nije kori
1. **Duplicate email → 409.** `UserService.createUser` er shurute: email age theke thakle `"Email rahim@example.com is already used"`. Lesson 4 er `existsByEmail` use koro.
2. **Validation error sundor koro.** `common/GlobalExceptionHandler.java` banao. `MethodArgumentNotValidException` dhoro, r prottek field er vul ekta `errors` map e dao.

⚠️ **Fande pora:** Spring Boot er nijer ekta error handler ase, jar `@Order(0)`. Tomar class e `@Order(Ordered.HIGHEST_PRECEDENCE)` na dile Spring er ta age dhore fele, tomar ta kokhono chole na!

### ✅ Check
- Ekoi email e 2 bar `POST /users` →
  ```json
  {"detail":"Email rahim@example.com is already used","status":409,"title":"Conflict"}
  ```
- `{"name":"","email":"rahim-at-example","phone":"12345"}` →
  ```json
  {"detail":"Validation failed","status":400,"title":"Bad Request",
   "errors":{"name":"name is required","phone":"phone must be like 01712345678","email":"email is not valid"}}
  ```
- Onno error aager motoi: `POST /loans` e amount 0 → `"amount must be greater than 0"`

<details>
<summary>💡 Solution</summary>

`UserService.createUser()` er shurute:
```java
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email " + request.email() + " is already used");
        }
```

`src/main/java/com/example/demo/common/GlobalExceptionHandler.java`:
```java
package com.example.demo.common;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Sob controller er error ek jaygay dhora hoy.
// @Order: Spring Boot er nijer error handler er AGE eta cholbe.
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    // @Valid fail korle: kon field e ki vul, sob ekshathe dekhai
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        problem.setProperty("errors", errors);
        return problem;
    }
}
```
</details>

> **Mone rakho:** dui jon ekdom ek sathe ekoi email e request dile `existsByEmail` duijon-kei "nai" bolte pare. Pakka protection holo database e **unique constraint**. EMI te emon ase: [EmiPayment.java](src/main/java/com/example/demo/model/EmiPayment.java) er `uk_emi_payment_loan_date`.

---

## Lesson 7: `@Transactional`: "hoy sob, noy kichui na"

### 📖 Bujhi
Bank transfer: A er account theke 1000 kata hoyeche, B te jog korar age error hoyeche. Tahole 1000 taka gayeb! Transaction mane **sob kaj ekshathe**. Majhe error hole sob ager obosthay fere jay (**rollback**).

Project e: [EmiPaymentService.payEmi()](src/main/java/com/example/demo/payment/EmiPaymentService.java) e payment save kora r loan er `paidAmount` barano. Duita-i hobe, na hoy kono tai na.

- `@Transactional`: method er sob database kaj ek transaction e. Shesh e **commit**, error hole **rollback**.
- `@Transactional(readOnly = true)`: shudhu porar jonno, ektu fast.
- `RuntimeException` hole rollback hoy. **Checked exception** (`Exception`, `IOException`) hole default e **rollback hoy na**!

### 🛠️ Nije kori: experiment (pore muche dibe)
1. `UserService.createUser` e `userRepository.save(user);` er **por** ei test code bosao (`@Transactional` **chara**):
   ```java
   if (request.name().equals("rollback")) {
       throw new RuntimeException("Test: transaction rollback");
   }
   ```
2. Restart. `POST /users` `{"name":"rollback","email":"rb1@example.com"}` → **500** error.
3. `GET /users`: **`rb1` user ta ase!** Error holeo save theke geche.
4. Ebar `createUser` method er upore `@Transactional` dao (`org.springframework.transaction.annotation.Transactional`). Restart.
5. `POST /users` `{"name":"rollback","email":"rb2@example.com"}` → 500.
6. `GET /users`: **`rb2` nai!** Rollback hoye geche. 🎉
7. Test code (`if ... rollback`) muche dao, `@Transactional` **rekhe dao**.
8. pgAdmin e `rb1` muche dao: `DELETE FROM users WHERE email = 'rb1@example.com';`

### ✅ Check
3 number step e `rb1` thakbe, 6 number step e `rb2` thakbe na.

> **Mone rakho (advanced):** ekoi class er ek method theke arek `@Transactional` method call korle transaction kaj kore na. Spring shudhu bahir theke asha call e transaction lagay. Ekhon shudhu mone rakho, pore lagbe.

---

## Lesson 8: Event: ek kaj hole onno kaj

### 📖 Bujhi
EMI pay hole aro kaj ase: MongoDB te log, Redis e rakha. Sob `payEmi()` er vitore likhle method boro r jotil hoye jay. Tai **event**:

```
EmiPaymentService.payEmi()
   │  payment save
   │  publishEvent(new EmiPaidEvent(...))      ← "ekta EMI pay hoyeche" khobor
   ▼
 PostgreSQL COMMIT
   │
   ├──► PaymentLogListener   → MongoDB log
   ├──► RecentPaymentCache   → Redis, 1 din
   └──► (tumi ekhon jog korbe) → SMS
```
Service jane na ke shunche. Notun kaj jogte service bodlate hoy na, shudhu notun listener.

| | Kokhon chole |
|---|---|
| `@EventListener` | sathe sathe, transaction shesh howar age |
| `@TransactionalEventListener(phase = AFTER_COMMIT)` | database e commit hoye gele. Rollback hole **cholei na** |

SMS, email, log, egula AFTER_COMMIT e korte hoy. Na hole payment rollback holeo SMS chole jabe!

### 🔍 Project e dekhi
[EmiPaidEvent](src/main/java/com/example/demo/payment/log/EmiPaidEvent.java), [PaymentLogListener](src/main/java/com/example/demo/payment/log/PaymentLogListener.java), [RecentPaymentCache](src/main/java/com/example/demo/payment/cache/RecentPaymentCache.java)

### 🛠️ Nije kori
`payment/notify/PaymentNotificationListener.java` banao. EMI pay hole log e likhbe:
```
SMS to user 1: Your EMI of 1000.00 taka for 2026-12-18 is received. Remaining: 2000.00 taka
```
Hint: `Logger log = LoggerFactory.getLogger(...)`, `log.info("... {} ...", value)`

### ✅ Check
- EMI pay → console e SMS line
- Ekoi din e abar pay (409) → **kono SMS na**

<details>
<summary>💡 Solution</summary>

```java
package com.example.demo.payment.notify;

import com.example.demo.payment.log.EmiPaidEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// EMI pay hole user ke "SMS" pathai (ekhon shudhu log e likhi)
@Component
public class PaymentNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentNotificationListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmiPaid(EmiPaidEvent event) {
        log.info("SMS to user {}: Your EMI of {} taka for {} is received. Remaining: {} taka",
                event.userId(), event.amount(), event.paymentDate(), event.remainingAfter());
    }
}
```
</details>

---

## Lesson 9: MongoDB

### 📖 Bujhi

| PostgreSQL | MongoDB |
|---|---|
| table | collection |
| row | document (JSON er moto) |
| column agei thik korte hoy | shape bodlano jay, schema nai |
| `@Entity` + `JpaRepository` | `@Document` + `MongoRepository` |

Log er moto data onek beshi hoy, r shape bodlay. Tai MongoDB te rakha valo. Method er naam diye query (Lesson 4) **MongoDB teo ekoi niyome** kaj kore.

### 🔍 Project e dekhi
- [PaymentLog.java](src/main/java/com/example/demo/model/PaymentLog.java): `@Document(collection = "payment_logs")`
- [PaymentLogRepository](src/main/java/com/example/demo/payment/log/PaymentLogRepository.java): `MongoRepository`
- **Compass:** `mongodb://localhost:27017` → `demo` → `payment_logs`. Ekta EMI pay korle notun document dekhbe.

### 🛠️ Nije kori
`GET /payment-logs?loanId=1` → oi loan er sob log, notun ta age.
1. `PaymentLogRepository` e method (hint: `findBy...OrderBy...Desc`, field `loanId`, `loggedAt`)
2. `payment/log/PaymentLogController.java`

### ✅ Check
```json
[{"amount":1000.00,"id":"6b24...","loanId":1,"loggedAt":"2026-12-17T18:25:59.931Z",
  "paymentDate":"2026-02-01","paymentId":1,"remainingAfter":2000.00,"source":"API","userId":1}]
```

<details>
<summary>💡 Solution</summary>

`PaymentLogRepository.java` (import: `java.util.List`):
```java
    // ek loan er sob log, notun ta age
    List<PaymentLog> findByLoanIdOrderByLoggedAtDesc(Long loanId);
```

`payment/log/PaymentLogController.java`:
```java
package com.example.demo.payment.log;

import com.example.demo.model.PaymentLog;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payment-logs")
public class PaymentLogController {

    private final PaymentLogRepository paymentLogRepository;

    public PaymentLogController(PaymentLogRepository paymentLogRepository) {
        this.paymentLogRepository = paymentLogRepository;
    }

    // MongoDB theke: GET /payment-logs?loanId=1
    @GetMapping
    public List<PaymentLog> byLoan(@RequestParam Long loanId) {
        return paymentLogRepository.findByLoanIdOrderByLoggedAtDesc(loanId);
    }
}
```
</details>

---

## Lesson 10: Redis cache

### 📖 Bujhi
Redis memory te **key → value** rakhe, tai khub fast. **TTL** dile oi somoy por nije muche jay.

**Cache** mane: barbar database e na giye, ekbar ana data Redis e rekhe dewa.
```
GET /loans/1
   │
   ├─ Redis e "demo:loan:1" ase?  ── hya ──► Redis theke dao  (fast, SQL nai)
   │
   └─ na ──► PostgreSQL theke ano ──► Redis e rakho (10 min) ──► dao
```

**Cache er bipod:** data 2 jaygay thake. PostgreSQL e bodlale Redis e **purono** copy theke jay. Tai data bodlale cache **muche** dite hoy (**cache eviction**).

### 🔍 Project e dekhi
- [RedisKeys.java](src/main/java/com/example/demo/utils/redis/RedisKeys.java): sob key ek jaygay
- [RedisService.java](src/main/java/com/example/demo/utils/redis/RedisService.java): `save`, `get`, `secondsLeft`
- [RecentPaymentCache.java](src/main/java/com/example/demo/payment/cache/RecentPaymentCache.java): payment 1 din Redis e

Redis e sorasori dekhte (PowerShell):
```
& "C:\Program Files\Memurai\memurai-cli.exe"
KEYS demo:*
GET demo:loan:1
TTL demo:loan:1
```

### 🛠️ Nije kori
**Step 1: Loan cache.**
1. `RedisKeys` e: `LOAN_TTL = Duration.ofMinutes(10)` r `loan(Long loanId)` → `demo:loan:1`
2. `RedisService` e `delete(String key)` (Redis command `DEL`)
3. `LoanService.getLoan()`: age Redis e khujo, na pele PostgreSQL theke ene Redis e rakho. Console e log likho: `"Loan 1 from Redis"` / `"Loan 1 from PostgreSQL, saved to Redis"`

**Step 2: Bug ta nije dekho.**
1. `GET /loans/1` → `paidAmount: 0.00`
2. EMI pay koro
3. `GET /loans/1` → abar **`paidAmount: 0.00`!** Vul, karon Redis er purono copy asche.

**Step 3: Bug thik koro.**
`loan/LoanCacheEvictListener.java`: EMI pay hole (`EmiPaidEvent`, AFTER_COMMIT) `demo:loan:{loanId}` muche dao.

### ✅ Check
- Prothom `GET /loans/1`: console e `from PostgreSQL` + SQL `select ... from loans`
- Abar `GET /loans/1`: `from Redis`, **kono SQL nai**
- `TTL demo:loan:1` → 600 er kachakachi
- EMI pay → `GET demo:loan:1` → `(nil)` → `GET /loans/1` e notun `paidAmount: 1000.00`

<details>
<summary>💡 Solution</summary>

`RedisKeys.java` e (`private RedisKeys()` er age):
```java
    // ---------- Loan ----------
    public static final Duration LOAN_TTL = Duration.ofMinutes(10);

    public static String loan(Long loanId) {
        return APP + "loan:" + loanId;                    // demo:loan:1
    }
```

`RedisService.java` e:
```java
    // Redis command: DEL key
    public void delete(String key) {
        try {
            redis.delete(key);
        } catch (DataAccessException e) {
            throw unavailable(e);
        }
    }
```

`LoanService.java`: constructor e `RedisService` jog koro, r `getLoan` bodlao
(import: `RedisKeys`, `RedisService`, `java.util.Optional`, `org.slf4j.Logger`, `org.slf4j.LoggerFactory`):
```java
    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final RedisService redisService;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository, RedisService redisService) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.redisService = redisService;
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoan(Long id) {
        String key = RedisKeys.loan(id);

        // 1) Age Redis e khuji
        Optional<LoanResponse> cached = redisService.get(key, LoanResponse.class);
        if (cached.isPresent()) {
            log.info("Loan {} from Redis", id);
            return cached.get();
        }

        // 2) Redis e na thakle PostgreSQL theke ani, tarpor Redis e rekhe dei
        LoanResponse loan = loanRepository.findById(id)
                .map(LoanResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan " + id + " not found"));
        redisService.save(key, loan, RedisKeys.LOAN_TTL);
        log.info("Loan {} from PostgreSQL, saved to Redis", id);
        return loan;
    }
```

`loan/LoanCacheEvictListener.java`:
```java
package com.example.demo.loan;

import com.example.demo.payment.log.EmiPaidEvent;
import com.example.demo.utils.redis.RedisKeys;
import com.example.demo.utils.redis.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// EMI pay hole loan er paidAmount bodlay, tai Redis er purono loan muche fele.
// Porer GET /loans/{id} abar PostgreSQL theke notun data ane.
@Component
public class LoanCacheEvictListener {

    private static final Logger log = LoggerFactory.getLogger(LoanCacheEvictListener.class);

    private final RedisService redisService;

    public LoanCacheEvictListener(RedisService redisService) {
        this.redisService = redisService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmiPaid(EmiPaidEvent event) {
        try {
            redisService.delete(RedisKeys.loan(event.loanId()));
        } catch (Exception e) {
            log.warn("Could not remove loan {} from Redis", event.loanId(), e);
        }
    }
}
```
</details>

> **Bonus vabna:** Redis bondho thakle ekhon `GET /loans/1` 503 dey. Cache bondho thakle-o loan dekhano uchit. `getLoan` e try/catch diye Redis fail hole sorasori PostgreSQL theke dite paro?

---

## Lesson 11: Spring Batch

### 📖 Bujhi
Ek lakh row er Excel ek request e process korle request timeout hoye jabe. Tai **background job**: request sathe sathe `202` dey, kaj pichone chole.

| Shobdo | Mane | User import e |
|---|---|---|
| **Job** | puro kaj | `userImportJob` |
| **Step** | job er ek dhap | `userImportStep` |
| **Chunk** | eto row ek sathe, ek transaction e | 1000 |
| **Reader** | ek row pore | [UserExcelReader](src/main/java/com/example/demo/worker/userimport/UserExcelReader.java) |
| **Processor** | check/bodlay | `userRowProcessor` (vul email → skip) |
| **Writer** | database e likhe | `userRowWriter` (1000 ta INSERT ek sathe) |
| **Listener** | job/step er age-pore kichu kore | [TempFileCleanupListener](src/main/java/com/example/demo/worker/TempFileCleanupListener.java) |
| **JobRepository** | job er hisab rakhe | PostgreSQL er `batch_...` table |

```
Reader ─► row 1 ─► Processor ─► ┐
Reader ─► row 2 ─► Processor ─► ├─ 1000 ta hole ─► Writer ─► COMMIT
  ...                           ┘
(file shesh porjonto abar)
```
Sob ek jaygay: [UserImportJobConfig.java](src/main/java/com/example/demo/worker/userimport/UserImportJobConfig.java)

### 🛠️ Nije kori
1. **Listener banao:** `worker/JobTimeLogger.java`. Job shuru hole `Job userImportJob started`, shesh hole `Job userImportJob finished: COMPLETED in 85 ms`. `UserImportJobConfig` e `.listener(new JobTimeLogger())` jog koro. Hint: `TempFileCleanupListener` er moto `JobExecutionListener` implement koro.
2. **Import koro:** Excel e 3 row: header `name | email`, ekta row te vul email (`b-not-email`). Swagger e `POST /users/import`, tarpor `GET /users/import/{executionId}`.
3. **Batch table dekho (pgAdmin):**
   ```sql
   SELECT step_name, status, read_count, write_count, commit_count,
          read_skip_count + process_skip_count + write_skip_count AS skip_count
   FROM batch_step_execution
   ORDER BY step_execution_id DESC;
   ```
4. **Experiment:** `CHUNK_SIZE` 1000 theke **1** kore abar import koro. `commit_count` bere jabe, karon ekhon prottek row alada commit. Tarpor 1000 e ferot dao.

### ✅ Check
- Console: `Job userImportJob started` → `Job userImportJob finished: COMPLETED in ... ms`
- SQL: `read_count 3, write_count 2, skip_count 1`

<details>
<summary>💡 Solution</summary>

`worker/JobTimeLogger.java`:
```java
package com.example.demo.worker;

import java.time.Duration;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;

// Job shuru r shesh e log likhe: kon job, ki status, koto somoy laglo
public class JobTimeLogger implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(JobTimeLogger.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Job {} started", jobExecution.getJobInstance().getJobName());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Duration took = Duration.between(jobExecution.getStartTime(), LocalDateTime.now());
        log.info("Job {} finished: {} in {} ms",
                jobExecution.getJobInstance().getJobName(), jobExecution.getStatus(), took.toMillis());
    }
}
```

`UserImportJobConfig.java` er `userImportJob` e (import: `com.example.demo.worker.JobTimeLogger`):
```java
                .listener(new TempFileCleanupListener()) // sesh hole temp file muche fele
                .listener(new JobTimeLogger())           // koto somoy laglo log kore
```
</details>

---

## Lesson 12: Test likha

### 📖 Bujhi
Notun code likhle purono kichu venge geche kina, protibar hate check kora kothin. **Test** eta automatic kore dey.

| Rokom | Ki load hoy | Speed | Example |
|---|---|---|---|
| **Unit test** | Spring chara, shudhu ekta class. Baki gula "nokol" (**mock**) | khub fast | `UserServiceTest` |
| **Web slice** (`@WebMvcTest`) | shudhu controller. DB lage na | fast | `HelloControllerTest` |
| **Full** (`@SpringBootTest`) | pura app, sob database lage | dhire | [DemoApplicationTests](src/test/java/com/example/demo/DemoApplicationTests.java) |

Mockito er 3 ta kaj:
- `mock(X.class)`: nokol object banay
- `when(...).thenReturn(...)`: "ei call hole eta ferot dio"
- `verify(...)`: "ei method call hoyechilo kina"

### 🛠️ Nije kori
1. `src/test/java/com/example/demo/` e niche er 2 ta file banao (type koro!).
2. Chalao:
   ```
   .\mvnw test "-Dtest=HelloControllerTest,UserServiceTest"
   ```
   Ba VS Code er bam pashe **Testing** (🧪) icon theke, ba test method er pashe ▶ click koro.
3. **Nije likho:** `UserServiceTest` e arekta test: `getUser(99L)` → 404. Hint: `when(userRepository.findById(99L)).thenReturn(Optional.empty());`
4. **Venge dekho:** `HelloController` e `"Hello, "` ke `"Hi, "` koro → test chalao → **FAIL**. Eta-i test er kaj! Tarpor thik koro.

`HelloControllerTest.java`:
```java
package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

// @WebMvcTest: shudhu HelloController load hoy. Database, Redis, Mongo kichui lage na.
@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void helloWithName() throws Exception {
        mockMvc.perform(get("/hello/Rahim"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Rahim!"));
    }

    @Test
    void greetInBangla() throws Exception {
        mockMvc.perform(get("/greet").param("name", "Rahim").param("lang", "bn"))
                .andExpect(status().isOk())
                .andExpect(content().string("Kemon acho, Rahim?"));
    }

    @Test
    void greetWithoutNameIs400() throws Exception {
        mockMvc.perform(get("/greet"))
                .andExpect(status().isBadRequest());
    }
}
```

`UserServiceTest.java`:
```java
package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.model.User;
import com.example.demo.user.UserRepository;
import com.example.demo.user.UserService;
import com.example.demo.user.dto.UserRequest;
import com.example.demo.user.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// Spring chara, shudhu Java: UserRepository er "nokol" (mock) diye UserService test
class UserServiceTest {

    UserRepository userRepository = mock(UserRepository.class);
    UserService userService = new UserService(userRepository);

    @Test
    void duplicateEmailGives409() {
        when(userRepository.existsByEmail("rahim@example.com")).thenReturn(true);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> userService.createUser(new UserRequest("Rahim", "rahim@example.com", null)));

        assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
        verify(userRepository, never()).save(any());   // save hoyni
    }

    @Test
    void newUserIsSaved() {
        when(userRepository.existsByEmail("karim@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> {
            User u = call.getArgument(0);
            u.setId(1L);                                  // database id dilo, emon vab kori
            return u;
        });

        UserResponse response = userService.createUser(new UserRequest("Karim", "karim@example.com", "01712345678"));

        assertEquals(1L, response.id());
        assertEquals("Karim", response.name());
        assertEquals("01712345678", response.phone());
    }
}
```

### ✅ Check
```
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
Nijer test jogar por `Tests run: 6`.

`Mockito is currently self-attaching...` warning ashle chinta koro na. Java er notun version er jonno ekta notice, test thik e chole.

<details>
<summary>💡 Solution (404 test)</summary>

`UserServiceTest` e (import: `java.util.Optional`):
```java
    @Test
    void missingUserGives404() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> userService.getUser(99L));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }
```
</details>

---

## Lesson 13: Docker e chalano

### 📖 Bujhi (chhoto kore)
| File | Kaj |
|---|---|
| [Dockerfile](Dockerfile) | app er image banar recipe: Maven diye jar → Java 27 JRE te chalano |
| [.dockerignore](.dockerignore) | ki image e jabe na (`.env` er password!) |
| [docker-compose.yml](docker-compose.yml) | ek command e chalano. App Docker e, database gulo tomar PC te (`host.docker.internal`) |

**Image** = class (template), **Container** = object (cholonto).

### 🛠️ Nije kori
1. VS Code er app **bondho** koro (port 8080).
2. Docker Desktop chalu ase kina dekho.
3. ```
   docker compose up --build -d
   ```
4. http://localhost:8080/hello/Docker → `Hello, Docker!`
5. Log dekho: `docker compose logs -f app` (ber hote `Ctrl+C`)
6. Swagger e ekta user banao. pgAdmin e dekho, user ta **tomar PC er database e** eseche.
7. **Experiment:** `greet` er message bodlao. Tarpor `--build` **chara** `docker compose up -d` dao → purono message-i ase! Keno? Image e purono jar. `--build` dile notun image hoy.
8. Shesh e: `docker compose down`

---

## Lesson 14: Erpor ki?

### 🏆 Challenge (solution nai, nije koro!)
1. **Search e pagination:** Lesson 4 er `GET /users/search?name=ra` ke page kore dao (`&page=0&size=20`). Hint: `GET /users` kivabe kora ase dekho. Repository te `Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable)`.
2. **User er sob loan:** `GET /users/{id}/loans`. Hint: `LoanRepository` e `findByUserId(Long userId)`.
3. **Loan er CRUD shesh koro:** user er CRUD dekho ([UserController.java](src/main/java/com/example/demo/user/UserController.java)). Oi moto `DELETE /loans/{id}`: kono payment thakle 409, na thakle `204 No Content`.
4. **Protidin sokal 9 tay:** je ACTIVE loan e ei mash e kono payment nai, tader log likho. Hint: `@EnableScheduling` + `@Scheduled(cron = "0 0 9 * * *")`.
5. **Sob loan er list:** `GET /loans?status=ACTIVE&page=0&size=20`. `status` na dile sob loan. `size` e `@Min`/`@Max` dao, `GET /users` er moto.

### 📚 Porer topic (ei order e)
| Topic | Keno |
|---|---|
| **Spring Security + JWT** | login, kon user ki korte parbe |
| **Flyway** | `ddl-auto=update` er bodole SQL file diye database change, real project e eta-i use hoy |
| **Profiles** (`application-dev.properties`) | dev/production er alada setting |
| **Actuator** | app er health, metrics (`/actuator/health`) |
| **`@Cacheable`** | Lesson 10 er cache, annotation diye |
| **spring-boot-devtools** | code save korlei app auto restart |

Valo jayga: https://spring.io/guides r https://www.baeldung.com/spring-boot

---

## Appendix A: Error dekhle ki korbo

**Niyom:** console e **sobcheye nicher `Caused by:`** line poro. Asol karon okhane.

| Error | Karon | Ki korbo |
|---|---|---|
| `Port 8080 was already in use` | arekta app (Docker / arekta VS Code run) cholche | `docker compose down`, ba `netstat -ano \| findstr :8080` → `taskkill /PID <pid> /F` |
| `password authentication failed for user "mamun"` | `.env` e `DB_PASSWORD` vul | `.env` check koro |
| `Could not resolve placeholder 'DB_PASSWORD'` | `.env` file nai | project folder e `.env` banao |
| `required a bean of type '...' that could not be found` | class e `@Service`/`@Component` nai, ba `com.example.demo` er baire | annotation r package check koro |
| `415 Unsupported Media Type` | JSON pathaccho kintu Content-Type nai | Postman: Body → **raw** → **JSON** |
| `400` + `JSON parse error` | JSON e comma/quote vul | JSON check koro |
| `404 No static resource ...` | URL vul | Swagger e sothik URL dekho |
| `405 Method Not Allowed` | GET er jaygay POST (ba ulta) | method check koro |
| `500 Internal Server Error` | code e bug | console er stack trace + debugger (Lesson 2) |
| Redis/Mongo warning, kintu app chole | Memurai ba MongoDB service bondho | Windows **Services** e chalu koro |

---

## Appendix B: Annotation cheat sheet

| Annotation | Kothay | Kaj |
|---|---|---|
| `@SpringBootApplication` | main class | app shuru, auto-config, component scan |
| `@RestController` | class | ei class API, return = JSON/text |
| `@RequestMapping("/users")` | class | sob method er URL er shuru |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | method | kon HTTP method + URL |
| `@PathVariable` | parameter | `/users/{id}` theke |
| `@RequestParam` | parameter | `?name=...` theke |
| `@RequestBody` | parameter | JSON body theke object |
| `@Valid` | parameter | validation chalao |
| `@Service` | class | business logic er class (bean) |
| `@Component` | class | sadharon bean (listener ityadi) |
| `@Configuration` + `@Bean` | class + method | nije bean banano |
| `@Entity`, `@Table`, `@Id`, `@Column` | entity | database table |
| `@ManyToOne`, `@JoinColumn` | field | onno table er sathe jog |
| `@Document` | class | MongoDB document |
| `@Transactional` | method | hoy sob, noy kichui na |
| `@TransactionalEventListener` | method | commit er por event shuno |
| `@RestControllerAdvice`, `@ExceptionHandler` | class, method | ek jaygay error dhora |
| `@Test` | method | test |
| `@WebMvcTest`, `@SpringBootTest` | test class | test e koto tuku load hobe |

---

**Shubho kamona! 🚀** Atke gele, ba kono lesson bujhte na parle jiggesh koro.
