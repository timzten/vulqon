package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class EndElement extends BaseElement {
    @Override
    public void execute() {
        System.out.println("EndElement executed: " + this.getId());
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process) {
        return Optional.empty();
    }
}
