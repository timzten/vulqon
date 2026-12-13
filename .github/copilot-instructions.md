# Project Description

Vulqon is a Java workflow engine that loads and executes process diagrams created in draw.io / diagrams.net. Workflows consist of start, end, task, and decision elements, along with connections. Custom tasks are implemented as Java classes using `ProcessTask`. The repository contains the Maven modules `vulqon-core` (API, parser, and runtime) and `vulqon-examples` (sample workflow and tasks).

# Tech Stack

- Java 21
- Maven multi-module project
- JUnit Jupiter and Mockito for testing
- Jackson, Jakarta XML Binding (JAXB), ClassGraph, and MVEL in the core module
- GitHub Actions for CI; the CI workflow runs `mvn --batch-mode --no-transfer-progress verify`

# Conventions

- Production code lives under `src/main/java`, and tests under `src/test/java`; test packages mirror the packages of the code being tested.
- Write tests with JUnit Jupiter. Mockito is available for test doubles.
- Add or update relevant tests when changing behavior.
- Before completing a code change, run at least `mvn verify` when the change and environment allow it.
- Keep changes limited to the affected Maven module where possible, and follow existing project patterns.

# Workflow

- Always use **Conventional Commits** when working with Git. Use one of these types: `feat`, `fix`, `docs`, `chore`, `refactor`, `test`, or `style`.
- Write commit messages in **English**.
- **Never push without explicit confirmation.** Ask for confirmation before every `git push`; prior approval does not authorize later pushes.