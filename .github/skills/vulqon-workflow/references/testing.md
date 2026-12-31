# Testing workflows

## Structure

`registry.validate()` reports missing connections, decisions without a default, unreachable elements, invalid `data` and broken process links. Add it once per process directory. It requires a Vulqon version newer than 0.1.10; on older versions, check the rules in `SKILL.md` manually.

```java
class OrderProcessTest {
    private static ProcessRegistry registry;

    @BeforeAll
    static void loadProcesses() {
        registry = new ProcessRegistry();
        registry.loadDirectory(Path.of("src/main/resources/processes"));
    }

    @Test
    void diagramsAreValid() {
        registry.validate();
    }

    @Test
    void countsUpToTheLimit() {
        Integer result = registry.callProcess(ProcessNames.COUNT_TO_LIMIT)
                .withContextVar(ProcessVariables.COUNTER, 0)
                .withContextVar(ProcessVariables.LIMIT, 3)
                .andReturn(ProcessVariables.COUNTER, Integer.class);

        assertEquals(3, result);
    }
}
```

Prefer the `callProcess(...)` builder when starting a process with input variables and receiving a result. Use `startProcessInstanceByName(...)` or `startProcessInstanceById(...)` when the test or application needs to pass or inspect an existing `ProcessContext`.

`validate()` does not check that task classes exist or that conditions evaluate; execution tests cover that.

With the Spring Boot starter, use `@SpringBootTest`, inject the `ProcessRegistry` and load the directory if the application does not do so at startup.

## Coverage

- Use a separate test file for each task, for example `IncrementCounterTaskTest.java` for `IncrementCounterTask`. Implement the task's unit tests there, asserting its behavior given context variables.
- Process tests that take every decision branch, including each default.
- For loops, test zero or one iteration and several iterations.
- Failures the process is expected to produce throw `ProcessExecutionException`.
- Assert results in the context, not only that execution finished.
