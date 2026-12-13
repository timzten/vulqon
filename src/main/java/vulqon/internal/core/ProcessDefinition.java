package vulqon.internal.core;

import vulqon.internal.core.elements.BaseElement;
import vulqon.internal.core.elements.ConnectionElement;
import vulqon.internal.core.elements.StartElement;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public record ProcessDefinition(
        String id,
        String name,
        List<BaseElement> elements
) {
    public Optional<StartElement> getStartElement() {
        return elementsOfType(StartElement.class)
                .findFirst();
    }

    public Optional<BaseElement> getNextElementBySourceId(String sourceId) {
        return findTargetIdsBySourceId(sourceId)
                .flatMap(this::findElementsById)
                .findFirst();
    }

    public List<ConnectionElement> getConnectionsBySourceId(String sourceId) {
        return elementsOfType(ConnectionElement.class)
                .filter(connection -> Objects.equals(connection.getSource(), sourceId))
                .toList();
    }

    public Optional<BaseElement> getElementById(String id) {
        return findElementsById(id).findFirst();
    }

    private Stream<String> findTargetIdsBySourceId(String sourceId) {
        return elementsOfType(ConnectionElement.class)
                .filter(connection -> Objects.equals(connection.getSource(), sourceId))
                .map(ConnectionElement::getTarget)
                .filter(Objects::nonNull);
    }

    private Stream<BaseElement> findElementsById(String id) {
        return elements.stream()
                .filter(element -> Objects.equals(element.getId(), id));
    }

    private <T extends BaseElement> Stream<T> elementsOfType(Class<T> type) {
        return elements.stream()
                .filter(type::isInstance)
                .map(type::cast);
    }
}