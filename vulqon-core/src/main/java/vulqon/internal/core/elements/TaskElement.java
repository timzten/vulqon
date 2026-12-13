package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.interfaces.ProcessTask;
import vulqon.api.exceptions.TaskExecutionException;
import vulqon.internal.core.JsonContextData;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class TaskElement extends BaseElement {
    private String className;
    private String data;

    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {
        if (className == null || className.isBlank()) {
            throw new TaskExecutionException("Task element '" + getId() + "' has no class name configured");
        }

        ProcessTask task;
        try {
            Class<? extends ProcessTask> taskClass = registry != null
                    ? registry.resolveTask(className).orElseGet(() -> loadTaskClass(className))
                    : loadTaskClass(className);
            task = taskClass
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new TaskExecutionException(
                    "Could not create task '" + className + "' for element '" + getId() + "'", e);
        }
        JsonContextData.apply(data, context, "task", getId());
        try {
            task.execute(context);
        } catch (RuntimeException e) {
            throw new TaskExecutionException(
                    "Task '" + className + "' failed while executing element '" + getId() + "'", e);
        }
    }

    private Class<? extends ProcessTask> loadTaskClass(String name) {
        try {
            return Class.forName(name).asSubclass(ProcessTask.class);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new TaskExecutionException("Could not create task class '" + name + "'", e);
        }
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return process.getNextElementBySourceId(getId());
    }
}
