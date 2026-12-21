# Week 10 Guided Project: Plant Shop API

This is a self-study project. You build one small API, step by step, from an empty Spring Boot project to a full create, read, update and delete on MySQL, with search and validation. It uses everything from week 10: Spring Initializr, a controller with `@RestController`, `@RequestMapping` and `@GetMapping`, a service handed over by Spring, Insomnia, JPA with an entity and `@Table` and `@Column`, a repository, `@PathVariable`, `Optional` and an honest 404 with `ResponseStatusException`, `@PostMapping`, `@PutMapping` and `@DeleteMapping` with the right status codes, finder methods, `@RequestParam` filters that combine in a stream, and validation with `@Valid`.

The API belongs to a small plant shop. The shop sells plants: each one has a name, a category (Fern, Succulent or Tropical), a price, the number in stock, and whether it is safe for cats and dogs. The API answers every question the shop's website will ask: all the plants, one plant, a search, and the changes the staff make.

Type every line yourself, restart the API at the end of every step, and send the request in the step. Compare the answer with the expected one. If it does not match, compare your code with the step line by line before you move on. Most problems are a missing annotation, a missing import, or an API that was not restarted after a change.

The API has one resource, plants. When it is finished, it answers these requests:

| Method | Address | Success | Fails with |
|---|---|---|---|
| GET | `/plants` | 200 and the list | 400 for a filter that is not a number or true/false |
| GET | `/plants?category=Fern&minPrice=10&maxPrice=20&petSafe=true` | 200 and a shorter list | 400 as above |
| GET | `/plants/{id}` | 200 and one plant | 404 for an unknown id, 400 for `abc` |
| POST | `/plants` | 201 and the new plant | 400 for bad data, 409 for a name that exists |
| PUT | `/plants/{id}` | 200 and the changed plant | 404 for an unknown id, 400 for bad data |
| DELETE | `/plants/{id}` | 204 and no body | 404 for an unknown id |

A word on commit messages. Every commit message has the shape `type: what changed`, where the type is one of `feat` (new behavior), `fix`, `docs`, `refactor` (same behavior, cleaner code), `chore` (setup, no code change) or `test`. The message at the end of every step already has that shape. Copy it exactly.

## Step 1 - Create the project

### Type this

Open start.spring.io in your browser and fill in the form like this:

```text
Project:        Maven
Language:       Java
Spring Boot:    4.2.0
Group:          com.pluralsight
Artifact:       plant-shop
Name:           plant-shop
Description:    An API for a small plant shop
Package name:   com.pluralsight.plantshop
Packaging:      Jar
Java:           17
Dependencies:   Spring Web
```

To add Spring Web, click Add Dependencies, type `web` and pick Spring Web. Click Generate: a file `plant-shop.zip` lands in your Downloads folder. Double-click it to unzip it, and move the `plant-shop` folder into the `guided-projects` folder inside `java-development`: Desktop > pluralsight > java-development > guided-projects. Create the folder if it does not exist yet.

In IntelliJ, choose File, Open, select the `plant-shop` folder and click Open. Wait until the progress bar at the bottom is gone: Maven is downloading what Spring Boot needs.

Open `PlantShopApplication.java` in `src/main/java/com/pluralsight/plantshop` and add the two comment lines above `@SpringBootApplication`:

```java
// The starting point of the Plant Shop API.
// Spring looks for our classes in this package and below, nowhere else.
@SpringBootApplication
public class PlantShopApplication {
```

Then put the project under Git and on GitHub right away: VCS menu, Create Git Repository, and pick the `plant-shop` folder. Then VCS menu, Share Project on GitHub. Keep the repository name `plant-shop`. When IntelliJ asks for the first commit message, use the one at the end of this step.

### What is happening

- Spring Initializr writes an empty Spring Boot project for you. Group and Artifact together name the project, and the package name is where your classes go.
- Spring Web brings two things: everything needed to answer web requests, and Tomcat, a web server that starts inside your program. In `pom.xml` it shows up as `spring-boot-starter-webmvc`.
- `@SpringBootApplication` on the main class starts Spring. Spring then looks for your classes in `com.pluralsight.plantshop` and in every package below it. A class outside it is never found.
- One project, one repository. This project gets its own repository on GitHub, and nothing else goes in it.

### Run it

Click the green arrow next to `public class PlantShopApplication` and choose Run. The console fills with lines; the last two end like this (your times are different):

```text
Tomcat started on port 8080 (http) with context path '/'
Started PlantShopApplication in 0.9 seconds (process running for 1.1)
```

The program does not stop: it waits for requests. Open `http://localhost:8080/plants` in the browser. The answer is an error page, because nothing answers `/plants` yet. Stop the program with the red square in the Run panel.

If the console says "Port 8080 was already in use", another program is running on that port. Stop the other Spring Boot program, or restart IntelliJ.

Commit and push: "chore: create the plant-shop project"

From now on, commit and push after every step, with the message given at the end of the step. One step, one commit. And after every change: stop the API with the red square, then run it again. A running API does not see your new code.

## Step 2 - The Plant class

### Type this

Right-click the `com.pluralsight.plantshop` package, choose New, Java Class, and type `models.Plant`. IntelliJ creates the `models` package and the class. Make the file look like this:

```java
package com.pluralsight.plantshop.models;

import java.math.BigDecimal;

// One plant the shop sells.
public class Plant {
    private int plantId;
    private String name;
    private String category;
    private BigDecimal price;
    private int stock;
    private boolean petSafe;

    public Plant() {
    }
}
```

Under the empty constructor, add the full constructor:

```java

    public Plant(int plantId, String name, String category, BigDecimal price, int stock, boolean petSafe) {
        this.plantId = plantId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.petSafe = petSafe;
    }
```

Then let IntelliJ write the getters and setters. Put the cursor under the full constructor, open Code, Generate (Cmd+N on a Mac, Alt+Insert on Windows), choose Getter and Setter, select all six fields and click OK. The first pair and the last pair look like this:

```java
    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }
```

```java
    public boolean isPetSafe() {
        return petSafe;
    }

    public void setPetSafe(boolean petSafe) {
        this.petSafe = petSafe;
    }
```

### What is happening

- `Plant` is a plain class, the kind you have written since week 2. Spring will turn its objects into JSON, and JSON into its objects.
- The price is a `BigDecimal`, never a `double`: it is money.
- The empty constructor is needed later. When a request carries a plant in JSON, Spring creates an empty `Plant` first and then calls the setters.
- The getters are not optional. Spring builds the JSON by calling every getter. A class without getters becomes `{}`, an empty object.
- For a `boolean`, the getter starts with `is`: `isPetSafe`. In the JSON the key is still `petSafe`.

### Run it

Nothing new answers yet. Run the API: it starts as in Step 1, with no error. Stop it.

Commit and push: "feat: add the Plant class"

