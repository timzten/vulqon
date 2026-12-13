package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class StartElement extends BaseElement {
    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {}

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return process.getNextElementBySourceId(getId());
    }
}
