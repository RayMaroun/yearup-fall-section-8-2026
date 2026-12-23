# Week 11 Guided Project: Plant Shop API, Locked and Tested

This is a self-study project. It starts where the Week 10 guided project ended: the Plant Shop API with full create, read, update and delete on MySQL, search and validation. You lock it with the security sample from class, document it with Swagger, and then write tests for each of its three layers. It uses everything from Modules 6 and 7: register, log in and carry a token, the three access levels with `@PreAuthorize` (`permitAll()`, `isAuthenticated()`, `hasRole('ROLE_ADMIN')`), 401 against 403, what is inside a JWT, Swagger with the Authorize button, a unit test of the service with Mockito (`@Mock`, `when`, `verify`), a controller test with `@WebMvcTest` and `MockMvc`, and a repository test with `@DataJpaTest` on a test database.

You need the finished `plant-shop` project from the Week 10 guided project, with its `plantshop` database. If you did not finish it, do that first: this project does not repeat it.

When this project is finished, the API has three levels of access:

| Who | May do | Otherwise |
|---|---|---|
| Anyone, no token | `GET /plants`, `GET /plants/{id}`, `POST /register`, `POST /login` | |
| A user who logged in | everything above, plus `POST /plants` and `PUT /plants/{id}` | 401 without a token |
| An admin | everything above, plus `DELETE /plants/{id}` | 403 for a user who is not an admin |

Type every line yourself, restart the API after every change, and send the request in the step. Compare the answer with the expected one. If it does not match, compare your code with the step line by line before you move on. The test steps run the tests instead of the API.

A word on commit messages. Every commit message has the shape `type: what changed`, where the type is one of `feat` (new behavior), `fix`, `docs`, `refactor` (same behavior, cleaner code), `chore` (setup, no code change) or `test`. The message at the end of every step already has that shape. Copy it exactly.

## Step 1 - Start plant-shop-2 from plant-shop

### Type this

Close the `plant-shop` project in IntelliJ (File, Close Project). In Finder, go to Desktop > pluralsight > java-development > guided-projects. Click the `plant-shop` folder, press Cmd+C and then Cmd+V: Finder makes a copy named `plant-shop copy`. Rename the copy `plant-shop-2`.

The copy also holds the Git history of `plant-shop`, in a hidden folder named `.git`. This project gets its own history, so delete it: open `plant-shop-2`, press Cmd+Shift+. (the period key) to show hidden files, drag the `.git` folder to the Trash, then press Cmd+Shift+. again to hide them.

In IntelliJ, choose File, Open, and open the `plant-shop-2` folder. In `pom.xml`, change the name, and leave the artifactId as it is:

```xml
	<name>plant-shop-2</name>
```

Then VCS menu, Create Git Repository, and pick the `plant-shop-2` folder. Then VCS menu, Share Project on GitHub, with the repository name `plant-shop-2`. When IntelliJ asks for the first commit message, use the one at the end of this step.

### What is happening

- One project per guided project. `plant-shop` stays on GitHub exactly as you finished it, and `plant-shop-2` starts from a copy.
- Without deleting `.git`, IntelliJ would see the copy as the old repository, and your commits would mix the two projects.
- `<name>` is the project's name. The `artifactId` stays `plant-shop`: it names what is built, and it does not change from one version to the next.
- The copy uses the same `plantshop` database, with the plants you created in Week 10.

### Run it

Run the API and send this request from your Insomnia collection:

```text
GET http://localhost:8080/plants/3
```

`200 OK` and the Echeveria, as in Week 10:

```json
{
  "plantId": 3,
  "name": "Echeveria",
  "category": "Succulent",
  "price": 7.25,
  "stock": 30,
  "petSafe": true
}
```

Commit and push: "chore: start plant-shop-2 from plant-shop"

## Step 2 - Turn security on

### Type this

In `pom.xml`, add a line inside `<properties>`, under the Java version:

```xml
		<jjwt.version>0.11.1</jjwt.version>
```

Inside `<dependencies>`, add these four dependencies under `mysql-connector-j`. First Spring Security:

```xml
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>
```

then the three pieces of the token library, right under it:

```xml
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-api</artifactId>
			<version>${jjwt.version}</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-impl</artifactId>
			<version>${jjwt.version}</version>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-jackson</artifactId>
			<version>${jjwt.version}</version>
			<scope>runtime</scope>
		</dependency>
```

Load the Maven changes. Then add these lines at the bottom of `application.properties`. The `jwt.secret` line is very long: copy it from the `application.properties` of the `sneaker-drops-secure` project you received in class, rather than typing it.

