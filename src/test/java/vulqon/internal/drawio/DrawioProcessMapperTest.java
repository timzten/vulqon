package vulqon.internal.drawio;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import io.github.timzten.vulqon.drawio.generated.MxGraphModelType;
import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.core.elements.ConnectionElement;
import vulqon.internal.core.elements.DecisionElement;
import vulqon.internal.core.elements.EndElement;
import vulqon.internal.core.elements.ProcessElement;
import vulqon.internal.core.elements.StartElement;
import vulqon.internal.core.elements.TaskElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static vulqon.testutil.DrawioTestData.cell;
import static vulqon.testutil.DrawioTestData.diagram;
import static vulqon.testutil.DrawioTestData.graphWith;
import static vulqon.testutil.DrawioTestData.object;
import static vulqon.testutil.DrawioTestData.rootWith;

class DrawioProcessMapperTest {
    private static DrawioProcessMapper mapper;

    @BeforeAll
    static void setUpParser() {
        mapper = new DrawioProcessMapper();
    }

    @Test
    void toProcessDefinition_shouldMapDiagramMetadata() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith()));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals("process-1", definition.id());
        assertEquals("Approval", definition.name());
        assertTrue(definition.elements().isEmpty());
    }

    @Test
    void toProcessDefinition_shouldMapStartElement() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("start-1", "Start", null, "type", "start")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(StartElement.class, definition.elements().getFirst());
        assertEquals("start-1", element.getId());
        assertEquals("Start", element.getLabel());
        assertEquals("start", element.getType());
    }

    @Test
    void toProcessDefinition_shouldMapEndElement() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("end-1", "Approved", null, "type", "end")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(EndElement.class, definition.elements().getFirst());
        assertEquals("end-1", element.getId());
        assertEquals("Approved", element.getLabel());
        assertEquals("end", element.getType());
    }

    @Test
    void toProcessDefinition_shouldMapTaskElement() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("task-1", "Review request", null,
                        "type", "task",
                        "className", "com.example.ReviewTask",
                        "data", "{\"requestId\":\"abc-123\"}")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(TaskElement.class, definition.elements().getFirst());
        assertEquals("task-1", element.getId());
        assertEquals("Review request", element.getLabel());
        assertEquals("task", element.getType());
        assertEquals("com.example.ReviewTask", element.getClassName());
        assertEquals("{\"requestId\":\"abc-123\"}", element.getData());
    }

    @Test
    void toProcessDefinition_shouldMapProcessData() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("process-2", "Run sub-process", null,
                        "type", "process",
                        "data", "{\"source\":\"review\"}")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(ProcessElement.class, definition.elements().getFirst());
        assertEquals("{\"source\":\"review\"}", element.getData());
    }

    @Test
    void toProcessDefinition_shouldMapDecisionElement() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("decision-1", "Approved?", null, "type", "decision")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(DecisionElement.class, definition.elements().getFirst());
        assertEquals("decision-1", element.getId());
        assertEquals("Approved?", element.getLabel());
        assertEquals("decision", element.getType());
    }

    @Test
    void toProcessDefinition_shouldMapConnectionElement() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("connection-1", "Continue", cell("task-1", "end-1"),
                        "type", "connection",
                        "condition", "approved",
                        "isDefault", "true")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertEquals(1, definition.elements().size());
        var element = assertInstanceOf(ConnectionElement.class, definition.elements().getFirst());
        assertEquals("connection-1", element.getId());
        assertEquals("Continue", element.getLabel());
        assertEquals("connection", element.getType());
        assertEquals("task-1", element.getSource());
        assertEquals("end-1", element.getTarget());
        assertEquals("approved", element.getCondition());
        assertTrue(element.isDefault());
    }

    @Test
    void toProcessDefinition_shouldIgnoreElementsWithoutSupportedType() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("missing-type", "Unknown", null),
                object("unknown-type", "Unknown", null, "type", "unknown")
        )));

        // Act
        ProcessDefinition definition = mapper.toProcessDefinition(diagram);

        // Assert
        assertTrue(definition.elements().isEmpty());
    }

    @Test
    void toProcessDefinition_shouldThrow_whenDiagramIsNull() {
        // Act
        // Assert
        assertThrows(NullPointerException.class, () -> mapper.toProcessDefinition(null));
    }

    @Test
    void toProcessDefinition_shouldThrow_whenDiagramIdIsMissing() {
        // Arrange
        var nullId = diagram(null, "Approval");
        var blankId = diagram("  ", "Approval");

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> mapper.toProcessDefinition(nullId));
        assertThrows(IllegalArgumentException.class, () -> mapper.toProcessDefinition(blankId));
    }

    @Test
    void toProcessDefinition_shouldThrow_whenGraphModelIsMissing() {
        // Arrange
        var diagram = diagram("process-1", "Approval");

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> mapper.toProcessDefinition(diagram));
    }

    @Test
    void toProcessDefinition_shouldThrow_whenGraphRootIsMissing() {
        // Arrange
        var diagram = diagram("process-1", "Approval", new MxGraphModelType());

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> mapper.toProcessDefinition(diagram));
    }

    @Test
    void toProcessDefinition_shouldThrow_whenConnectionHasNoMxCell() {
        // Arrange
        var diagram = diagram("process-1", "Approval", graphWith(rootWith(
                object("connection-1", "Continue", null,
                        "type", "connection")
        )));

        // Act
        // Assert
        assertThrows(IllegalArgumentException.class, () -> mapper.toProcessDefinition(diagram));
    }
}