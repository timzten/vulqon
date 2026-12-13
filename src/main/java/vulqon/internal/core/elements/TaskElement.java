package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class TaskElement extends BaseElement {
    private String className;

    @Override
    public void execute() {
        System.out.println("TaskElement executed: " + this.getId());
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process) {
        return process.getNextElementBySourceId(getId());
    }
}
