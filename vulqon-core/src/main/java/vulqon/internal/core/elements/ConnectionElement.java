package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;

@Getter
@SuperBuilder
public class ConnectionElement extends BaseElement {
    private String source;
    private String target;
    private String condition;
    private boolean isDefault;

    @Override
    public void execute(ProcessContext context, ProcessRegistry registry) {}

    @Override
    public Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context) {
        return Optional.empty();
    }
}
