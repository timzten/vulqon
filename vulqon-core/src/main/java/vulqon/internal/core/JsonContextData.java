package vulqon.internal.core;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import vulqon.api.ProcessContext;
import vulqon.api.exceptions.ProcessDefinitionException;

import java.util.Map;

public final class JsonContextData {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> VARIABLES_TYPE = new TypeReference<>() {};

    private JsonContextData() {}

    public static void apply(String json, ProcessContext context, String elementType, String elementId) {
        if (json == null || json.isBlank()) {
            return;
        }

        Map<String, Object> variables;
        try {
            variables = OBJECT_MAPPER.readValue(json, VARIABLES_TYPE);
        } catch (JacksonException e) {
            throw invalidData(elementType, elementId, e);
        }

        if (variables == null) {
            throw invalidData(elementType, elementId, null);
        }

        variables.forEach(context::setVariable);
    }

    private static ProcessDefinitionException invalidData(String elementType, String elementId, Exception cause) {
        var message = "Data for " + elementType + " element '" + elementId + "' must be a JSON object";
        return cause == null
                ? new ProcessDefinitionException(message)
                : new ProcessDefinitionException(message, cause);
    }
}