```properties

# The key that signs every token, and how long a token stays valid (30 hours)
jwt.secret=q8iMBSth1xu3cC+YWZPd/4XyelVYi2Bo3qr4dC1ugJL+bShsS6NTviJMdgC3rwIE7pRmxQIFzWpQW1Yb5XGWcZ1vpxs5afVogHNDZhyi5gOj8FsdRZnNLJz7P3PjGMi8whO0l9vnHRAKv5ZSoBQ7bw9KNUw7yoFGXuoGUEa9HsUyM56MKx6xVpxdFFeLkoHF3BU4hSkD7VDghZs2BzmOa1YcyN76qGY6nH5zjD1Gwea1NpxXTS6VvYF1qEchz2hGdZHNHE9T0QpBzeGsDJssYJ2zi9PZwjfZECyYyFiZC5jwDyD2oLkI6C95db8bf2KzI/g8FcBGNT2XG6HswnPtGeUfMqekk3xjJMK3iHfR6Q7y1I7D8ivjqP0oUDycT6f9rx3N6RbDfKTG9krAxzcCX9+gqR6GJO+x3moX82aZyW5WfgXek2uKGJJjP2pMnyoI6C/Uj8RAd3jAbhptx5/hQ91fxJiybG9RvfhPQEXyEYOMsI+Ve4rVd0JGneiD9azN2GzStQey9g7uGm04bE1Y+GgC/mSxIi5PIMhSPd+rBb7Sx3JJk1f7nH68iK+iXjtRGLFm0avq+2RiV4aw1nvQksh0aiMjDSZXqWpeN7o1oHe+FK1EeS4B2k3t+k6NU06QDmlGh6W1SjU2sJx0X+hxXU/IpDVgN5N0xfG9m3sQjFOLUQHbzqYceCstwIq3tsWZ+xhH/D51k36mR+sQ3xk8Jw3tj6Gd4w9jhIwAWY5/wf2T2VNrmYdR08H0BdMv8uR+lfmfbz+/vT+EAAAA==
jwt.token-timeout-seconds=108000
```

### What is happening

- `spring-boot-starter-security` is Spring Security. The moment it is in the project, it locks every address of the API. You will open them again, one level at a time.
- The three `jjwt` pieces create and read JWTs, the tokens the API hands out at login.
- `jwt.secret` is the key that signs every token. Only the API knows it, so only the API can make a token that it will accept.
- `jwt.token-timeout-seconds=108000` is 30 hours. After that, a token is refused and the user logs in again.
- The properties do nothing yet: the classes that read them arrive in the next step.

### Run it

Run the API. The console shows a line like this, with another password:

```text
Using generated security password: dc3c8863-5c51-4067-9f5f-8aaacb55dee7
```

Send `GET http://localhost:8080/plants/3` again. The answer is `401 Unauthorized`: without any setup, Spring Security refuses every request that does not log in. In the browser, the same address opens a login window. Close it.

Commit and push: "chore: add the security dependencies"

## Step 3 - The security sample

### Type this

Open the folder of the `sneaker-drops-secure` project from class in Finder, and go down to `src/main/java/com/pluralsight/sneakerdrops`. In a second Finder window, open `plant-shop-2` and go down to `src/main/java/com/pluralsight/plantshop`. Copy these folders and files from the first window into the same folders of the second (hold Option while you drag, so Finder copies instead of moving):

| Copy | Into the folder | What it is for |
|---|---|---|
| the whole `security` folder, with `jwt` inside | `plantshop` itself | the rules, the filter that reads the token on every request, the token maker |
| the whole `authentication` folder from `models` | `models` | the bodies of login and register, and the login answer |
| `User.java` | `models` | a user: username, hashed password, role |
| `UserRepository.java` | `repository` | the users table |
| `UserService.java` | `service` | finding users, and saving a new user with a hashed password |
| `AuthenticationController.java` | `controllers` | `POST /register` and `POST /login` |

That is 16 files: 8 in `security` (2 of them in `jwt`), 4 in `authentication`, and the 4 single files.

Then make every file use your package. Choose Edit, Find, Replace in Files. In the first box type `com.pluralsight.sneakerdrops`, in the second `com.pluralsight.plantshop`, and click Replace All. Build the project with Build, Build Project: there must be no red file in the Project panel.

### What is happening

- You do not write a security layer. You add the sample from class, unchanged except for the package.
- `User` is an entity like `Plant`. With `ddl-auto=update`, Hibernate creates the `users` table at the next start.
- A password is never stored. `UserService` stores a hash: a scrambled version that cannot be turned back into the password. At login, the password is hashed again and the two hashes are compared.
- `WebSecurityConfig` ends with `.anyRequest().permitAll()`: every address is open again. The decision moves to each method, with `@PreAuthorize`, in the next steps.
- `JWTFilter` runs before every request. When the request has an `Authorization: Bearer ...` header with a valid token, the filter tells Spring who the user is.

### Run it

Run the API. The console shows the new table: `Hibernate: create table users (...)`. `GET http://localhost:8080/plants/3` answers `200 OK` again.

Now register a user. Send this, and save it in the collection as `register`:

```text
POST http://localhost:8080/register
```

```json
{
  "username": "nadia",
  "password": "plants123",
  "confirmPassword": "plants123",
  "role": "USER"
}
```

`201 Created`:

```json
{
  "id": 1,
  "username": "nadia",
  "authorities": [
    {
      "name": "ROLE_USER"
    }
  ]
}
```

Then log in, and save it as `login`:

