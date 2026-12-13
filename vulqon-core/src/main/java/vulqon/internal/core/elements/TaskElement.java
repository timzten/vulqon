package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.ProcessTask;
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
            throw new IllegalStateException("Task element '" + getId() + "' has no class name configured");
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
            throw new IllegalStateException("Could not create task class '" + className + "'", e);
        }
        JsonContextData.apply(data, context, "task", getId());
        task.execute(context);
    }

    private Class<? extends ProcessTask> loadTaskClass(String name) {
        try {
            return Class.forName(name).asSubclass(ProcessTask.class);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new IllegalStateException("Could not create task class '" + name + "'", e);
        }
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return process.getNextElementBySourceId(getId());
    }
}