## Step 3 - Your first controller

### Type this

Right-click the `com.pluralsight.plantshop` package, choose New, Java Class, and type `controllers.PlantController`. Make the file look like this:

```java
package com.pluralsight.plantshop.controllers;

import com.pluralsight.plantshop.models.Plant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Receives every request for /plants and decides the answer.
@RestController
@RequestMapping("/plants")
public class PlantController {
}
```

Inside the class, add the first method:

```java
    // GET /plants
    @GetMapping
    public List<Plant> getAll() {
        List<Plant> plants = new ArrayList<>();
        plants.add(new Plant(1, "Boston Fern", "Fern", new BigDecimal("18.50"), 12, true));
        plants.add(new Plant(2, "Snake Plant", "Tropical", new BigDecimal("24.00"), 8, false));
        plants.add(new Plant(3, "Echeveria", "Succulent", new BigDecimal("7.25"), 30, true));
        return plants;
    }
```

### What is happening

- A controller is the class that receives requests and decides the answer. One controller per resource: this one is for plants.
- `@RestController` says two things: Spring must create this class, and what its methods return is the answer itself, turned into JSON.
- `@RequestMapping("/plants")` is the base address of every method in the class.
- `@GetMapping` ties `getAll` to one verb, GET, on the base address. A GET to `/plants` now runs this method.
- You never call `getAll` yourself. Spring calls it when the request arrives, takes the list it returns, and turns every plant into a JSON object through its getters.

### Run it

Run the API and open `http://localhost:8080/plants` in the browser. The answer is the list, in JSON. The browser may show it on one line; here it is one plant per line:

```json
[
  {"plantId": 1, "name": "Boston Fern", "category": "Fern", "price": 18.50, "stock": 12, "petSafe": true},
  {"plantId": 2, "name": "Snake Plant", "category": "Tropical", "price": 24.00, "stock": 8, "petSafe": false},
  {"plantId": 3, "name": "Echeveria", "category": "Succulent", "price": 7.25, "stock": 30, "petSafe": true}
]
```

Then open `http://localhost:8080/plant`, without the s. The answer is a 404 page: no method is tied to that address.

Commit and push: "feat: answer GET /plants with three plants"

## Step 4 - A service, handed over

### Type this

The controller does two jobs: it answers requests and it holds the plants. The plants move to a service. Right-click the `com.pluralsight.plantshop` package, choose New, Java Class, and type `service.PlantService`. Make the file look like this:

```java
package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Does the work for plants, so the controller only handles requests and answers.
@Service
public class PlantService {
}
```

In `PlantController`, cut the whole `getAll` method (Cmd+X on a Mac, Ctrl+X on Windows) and paste it inside `PlantService`. In the service, delete the comment line `// GET /plants` and the `@GetMapping` line above the method: the service has no addresses. The method in the service now starts like this:

```java
    public List<Plant> getAll() {
        List<Plant> plants = new ArrayList<>();
```

Back in `PlantController`, add this inside the class, where `getAll` was:

```java
    private final PlantService plantService;

    // Spring creates the PlantService and hands it over here
    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    // GET /plants
    @GetMapping
    public List<Plant> getAll() {
        return plantService.getAll();
    }
```

Add the import `import com.pluralsight.plantshop.service.PlantService;` at the top (click `PlantService` in red and press Option+Enter on a Mac, Alt+Enter on Windows). The imports of `BigDecimal` and `ArrayList` are grey now: nothing uses them in the controller. Delete those two lines.

### What is happening

- `PlantService` is a dependency of `PlantController`: the controller cannot do its work without it.
- You never write `new PlantService()`. `@Service` tells Spring to create one `PlantService` at startup. That object is a bean, and there is only one of it.
- Spring sees that the controller's constructor needs a `PlantService` and hands over the one it created. This is constructor injection. The field is `final`: it is set once, in the constructor, and never changes.
- The controller now only receives the request and returns the answer. The service does the work. That is the layer rule you will follow in every step.

### Run it

The answer is the same as in Step 3. This time, send it from Insomnia, the tool you will use for every request from now on. Open Insomnia, create a collection named `Plant Shop`, and in it a new HTTP request. Set the method to GET, type the address and click Send:

```text
GET http://localhost:8080/plants
```

The right side shows the status, `200 OK`, the time, and the same three plants as in Step 3. Rename the request `all plants` and keep it: every request in this project goes into this collection.

Now change the method to POST, keep the address, and click Send. The answer is `405 Method Not Allowed`: the address exists, but nothing answers a POST on it yet. Put the method back to GET.

To see what Spring does without `@Service`, put `//` in front of `@Service` and run the API. It stops at once, and the console says:

```text
Parameter 0 of constructor in com.pluralsight.plantshop.controllers.PlantController required a bean of type 'com.pluralsight.plantshop.service.PlantService' that could not be found.
```

Spring created no `PlantService`, so it has nothing to hand to the controller. Remove the `//` and run the API again.

Commit and push: "refactor: move the plant list into PlantService"

## Step 5 - Connect to MySQL

### Type this

Open MySQL Workbench, connect to your local connection, and run this statement in a query tab:

```sql
CREATE DATABASE plantshop;
```

In `pom.xml`, inside `<dependencies>`, add these two dependencies above `spring-boot-starter-webmvc-test`:

```xml
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>
		<dependency>
			<groupId>com.mysql</groupId>
			<artifactId>mysql-connector-j</artifactId>
			<scope>runtime</scope>
		</dependency>
```

Click the small Maven icon that appears at the top right of the editor (Load Maven Changes), and wait until the download ends. Then open `src/main/resources/application.properties` and add these lines under the first one:

```properties

# Where the database is, and how to log in
spring.datasource.url=jdbc:mysql://localhost:3306/plantshop
spring.datasource.username=root
spring.datasource.password=yearup26

# Create and change the tables from the entity classes
spring.jpa.hibernate.ddl-auto=update
# Print every SQL statement in the console
spring.jpa.show-sql=true
```

### What is happening

- `spring-boot-starter-data-jpa` brings JPA, the Java rules for saving objects in tables, with Hibernate, which follows those rules, and Spring Data, which writes the code that reads and saves for you.
- `mysql-connector-j` is the driver: the piece that speaks to MySQL. You used it with JDBC in the last workbook.
- The address `jdbc:mysql://localhost:3306/plantshop` reads: JDBC, MySQL, on this computer, port 3306, database `plantshop`. The database must exist before the API starts; Spring does not create it.
- `ddl-auto=update` lets Hibernate create the tables from your classes, and add a column when you add a field. It never deletes anything.
- `show-sql=true` prints every SQL statement Hibernate sends. You will read them in the console from now on.

### Run it

Run the API. Among the lines of the console you find these two, which say the connection works:

```text
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
```

