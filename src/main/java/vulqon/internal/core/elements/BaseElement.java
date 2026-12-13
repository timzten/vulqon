package vulqon.internal.core.elements;

import lombok.Data;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;


@Data
@SuperBuilder
public abstract class BaseElement {
    private String id;
    private String label;
    private String type;

    public abstract void execute(ProcessContext context);

    public abstract Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context);
}
