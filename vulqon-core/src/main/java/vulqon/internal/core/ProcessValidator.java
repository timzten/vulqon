package vulqon.internal.core;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import vulqon.internal.core.elements.*;

import java.util.*;

/**
 * Finds structural errors that would make a process fail or silently stop at runtime.
 */
public final class ProcessValidator {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private ProcessValidator() {}

    public static List<String> validate(ProcessDefinition process, Set<String> knownProcessIds) {
        var errors = new ArrayList<String>();
        var nodes = new LinkedHashMap<String, BaseElement>();
        var connections = new ArrayList<ConnectionElement>();
        var ids = new HashSet<String>();

        for (var element : process.elements()) {
            if (!ids.add(element.getId())) {
                errors.add("Element ID '" + element.getId() + "' is used more than once");
            }
            if (element instanceof ConnectionElement connection) {
                connections.add(connection);
            } else {
                nodes.put(element.getId(), element);
            }
        }

        var startIds = nodes.values().stream()
                .filter(StartElement.class::isInstance)
                .map(BaseElement::getId)
                .toList();
        if (startIds.size() != 1) {
            errors.add("Expected exactly one start element but found " + startIds.size());
        }

        var targets = new HashMap<String, List<String>>();
        var sources = new HashMap<String, List<String>>();
        for (var connection : connections) {
            var source = connection.getSource();
            var target = connection.getTarget();
            if (source == null || target == null || !nodes.containsKey(source) || !nodes.containsKey(target)) {
                errors.add("Connection '" + connection.getId() + "' must link two process elements");
                continue;
            }
            targets.computeIfAbsent(source, key -> new ArrayList<>()).add(target);
            sources.computeIfAbsent(target, key -> new ArrayList<>()).add(source);
        }

        for (var node : nodes.values()) {
            validateOutgoing(node, connections, errors);
            validateConfiguration(node, knownProcessIds, errors);
        }

        if (startIds.size() == 1) {
            var endIds = nodes.values().stream()
                    .filter(EndElement.class::isInstance)
                    .map(BaseElement::getId)
                    .toList();
            var reachableFromStart = reachable(startIds, targets);
            var reachingEnd = reachable(endIds, sources);
            for (var node : nodes.values()) {
                if (!reachableFromStart.contains(node.getId())) {
                    errors.add(describe(node) + " is not reachable from the start element");
                } else if (!reachingEnd.contains(node.getId())) {
                    errors.add(describe(node) + " has no path to an end element");
                }
            }
        }

        return errors;
    }

    private static void validateOutgoing(
            BaseElement node, List<ConnectionElement> connections, List<String> errors) {
        var outgoing = connections.stream()
                .filter(connection -> Objects.equals(connection.getSource(), node.getId()))
                .toList();

        if (node instanceof EndElement) {
            if (!outgoing.isEmpty()) {
                errors.add(describe(node) + " must not have outgoing connections");
            }
        } else if (node instanceof DecisionElement) {
            if (outgoing.stream().filter(ConnectionElement::isDefault).count() != 1) {
                errors.add(describe(node) + " needs exactly one default connection");
            }
            outgoing.stream()
                    .filter(connection -> !connection.isDefault() && isBlank(connection.getCondition()))
                    .forEach(connection -> errors.add(
                            "Connection '" + connection.getId() + "' needs a condition or must be the default"));
        } else if (outgoing.size() != 1) {
            errors.add(describe(node) + " needs exactly one outgoing connection but has " + outgoing.size());
        }
    }

    private static void validateConfiguration(
            BaseElement node, Set<String> knownProcessIds, List<String> errors) {
        if (node instanceof TaskElement task) {
            if (isBlank(task.getClassName())) {
                errors.add(describe(node) + " has no className");
            }
            validateData(node, task.getData(), errors);
        } else if (node instanceof ProcessElement processElement) {
            var link = processElement.getLink();
            var linkedId = link == null ? "" : link.substring(link.indexOf(',') + 1);
            if (link == null || link.indexOf(',') < 0 || !knownProcessIds.contains(linkedId)) {
                errors.add(describe(node) + " does not link to a loaded process");
            }
            validateData(node, processElement.getData(), errors);
        }
    }

    private static void validateData(BaseElement node, String data, List<String> errors) {
        if (isBlank(data)) {
            return;
        }
        try {
            if (OBJECT_MAPPER.readTree(data).isObject()) {
                return;
            }
        } catch (JacksonException e) {
            // reported below
        }
        errors.add(describe(node) + " data must be a JSON object");
    }

    private static Set<String> reachable(List<String> from, Map<String, List<String>> edges) {
        var visited = new HashSet<String>();
        var pending = new ArrayDeque<>(from);
        while (!pending.isEmpty()) {
            var id = pending.pop();
            if (visited.add(id)) {
                pending.addAll(edges.getOrDefault(id, List.of()));
            }
        }
        return visited;
    }

    private static String describe(BaseElement element) {
        return "Element '" + element.getId() + "' (" + element.getType() + ")";
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