A yellow WARN line about `spring.jpa.open-in-view` also appears. It is a warning, not an error, and you can ignore it.

`GET http://localhost:8080/plants` in Insomnia still answers the three plants of the service: nothing reads the database yet.

If the API stops instead, read the first error line. "Unknown database 'plantshop'" means the database was not created, or its name has a typo. "Access denied for user 'root'@'localhost'" means the password is wrong.

Commit and push: "chore: connect to the plantshop database"

## Step 6 - Plant becomes an entity

### Type this

In `Plant.java`, replace everything from the comment line above the class down to the `petSafe` field with this:

```java
// One plant the shop sells. One object is one row of the plants table.
@Entity
@Table(name = "plants")
public class Plant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_id")
    private int plantId;

    @Column(name = "name")
    private String name;

    @Column(name = "category")
    private String category;
```

and then the three other fields, each with its column:

```java
    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "stock")
    private int stock;

    @Column(name = "pet_safe")
    private boolean petSafe;
```

Add the imports. Every one comes from `jakarta.persistence`: when IntelliJ offers several, pick that one.

```java
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
```

### What is happening

- An entity is a class that is also a table: the class is the table, each field is a column, each object is a row. `@Entity` marks it.
- `@Table(name = "plants")` names the table. Tables have plural names: one table holds many plants.
- `@Id` marks the primary key. `@GeneratedValue(strategy = GenerationType.IDENTITY)` is the `AUTO_INCREMENT` you know from SQL: MySQL gives every new row its number.
- `@Column(name = "...")` on every field names the column. Java writes `petSafe`, SQL writes `pet_safe`. With the annotation on every field, nothing is left to a guess.
- This is code first: you write the class, Hibernate writes the table.

### Run it

Run the API. Because of `ddl-auto=update`, Hibernate sees there is no `plants` table and creates it. The console shows the statement:

```text
Hibernate: create table plants (plant_id integer not null auto_increment, category varchar(255), name varchar(255), pet_safe bit, price decimal(38,2), stock integer, primary key (plant_id)) engine=InnoDB
```

In Workbench, click the refresh arrows in the Schemas panel and open `plantshop` > Tables: `plants` is there. Run the API a second time: no `create table` this time, the table exists already.

Commit and push: "feat: map Plant to the plants table"

## Step 7 - The sample plants

### Type this

In IntelliJ, right-click the `plant-shop` project folder at the very top of the Project panel, choose New, File, and type `plants-data.sql`. Type the first two rows of the script yourself, then you may paste the rest:

```sql
-- Sample plants for the Plant Shop API
USE plantshop;

INSERT INTO plants (name, category, price, stock, pet_safe)
VALUES ('Boston Fern', 'Fern', 18.50, 12, TRUE),
       ('Snake Plant', 'Tropical', 24.00, 8, FALSE),
       ('Echeveria', 'Succulent', 7.25, 30, TRUE),
       ('Monstera', 'Tropical', 39.99, 5, FALSE),
       ('Maidenhair Fern', 'Fern', 15.00, 0, TRUE),
       ('Jade Plant', 'Succulent', 12.75, 20, FALSE),
       ('Calathea', 'Tropical', 29.50, 6, TRUE);
```

Copy the whole script into a query tab in Workbench and run it once, with the lightning bolt button.

### What is happening

- The table was made by Hibernate in Step 6. The rows come from this script, as they would in a real shop where the data already exists.
- `plant_id` is not in the list: `AUTO_INCREMENT` gives the plants the numbers 1 to 7, in this order. The later steps use these numbers.
- `pet_safe` is a `bit` column: `TRUE` is stored as 1, `FALSE` as 0. In Java it is a `boolean` again.
- The script lives in the project so it is on GitHub with the code. Run it only once: a second run adds seven more plants.

### Run it

The Output panel in Workbench shows:

```text
7 row(s) affected Records: 7  Duplicates: 0  Warnings: 0
```

The API still answers the three plants of the service. The next step connects the two.

Commit and push: "chore: add the sample plants script"

## Step 8 - The repository, and real rows

### Type this

Right-click the `com.pluralsight.plantshop` package, choose New, Java Class, type `repository.PlantRepository`, and pick Interface in the list under the name. Make the file look like this:

```java
package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.springframework.data.jpa.repository.JpaRepository;

// Reads and writes the plants table. Spring writes the class behind this interface.
public interface PlantRepository extends JpaRepository<Plant, Integer> {
}
```

In `PlantService`, add the field and the constructor at the top of the class, above `getAll`:

```java
    private final PlantRepository plantRepository;

    // Spring creates the repository and hands it over here
    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

```

Then replace the whole body of `getAll`, so the method looks like this:

```java
    public List<Plant> getAll() {
        return plantRepository.findAll();
    }
```

Add the import of `PlantRepository`, and delete the two grey imports of `BigDecimal` and `ArrayList`.

### What is happening

- A repository is the class that reads and writes one table. You write only the interface. At startup, Spring writes a class that implements it, creates one object of it, and hands it to whoever asks.
- `JpaRepository<Plant, Integer>` gives you methods for free: `findAll`, `findById`, `save`, `deleteById`, `existsById`, `count`. The first type is the entity, the second is the type of its id.
- The id type is `Integer`, not `int`: between angle brackets, Java only accepts classes.
- The service receives the repository in its constructor, as the controller receives the service. Nobody writes `new`: there is nothing to `new`, only Spring knows the class it wrote.
- The controller did not change at all. It still asks the service for `getAll()`; where the plants come from is the service's business.

### Run it

```text
GET http://localhost:8080/plants
```

`200 OK`, and the seven plants from MySQL:

```json
[
  {"plantId": 1, "name": "Boston Fern", "category": "Fern", "price": 18.50, "stock": 12, "petSafe": true},
  {"plantId": 2, "name": "Snake Plant", "category": "Tropical", "price": 24.00, "stock": 8, "petSafe": false},
  {"plantId": 3, "name": "Echeveria", "category": "Succulent", "price": 7.25, "stock": 30, "petSafe": true},
  {"plantId": 4, "name": "Monstera", "category": "Tropical", "price": 39.99, "stock": 5, "petSafe": false},
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true},
  {"plantId": 6, "name": "Jade Plant", "category": "Succulent", "price": 12.75, "stock": 20, "petSafe": false},
  {"plantId": 7, "name": "Calathea", "category": "Tropical", "price": 29.50, "stock": 6, "petSafe": true}
]
```

The console shows the SELECT that Spring wrote for `findAll`:

```text
Hibernate: select p1_0.plant_id,p1_0.category,p1_0.name,p1_0.pet_safe,p1_0.price,p1_0.stock from plants p1_0
```

Commit and push: "feat: read the plants from MySQL"

## Step 9 - One plant by id

### Type this

In `PlantService`, add this method under `getAll`:

```java

    // Returns null when there is no plant with this id
    public Plant getById(int id) {
        return plantRepository.findById(id).orElse(null);
    }
```

In `PlantController`, add this method under `getAll`, and import `PathVariable`:

```java

    // GET /plants/3
    @GetMapping("/{id}")
    public Plant getById(@PathVariable int id) {
        return plantService.getById(id);
    }
```

### What is happening

- `@GetMapping("/{id}")` adds a piece to the base address: `/plants/3`. The braces show a part that changes from one request to the next.
- `@PathVariable int id` takes that part out of the address and puts it in `id`. Spring turns the text `3` into the number 3 for you.
- `findById` does not return a `Plant`. It returns an `Optional<Plant>`: a box that holds the plant, or is empty when there is no such row.
- `orElse(null)` opens the box: the plant if it is there, `null` if the box is empty.

### Run it

Send three requests, one after the other. Save each one in the collection.

```text
GET http://localhost:8080/plants/3
```

`200 OK`:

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

```text
GET http://localhost:8080/plants/99
```

`200 OK` and an empty body. There is no plant 99, and the API says everything is fine. That answer is not honest; the next step fixes it.

```text
GET http://localhost:8080/plants/abc
```

`400 Bad Request`. You did not write that: Spring could not turn `abc` into an `int` and answered by itself, before your method ever ran.

Commit and push: "feat: answer GET /plants/{id}"

## Step 10 - An honest 404

### Type this

In `PlantController`, replace the body of `getById`, so the method looks like this:

```java
    // GET /plants/3
    @GetMapping("/{id}")
    public Plant getById(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return plant;
    }
```

Import `ResponseStatusException` and `HttpStatus`. In `application.properties`, add these lines at the bottom:

```properties

# Put the message of an error in the body of the answer
spring.web.error.include-message=always
```

### What is happening

- The service only says "found" or "not found", with a plant or `null`. The controller decides what that means in HTTP.
- `throw new ResponseStatusException(HttpStatus.NOT_FOUND, ...)` stops the method and makes Spring answer with status 404 and your message.
- `HttpStatus.NOT_FOUND` is 404 written as a name. Names are easier to read than numbers.
- Without the new property, Spring keeps the message out of the answer. With it, the caller learns which id was missing.

### Run it

```text
GET http://localhost:8080/plants/99
```

`404 Not Found`, with this body (your timestamp is your own date and time):

```json
{
  "timestamp": "2026-12-12T00:23:23.206Z",
  "status": 404,
  "error": "Not Found",
  "message": "No plant with id 99",
  "path": "/plants/99"
}
```

`GET http://localhost:8080/plants/3` still answers `200 OK` with the Echeveria.

Commit and push: "feat: answer 404 for an unknown plant"

## Step 11 - Create a plant with POST

### Type this

In `PlantService`, add this method under `getById`:

```java

    public Plant create(Plant plant) {
        // id 0 means "new": save inserts a row and MySQL gives the real id
        plant.setPlantId(0);
        return plantRepository.save(plant);
    }
```

In `PlantController`, add this method under `getById`, and import `PostMapping`, `RequestBody` and `ResponseEntity`:

```java

    // POST /plants with a plant in the body
    @PostMapping
    public ResponseEntity<Plant> create(@RequestBody Plant plant) {
        Plant saved = plantService.create(plant);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
```

In `application.properties`, add these lines at the bottom:

```properties

# A body without a plantId gets 0 instead of a 400
spring.jackson.deserialization.fail-on-null-for-primitives=false
```

### What is happening

- `@PostMapping` ties the method to a POST on `/plants`. A POST creates something new.
- `@RequestBody` turns the JSON of the request into a `Plant`: Spring calls the empty constructor, then a setter for every key.
- `save` inserts a row when the id is 0 and updates the row when the id exists. Setting the id to 0 first means a POST always creates, even if the body carries an id.
- `ResponseEntity` is an answer where you choose the status. 201 Created is the honest status for something new, and the body is the plant with the id MySQL gave it.
- The body of a new plant has no `plantId`, and `plantId` is an `int`, which cannot be empty. The property tells Spring to use 0 instead of refusing the body.

### Run it

In Insomnia, set the method to POST and the address to `http://localhost:8080/plants`. Under the address, open Body and choose JSON. Type this body and click Send:

```json
{
  "name": "Peace Lily",
  "category": "Tropical",
  "price": 21.00,
  "stock": 10,
  "petSafe": false
}
```

`201 Created`, and the new plant with its id:

```json
{
  "plantId": 8,
  "name": "Peace Lily",
  "category": "Tropical",
  "price": 21.00,
  "stock": 10,
  "petSafe": false
}
```

Now send a POST whose body carries the id of the Snake Plant:

```json
{
  "plantId": 2,
  "name": "Aloe Vera",
  "category": "Succulent",
  "price": 9.50,
  "stock": 15,
  "petSafe": false
}
```

`201 Created` with `"plantId": 9`. `GET http://localhost:8080/plants/2` still answers the Snake Plant: nothing was overwritten. The console shows one `Hibernate: insert into plants ...` line per POST.

If you sent a POST more than once, your ids are higher. Use your own ids in the next steps.

Commit and push: "feat: create a plant with POST"

## Step 12 - Replace a plant with PUT

### Type this

In `PlantService`, add this method under `create`:

```java

    // Returns null when there is no plant with this id
    public Plant update(int id, Plant plant) {
        Plant existing = plantRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setName(plant.getName());
        existing.setCategory(plant.getCategory());
        existing.setPrice(plant.getPrice());
        existing.setStock(plant.getStock());
        existing.setPetSafe(plant.isPetSafe());
        return plantRepository.save(existing);
    }
```

In `PlantController`, add this method under `create`, and import `PutMapping`:

```java

    // PUT /plants/3 with the new values of every field in the body
    @PutMapping("/{id}")
    public Plant update(@PathVariable int id, @RequestBody Plant plant) {
        Plant saved = plantService.update(id, plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return saved;
    }
```

Add `@CrossOrigin` between `@RestController` and `@RequestMapping` at the top of the class, and import it:

```java
@RestController
@CrossOrigin
@RequestMapping("/plants")
public class PlantController {
```

### What is happening

- PUT replaces a plant that exists: the id is in the address, the new values of every field are in the body.
- The service loads the row first. No row, no update: it returns `null`, and the controller answers 404, as in Step 10.
- It then copies every field from the body onto the loaded plant and saves it. The plant has an id, so `save` runs an UPDATE this time, not an INSERT.
- PUT answers 200 with the changed plant. Sending the same PUT twice leaves the same row: PUT is idempotent. Two identical POSTs make two rows: POST is not.
- A web page served from another address, a second origin, is blocked by the browser when it calls your API. `@CrossOrigin` tells the browser that is allowed. Insomnia is not a browser, so you see no difference there.

