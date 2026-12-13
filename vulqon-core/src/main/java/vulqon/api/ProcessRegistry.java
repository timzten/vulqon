package vulqon.api;

import vulqon.api.annotations.Task;
import vulqon.api.interfaces.ProcessTask;
import vulqon.internal.core.ProcessDefinition;
import vulqon.internal.core.ProcessInstance;
import vulqon.internal.drawio.DrawioParser;
import vulqon.internal.drawio.DrawioProcessMapper;
import io.github.classgraph.ClassGraph;
import vulqon.api.exceptions.DrawioImportException;
import vulqon.api.exceptions.ProcessDefinitionException;
import vulqon.api.exceptions.ProcessExecutionException;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ProcessRegistry {
    private final DrawioParser parser;
    private final DrawioProcessMapper mapper;
    private final Map<String, ProcessDefinition> processes;
    private final Map<String, Class<? extends ProcessTask>> tasks;

    /**
     * Creates the default process registry implementation.
     *
     * @return a ready-to-use process registry
     */
    public static ProcessRegistry createDefault() {
        return new ProcessRegistry(new DrawioParser(), new DrawioProcessMapper());
    }

    public ProcessRegistry(DrawioParser parser, DrawioProcessMapper mapper) {
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.processes = new ConcurrentHashMap<>();
        this.tasks = new ConcurrentHashMap<>();
        scanTasks();
    }

    private void scanTasks() {
        try (var scanResult = new ClassGraph()
                .enableAllInfo()
                .ignoreClassVisibility()
                .scan()) {
            for (Class<?> candidate : scanResult
                    .getClassesImplementing(ProcessTask.class)
                    .loadClasses()) {
                if (candidate.isInterface()
                        || Modifier.isAbstract(candidate.getModifiers())) {
                    continue;
                }

                Class<? extends ProcessTask> taskClass = candidate.asSubclass(ProcessTask.class);
                var annotation = candidate.getAnnotation(Task.class);
                var name = annotation != null && !annotation.value().isBlank()
                        ? annotation.value()
                        : taskClass.getSimpleName();

                var existing = tasks.putIfAbsent(name, taskClass);
                if (existing != null && existing != taskClass) {
                    throw new ProcessDefinitionException(
                            "Task name '" + name + "' is already registered for '" + existing.getName()
                                    + "' and '" + taskClass.getName() + "'");
                }
            }
        }
    }

    /**
     * Resolves a registered short task name.
     */
    public Optional<Class<? extends ProcessTask>> resolveTask(String name) {
        Objects.requireNonNull(name, "name must not be null");
        return Optional.ofNullable(tasks.get(name));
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
     * Starts the process with the given ID.
     *
     * @param id the ID of the process to start
     * @throws NullPointerException if {@code id} or {@code context} is {@code null}
     * @throws IllegalArgumentException if no process with this ID is loaded
     */
    public void startProcessInstance(String id, ProcessContext context) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(context, "context must not be null");

        var process = this.processes.get(id);
        if (process == null) {
            throw new ProcessExecutionException("No process with ID '" + id + "' is loaded");
        }

        var processInstance = new ProcessInstance(process, context, this);
        processInstance.start();
    }
}
