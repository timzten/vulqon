package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.TaskExecutionException;
import vulqon.api.exceptions.TaskResolutionException;
import vulqon.api.interfaces.ProcessTask;
import vulqon.spi.ProcessTaskResolver;
import vulqon.internal.core.JsonContextData;
import vulqon.internal.core.DefaultProcessTaskResolver;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class TaskElement extends BaseElement {
    private String className;
    private String data;

    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {
        executeWithTaskResolver(context, registry, new DefaultProcessTaskResolver());
    }

    @Override
    public void executeWithTaskResolver(
            ProcessContext context, ProcessRegistry registry, ProcessTaskResolver taskResolver) {
        if (className == null || className.isBlank()) {
            throw new TaskResolutionException("Task element '" + getId() + "' has no class name configured");
        }

        ProcessTask task;
        try {
            task = taskResolver.resolve(className);
        } catch (TaskResolutionException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new TaskResolutionException(
                    "Could not resolve task '" + className + "' for element '" + getId() + "'", e);
        }
        JsonContextData.apply(data, context, "task", getId());
        try {
            task.execute(context);
        } catch (RuntimeException e) {
            throw new TaskExecutionException(
                    "Task '" + className + "' failed while executing element '" + getId() + "'", e);
        }
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return process.getNextElementBySourceId(getId());
    }
}