### Run it

```text
PUT http://localhost:8080/plants/8
```

with this body:

```json
{
  "name": "Peace Lily",
  "category": "Tropical",
  "price": 19.50,
  "stock": 14,
  "petSafe": false
}
```

`200 OK`:

```json
{
  "plantId": 8,
  "name": "Peace Lily",
  "category": "Tropical",
  "price": 19.50,
  "stock": 14,
  "petSafe": false
}
```

The console shows `Hibernate: update plants set category=?,name=?,pet_safe=?,price=?,stock=? where plant_id=?`.

Send the same body to `PUT http://localhost:8080/plants/99`. `404 Not Found`, with `"message": "No plant with id 99"`.

Commit and push: "feat: replace a plant with PUT"

## Step 13 - Delete a plant

### Type this

In `PlantService`, add this method under `update`:

```java

    public void delete(int id) {
        plantRepository.deleteById(id);
    }
```

In `PlantController`, add this method under `update`, and import `DeleteMapping`:

```java

    // DELETE /plants/3
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        plantService.delete(id);
        return ResponseEntity.noContent().build();
    }
```

### What is happening

- `@DeleteMapping("/{id}")` ties the method to a DELETE on `/plants/3`.
- The controller asks the service for the plant first. Deleting what does not exist is a 404, like reading it.
- 204 No Content means "done, and there is nothing to send back". `ResponseEntity<Void>` says the answer has no body.
- DELETE is idempotent too: after the first one, the row is gone, and every later one changes nothing. The status of the second one is 404, but the table is the same.

### Run it

```text
DELETE http://localhost:8080/plants/9
```

`204 No Content`, and no body. The Aloe Vera is gone. Click Send again:

`404 Not Found`, with `"message": "No plant with id 9"`.

Commit and push: "feat: delete a plant"

## Step 14 - A finder method

### Type this

In `PlantRepository`, add this method inside the interface, and import `java.util.List`:

```java
    // Spring reads the name and writes: SELECT ... WHERE category = ?
    List<Plant> findByCategory(String category);
```

In `PlantService`, add this method under `getAll`:

```java

    public List<Plant> getByCategory(String category) {
        return plantRepository.findByCategory(category);
    }
```

In `PlantController`, replace the whole `getAll` method with this one, and import `RequestParam`:

```java
    // GET /plants or GET /plants?category=Fern
    @GetMapping
    public List<Plant> getAll(@RequestParam(required = false) String category) {
        if (category == null) {
            return plantService.getAll();
        }
        return plantService.getByCategory(category);
    }
```

### What is happening

- A finder method is a repository method whose name is the query. `findBy` starts it, `Category` is the field. You write no body and no SQL.
- The name must match a field of the entity. A typo like `findByCatgory` stops the API at startup with "No property 'catgory' found for type 'Plant'".
- `@RequestParam` reads a value from the query string, the part after the `?`. The filter is not part of the path: the resource is still `/plants`.
- `required = false` makes it optional. When the address has no `category`, the value is `null`, and the controller returns everything.

### Run it

```text
GET http://localhost:8080/plants?category=Fern
```

`200 OK` and the two ferns:

```json
[
  {"plantId": 1, "name": "Boston Fern", "category": "Fern", "price": 18.50, "stock": 12, "petSafe": true},
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true}
]
```

The console shows the SELECT that Spring wrote from the method name, ending in `where p1_0.category=?`.

`GET http://localhost:8080/plants?category=Cactus` answers `200 OK` and `[]`: an empty list is a correct answer to a search. `GET http://localhost:8080/plants` still answers all eight plants.

Commit and push: "feat: filter plants by category with a finder method"

## Step 15 - Search with a stream

### Type this

A second filter, a maximum price, has to work alone and together with the category. One finder per combination would not scale, so the search moves to a stream. In `PlantService`, replace the whole `getByCategory` method with this one:

```java
    // Every filter that is null is skipped
    public List<Plant> search(String category, BigDecimal maxPrice) {
        List<Plant> plants;
        if (category == null) {
            plants = getAll();
        } else {
            plants = plantRepository.findByCategory(category);
        }

        return plants.stream()
                .filter(plant -> maxPrice == null || plant.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
    }
```

Import `java.math.BigDecimal` and `java.util.stream.Collectors`. In `PlantController`, replace the whole `getAll` method, and import `java.math.BigDecimal`:

```java
    // GET /plants, GET /plants?category=Fern, GET /plants?maxPrice=20
    @GetMapping
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal maxPrice) {
        return plantService.search(category, maxPrice);
    }
```

### What is happening

- The finder still does the first cut: with a category, MySQL sends only those rows. Without one, `getAll()` sends them all.
- The stream does the rest. `filter` keeps the plants whose price is at most `maxPrice`.
- `maxPrice == null ||` is what skips the filter: when there is no `maxPrice` in the address, the left side is true and every plant is kept. Java never even looks at the right side.
- Prices are `BigDecimal`, so they are compared with `compareTo`, never with `<`. `compareTo` answers a negative number, zero or a positive number; `<= 0` means "smaller or equal".
- The parameter is `BigDecimal`, not `double`, and an object type. An optional parameter must be able to be `null`, and a primitive cannot.

### Run it

```text
GET http://localhost:8080/plants?maxPrice=20
```

`200 OK`:

```json
[
  {"plantId": 1, "name": "Boston Fern", "category": "Fern", "price": 18.50, "stock": 12, "petSafe": true},
  {"plantId": 3, "name": "Echeveria", "category": "Succulent", "price": 7.25, "stock": 30, "petSafe": true},
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true},
  {"plantId": 6, "name": "Jade Plant", "category": "Succulent", "price": 12.75, "stock": 20, "petSafe": false},
  {"plantId": 8, "name": "Peace Lily", "category": "Tropical", "price": 19.50, "stock": 14, "petSafe": false}
]
```

Both filters together:

```text
GET http://localhost:8080/plants?category=Fern&maxPrice=16
```

```json
[
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true}
]
```

`GET http://localhost:8080/plants?maxPrice=abc` answers `400 Bad Request`: Spring could not turn `abc` into a `BigDecimal`.

Commit and push: "feat: search plants by category and maximum price"

## Step 16 - A minimum price

### Type this

In `PlantService`, change the first line of `search` so it takes a minimum price:

```java
    public List<Plant> search(String category, BigDecimal minPrice, BigDecimal maxPrice) {
```

and add this filter above the `maxPrice` filter:

```java
                .filter(plant -> minPrice == null || plant.getPrice().compareTo(minPrice) >= 0)
```

In `PlantController`, replace the whole `getAll` method:

```java
    // GET /plants, GET /plants?category=Fern, GET /plants?minPrice=10&maxPrice=20
    @GetMapping
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice) {
        return plantService.search(category, minPrice, maxPrice);
    }
```

