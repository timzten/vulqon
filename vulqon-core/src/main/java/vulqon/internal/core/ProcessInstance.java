package vulqon.internal.core;

import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.api.interfaces.VulqonException;
import vulqon.internal.core.elements.BaseElement;

import java.util.logging.Logger;

public class ProcessInstance {
    private static final Logger LOGGER = Logger.getLogger(ProcessInstance.class.getName());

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
            try {
                if (registry.isLoggingEnabled()) {
                    LOGGER.info(() -> "Executing process '" + process.name() + "' (" + process.id()
                            + ") at element '" + element.getId() + "' (" + element.getType() + ")");
                }
                element.execute(context, registry);
                next = element.getNext(process, context);
            } catch (ProcessExecutionException e) {
                throw e;
            } catch (RuntimeException e) {
                if (e instanceof VulqonException) {
                    throw new ProcessExecutionException(
                            "Process '" + process.id() + "' failed at element '" + element.getId()
                                    + "' (" + element.getType() + ")", e);
                }
                throw new ProcessExecutionException(
                        "Process '" + process.id() + "' failed at element '" + element.getId()
                                + "' (" + element.getType() + ")", e);
            }
        }
    }
}
