package vulqon.api;

import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.core.ProcessInstance;
import vulqon.internal.core.ProcessValidator;
import vulqon.internal.drawio.DrawioParser;
import vulqon.internal.drawio.DrawioProcessMapper;
import vulqon.api.exceptions.DrawioImportException;
import vulqon.api.exceptions.ProcessDefinitionException;
import vulqon.api.exceptions.ProcessExecutionException;
import vulqon.spi.ProcessTaskResolver;
import vulqon.internal.core.DefaultProcessTaskResolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry for process definitions loaded from Draw.io files.
 *
 * <p>Use this class to load process definitions from a directory and start
 * process instances by process name or ID. Tasks are resolved using the
 * configured {@link ProcessTaskResolver}; the default resolver loads task
 * classes by their fully qualified names.</p>
 */
public class ProcessRegistry {
    private final DrawioParser parser;
    private final DrawioProcessMapper mapper;
    private final ProcessTaskResolver taskResolver;
    private final Map<String, ProcessDefinition> processes;
    private volatile boolean loggingEnabled;

    /**
     * Creates a process registry.
     */
    public ProcessRegistry() {
        this(new DrawioParser(), new DrawioProcessMapper(), new DefaultProcessTaskResolver());
    }

    /**
     * Creates a process registry using the given task resolver.
     *
     * @param taskResolver the resolver used to create or locate tasks
     */
    public ProcessRegistry(ProcessTaskResolver taskResolver) {
        this(new DrawioParser(), new DrawioProcessMapper(), taskResolver);
    }

    /**
     * Enables or disables logging for each process step.
     *
     * <p>Logging is disabled by default. When enabled, process steps are logged
     * using {@code java.util.logging} at the {@code INFO} level.</p>
     *
     * @param loggingEnabled whether process-step logging should be enabled
     */
    @SuppressWarnings("LombokSetterOnClass")
    public void setLoggingEnabled(boolean loggingEnabled) {
        this.loggingEnabled = loggingEnabled;
    }

    /**
     * Returns whether process-step logging is enabled.
     *
     * @return {@code true} if process-step logging is enabled
     */
    @SuppressWarnings("LombokGetterOnClass")
    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    /**
     * Creates a fluent call for the process with the given name.
     *
     * @param name the name of the process to call
     * @return a builder for supplying input variables and retrieving a result
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public ProcessCallBuilder callProcess(String name) {
        return new ProcessCallBuilder(this, name);
    }

    /**
     * Creates a process registry with the given parser and mapper.
     *
     * @param parser the parser used to read Draw.io files
     * @param mapper the mapper used to convert diagrams to process definitions
     */
    ProcessRegistry(DrawioParser parser, DrawioProcessMapper mapper) {
        this(parser, mapper, new DefaultProcessTaskResolver());
    }

    ProcessRegistry(DrawioParser parser, DrawioProcessMapper mapper, ProcessTaskResolver taskResolver) {
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.taskResolver = Objects.requireNonNull(taskResolver, "taskResolver must not be null");
        this.processes = new ConcurrentHashMap<>();
    }

    /**
     * Loads all Draw.io files with the {@code .drawio} extension from the given directory
     * and registers the process definitions they contain.
     *
     * @param directory the directory containing the Draw.io files
     * @throws NullPointerException if {@code directory} is {@code null}
     * @throws IllegalArgumentException if {@code directory} is not a directory, or if a Draw.io file
     *                                  or diagram does not contain a valid process ID
     * @throws java.io.UncheckedIOException if files cannot be read
     */
    public void loadDirectory(Path directory) {
        Objects.requireNonNull(directory, "directory must not be null");

        if (!Files.isDirectory(directory)) {
            throw new ProcessDefinitionException("Given path is not a directory: " + directory);
        }

        try (var files = Files.newDirectoryStream(directory, "*.drawio")) {
            for (Path file : files) {
                var result = this.parser.parse(file);

                for (var diagram : result.getDiagram()) {
                    var definition = this.mapper.toProcessDefinition(diagram);
                    var existing = processes.putIfAbsent(definition.id(), definition);
                    if (existing != null) {
                        throw new ProcessDefinitionException(
                                "Process ID '" + definition.id() + "' is duplicated in Draw.io file '"
                                        + file + "'");
                    }
                }
            }
        } catch (IOException e) {
            throw new DrawioImportException(
                    "Could not read Draw.io files from directory '" + directory + "'", e);
        }
    }

    /**
     * Checks all loaded process definitions for structural errors, such as missing
     * connections or decisions without a default. Loading and starting processes
     * does not perform this check; call it from tests or at application startup.
     *
     * @throws ProcessDefinitionException listing all errors found
     */
    public void validate() {
        var errors = processes.values().stream()
                .flatMap(process -> ProcessValidator.validate(process, processes.keySet()).stream()
                        .map(error -> "Process '" + process.name() + "': " + error))
                .sorted()
                .toList();
        if (!errors.isEmpty()) {
            throw new ProcessDefinitionException("Invalid process definitions:\n" + String.join("\n", errors));
        }
    }

    /**
     * Starts the process with the given ID.
     *
     * @param id the ID of the process to start
     * @throws NullPointerException if {@code id} or {@code context} is {@code null}
     * @throws ProcessExecutionException if no process with this ID is loaded
     */
    public void startProcessInstanceById(String id, ProcessContext context) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(context, "context must not be null");

        var process = this.processes.get(id);
        if (process == null) {
            throw new ProcessExecutionException("No process with ID '" + id + "' is loaded");
        }

        runProcessInstance(process, context);
    }

    /**
     * Starts the process with the given name.
     *
     * @param name the name of the process to start
     * @throws NullPointerException if {@code name} or {@code context} is {@code null}
     * @throws ProcessExecutionException if no process with this name is loaded or the name is ambiguous
     */
    public void startProcessInstanceByName(String name, ProcessContext context) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(context, "context must not be null");

        List<ProcessDefinition> matchingProcesses = processes.values().stream()
                .filter(process -> Objects.equals(process.name(), name))
                .toList();
        if (matchingProcesses.isEmpty()) {
            throw new ProcessExecutionException("No process with name '" + name + "' is loaded");
        }
        if (matchingProcesses.size() > 1) {
            throw new ProcessExecutionException("Multiple processes with name '" + name + "' are loaded");
        }

        runProcessInstance(matchingProcesses.getFirst(), context);
    }

    private void runProcessInstance(ProcessDefinition process, ProcessContext context) {
        var processInstance = new ProcessInstance(process, context, this, taskResolver);
        processInstance.start();
    }
}