### What is happening

- One more parameter, one more `filter`. Each filter keeps what passes and hands the rest to the next one.
- `>= 0` means "greater or equal": the price is at least `minPrice`.
- Every filter is skipped on its own when its value is `null`. So `minPrice` works alone, with `maxPrice`, with the category, or with both.
- The order of the parameters in the address does not matter: `?maxPrice=20&minPrice=10` is the same request.

### Run it

```text
GET http://localhost:8080/plants?minPrice=10&maxPrice=20
```

`200 OK`:

```json
[
  {"plantId": 1, "name": "Boston Fern", "category": "Fern", "price": 18.50, "stock": 12, "petSafe": true},
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true},
  {"plantId": 6, "name": "Jade Plant", "category": "Succulent", "price": 12.75, "stock": 20, "petSafe": false},
  {"plantId": 8, "name": "Peace Lily", "category": "Tropical", "price": 19.50, "stock": 14, "petSafe": false}
]
```

```text
GET http://localhost:8080/plants?minPrice=25
```

```json
[
  {"plantId": 4, "name": "Monstera", "category": "Tropical", "price": 39.99, "stock": 5, "petSafe": false},
  {"plantId": 7, "name": "Calathea", "category": "Tropical", "price": 29.50, "stock": 6, "petSafe": true}
]
```

Commit and push: "feat: add a minimum price to the search"

## Step 17 - Pet-safe plants

### Type this

In `PlantService`, change the first line of `search` once more:

```java
    public List<Plant> search(String category, BigDecimal minPrice, BigDecimal maxPrice, Boolean petSafe) {
```

and add this filter under the `maxPrice` filter, above `.collect`:

```java
                .filter(plant -> petSafe == null || plant.isPetSafe() == petSafe)
```

In `PlantController`, replace the whole `getAll` method:

```java
    // GET /plants, GET /plants?category=Fern, GET /plants?minPrice=10&maxPrice=20&petSafe=true
    @GetMapping
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              @RequestParam(required = false) Boolean petSafe) {
        return plantService.search(category, minPrice, maxPrice, petSafe);
    }
```

### What is happening

- The type is `Boolean` with a capital B, the object type. A `boolean` can only be true or false; a `Boolean` can also be `null`, which means "this filter was not sent".
- `?petSafe=true` keeps the pet-safe plants, `?petSafe=false` keeps the others, and no `petSafe` keeps both.
- The search is complete: four filters, each one optional, all of them combining. `GET /plants` with nothing after it still returns everything.

### Run it

```text
GET http://localhost:8080/plants?petSafe=true&maxPrice=16
```

`200 OK`:

```json
[
  {"plantId": 3, "name": "Echeveria", "category": "Succulent", "price": 7.25, "stock": 30, "petSafe": true},
  {"plantId": 5, "name": "Maidenhair Fern", "category": "Fern", "price": 15.00, "stock": 0, "petSafe": true}
]
```

```text
GET http://localhost:8080/plants?category=Tropical&petSafe=false
```

```json
[
  {"plantId": 2, "name": "Snake Plant", "category": "Tropical", "price": 24.00, "stock": 8, "petSafe": false},
  {"plantId": 4, "name": "Monstera", "category": "Tropical", "price": 39.99, "stock": 5, "petSafe": false},
  {"plantId": 8, "name": "Peace Lily", "category": "Tropical", "price": 19.50, "stock": 14, "petSafe": false}
]
```

`GET http://localhost:8080/plants?petSafe=maybe` answers `400 Bad Request`.

Commit and push: "feat: add the pet-safe filter to the search"

## Step 18 - Refuse bad data

### Type this

Right now the API accepts a plant with no name and a price of minus 5. In `pom.xml`, add this dependency above `spring-boot-starter-data-jpa`, and load the Maven changes:

```xml
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
		</dependency>
```

In `Plant.java`, put the rules on the fields, above their `@Column`. These four fields change; `plantId` and `petSafe` stay as they are:

```java
    @NotBlank(message = "A plant needs a name")
    @Column(name = "name")
    private String name;

    @NotBlank(message = "A plant needs a category")
    @Column(name = "category")
    private String category;

    @NotNull(message = "A plant needs a price")
    @Min(value = 0, message = "The price cannot be negative")
    @Column(name = "price")
    private BigDecimal price;

    @Min(value = 0, message = "The stock cannot be negative")
    @Column(name = "stock")
    private int stock;
```

Import the three rules from `jakarta.validation.constraints`. In `PlantController`, put `@Valid` in front of `@RequestBody` in both `create` and `update`, and import `jakarta.validation.Valid`:

```java
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
```

```java
    public Plant update(@PathVariable int id, @Valid @RequestBody Plant plant) {
```

In `application.properties`, add these lines at the bottom:

```properties

# Put the list of fields that failed validation in the body of a 400
spring.web.error.include-binding-errors=always
```

### What is happening

- Validation means checking what arrives before you use it. The API must never trust a body: anyone can send anything.
- Each annotation on a field is a constraint, a rule the value must follow. `@NotBlank` refuses `null`, `""` and a text of only spaces. `@Min(value = 0)` refuses a number below 0.
- `@Min` lets a `null` through, so the price also gets `@NotNull`. Without it, a body with no price would be saved with an empty price.
- The rules are only checked where you write `@Valid`. With it, a body that breaks a rule never reaches your method: Spring answers 400 Bad Request at once.
- The new property puts an `errors` list in the 400. Each entry names the `field` that failed and its `defaultMessage`, your message.

### Run it

```text
POST http://localhost:8080/plants
```

with a blank name:

```json
{
  "name": "",
  "category": "Fern",
  "price": 12.00,
  "stock": 4,
  "petSafe": true
}
```

`400 Bad Request`. The body is long. These are the lines to look for:

```json
  "message": "Validation failed for object='plant'. Error count: 1",
  "errors": [
    {
      "objectName": "plant",
      "field": "name",
      "rejectedValue": "",
```

and further down in the same entry:

```json
      "defaultMessage": "A plant needs a name"
```

Send the same POST with `"name": "Spider Plant"` and `"price": -5`. `400 Bad Request`, and this time the entry says `"field": "price"` and `"defaultMessage": "The price cannot be negative"`.

Send `PUT http://localhost:8080/plants/8` with a body that has no `price` line at all. `400 Bad Request`, `"field": "price"`, `"defaultMessage": "A plant needs a price"`. Nothing was saved in any of the three: `GET http://localhost:8080/plants` still shows the same eight plants.

Commit and push: "feat: refuse a plant with bad data"

## Step 19 - No two plants with the same name

### Type this

In `PlantRepository`, add a second finder method under `findByCategory`:

```java

    // SELECT ... WHERE name = ?, answered with true or false
    boolean existsByName(String name);
```