```text
POST http://localhost:8080/login
```

```json
{
  "username": "nadia",
  "password": "plants123"
}
```

`200 OK`. The body holds a `token`, a long text in three parts separated by dots, and the user:

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJuYWRpYSIsImF1dGgiOiJST0xFX1VTRVIsRkFDVE9SX1BBU1NXT1JEIiwiZXhwIjoxNzk3MTQzNjA2fQ.ettujOY0PkItRupDbwLGpywaHLKKKxza2ebcGfu4GDRBu9KZqx1CED5_faAI10FMK_REHZjdor39ZHl5yY99jg",
  "user": {
    "id": 1,
    "username": "nadia",
    "authorities": [
      {
        "name": "ROLE_USER"
      }
    ]
  }
}
```

Your token is different. Copy it, open jwt.io in the browser and paste it in the Encoded box. The middle part, the payload, shows your username and your role:

```json
{
  "sub": "nadia",
  "auth": "ROLE_USER,FACTOR_PASSWORD",
  "exp": 1797143606
}
```

`sub` is the username, `auth` the roles (`FACTOR_PASSWORD` is added by Spring Security to say this login used a password), and `exp` the moment the token expires. Anyone can read a payload: a token is signed, not hidden. Never put a password in one.

Log in with a wrong password: `401 Unauthorized`, with `"message": "Invalid username or password."`.

Commit and push: "feat: add the security sample"

## Step 4 - Reading is public

### Type this

In `PlantController`, add `@PreAuthorize("permitAll()")` under the `@GetMapping` of both reading methods, and import `PreAuthorize`:

```java
    // GET /plants, GET /plants?category=Fern, GET /plants?minPrice=10&maxPrice=20&petSafe=true
    @GetMapping
    @PreAuthorize("permitAll()")
```

```java
    // GET /plants/3
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
```

### What is happening

- `@PreAuthorize` is checked before the method runs. If the phrase in quotes is false, the method never runs.
- `permitAll()` is always true: anyone may call the method, with or without a token.
- It changes no answer today, because `WebSecurityConfig` lets everything through. It writes the decision down where the next reader looks: on the method.
- `AuthenticationController` has `@PreAuthorize("permitAll()")` on the whole class. Register and login must be open, or nobody could ever get a token.

### Run it

`GET http://localhost:8080/plants/3` answers `200 OK` with the Echeveria, with no token.

Commit and push: "feat: keep the reads public"

## Step 5 - Changes need a login

### Type this

In `PlantController`, add `@PreAuthorize("isAuthenticated()")` under `@PostMapping` and under `@PutMapping`:

```java
    // POST /plants with a plant in the body
    @PostMapping
    @PreAuthorize("isAuthenticated()")
```

```java
    // PUT /plants/3 with the new values of every field in the body
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
```

### What is happening

- Authentication answers "who are you?". `isAuthenticated()` is true when the request carries a valid token, whoever the user is.
- With no token, or a token the API refuses, the answer is 401 Unauthorized: "I do not know who you are".
- The token travels in a header of every request: `Authorization: Bearer ` followed by the token. HTTP has no memory, so the API checks it every single time.
- Insomnia writes that header for you when you choose Bearer Token in the Auth tab.

### Run it

Send this without a token:

```text
POST http://localhost:8080/plants
```

```json
{
  "name": "Rubber Plant",
  "category": "Tropical",
  "price": 27.00,
  "stock": 7,
  "petSafe": false
}
```

`401 Unauthorized`:

```json
{
  "timestamp": "2026-12-12T00:34:03.023Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Full authentication is required to access this resource",
  "path": "/plants"
}
```

Now open the Auth tab of the request, choose Bearer Token, and paste the token from your login into the Token box. Send the same POST again. `201 Created`:

```json
{
  "plantId": 11,
  "name": "Rubber Plant",
  "category": "Tropical",
  "price": 27.00,
  "stock": 7,
  "petSafe": false
}
```

With the token, `PUT http://localhost:8080/plants/11` with `"price": 25.00` answers `200 OK` with the new price.

Last, break the token on purpose. In the Token box, change one letter in the middle part, between the two dots, and send the POST again. `401 Unauthorized`: the signature no longer matches the payload, so `JWTFilter` ignores the token, and the console shows `Token Invalid.`. Put your real token back.

Commit and push: "feat: require a login to create and change plants"

## Step 6 - Deleting needs an admin

### Type this

In `PlantController`, add this under `@DeleteMapping`:

```java
    // DELETE /plants/3
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
```

### What is happening

- Authorization answers "what may you do?". `hasRole('ROLE_ADMIN')` is true only when the user has the role `ROLE_ADMIN`.
- The roles come from the `role` column of `users`, are written into the token at login, and are read back from the token on every request.
- The API knows who you are, but you are not allowed: that is 403 Forbidden. 401 and 403 are two different gates: the first asks for a name, the second checks the role.
- `ROLE_` is a prefix Spring Security puts in front of every role. The column holds `USER` or `ADMIN`; the token holds `ROLE_USER` or `ROLE_ADMIN`.

