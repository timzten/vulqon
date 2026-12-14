package vulqon.integration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.ProcessExecutionException;

import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkflowExecutionIT {
    private static ProcessRegistry registry;

    record WorkflowCase(
            String description,
            String processName,
            Map<String, Object> initialContext,
            Map<String, Object> expectedContext,
            Class<? extends Throwable> expectedException,
            String expectedExceptionMessage) {
    }

    @BeforeAll
    static void loadProcesses() {
        registry = new ProcessRegistry();
        registry.loadDirectory(Path.of("src/test/resources/integration"));
        registry.setLoggingEnabled(true);
    }

    static Stream<Arguments> workflowCases() {
        return Stream.of(
                // Reject a process name that is not present in the loaded diagrams
                workflowArguments(new WorkflowCase(
                        "Reject a process name that is not present in the loaded diagrams",
                        "Test 0",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "No process with name 'Test 0' is loaded")),
                // Load an empty process without producing execution variables
                workflowArguments(new WorkflowCase(
                        "Load an empty process without producing execution variables",
                        "Test 1",
                        Map.of(),
                        Map.of(),
                        null,
                        null)),
                // Execute a minimal process that connects start directly to end
                workflowArguments(new WorkflowCase(
                        "Execute a minimal process that connects start directly to end",
                        "Test 2",
                        Map.of(),
                        Map.of(),
                        null,
                        null)),
                // Reject a process name shared by multiple loaded diagrams
                workflowArguments(new WorkflowCase(
                        "Reject a process name shared by multiple loaded diagrams",
                        "Test 3",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "Multiple processes with name 'Test 3' are loaded")),
                // Execute a task that updates an existing context variable
                workflowArguments(new WorkflowCase(
                        "Execute a task that updates an existing context variable",
                        "Test 4",
                        Map.of("counter", 1),
                        Map.of("counter", 2),
                        null,
                        null)),
                // Apply task data from the diagram and add it to the process context
                workflowArguments(new WorkflowCase(
                        "Apply task data from the diagram and add it to the process context",
                        "Test 5",
                        Map.of(),
                        Map.of("counter", 2),
                        null,
                        null)),
                // Wrap an unavailable task class as a process execution exception
                workflowArguments(new WorkflowCase(
                        "Wrap an unavailable task class as a process execution exception",
                        "Test 6",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "Process 'lZ3FilI1KH0zlydjTXM8' failed at element 'JrBMWZ16hfIzAdy6FZol-3' (task)")),
                // Wrap a failing task as a process execution exception
                workflowArguments(new WorkflowCase(
                        "Wrap a failing task as a process execution exception",
                        "Test 7",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "Process 'P0LjDZw0DVAcu_aKr8mS' failed at element '-lOy8ojdcF4xNlLiMHoF-3' (task)")),
                // Wrap a failing decision condition as a process execution exception
                workflowArguments(new WorkflowCase(
                        "Wrap a failing decision condition as a process execution exception",
                        "Test 8",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "Process 'KXEyfznmlLY3YbvCp3hA' failed at element 'Eb5SZD7Vffzv-qNCeBck-7' (decision)")),
                // Execute a decision that evaluates to true and increments the counter
                workflowArguments(new WorkflowCase(
                        "Execute a decision that evaluates to true and increments the counter",
                        "Test 9",
                        Map.of("counter", 1),
                        Map.of("counter", 3),
                        null,
                        null)),
                // Execute a decision that evaluates to false uses the default connection and increments the counter
                workflowArguments(new WorkflowCase(
                        "Execute a decision that evaluates to false uses the default connection and increments the counter",
                        "Test 9",
                        Map.of("counter", 2),
                        Map.of("counter", 3),
                        null,
                        null)),
                // Execute a linked process that increments the counter twice
                workflowArguments(new WorkflowCase(
                        "Execute a linked process that increments the counter twice",
                        "Test 10",
                        Map.of("counter", 1),
                        Map.of("counter", 3),
                        null,
                        null)),
                // Wrap a failing linked process as a process execution exception
                workflowArguments(new WorkflowCase(
                        "Wrap a failing linked process as a process execution exception",
                        "Test 11",
                        Map.of(),
                        Map.of(),
                        ProcessExecutionException.class,
                        "Process 'qM3GtsJ-vCz7OWp8MyfQ' failed at element 'P3UsQjya1Ex2i5L5q-PN-3' (process)"))
        );
    }

    private static Arguments workflowArguments(WorkflowCase testCase) {
        return Arguments.of(testCase.description(), testCase);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("workflowCases")
    void shouldProduceExpectedResult(String description, WorkflowCase testCase) {
        var context = new ProcessContext();
        testCase.initialContext().forEach(context::setVariable);

        if (testCase.expectedException() == null) {
            registry.startProcessInstanceByName(testCase.processName(), context);

            assertEquals(testCase.expectedContext(), context.getVariables());
            return;
        }

        var exception = assertThrows(
                testCase.expectedException(),
                () -> registry.startProcessInstanceByName(testCase.processName(), context));

        assertEquals(testCase.expectedExceptionMessage(), exception.getMessage());
        assertEquals(testCase.expectedContext(), context.getVariables());
    }
}
