package vulqon.internal.core.elements;

import lombok.Data;
import lombok.experimental.SuperBuilder;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.spi.ProcessTaskResolver;
import vulqon.internal.core.ProcessDefinition;

import java.util.Optional;


@Data
@SuperBuilder
public abstract class BaseElement {
    private String id;
    private String label;
    private String type;

    public abstract void execute(ProcessContext context, ProcessRegistry registry);

    /** Internal runtime hook used to pass task resolution without exposing it through ProcessRegistry. */
    public void executeWithTaskResolver(
            ProcessContext context, ProcessRegistry registry, ProcessTaskResolver taskResolver) {
        execute(context, registry);
    }

    public abstract Optional<BaseElement> getNext(ProcessDefinition process, ProcessContext context);
}