### Run it

With Nadia's token in the Auth tab:

```text
DELETE http://localhost:8080/plants/11
```

`403 Forbidden`:

```json
{
  "timestamp": "2026-12-12T00:34:03.127Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/plants/11"
}
```

Make Nadia an admin. In Workbench, run:

```sql
USE plantshop;
UPDATE users SET role = 'ADMIN' WHERE user_id = 1;
```

Send the DELETE again with the same token: still `403 Forbidden`. The token still says `ROLE_USER`: it was made before the change. Log in again, copy the new token, and paste it in the Auth tab. jwt.io now shows `"auth": "ROLE_ADMIN,FACTOR_PASSWORD"`. Send the DELETE once more: `204 No Content`. The Rubber Plant is gone, and a second DELETE answers `404 Not Found`.

Commit and push: "feat: only an admin can delete a plant"

## Step 7 - Swagger and the Authorize button

### Type this

In `pom.xml`, add this dependency above `spring-boot-starter-webmvc-test`, and load the Maven changes:

```xml
		<dependency>
			<groupId>org.springdoc</groupId>
			<artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
			<version>3.2.1</version>
		</dependency>

```

In `PlantShopApplication`, add these three lines between `@SpringBootApplication` and the class:

```java
// Swagger: an Authorize button that takes a token, sent on every request as "Bearer <token>"
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(info = @Info(title = "Plant Shop API", version = "1.0"), security = @SecurityRequirement(name = "bearerAuth"))
```

Add the imports. They all come from `io.swagger.v3.oas.annotations`:

```java
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
```

### What is happening

- API documentation tells the people who use your API what it offers: every address, every method, what to send and what comes back.
- OpenAPI is the standard way to write that documentation, as JSON. springdoc writes it for you by reading your controllers, at `/v3/api-docs`. Swagger is the web page that shows it, at `/swagger-ui.html`, and lets you send each request from the page.
- `@SecurityScheme` tells Swagger how your API wants a token: in the `Authorization` header, as `Bearer` followed by a JWT. It gets the name `bearerAuth`, and it is what puts the Authorize button on the page.
- `@OpenAPIDefinition` gives the page its title, and says that every request may carry the `bearerAuth` token. These annotations change only the documentation: the access rules are still the `@PreAuthorize` lines of the controller.
- `WebSecurityConfig` already lets the Swagger addresses through without a token.

### Run it

Run the API and open `http://localhost:8080/swagger-ui.html` in the browser. The title is Plant Shop API, and the page lists two groups. `plant-controller` holds `GET /plants`, `POST /plants`, `GET /plants/{id}`, `PUT /plants/{id}` and `DELETE /plants/{id}`; `authentication-controller` holds `POST /register` and `POST /login`.

Open `GET /plants/{id}`, click Try it out, type 3 in the id box and click Execute. The Responses part shows code `200` and the Echeveria. Swagger sent a real request to your API, as Insomnia does.

Now the Authorize button with a lock, at the top right. In Insomnia, log in as Nadia and copy the token. On the Swagger page, click Authorize, paste the token in the Value box (the token alone, without the word Bearer), click Authorize, then Close. Open `DELETE /plants/{id}`, click Try it out, type 10 and click Execute. Code `204`: the Spider Plant is deleted, from Swagger, as an admin. Without the Authorize step, the same Execute answers `401`.

Commit and push: "feat: add the Swagger page with the Authorize button"

## Step 8 - A first test of the service

### Type this

Every check so far was done by hand. Tests do it for you, after every change. In the Project panel, open `src/test/java`, right-click the `com.pluralsight.plantshop` package inside it, choose New, Java Class, and type `service.PlantServiceTest`. Make the file look like this:

```java
package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.repository.PlantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
```

and under the imports, the class with its first test:

```java
// Tests PlantService on its own: the repository is a stand-in, no database is used.
@ExtendWith(MockitoExtension.class)
class PlantServiceTest {
    @Mock
    private PlantRepository plantRepository;

    @Test
    public void getById_PlantExists_ReturnsThePlant() {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantRepository.findById(1)).thenReturn(Optional.of(fern));
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(1);

        // Assert
        assertEquals("Boston Fern", actual.getName());
    }
}
```

### What is happening

- This is a unit test: it checks one method of one class, alone. The shape is the one from week 5: Arrange, Act, Assert, and a name in three parts, method, state, expected result.
- The service needs a repository, and a real one needs MySQL. A mock is a stand-in: an object that has every method of `PlantRepository`, and answers only what you tell it to. Mockito makes it, from `@Mock`.
- `when(plantRepository.findById(1)).thenReturn(Optional.of(fern))` tells the mock what to answer. The test decides what is in the "database".
- `new PlantService(plantRepository)` hands the mock to the service through its constructor. This is what constructor injection was for: Spring hands over the real repository, the test hands over the stand-in.
- `@ExtendWith(MockitoExtension.class)` lets Mockito fill the `@Mock` field before each test. No Spring starts, so the test runs in a fraction of a second.

### Run it

