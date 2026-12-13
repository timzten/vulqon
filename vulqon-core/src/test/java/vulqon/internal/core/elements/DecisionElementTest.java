package vulqon.internal.core.elements;

import org.junit.jupiter.api.Test;
import vulqon.api.exceptions.DecisionExecutionException;
import vulqon.api.ProcessContext;
import vulqon.internal.core.ProcessDefinition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DecisionElementTest {
    @Test
    void execute_shouldDoNothing() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var context = new ProcessContext();

        // Act & Assert
        assertDoesNotThrow(() -> decision.execute(context, null));
    }

    @Test
    void getNext_shouldUseFirstMatchingCondition() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var falseTarget = TaskElement.builder().id("false-target").build();
        var matchingTarget = TaskElement.builder().id("matching-target").build();
        var defaultTarget = TaskElement.builder().id("default-target").build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision").target("false-target").condition("number == 1").build(),
                ConnectionElement.builder()
                        .source("decision").target("matching-target").condition("number == 2").build(),
                ConnectionElement.builder()
                        .source("decision").target("default-target").isDefault(true).build(),
                falseTarget,
                matchingTarget,
                defaultTarget));
        var context = new ProcessContext();
        context.setVariable("number", 2);

        // Act
        var next = decision.getNext(process, context);

        // Assert
        assertSame(matchingTarget, next.orElseThrow());
    }

    @Test
    void getNext_shouldUseDefaultWhenNoConditionMatches() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var conditionalTarget = TaskElement.builder().id("conditional").build();
        var defaultTarget = TaskElement.builder().id("default").build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision").target("conditional").condition("number == 2").build(),
                ConnectionElement.builder()
                        .source("decision").target("default").isDefault(true).build(),
                conditionalTarget,
                defaultTarget));
        var context = new ProcessContext();
        context.setVariable("number", 1);

        // Act
        var next = decision.getNext(process, context);

        // Assert
        assertSame(defaultTarget, next.orElseThrow());
    }

    @Test
    void getNext_shouldReturnEmptyWhenNoConditionMatchesAndNoDefaultExists() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision").target("conditional").condition("false").build()));

        // Act
        var next = decision.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isEmpty());
    }

    @Test
    void getNext_shouldRejectInvalidCondition() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision").target("conditional").condition("number ==").build()));

        // Act & Assert
        assertThrows(DecisionExecutionException.class, () -> decision.getNext(process, new ProcessContext()));
    }

    @Test
    void getNext_shouldEvaluateMvelExpression() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var javascriptTarget = TaskElement.builder().id("javascript").build();
        var defaultTarget = TaskElement.builder().id("default").build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision")
                        .target("javascript")
                        .condition("number == 2 && number.toString() == '2'")
                        .build(),
                ConnectionElement.builder()
                        .source("decision").target("default").isDefault(true).build(),
                javascriptTarget,
                defaultTarget));
        var context = new ProcessContext();
        context.setVariable("number", 2);

        // Act
        var next = decision.getNext(process, context);

        // Assert
        assertSame(javascriptTarget, next.orElseThrow());
    }

    @Test
    void getNext_shouldRejectNonBooleanConditionResult() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision").target("target").condition("number").build()));
        var context = new ProcessContext();
        context.setVariable("number", 2);

        // Act & Assert
        var exception = assertThrows(
                DecisionExecutionException.class,
                () -> decision.getNext(process, context));
        assertTrue(exception.getMessage().contains("instead of a boolean"));
    }

    @Test
    void getNext_shouldIgnoreBlankConditionAndUseDefault() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var defaultTarget = TaskElement.builder()
                .id("default")
                .build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision")
                        .target("conditional")
                        .condition("   ")
                        .build(),
                ConnectionElement.builder()
                        .source("decision")
                        .target("default")
                        .isDefault(true)
                        .build(),
                defaultTarget));

        // Act
        var next = decision.getNext(process, new ProcessContext());

        // Assert
        assertSame(defaultTarget, next.orElseThrow());
    }

    @Test
    void getNext_shouldReturnEmptyWhenMatchingTargetDoesNotExist() {
        // Arrange
        var decision = DecisionElement.builder()
                .id("decision")
                .build();
        var process = new ProcessDefinition("process", "Test", List.of(
                decision,
                ConnectionElement.builder()
                        .source("decision")
                        .target("missing")
                        .condition("true")
                        .build()));

        // Act
        var next = decision.getNext(process, new ProcessContext());

        // Assert
        assertTrue(next.isEmpty());
    }
}
