package vulqon.internal.drawio;

import io.github.timzten.vulqon.drawio.generated.DiagramType;
import io.github.timzten.vulqon.drawio.generated.UserObjectType;
import jakarta.xml.bind.JAXBElement;
import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.core.elements.*;

import javax.xml.namespace.QName;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DrawioProcessMapper {
    private static final QName TYPE_ATTRIBUTE = QName.valueOf("type");
    private static final QName CONDITION_ATTRIBUTE = QName.valueOf("condition");
    private static final QName DEFAULT_ATTRIBUTE = QName.valueOf("isDefault");
    private static final QName CLASS_NAME_ATTRIBUTE = QName.valueOf("className");
    private static final QName DATA_ATTRIBUTE = QName.valueOf("data");

    public ProcessDefinition toProcessDefinition(DiagramType diagram) {
        Objects.requireNonNull(diagram, "diagram must not be null");

        var id = requireProcessId(diagram);
        var elements = mapElements(diagram);
        return new ProcessDefinition(id, diagram.getName(), elements);
    }

    private String requireProcessId(DiagramType diagram) {
        var id = diagram.getId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Draw.io diagram does not contain a valid process ID");
        }
        return id;
    }

    private List<BaseElement> mapElements(DiagramType diagram) {
        if (diagram.getMxGraphModel() == null
                || diagram.getMxGraphModel().getRoot() == null) {
            throw new IllegalArgumentException("Draw.io diagram does not contain a valid graph model");
        }

        var objects = diagram.getMxGraphModel()
                .getRoot()
                .getMxCellOrUserObjectOrObject();
        var elements = new ArrayList<BaseElement>();

        for (Object entry : objects) {
            if (entry instanceof JAXBElement<?> element
                    && element.getValue() instanceof UserObjectType userObject) {
                mapElement(userObject).ifPresent(elements::add);
            }
        }
        return elements;
    }

    private Optional<BaseElement> mapElement(UserObjectType userObject) {
        var type = attribute(userObject, TYPE_ATTRIBUTE);
        if (type == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(switch (type) {
            case "start" -> toStartElement(userObject);
            case "end" -> toEndElement(userObject);
            case "task" -> toTaskElement(userObject);
            case "decision" -> toDecisionElement(userObject);
            case "connection" -> toConnectionElement(userObject);
            case "process" -> toProcessElement(userObject);
            default -> null;
        });
    }

    private StartElement toStartElement(UserObjectType userObjectType) {
        return StartElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("start")
                .build();
    }

    private EndElement toEndElement(UserObjectType userObjectType) {
        return EndElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("end")
                .build();
    }

    private ConnectionElement toConnectionElement(UserObjectType userObjectType) {
        var cell = userObjectType.getMxCell();
        if (cell == null) {
            throw new IllegalArgumentException("Draw.io connection element does not contain an mxCell");
        }

        return ConnectionElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("connection")
                .source(cell.getSource())
                .target(cell.getTarget())
                .condition(attribute(userObjectType, CONDITION_ATTRIBUTE))
                .isDefault(Boolean.parseBoolean(attribute(userObjectType, DEFAULT_ATTRIBUTE)))
                .build();
    }

    private TaskElement toTaskElement(UserObjectType userObjectType) {
        return TaskElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("task")
                .className(attribute(userObjectType, CLASS_NAME_ATTRIBUTE))
                .data(attribute(userObjectType, DATA_ATTRIBUTE))
                .build();
    }

    private DecisionElement toDecisionElement(UserObjectType userObjectType) {
        return DecisionElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("decision")
                .build();
    }

    private ProcessElement toProcessElement(UserObjectType userObjectType) {
        return ProcessElement.builder()
                .id(userObjectType.getId())
                .label(userObjectType.getLabel())
                .type("process")
                .link(userObjectType.getLink())
                .data(attribute(userObjectType, DATA_ATTRIBUTE))
                .build();
    }

    private String attribute(UserObjectType userObject, QName name) {
        return userObject.getOtherAttributes().get(name);
    }
}