Click the green arrow next to `class PlantServiceTest` and choose Run. The Run panel shows a green check next to `PlantServiceTest` and next to `getById_PlantExists_ReturnsThePlant`, and at the top:

```text
Tests passed: 1 of 1 test
```

Commit and push: "test: getById returns the plant the repository gives"

## Step 9 - An id that does not exist

### Type this

In `PlantServiceTest`, add this test under the first one, and import `assertNull` the same way as `assertEquals`:

```java

    @Test
    public void getById_UnknownId_ReturnsNull() {
        // Arrange
        when(plantRepository.findById(99)).thenReturn(Optional.empty());
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(99);

        // Assert
        assertNull(actual);
    }
```

```java
import static org.junit.jupiter.api.Assertions.assertNull;
```

### What is happening

- `Optional.empty()` is the empty box: what `findById` returns when there is no row.
- The service must open the empty box with `orElse(null)` and answer `null`. That `null` is what the controller turns into a 404.
- `assertNull(actual)` passes when `actual` is `null`, and fails otherwise.
- Each test starts clean. The mock of this test knows nothing about the fern of the first test.

### Run it

Run the class again:

```text
Tests passed: 2 of 2 tests
```

Commit and push: "test: getById returns null for an unknown id"

## Step 10 - A duplicate is refused and nothing is saved

### Type this

In `PlantServiceTest`, add this test under the second one:

```java

    @Test
    public void create_NameAlreadyExists_ReturnsNullAndSavesNothing() {
        // Arrange
        Plant fern = new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 3, true);
        when(plantRepository.existsByName("Boston Fern")).thenReturn(true);
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.create(fern);

        // Assert
        assertNull(actual);
        verify(plantRepository, never()).save(any());
    }
```

Import the three new methods:

```java
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
```

### What is happening

- The mock answers `true` to `existsByName("Boston Fern")`: the shop already has that plant.
- The result alone is not enough. The test must also prove that nothing reached the table.
- `verify` checks what the service did with the mock. `verify(plantRepository, never()).save(any())` means: `save` was never called, with any plant at all.
- A mock remembers every call made to it. That is how `verify` can look back after the Act part.

### Run it

```text
Tests passed: 3 of 3 tests
```

Now break the service on purpose. In `PlantService.create`, put `//` in front of the three lines of the `existsByName` check, and run the test class again. Two tests pass and `create_NameAlreadyExists_ReturnsNullAndSavesNothing` fails. The panel names the problem:

```text
org.mockito.exceptions.verification.NeverWantedButInvoked:
plantRepository.save(<any>);
Never wanted here:
-> at com.pluralsight.plantshop.service.PlantServiceTest.create_NameAlreadyExists_ReturnsNullAndSavesNothing(PlantServiceTest.java:65)
But invoked here:
-> at com.pluralsight.plantshop.service.PlantService.create(PlantService.java:53) with arguments: [com.pluralsight.plantshop.models.Plant@51b35e4e]
```

The line numbers and the `@51b35e4e` at the end are different on your computer.

The test caught a bug that Insomnia would only show if someone thought of sending a duplicate. Remove the three `//` and run the class: 3 of 3 pass again.

Commit and push: "test: create refuses a duplicate name and saves nothing"

## Step 11 - A controller test

### Type this

Right-click the `com.pluralsight.plantshop` package in `src/test/java`, choose New, Java Class, and type `controllers.PlantControllerTest`. Make the file look like this:

```java
package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.service.PlantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
```

and under the imports:

```java
// Tests PlantController: requests are sent without starting the server.
@WebMvcTest(PlantController.class)
class PlantControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlantService plantService;

    @Test
    public void getById_PlantExists_Returns200AndThePlant() throws Exception {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantService.getById(1)).thenReturn(fern);

        // Act and Assert
        mockMvc.perform(get("/plants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Boston Fern"));
    }
}
```

### What is happening

- `@WebMvcTest(PlantController.class)` starts a small part of Spring: only what is needed to send requests to `PlantController`. No server, no database, and none of the security classes.
- `MockMvc` sends a request straight to the controller, and lets you check the answer: `perform(get("/plants/1"))` is the `GET http://localhost:8080/plants/1` of Insomnia.
- `@MockitoBean` is `@Mock` inside Spring: Spring hands this stand-in to the controller's constructor instead of the real `PlantService`.
- `status().isOk()` checks the 200. `jsonPath("$.name")` reads the `name` key of the JSON answer: `$` is the whole body.
- The Act and the Assert are one chain here: `perform` sends the request, each `andExpect` checks one thing about the answer.

### Run it

Click the green arrow next to `class PlantControllerTest` and choose Run. The console shows the Spring banner (the test starts a small Spring), then:

```text
Tests passed: 1 of 1 test
```

Commit and push: "test: GET /plants/1 answers 200 with the plant"

## Step 12 - The 404 in a controller test

### Type this

In `PlantControllerTest`, add this test under the first one:

```java

    @Test
    public void getById_UnknownId_Returns404() throws Exception {
        // Arrange
        when(plantService.getById(99)).thenReturn(null);

        // Act and Assert
        mockMvc.perform(get("/plants/99"))
                .andExpect(status().isNotFound());
    }
```

