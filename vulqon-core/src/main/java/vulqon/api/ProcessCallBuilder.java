package vulqon.api;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Configures and executes a process call through a {@link ProcessRegistry}.
 */
public final class ProcessCallBuilder {
    private final ProcessRegistry registry;
    private final String processName;
    private final Map<String, Object> contextVariables = new HashMap<>();

    ProcessCallBuilder(ProcessRegistry registry, String processName) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
        this.processName = Objects.requireNonNull(processName, "name must not be null");
    }

    /**
     * Adds or replaces an input variable for this process call.
     *
     * @param name the variable name
     * @param value the variable value
     * @return this builder
     */
    public ProcessCallBuilder withContextVar(String name, Object value) {
        contextVariables.put(name, value);
        return this;
    }

    /**
     * Executes the process and returns the named context variable as the requested type.
     *
     * @param name the name of the result variable
     * @param type the expected result type
     * @param <T> the expected result type
     * @return the result variable, or {@code null} if it is not set
     * @throws NullPointerException if {@code type} is {@code null}
     * @throws ClassCastException if the result variable is not an instance of {@code type}
     */
    public <T> T andReturn(String name, Class<T> type) {
        Objects.requireNonNull(type, "type must not be null");
        var context = new ProcessContext(new HashMap<>(contextVariables));
        registry.startProcessInstanceByName(processName, context);
        return context.getVariable(name, type);
    }
}
