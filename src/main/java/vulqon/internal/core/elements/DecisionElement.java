package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class DecisionElement extends BaseElement {
    @Override
    public void execute() {}

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process) {
        return process.getNextElementBySourceId(getId());
    }
}