### What is happening

- The stand-in service answers `null`, as the real one does for an id that is not in the table.
- The test checks the controller's part of the job: turning that `null` into a 404.
- The service test of Step 9 and this test meet in the middle: the service answers `null`, the controller answers 404. Each layer is tested for its own job.
- `isNotFound()` is the 404. There is a name for every common status: `isCreated()`, `isNoContent()`, `isBadRequest()`.

### Run it

```text
Tests passed: 2 of 2 tests
```

Commit and push: "test: GET /plants/99 answers 404"

## Step 13 - A repository test on a test database

### Type this

In `pom.xml`, add these two dependencies under `spring-boot-starter-webmvc-test`, and load the Maven changes:

```xml
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>com.h2database</groupId>
			<artifactId>h2</artifactId>
			<scope>test</scope>
		</dependency>
```

Right-click the `com.pluralsight.plantshop` package in `src/test/java`, choose New, Java Class, and type `repository.PlantRepositoryTest`. Make the file look like this:

```java
package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
```

and under the imports:

```java
// Tests PlantRepository against a test database that lives only while the test runs.
@DataJpaTest
class PlantRepositoryTest {
    @Autowired
    private PlantRepository plantRepository;

    @Test
    public void findByCategory_TwoFernsAndOneSucculent_ReturnsTheTwoFerns() {
        // Arrange
        plantRepository.save(new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true));
        plantRepository.save(new Plant(0, "Maidenhair Fern", "Fern", new BigDecimal("15.00"), 0, true));
        plantRepository.save(new Plant(0, "Echeveria", "Succulent", new BigDecimal("7.25"), 30, true));

        // Act
        List<Plant> actual = plantRepository.findByCategory("Fern");

        // Assert
        assertEquals(2, actual.size());
    }
}
```

### What is happening

- A repository test needs a real database, because the SQL is what it tests. It must not be your MySQL: a test must never change real data.
- H2 is a small database that lives in memory. `@DataJpaTest` starts it in place of MySQL, lets Hibernate create the tables from your entities, and throws it all away after the test. That is a test database.
- `@DataJpaTest` also starts only the repository part of Spring. `@Autowired` on the field asks Spring for the real `PlantRepository`, the one it wrote from your interface.
- The Arrange part fills the empty test database with three plants. The test then checks that the finder of Week 10 keeps only the two ferns.
- Worth testing: your finder methods and anything you wrote. Not worth testing: `findAll` and `save`, which Spring wrote and tested long before you.

### Run it

Click the green arrow next to `class PlantRepositoryTest` and choose Run. The console shows `Starting embedded database: url='jdbc:h2:mem:...'` and Hibernate creating the tables in it, then:

```text
Tests passed: 1 of 1 test
```

Now run every test at once: right-click the `java` folder under `src/test` and choose Run 'All Tests'. MySQL must be running, because the `PlantShopApplicationTests` class that Spring Initializr wrote starts the whole API. The Run panel lists the four test classes, and at the top:

```text
Tests passed: 7 of 7 tests
```

Commit and push: "test: findByCategory returns only that category"

## Check your history

Open the repository on GitHub and look at its commit list. It should show 13 commits, one per step, with the messages from this guide, newest first. `chore` for the copy and the dependencies, `feat` for the security and Swagger steps, and `test` for the six test steps. Open any commit to see exactly what that step changed.

## What you built

- A copy of the Week 10 API in its own repository: Step 1.
- Spring Security, with every address locked by default: Step 2.
- The security sample: users with hashed passwords, register, login and a token: Step 3.
- The three levels of access with `@PreAuthorize`, and 401 against 403 proven in Insomnia: Steps 4 to 6.
- Swagger, and the Authorize button for the secured endpoints: Step 7.
- Unit tests of the service with a mock repository, `when` and `verify`: Steps 8 to 10.
- Controller tests with `@WebMvcTest` and `MockMvc`: Steps 11 and 12.
- A repository test with `@DataJpaTest` on an H2 test database, and the whole suite in one run: Step 13.

## Challenges

Optional. Do each one in a new project (copy the code in), so this repository stays as it is.

1. `GET /profile` answers the user who is logged in, and `401 Unauthorized` without a token. Add a `Principal principal` parameter to the method: `principal.getName()` is the username in the token. (`@PreAuthorize("isAuthenticated()")`, `UserService.getByUserName`)
2. A controller test: `POST /plants` with a blank name answers `400 Bad Request`. (`post("/plants")`, `.contentType("application/json")`, `.content(...)` with the JSON as a String)
3. A service test for `update` with an unknown id: it answers `null` and `save` is never called.
4. A repository test for `existsByName`: `true` for a name you saved in the Arrange part, `false` for another one.
5. Register a second user, `leo`, with the role `USER`. Log in as Leo and prove each level once more: `GET` answers 200, `POST` 201, `DELETE` 403.

## Pages that help

