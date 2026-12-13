package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class EndElement extends BaseElement {
    @Override
    public void execute(ProcessContext context) {
        System.out.println("EndElement executed: " + this.getId());
    }

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return Optional.empty();
    }
}
