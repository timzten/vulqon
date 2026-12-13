package vulqon.internal.core;

import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.internal.core.elements.BaseElement;

public class ProcessInstance {
    private final ProcessDefinition process;
    private final ProcessContext context;
    private final ProcessRegistry registry;

    public ProcessInstance(ProcessDefinition process, ProcessContext context, ProcessRegistry registry) {
        this.process = process;
        this.context = context;
        this.registry = registry;
    }

    public void start() {
        var next = this.process.getStartElement()
                .map(startElement -> (BaseElement) startElement);

        while (next.isPresent()) {
            var element = next.get();
            element.execute(context, registry);
            next = element.getNext(process, context);
        }
    }
}