- [The Given Code](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/08-the-given-code.html): what the security sample does for you, and the one part you write, as in Step 3.
- [The Token Flow](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/03-the-token-flow.html): register, log in once, carry the token on every request, as in Steps 3 and 5.
- [Register and Log In](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/09-register-and-log-in.html): the two requests and the token that comes back, as in Step 3.
- [One Rule per Endpoint](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/10-one-rule-per-endpoint.html): `permitAll`, `isAuthenticated` and `hasRole` above each method, as in Steps 4 to 6.
- [Two Gates](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/05-two-gates.html): the first gate answers 401, the second 403, as in Steps 5 and 6.
- [Inside a Token](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/07-inside-a-token.html): the three parts of a token, a changed letter, and why the old token still says user, as in Steps 3, 5 and 6.
- [Log In Again](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/11-log-in-again.html): a new role needs a new token, as in Step 6.
- [The Swagger Page](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/14-the-swagger-page.html): every endpoint on one page, sent from the browser, as in Step 7.
- [The Authorize Button](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/15-the-authorize-button.html): giving the page a token before a locked request, as in Step 7.
- [Arrange, Act, Assert](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/18-arrange-act-assert.html): the three parts of every test, as in Step 8.
- [A Stand-In](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/21-a-stand-in.html): a mock repository that answers what the test tells it, as in Step 8.
- [When ..., Then Return](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/23-when-then-return.html): telling the stand-in what to answer, as in Steps 8 and 9.
- [The Service on the Test Bench](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/20-the-service-on-the-test-bench.html): a stand-in repository for found, not found and a refused duplicate, as in Steps 8 to 10.
- [Ask It Afterwards: verify](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/24-verify.html): checking that `save` was never called, as in Step 10.
- [A Request Without a Server](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/27-a-request-without-a-server.html): `@WebMvcTest` and MockMvc, the status and the JSON, as in Steps 11 and 12.
- [A Database Just for the Test](https://raymaroun.github.io/yearup-java-fall2026/week-11/visuals/28-a-database-just-for-the-test.html): a repository test on a database that lives only while the test runs, as in Step 13.

## Final files

These are the files you wrote or changed after Step 13. The files you copied in Step 3 are not repeated here: they are the sample from class, with your package name. Compare yours with these line by line and fix any difference.

`src/main/java/com/pluralsight/plantshop/PlantShopApplication.java`

```java
package com.pluralsight.plantshop;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the Plant Shop API.
// Spring looks for our classes in this package and below, nowhere else.
@SpringBootApplication
// Swagger: an Authorize button that takes a token, sent on every request as "Bearer <token>"
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@OpenAPIDefinition(info = @Info(title = "Plant Shop API", version = "1.0"), security = @SecurityRequirement(name = "bearerAuth"))
public class PlantShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlantShopApplication.class, args);
	}

}
```

`src/main/java/com/pluralsight/plantshop/controllers/PlantController.java`

```java
package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

// Receives every request for /plants and decides the answer.
@RestController
@CrossOrigin
@RequestMapping("/plants")
public class PlantController {
    private final PlantService plantService;

    // Spring creates the PlantService and hands it over here
    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    // GET /plants, GET /plants?category=Fern, GET /plants?minPrice=10&maxPrice=20&petSafe=true
    @GetMapping
    @PreAuthorize("permitAll()")
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              @RequestParam(required = false) Boolean petSafe) {
        return plantService.search(category, minPrice, maxPrice, petSafe);
    }

    // GET /plants/3
    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public Plant getById(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return plant;
    }

    // POST /plants with a plant in the body
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
        Plant saved = plantService.create(plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A plant named " + plant.getName() + " already exists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /plants/3 with the new values of every field in the body
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Plant update(@PathVariable int id, @Valid @RequestBody Plant plant) {
        Plant saved = plantService.update(id, plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return saved;
    }

    // DELETE /plants/3
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        plantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

`src/test/java/com/pluralsight/plantshop/service/PlantServiceTest.java`

```java
package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.repository.PlantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Tests PlantService on its own: the repository is a stand-in, no database is used.
@ExtendWith(MockitoExtension.class)
class PlantServiceTest {
    @Mock
    private PlantRepository plantRepository;

    @Test
    public void getById_PlantExists_ReturnsThePlant() {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantRepository.findById(1)).thenReturn(Optional.of(fern));
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(1);

        // Assert
        assertEquals("Boston Fern", actual.getName());
    }

    @Test
    public void getById_UnknownId_ReturnsNull() {
        // Arrange
        when(plantRepository.findById(99)).thenReturn(Optional.empty());
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.getById(99);

        // Assert
        assertNull(actual);
    }

    @Test
    public void create_NameAlreadyExists_ReturnsNullAndSavesNothing() {
        // Arrange
        Plant fern = new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 3, true);
        when(plantRepository.existsByName("Boston Fern")).thenReturn(true);
        PlantService plantService = new PlantService(plantRepository);

        // Act
        Plant actual = plantService.create(fern);

        // Assert
        assertNull(actual);
        verify(plantRepository, never()).save(any());
    }
}
```

`src/test/java/com/pluralsight/plantshop/controllers/PlantControllerTest.java`

```java
package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.service.PlantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests PlantController: requests are sent without starting the server.
@WebMvcTest(PlantController.class)
class PlantControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlantService plantService;

    @Test
    public void getById_PlantExists_Returns200AndThePlant() throws Exception {
        // Arrange
        Plant fern = new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true);
        when(plantService.getById(1)).thenReturn(fern);

        // Act and Assert
        mockMvc.perform(get("/plants/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Boston Fern"));
    }

    @Test
    public void getById_UnknownId_Returns404() throws Exception {
        // Arrange
        when(plantService.getById(99)).thenReturn(null);

        // Act and Assert
        mockMvc.perform(get("/plants/99"))
                .andExpect(status().isNotFound());
    }
}
```

`src/test/java/com/pluralsight/plantshop/repository/PlantRepositoryTest.java`

```java
package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Tests PlantRepository against a test database that lives only while the test runs.
@DataJpaTest
class PlantRepositoryTest {
    @Autowired
    private PlantRepository plantRepository;

