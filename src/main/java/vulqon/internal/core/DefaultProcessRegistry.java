package vulqon.internal.core;

import vulqon.api.ProcessDefinition;
import vulqon.api.ProcessRegistry;
import vulqon.internal.drawio.DrawioParser;
import vulqon.internal.drawio.DrawioProcessMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultProcessRegistry implements ProcessRegistry {
    private final DrawioParser parser;
    private final DrawioProcessMapper mapper;
    private final Map<String, ProcessDefinition> processes;

    public DefaultProcessRegistry() {
        this(new DrawioParser(), new DrawioProcessMapper());
    }

    DefaultProcessRegistry(DrawioParser parser, DrawioProcessMapper mapper) {
        this.parser = Objects.requireNonNull(parser, "parser must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.processes = new ConcurrentHashMap<>();
    }

    @Override
    public void loadDirectory(Path directory) {
        Objects.requireNonNull(directory, "directory must not be null");

        if (!Files.isDirectory(directory)) {
            throw new IllegalArgumentException("Given path is not a directory: " + directory);
        }

        try (var files = Files.newDirectoryStream(directory, "*.drawio")) {
            for (Path file : files) {
                var result = this.parser.parse(file);

                for (var diagram : result.getDiagram()) {
                    var definition = this.mapper.toProcessDefinition(diagram);
                    processes.put(definition.id(), definition);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read Draw.io files from " + directory, e);
        }
    }

    @Override
    public Optional<ProcessDefinition> getProcessDefinition(String id) {
        Objects.requireNonNull(id, "id must not be null");
        return Optional.ofNullable(this.processes.get(id));
    }
}
