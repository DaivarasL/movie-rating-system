# Movie Rating System

A Spring Boot web application that lets users browse movies, add new movies, and submit
star ratings/reviews for them. Built as a homework project to demonstrate a layered Spring
architecture (Controller → Service → Repository → Domain/DTO), automated testing, CI with
Jenkins, and static analysis with SonarQube/SonarCloud.

## 1. Idea / Domain

- **Movie**: title, genre, release year, director.
- **Rating**: reviewer name, score (1-5), optional comment, linked to a movie.
- A movie's **average score** and **rating count** are computed on the fly from its ratings.

Two ways to use the app are provided:

- A **REST API** (`/api/movies`, `/api/movies/{id}/ratings`) for programmatic access.
- A simple **server-rendered web UI** (Thymeleaf, `/`) for browsing/adding movies and ratings
  in a browser — useful for the live demo.

## 2. Tech Stack

| Concern            | Choice                                   |
|---------------------|-------------------------------------------|
| Language / Build    | Java 17, Maven                            |
| Framework           | Spring Boot 3 (Web, Data JPA, Validation, Thymeleaf) |
| Database            | H2 in-memory                              |
| Unit tests          | JUnit 5, Mockito, AssertJ                 |
| Integration tests   | Spring Boot Test + MockMvc                |
| Coverage            | JaCoCo (enforced ≥ 70% line coverage on `service` package) |
| CI                  | Jenkins (`Jenkinsfile`)                   |
| Code quality        | SonarQube / SonarCloud                    |

## 3. Project Structure

```
src/main/java/com/daivaras/movierating/
  ├── MovieRatingSystemApplication.java   # Spring Boot entry point
  ├── domain/        # JPA entities: Movie, Rating
  ├── dto/           # Request/response DTOs (MovieRequest, MovieResponse, RatingRequest, RatingResponse)
  ├── repository/    # Spring Data JPA repositories
  ├── service/       # Business logic: MovieService, RatingService
  ├── controller/    # MovieController & RatingController (REST), WebController (Thymeleaf UI)
  └── exception/     # ResourceNotFoundException + @RestControllerAdvice error handling
src/main/resources/
  ├── application.properties
  ├── data.sql                 # seed data (3 movies + 4 ratings)
  ├── templates/                # Thymeleaf views (index.html, movie-details.html)
  └── static/css/style.css
src/test/java/com/daivaras/movierating/
  ├── service/       # Unit tests (Mockito) for MovieService & RatingService
  └── controller/    # Integration tests (MockMvc + real Spring context + H2)
Jenkinsfile          # CI pipeline: build, test, JaCoCo coverage, SonarQube, package
```

## 4. Running the App

```bash
mvn spring-boot:run
```

Then open:

- Web UI: <http://localhost:8080/>
- REST API: <http://localhost:8080/api/movies>
- H2 console (dev only): <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:moviedb`, user `sa`, empty password)

### Demo-able functions (for the presentation)

1. **Add a movie** — via the web form on `/` or `POST /api/movies`.
2. **Rate a movie** — open a movie's detail page and submit a rating, or `POST /api/movies/{id}/ratings`; the average score updates immediately.
3. Bonus: search/filter movies by title or genre from the home page, delete a movie, delete a rating.

### Example REST calls

```bash
# Create a movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Interstellar","genre":"Sci-Fi","releaseYear":2014,"director":"Christopher Nolan"}'

# Rate it (replace {id} with the id returned above)
curl -X POST http://localhost:8080/api/movies/{id}/ratings \
  -H "Content-Type: application/json" \
  -d '{"reviewerName":"Alice","score":5,"comment":"Loved it!"}'

# List movies with computed average score
curl http://localhost:8080/api/movies
```

## 5. Running Tests & Coverage

```bash
mvn test      # unit + integration tests
mvn verify    # tests + JaCoCo coverage report + coverage threshold check
```

- HTML coverage report: `target/site/jacoco/index.html`
- The build fails (`mvn verify`) if line coverage in `com.daivaras.movierating.service` drops below 70%.
- Current coverage: **service layer 100% line coverage**, overall project ≈ 80% instruction coverage.

## 6. Jenkins Setup

1. Install the **Pipeline**, **Maven Integration**, **JaCoCo**, and **SonarQube Scanner** Jenkins plugins.
2. Configure a JDK 17 installation named `JDK 17` and a Maven installation named `Maven 3.9`
   under *Manage Jenkins → Tools* (or rename the ones referenced in the `Jenkinsfile`).
3. Create a new **Pipeline** job pointing at this repository/branch (`feature/movie-rating-app`),
   using "Pipeline script from SCM" with the `Jenkinsfile` at the repo root.
4. (Optional, for the Sonar stage) Configure a SonarQube server under
   *Manage Jenkins → System → SonarQube servers* named `SonarQube`, and add the
   `SONAR_AUTH_TOKEN` credential. If no Sonar server is configured, that stage is skipped automatically.
5. Run the job — it will: checkout → compile → run unit & integration tests (publishing
   JUnit results) → run JaCoCo coverage check → optionally run SonarQube analysis → package the jar.

## 7. SonarQube / SonarCloud Analysis

Run locally against a SonarQube server (e.g. `docker run -p 9000:9000 sonarqube:community`):

```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=movie-rating-system \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=<your-token>
```

Or against SonarCloud:

```bash
mvn clean verify sonar:sonar \
  -Dsonar.projectKey=<your-org>_movie-rating-system \
  -Dsonar.organization=<your-org> \
  -Dsonar.host.url=https://sonarcloud.io \
  -Dsonar.token=<your-token>
```

The `pom.xml` already wires the JaCoCo XML report (`target/site/jacoco/jacoco.xml`) into
`sonar.coverage.jacoco.xmlReportPaths`, so the Sonar dashboard will display accurate test
coverage alongside code smells, bugs, and duplication metrics. Take a screenshot of the
resulting Sonar dashboard (Coverage %, Bugs, Code Smells, Duplications) for the presentation.

## 8. Git Workflow

- Application code lives on the `feature/movie-rating-app` branch.
- Naming conventions follow standard Java conventions (PascalCase classes, camelCase
  methods/fields, packages lower-case) and Spring best practices (constructor injection,
  layered architecture, DTOs at the API boundary, centralized exception handling).
