package vulqon.internal.core;

import org.junit.jupiter.api.Test;
import vulqon.internal.core.elements.*;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProcessValidatorTest {

    @Test
    void acceptsDecisionLoopWithExit() {
        assertEquals(List.of(), validate(
                start(), task("t", "{\"a\":1}"), decision(), end(),
                connection("c1", "s", "t", null, false),
                connection("c2", "t", "d", null, false),
                connection("c3", "d", "t", "a < 2", false),
                connection("c4", "d", "e", null, true)));
    }

    @Test
    void reportsDeadEndAndDecisionWithoutDefault() {
        assertEquals(List.of(
                        "Element 'd' (decision) needs exactly one default connection",
                        "Connection 'c3' needs a condition or must be the default",
                        "Element 't' (task) needs exactly one outgoing connection but has 0",
                        "Element 't' (task) has no path to an end element"),
                validate(
                        start(), decision(), task("t", null), end(),
                        connection("c1", "s", "d", null, false),
                        connection("c2", "d", "t", "true", false),
                        connection("c3", "d", "e", "", false)));
    }

    @Test
    void reportsDanglingConnectionBadDataAndUnknownLink() {
        var process = ProcessElement.builder().id("p").type("process").link("data:page/id,missing").build();

        assertEquals(List.of(
                        "Connection 'c3' must link two process elements",
                        "Element 't' (task) data must be a JSON object",
                        "Element 'p' (process) does not link to a loaded process"),
                validate(
                        start(), task("t", "[1]"), process, end(),
                        connection("c1", "s", "t", null, false),
                        connection("c2", "t", "p", null, false),
                        connection("c4", "p", "e", null, false),
                        connection("c3", "e", null, null, false))
                        .stream().filter(error -> !error.contains("outgoing")).toList());
    }

    private static List<String> validate(BaseElement... elements) {
        return ProcessValidator.validate(new ProcessDefinition("id", "name", List.of(elements)), Set.of("id"));
    }

    private static StartElement start() {
        return StartElement.builder().id("s").type("start").build();
    }

    private static EndElement end() {
        return EndElement.builder().id("e").type("end").build();
    }

    private static DecisionElement decision() {
        return DecisionElement.builder().id("d").type("decision").build();
    }

    private static TaskElement task(String id, String data) {
        return TaskElement.builder().id(id).type("task").className("Task").data(data).build();
    }

    private static ConnectionElement connection(
            String id, String source, String target, String condition, boolean isDefault) {
        return ConnectionElement.builder().id(id).type("connection")
                .source(source).target(target).condition(condition).isDefault(isDefault).build();
    }
}
