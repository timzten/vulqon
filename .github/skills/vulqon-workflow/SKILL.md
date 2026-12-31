---
name: vulqon-workflow
description: Plan, build and test Vulqon workflows. Use when creating or changing .drawio process diagrams or ProcessTask implementations in a project that depends on vulqon-core or vulqon-spring-boot-starter.
---

# Developing Vulqon workflows

Work through the steps in order. Follow the host project's conventions for packages, directories and tests.

## 1. Plan in draw.io

The plan is the executable diagram itself. Do not draw it in Mermaid, ASCII or any other notation.

- Create or edit the `.drawio` file as described in [references/elements.md](references/elements.md), including the intended `className`, `data`, conditions and default connections. Keep existing IDs, styles and positions when editing.
- Plan the process architecture so processes linked by a Process element are in the same `.drawio` file, each on its own diagram page.
- Define task boundaries using the criteria in [Tasks](#3-tasks) before placing the task elements.
- Follow every rule in [references/layout.md](references/layout.md) and run its geometry check before showing the diagram. A readable diagram is a requirement, not a nicety.
- Do not write Java code or tests yet.
- Tell the user the file path so they can open it in draw.io (desktop app or IDE plugin).
- If a draw.io MCP server is available, also open the diagram with it, for example with `open_drawio_xml`. That opens a copy: changes made there count only after the user saves them to the project file.
- In chat, list the tasks (responsibility, variables read and written) and the process variables (name, Java type, who provides the initial value).

## 2. Review

Wait for the user's approval unless they explicitly request skipping the diagram review. Apply requested changes to the same file. The user may edit the diagram too, so re-read the file before continuing; it is the source of truth. If the flow has to change later, update the diagram and ask again unless the user has requested skipping diagram reviews.

## 3. Tasks

Implement one `ProcessTask` per distinct task, and reuse existing tasks where possible.

After the diagram review is approved or skipped, implement the first task and its task-specific unit tests and run those tests. Unless the user explicitly requests skipping task implementation review, show the implementation and test file paths, ask whether the implementation is acceptable and wait for approval. Apply requested changes before asking again. Then implement the remaining tasks and their tests.

Design tasks as narrow, cohesive and reusable building blocks:

- Give each task one clearly named business or technical responsibility with a meaningful outcome. Separate independent responsibilities, such as validating an order, calculating its total and sending a confirmation.
- Name each task class and its Java file with a meaningful name followed by the `Task` suffix, for example `IncrementCounterTask.java` for `IncrementCounterTask`.
- Organize task classes into logical subpackages and directories by domain or responsibility instead of placing all tasks in one directory. Follow the host project's package conventions and mirror the packages in tests.
- Keep operations that belong together to achieve that outcome in the same task; do not split every method call or trivial operation into its own diagram element.
- Put sequencing, branching and repetition in the diagram, not in a task that orchestrates an entire workflow. Use Decisions for process routing.
- Define each task's required context variables, outputs and side effects explicitly. Read and write only what the task needs, so its contract can be understood and tested independently.
- Prefer existing tasks with the same responsibility and compatible contract. Avoid workflow-specific assumptions in reusable tasks, but do not add speculative configuration or abstractions solely for reuse.

After the diagram review is approved or skipped, put process variable names and process names in separate Java constants classes, reusing existing classes where appropriate. Use their `public static final String` constants throughout Java code and tests instead of hardcoded names. The diagram remains the source of truth: its process names, variable names in `data` and conditions, and the constants must match.

For example, define these in separate files:

```java
public final class ProcessVariables {
    public static final String COUNTER = "counter";
    public static final String LIMIT = "limit";

    private ProcessVariables() {}
}
```

```java
public final class ProcessNames {
    public static final String COUNT_TO_LIMIT = "Count to limit";

    private ProcessNames() {}
}
```

```java
public class IncrementCounterTask implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        Integer counter = context.getVariable(ProcessVariables.COUNTER, Integer.class);
        context.setVariable(ProcessVariables.COUNTER, counter + 1);
    }
}
```

- Keep tasks stateless; per-execution state belongs in the `ProcessContext`.
- The task element's `className` is the fully qualified class name. With the Spring Boot starter, annotate the task with `@Component("name")` and use the bean name.

## 4. Tests

Create a separate test file for each task and implement that task's unit tests alongside the task, reusing an existing task-specific test file where available. After the first task's review is approved or skipped, add the process tests. Follow [references/testing.md](references/testing.md).

## 5. Verify

Run the project's build (for example `mvn verify`) and fix all failures. Report what was built and tested.

## Rules

- Exactly one Start element per process.
- Every element except End has exactly one outgoing connection; only Decisions have several.
- Every Decision has exactly one default connection; every other outgoing connection has a condition. Without a matching path, the engine stops silently.
- Every element is reachable from Start and has a path to End.
- There is no parallel execution, timer, event or user-task element. Say so instead of inventing one.
- Diagram names and IDs are unique across all loaded files.
- Diagrams can execute Java classes and MVEL expressions: never build them from untrusted input.
- When starting a process from application or test code, prefer `ProcessRegistry.callProcess(...)` with `withContextVar(...)` and `andReturn(...)` when the call can be expressed as input variables plus a returned result.
- Use `startProcessInstanceByName(...)` or `startProcessInstanceById(...)` only when an existing `ProcessContext` must be passed or inspected, or when a process must be started by ID.
