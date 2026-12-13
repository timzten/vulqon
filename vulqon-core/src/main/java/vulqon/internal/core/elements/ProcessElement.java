package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.ProcessDefinitionException;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.internal.core.JsonContextData;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class ProcessElement extends BaseElement {
    private String link;
    private String data;

    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {
        var processId = linkedProcessId();
        if (registry == null) {
            throw new ProcessExecutionException("Process element '" + getId() + "' requires a process registry");
        }

        JsonContextData.apply(data, context, "process", getId());
        registry.startProcessInstanceById(processId, context);
    }

    private String linkedProcessId() {
        if (link == null) {
            throw new ProcessDefinitionException("Process element '" + getId() + "' has no link configured");
        }

        var separatorIndex = link.indexOf(',');
        if (separatorIndex < 0 || separatorIndex == link.length() - 1) {
            throw new ProcessDefinitionException(
                    "Process element '" + getId() + "' has an invalid link: " + link);
        }

        return link.substring(separatorIndex + 1);
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return process.getNextElementBySourceId(getId());
    }
}
