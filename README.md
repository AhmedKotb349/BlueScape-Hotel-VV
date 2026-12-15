# BlueScape Hotel Management System - Software Verification and Validation

![JUnit tests](../../actions/workflows/tests.yml/badge.svg)

Course project for **CSE4301 Software Verification and Validation**, Arab Academy for Science, Technology and Maritime Transport.
We audit the open-source Java program [Hotel-Management-Project-Java](https://github.com/shouryaj98/Hotel-Management-Project-Java) (`Main.java`, 588 lines) with the techniques of the course and report the defects we found.

**Instructor:** Dr. Hagar Hussein - **Teaching assistant:** Salma ElKady

## Team

| Name | Registration number |
|---|---|
| Ahmed Kotb | 232000349 |
| David Samir | 232000209 |
| Omar Essam | 241001994 |

## Results

| Measure | Result |
|---|---|
| Defects found | 12 (2 High, 6 Medium, 4 Low) |
| Control flow graph of `order()` | 13 nodes, 28 edges |
| Mutants | 13 generated, 12 killed, 1 equivalent |
| JUnit 5 tests | 19 run, 0 failures |
| Selenium IDE tests | 5 tests, 54 commands |

## Repository contents

| Path | Content |
|---|---|
| `reports/` | Milestone 1 report, Milestone 2 report and the complete report (DOCX) |
| `junit-project/` | Maven project with the 19 JUnit 5 tests for `order` / `addFood` |
| `hotel-app/` | JavaFX desktop application: the hotel system with the defects corrected |
| `selenium/` | Selenium IDE project (`.side`) with the login tests |
| `diagrams/` | `BlueScape_Diagrams.drawio` (all figures), `CFG_1_availability.drawio` and `CFG_2_order.drawio` (one file per control flow graph), and PNG exports |
| `screenshots/` | JUnit and Selenium IDE run screenshots and screens of the JavaFX application |
| `index.html` | Project presentation (English / Arabic) |

## Milestone 1 - Parts 1 to 5

1. Weakest precondition of the availability check, with loop invariant and variant
2. Control flow graph and graph coverage of `order` (node, edge, edge-pair, prime path, data-flow)
3. Input space partitioning and boundary value analysis
4. The nine testing types applied to the hotel system
5. Logic coverage (GACC, RACC, GICC, RICC, implicant coverage)

## Milestone 2 - Parts 6 to 8

6. Mutation testing of `order` / `addFood`, with RIPR analysis of each mutant
7. JUnit 5 tests
8. Selenium IDE login automation

## Run the JUnit tests

Requirements: JDK 17 and Maven 3.8 or newer.

```
cd junit-project
mvn test
```

The same tests run automatically on GitHub (Actions tab) at every commit.

## Run the hotel application

Requirements: JDK 17, Maven, and NetBeans with Scene Builder if you want to edit the screens.

```
cd hotel-app
mvn javafx:run
```

In NetBeans: File > Open Project > `hotel-app`, then Run. The screens are the `.fxml` files in `hotel-app/src/main/resources/com/bluescape/hotel/ui/`.

## Run the Selenium IDE tests

1. Install the Selenium IDE extension in Firefox or Chrome.
2. Open Selenium IDE and choose **Open an existing project**.
3. Select `selenium/BlueScape_Login_Automation.side`.
4. Run each test. They use https://practicetestautomation.com/practice-test-login/ (user `student`, password `Password123`).

## Presentation

Open `index.html` in a browser, or use the GitHub Pages link of this repository.
