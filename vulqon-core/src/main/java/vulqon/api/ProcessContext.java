package vulqon.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores the variables that belong to a process instance.
 *
 * <p>The context is shared by the process elements and can be used to pass values
 * between them during process execution.</p>
 */
public class ProcessContext {
    private final Map<String, Object> context;

    /**
     * Creates a process context backed by the given variable map.
     *
     * @param context the map that stores the process variables
     */
    public ProcessContext(Map<String, Object> context) {
        this.context = context;
    }

    /**
     * Creates an empty process context.
     */
    public ProcessContext() {
        this.context = new HashMap<>();
    }

    /**
     * Sets or replaces a process variable.
     *
     * @param key the variable name
     * @param value the value to store
     */
    public void setVariable(String key, Object value) {
        this.context.put(key, value);
    }

    /**
     * Returns the value of a process variable.
     *
     * @param key the variable name
     * @return the stored value, or {@code null} if no value exists for the key
     */
    public Object getVariable(String key) {
        return this.context.get(key);
    }

    /**
     * Returns an unmodifiable view of the process variables.
     *
     * @return the variables stored in this context
     */
    public Map<String, Object> getVariables() {
        return Collections.unmodifiableMap(this.context);
    }
}
