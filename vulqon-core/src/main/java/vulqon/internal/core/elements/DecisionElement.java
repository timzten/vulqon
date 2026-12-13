package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.mvel2.MVEL;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.DecisionExecutionException;
import vulqon.internal.core.ProcessDefinition;

import java.util.List;
import java.util.Optional;

@Getter
@SuperBuilder
public class DecisionElement extends BaseElement {
    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {}

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        var connections = process.getConnectionsBySourceId(getId());

        return findMatchingConnection(connections, context)
                .or(() -> findDefaultConnection(connections))
                .flatMap(connection -> process.getElementById(connection.getTarget()));
    }

    private Optional<ConnectionElement> findMatchingConnection(
            List<ConnectionElement> connections, ProcessContext context) {
        return connections.stream()
                .filter(connection -> !connection.isDefault())
                .filter(this::hasCondition)
                .filter(connection -> evaluateCondition(connection, context))
                .findFirst();
    }

    private boolean evaluateCondition(ConnectionElement connection, ProcessContext context) {
        Object result;
        try {
            result = MVEL.eval(connection.getCondition(), context.getVariables());
        } catch (RuntimeException e) {
            throw new DecisionExecutionException(
                    "Decision element '" + getId() + "' could not evaluate condition '"
                            + connection.getCondition() + "'", e);
        }
        if (!(result instanceof Boolean)) {
            throw new DecisionExecutionException(
                    "Decision element '" + getId() + "' condition '"
                            + connection.getCondition() + "' evaluated to "
                            + (result == null ? "null" : result.getClass().getSimpleName())
                            + " instead of a boolean");
        }
        return (Boolean) result;
    }

    private Optional<ConnectionElement> findDefaultConnection(List<ConnectionElement> connections) {
        return connections.stream()
                .filter(ConnectionElement::isDefault)
                .findFirst();
    }

    private boolean hasCondition(ConnectionElement connection) {
        return connection.getCondition() != null && !connection.getCondition().isBlank();
    }
}
