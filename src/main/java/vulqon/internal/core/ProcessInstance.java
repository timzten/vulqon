package vulqon.internal.core;

import vulqon.internal.core.elements.BaseElement;

public class ProcessInstance {
    private final ProcessDefinition process;

    public ProcessInstance(ProcessDefinition process) {
        this.process = process;
    }

    public void start() {
        var next = this.process.getStartElement()
                .map(startElement -> (BaseElement) startElement);

        while (next.isPresent()) {
            var element = next.get();
            element.execute();
            next = element.getNext(process);
        }
    }
}
