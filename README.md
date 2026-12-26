# Online Shop - Software Design Principles (Phase 3)

A console-based online shop written in Java. Customers can browse, search and filter products, manage a cart, place orders, pay through a simulated payment gateway and review the products they bought. Admins manage categories, products, inventory and orders.

- **Phase 1:** domain model and first version of the code
- **Phase 2:** UML models and refactoring based on the SOLID principles
- **Phase 3 (current):** layered architecture `Controller -> Service -> Repository`. No new features were added.

- **Course:** Software Design Principles (اصول طراحی نرم‌افزار), Amirkabir University of Technology, Faculty of Mathematics and Computer Science
- **Semester:** first semester of 1405-1406

## Team

| Name | Student ID | GitHub |
|---|---|---|
| Nastaran Afsari (نسترن افسری) | 40212004 | [@NastaranAfsari](https://github.com/NastaranAfsari) |

This is a single-member project. As agreed with the head TA, pull requests were merged without a review by a second member.

## Package structure

```
OnlineShop/
├── src/main/java/shop/
│   ├── Main.java          # creates all objects, connects the layers, adds sample data
│   ├── controller/        # reads and checks input, calls services, shows results
│   ├── service/           # carries out the use cases and checks the application rules
│   ├── repository/        # repository interfaces and in-memory implementations
│   └── model/             # entities, value objects, enums, shared validation
├── src/test/java/shop/    # unit tests (JUnit 5)
├── lib/                   # JUnit library, used only by the tests
├── docs/
│   ├── diagrams/          # Phase 1 diagrams
│   ├── phase2/            # Phase 2 UML diagrams and design document
│   └── phase3/            # layer design, repository operations, Phase 3 document
├── run.sh                 # compile and run
└── run-tests.sh           # compile and run the tests
```

## Layers

```
Controller  ->  Service  ->  Repository (interface)  <-  InMemory...Repository
```

| Layer | Example | Task |
|---|---|---|
| Controller | `OrderController` | Checks that the input has the format of an ID, calls the service, shows the order |
| Service | `OrderService` | Decides whether this customer may see the order |
| Repository | `OrderRepository` | Searches for the order; an empty result means it does not exist, a `DataAccessException` means the search failed |

- Controllers never use a repository.
- Services receive repository **interfaces** through the constructor.
- `Main` creates one instance of each repository and shares it between the services.

More details:
- [Layer design: responsibilities per use case](docs/phase3/layer-design.md)
- [Repository operations and their meaning](docs/phase3/repository-operations.md)
- [Phase 3 document (PDF, Persian)](docs/phase3/OnlineShop-Phase3-Document.pdf)

The [UML diagrams](docs/phase2/diagrams) and the [Phase 2 design document](docs/phase2/OnlineShop-Phase2-Design-Document.pdf) (SOLID refactoring) show the code at the end of Phase 2.

## How to run

Requirement: **JDK 17 or newer**.

**IntelliJ IDEA**
1. Open the `OnlineShop` folder as a project.
2. Open `src/main/java/shop/Main.java` and click the green ▶ button next to `public class Main`.
3. Use the menu in the Run window.

**Terminal (Linux, macOS or Git Bash on Windows)**
```bash
bash run.sh
```

**Windows PowerShell**
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName
java -cp out shop.Main
```

**Demo accounts**

| Role | Email | Password |
|---|---|---|
| Admin | admin@shop.com | admin123 |
| Customer | ali@shop.com | 123456 |

Data is kept in memory, so every run starts with the same sample data. During payment the program asks whether the simulated gateway should approve it, so success and failure can both be tried.

## How to run the tests

In IntelliJ IDEA, right-click `src/test/java` and choose **Run 'All Tests'**. In a terminal on Linux or macOS:

```bash
bash run-tests.sh
```

## Git workflow

- `main`: stable, final version
- `develop`: integration branch
- `member-1`: personal branch, created from `develop`
- `feature/*`: one branch per layer or feature, created from `member-1` and merged back into it through a pull request

Feature branches are never merged directly into `develop` or `main`. Commit messages follow `<type>: <short summary>` with the types `init`, `feat`, `fix`, `style`, `refactor`, `docs`, `test` and `chore`.