In `PlantService`, replace the start of `create`, so the whole method looks like this:

```java
    // Returns null when a plant with this name already exists
    public Plant create(Plant plant) {
        if (plantRepository.existsByName(plant.getName())) {
            return null;
        }
        // id 0 means "new": save inserts a row and MySQL gives the real id
        plant.setPlantId(0);
        return plantRepository.save(plant);
    }
```

In `PlantController`, add the check to `create`, so the whole method looks like this:

```java
    // POST /plants with a plant in the body
    @PostMapping
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
        Plant saved = plantService.create(plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A plant named " + plant.getName() + " already exists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
```

### What is happening

- `existsByName` is a finder that starts with `existsBy` instead of `findBy`: it answers `true` or `false` instead of rows.
- The service does the check and says "refused" with `null`, the same way `update` says "not found". The controller turns that `null` into the right status.
- 409 Conflict is the status for a request that is well formed but clashes with what is already there. It is not a 400: the body broke no rule, the shop already has that plant.
- The check comes before `save`, so a refused plant never reaches the table.

### Run it

```text
POST http://localhost:8080/plants
```

with a name the shop already has:

```json
{
  "name": "Boston Fern",
  "category": "Fern",
  "price": 18.50,
  "stock": 3,
  "petSafe": true
}
```

`409 Conflict`:

```json
{
  "timestamp": "2026-12-12T00:26:20.585Z",
  "status": 409,
  "error": "Conflict",
  "message": "A plant named Boston Fern already exists",
  "path": "/plants"
}
```

Then a new one:

```json
{
  "name": "Spider Plant",
  "category": "Tropical",
  "price": 11.00,
  "stock": 9,
  "petSafe": true
}
```

`201 Created`:

```json
{
  "plantId": 10,
  "name": "Spider Plant",
  "category": "Tropical",
  "price": 11.00,
  "stock": 9,
  "petSafe": true
}
```

The id is 10, not 9: MySQL never gives a number twice, even after the Aloe Vera was deleted.

Commit and push: "feat: refuse a second plant with the same name"

## Check your history

Open the repository on GitHub and look at its commit list. It should show 19 commits, one per step, with the messages from this guide, newest first. Every message starts with a type and a colon: `chore` for the three setup steps, `refactor` for the service in Step 4, which changed no answer, and `feat` for the rest. Open any commit to see exactly what that step changed.

## What you built

- A Spring Boot project from Spring Initializr, and the main class that starts it: Step 1.
- A model class and a controller that answers GET with JSON: Steps 2 and 3.
- A service handed to the controller by constructor injection, and Insomnia: Step 4.
- The connection to MySQL, an entity with `@Table` and `@Column`, and a table made by Hibernate: Steps 5 to 7.
- A repository, and the API reading real rows: Step 8.
- One plant by id with `@PathVariable`, and an honest 404: Steps 9 and 10.
- Create with POST and 201, update with PUT and 200, delete with DELETE and 204: Steps 11 to 13.
- A finder method, then a search with four optional filters in a stream: Steps 14 to 17.
- Validation with a 400, and a 409 for a name that exists: Steps 18 and 19.

## Challenges

Optional. Do each one in a new project (copy the code in), so this repository stays as it is.

1. `GET /plants/0` and `GET /plants/-3` answer `400 Bad Request` with your own message, "The id must be 1 or more". (`ResponseStatusException` with `HttpStatus.BAD_REQUEST`)
2. `GET /plants?inStock=true` returns only the plants with a stock above 0, and works together with the other filters. Which plant disappears from `GET /plants?category=Fern&inStock=true`?
3. `GET /plants?sort=price` returns the plants from the cheapest to the most expensive, and `?sort=name` from A to Z, both together with the filters. (`sorted` with `Comparator.comparing`)
4. A PUT that renames a plant to the name of another plant answers `409 Conflict` and changes nothing. Careful: a PUT that keeps its own name must still work.
5. Send the same PUT twice, then the same POST twice. Write down what differs in the table after each pair, and say why in one sentence.

## Pages that help