    @Test
    public void findByCategory_TwoFernsAndOneSucculent_ReturnsTheTwoFerns() {
        // Arrange
        plantRepository.save(new Plant(0, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true));
        plantRepository.save(new Plant(0, "Maidenhair Fern", "Fern", new BigDecimal("15.00"), 0, true));
        plantRepository.save(new Plant(0, "Echeveria", "Succulent", new BigDecimal("7.25"), 30, true));

        // Act
        List<Plant> actual = plantRepository.findByCategory("Fern");

        // Assert
        assertEquals(2, actual.size());
    }
}
```

`src/main/resources/application.properties`

```properties
spring.application.name=plant-shop

# Where the database is, and how to log in
spring.datasource.url=jdbc:mysql://localhost:3306/plantshop
spring.datasource.username=root
spring.datasource.password=yearup26

# Create and change the tables from the entity classes
spring.jpa.hibernate.ddl-auto=update
# Print every SQL statement in the console
spring.jpa.show-sql=true

# Put the message of an error in the body of the answer
spring.web.error.include-message=always

# A body without a plantId gets 0 instead of a 400
spring.jackson.deserialization.fail-on-null-for-primitives=false

# Put the list of fields that failed validation in the body of a 400
spring.web.error.include-binding-errors=always

# The key that signs every token, and how long a token stays valid (30 hours)
jwt.secret=q8iMBSth1xu3cC+YWZPd/4XyelVYi2Bo3qr4dC1ugJL+bShsS6NTviJMdgC3rwIE7pRmxQIFzWpQW1Yb5XGWcZ1vpxs5afVogHNDZhyi5gOj8FsdRZnNLJz7P3PjGMi8whO0l9vnHRAKv5ZSoBQ7bw9KNUw7yoFGXuoGUEa9HsUyM56MKx6xVpxdFFeLkoHF3BU4hSkD7VDghZs2BzmOa1YcyN76qGY6nH5zjD1Gwea1NpxXTS6VvYF1qEchz2hGdZHNHE9T0QpBzeGsDJssYJ2zi9PZwjfZECyYyFiZC5jwDyD2oLkI6C95db8bf2KzI/g8FcBGNT2XG6HswnPtGeUfMqekk3xjJMK3iHfR6Q7y1I7D8ivjqP0oUDycT6f9rx3N6RbDfKTG9krAxzcCX9+gqR6GJO+x3moX82aZyW5WfgXek2uKGJJjP2pMnyoI6C/Uj8RAd3jAbhptx5/hQ91fxJiybG9RvfhPQEXyEYOMsI+Ve4rVd0JGneiD9azN2GzStQey9g7uGm04bE1Y+GgC/mSxIi5PIMhSPd+rBb7Sx3JJk1f7nH68iK+iXjtRGLFm0avq+2RiV4aw1nvQksh0aiMjDSZXqWpeN7o1oHe+FK1EeS4B2k3t+k6NU06QDmlGh6W1SjU2sJx0X+hxXU/IpDVgN5N0xfG9m3sQjFOLUQHbzqYceCstwIq3tsWZ+xhH/D51k36mR+sQ3xk8Jw3tj6Gd4w9jhIwAWY5/wf2T2VNrmYdR08H0BdMv8uR+lfmfbz+/vT+EAAAA==
jwt.token-timeout-seconds=108000
```

The `<dependencies>` part of `pom.xml`

```xml
	<dependencies>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>
		<dependency>
			<groupId>com.mysql</groupId>
			<artifactId>mysql-connector-j</artifactId>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-api</artifactId>
			<version>${jjwt.version}</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-impl</artifactId>
			<version>${jjwt.version}</version>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-jackson</artifactId>
			<version>${jjwt.version}</version>
			<scope>runtime</scope>
		</dependency>

		<dependency>
			<groupId>org.springdoc</groupId>
			<artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
			<version>3.2.1</version>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>com.h2database</groupId>
			<artifactId>h2</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>
```
