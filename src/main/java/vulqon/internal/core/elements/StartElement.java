package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class StartElement extends BaseElement {
    @Override
    public void execute() {
        System.out.println("StartElement executed: " + this.getId());
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process) {
        return process.getNextElementBySourceId(getId());
    }
}