- [The New Project Wizard](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/30-the-project-wizard.html): the name, group, artifact and package you fill in, as in Step 1.
- [Follow a Request](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/04-follow-a-request.html): `localhost`, the port and the program that answers, as in Step 1.
- [What a Controller Is](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/36-what-a-controller-is.html): the class that receives requests and decides the answer, as in Step 3.
- [Three Annotations](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/37-three-annotations.html): `@RestController`, `@RequestMapping` and `@GetMapping` together, as in Step 3.
- [From Object to JSON](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/39-from-object-to-json.html): the getters that become the keys of the JSON, as in Steps 2 and 3.
- [Build a Request](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/09-build-a-request.html): method, address and body, and the status that comes back, as in Step 4 and Steps 11 to 13.
- [Constructor Injection](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/49-constructor-injection.html): the service handed to the controller through its constructor, as in Step 4.
- [The Connection Address](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/55-the-connection-address.html): the `spring.datasource` lines and what each part of the address means, as in Step 5.
- [What Makes an Entity](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/59-what-makes-an-entity.html): the annotations that tie a class to a table, as in Step 6.
- [An Interface, and Spring Writes the Class](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/65-an-interface-spring-writes.html): a repository you only declare, as in Step 8.
- [The Id in the Path](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/70-the-id-in-the-path.html): `{id}` in the address handed to the method with `@PathVariable`, as in Step 9.
- [An Honest 404](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/73-an-honest-404.html): a missing id answered with 404 and a message, as in Step 10.
- [JSON Becomes a Game](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/76-json-becomes-a-game.html): how `@RequestBody` turns the JSON body into an object, as in Step 11.
- [Save: Insert or Update?](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/78-save-insert-or-update.html): why `save` inserts a row when the id is 0 and updates it otherwise, as in Steps 11 and 12.
- [An Answer Whose Status You Choose](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/79-an-answer-whose-status-you-choose.html): `ResponseEntity` and the 201 of a create, as in Step 11.
- [JSON Fixer](https://raymaroun.github.io/yearup-java-fall2026/week-10/games/json-fixer.html): the JSON bodies you send with POST and PUT, as in Step 11.
- [Load, Copy, Save](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/81-load-copy-save.html): the three moves of an update, as in Step 12.
- [DELETE and 204](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/84-delete-and-204.html): a delete that answers 204, or 404 when there is nothing to delete, as in Step 13.
- [Name the Address](https://raymaroun.github.io/yearup-java-fall2026/week-10/games/name-the-address.html): plural nouns, the id in the path, filters in the query string, as in Steps 9 and 14.
- [Build a Finder](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/88-build-a-finder.html): a repository method name turned into a query, and the startup error for a field that does not exist, as in Step 14.
- [The Same Address, a Shorter List](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/91-the-same-address-a-shorter-list.html): optional filters switched on and off on one address, as in Steps 15 to 17.
- [One Filter After Another](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/93-one-filter-after-another.html): a stream that runs every filter in turn, and a filter left out when its value is null, as in Steps 15 to 17.
- [Compare with compareTo](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/94-compare-with-compareto.html): comparing two prices, as in Step 16.
- [Take an Address Apart](https://raymaroun.github.io/yearup-java-fall2026/week-10/games/take-an-address-apart.html): the path and the query string of an address, as in Steps 14 to 17.
- [The Gates a Body Passes](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/97-the-gates-a-body-passes.html): the rules on the class and the 400 they give, as in Step 18.
- [@Valid On and Off](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/98-valid-on-and-off.html): what changes when `@Valid` is missing, as in Step 18.
- [Read the 400](https://raymaroun.github.io/yearup-java-fall2026/week-10/visuals/99-read-the-400.html): the field and the message in a refused body, as in Step 18.

## Final files

These are the files after Step 19. Compare yours with them line by line and fix any difference.

`src/main/java/com/pluralsight/plantshop/PlantShopApplication.java`

```java
package com.pluralsight.plantshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The starting point of the Plant Shop API.
// Spring looks for our classes in this package and below, nowhere else.
@SpringBootApplication
public class PlantShopApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlantShopApplication.class, args);
	}

}
```

`src/main/java/com/pluralsight/plantshop/models/Plant.java`

```java
package com.pluralsight.plantshop.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

// One plant the shop sells. One object is one row of the plants table.
@Entity
@Table(name = "plants")
public class Plant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plant_id")
    private int plantId;

    @NotBlank(message = "A plant needs a name")
    @Column(name = "name")
    private String name;

    @NotBlank(message = "A plant needs a category")
    @Column(name = "category")
    private String category;

    @NotNull(message = "A plant needs a price")
    @Min(value = 0, message = "The price cannot be negative")
    @Column(name = "price")
    private BigDecimal price;

    @Min(value = 0, message = "The stock cannot be negative")
    @Column(name = "stock")
    private int stock;

    @Column(name = "pet_safe")
    private boolean petSafe;

    public Plant() {
    }

    public Plant(int plantId, String name, String category, BigDecimal price, int stock, boolean petSafe) {
        this.plantId = plantId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.petSafe = petSafe;
    }

    public int getPlantId() {
        return plantId;
    }

    public void setPlantId(int plantId) {
        this.plantId = plantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public boolean isPetSafe() {
        return petSafe;
    }

    public void setPetSafe(boolean petSafe) {
        this.petSafe = petSafe;
    }
}
```

`src/main/java/com/pluralsight/plantshop/repository/PlantRepository.java`

```java
package com.pluralsight.plantshop.repository;

import com.pluralsight.plantshop.models.Plant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Reads and writes the plants table. Spring writes the class behind this interface.
public interface PlantRepository extends JpaRepository<Plant, Integer> {
    // Spring reads the name and writes: SELECT ... WHERE category = ?
    List<Plant> findByCategory(String category);

    // SELECT ... WHERE name = ?, answered with true or false
    boolean existsByName(String name);
}
```

`src/main/java/com/pluralsight/plantshop/service/PlantService.java`

```java
package com.pluralsight.plantshop.service;

import com.pluralsight.plantshop.models.Plant;
import com.pluralsight.plantshop.repository.PlantRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

// Does the work for plants, so the controller only handles requests and answers.
@Service
public class PlantService {
    private final PlantRepository plantRepository;

    // Spring creates the repository and hands it over here
    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    public List<Plant> getAll() {
        return plantRepository.findAll();
    }

    // Every filter that is null is skipped
    public List<Plant> search(String category, BigDecimal minPrice, BigDecimal maxPrice, Boolean petSafe) {
        List<Plant> plants;
        if (category == null) {
            plants = getAll();
        } else {
            plants = plantRepository.findByCategory(category);
        }

        return plants.stream()
                .filter(plant -> minPrice == null || plant.getPrice().compareTo(minPrice) >= 0)
                .filter(plant -> maxPrice == null || plant.getPrice().compareTo(maxPrice) <= 0)
                .filter(plant -> petSafe == null || plant.isPetSafe() == petSafe)
                .collect(Collectors.toList());
    }

    // Returns null when there is no plant with this id
    public Plant getById(int id) {
        return plantRepository.findById(id).orElse(null);
    }

    // Returns null when a plant with this name already exists
    public Plant create(Plant plant) {
        if (plantRepository.existsByName(plant.getName())) {
            return null;
        }
        // id 0 means "new": save inserts a row and MySQL gives the real id
        plant.setPlantId(0);
        return plantRepository.save(plant);
    }

    // Returns null when there is no plant with this id
    public Plant update(int id, Plant plant) {
        Plant existing = plantRepository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setName(plant.getName());
        existing.setCategory(plant.getCategory());
        existing.setPrice(plant.getPrice());
        existing.setStock(plant.getStock());
        existing.setPetSafe(plant.isPetSafe());
        return plantRepository.save(existing);
    }

    public void delete(int id) {
        plantRepository.deleteById(id);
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
    public List<Plant> getAll(@RequestParam(required = false) String category,
                              @RequestParam(required = false) BigDecimal minPrice,
                              @RequestParam(required = false) BigDecimal maxPrice,
                              @RequestParam(required = false) Boolean petSafe) {
        return plantService.search(category, minPrice, maxPrice, petSafe);
    }

    // GET /plants/3
    @GetMapping("/{id}")
    public Plant getById(@PathVariable int id) {
        Plant plant = plantService.getById(id);
        if (plant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return plant;
    }

    // POST /plants with a plant in the body
    @PostMapping
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
        Plant saved = plantService.create(plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A plant named " + plant.getName() + " already exists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /plants/3 with the new values of every field in the body
    @PutMapping("/{id}")
    public Plant update(@PathVariable int id, @Valid @RequestBody Plant plant) {
        Plant saved = plantService.update(id, plant);
        if (saved == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No plant with id " + id);
        }
        return saved;
    }

    // DELETE /plants/3
    @DeleteMapping("/{id}")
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
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>
```

`plants-data.sql`

```sql
-- Sample plants for the Plant Shop API
USE plantshop;

INSERT INTO plants (name, category, price, stock, pet_safe)
VALUES ('Boston Fern', 'Fern', 18.50, 12, TRUE),
       ('Snake Plant', 'Tropical', 24.00, 8, FALSE),
       ('Echeveria', 'Succulent', 7.25, 30, TRUE),
       ('Monstera', 'Tropical', 39.99, 5, FALSE),
       ('Maidenhair Fern', 'Fern', 15.00, 0, TRUE),
       ('Jade Plant', 'Succulent', 12.75, 20, FALSE),
       ('Calathea', 'Tropical', 29.50, 6, TRUE);
```
