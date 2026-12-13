package vulqon.api;

import vulqon.internal.core.DefaultProcessRegistry;

import java.nio.file.Path;
import java.util.Optional;

public interface ProcessRegistry {
    /**
     * Creates the default process registry implementation.
     *
     * @return a ready-to-use process registry
     */
    static ProcessRegistry createDefault() {
        return new DefaultProcessRegistry();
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
    void loadDirectory(Path directory);

    /**
     * Returns the process definition with the given ID.
     *
     * @param id the process ID
     * @return the matching process definition, or an empty optional if no process with this ID is loaded
     * @throws NullPointerException if {@code id} is {@code null}
     */
    Optional<ProcessDefinition> getProcessDefinition(String id);
}
