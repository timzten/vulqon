package vulqon.internal.core;

import vulqon.api.ProcessContext;
import vulqon.internal.core.elements.BaseElement;

public class ProcessInstance {
    private final ProcessDefinition process;
    private final ProcessContext context;

    public ProcessInstance(ProcessDefinition process, ProcessContext context) {
        this.process = process;
        this.context = context;
    }

    public void start() {
        var next = this.process.getStartElement()
                .map(startElement -> (BaseElement) startElement);

        while (next.isPresent()) {
            var element = next.get();
            element.execute(context);
            next = element.getNext(process, context);
        }
    }
}
