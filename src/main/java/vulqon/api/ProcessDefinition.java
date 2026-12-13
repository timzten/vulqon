package vulqon.api;

import vulqon.internal.core.elements.BaseElement;

import java.util.List;

/**
 * Represents a process definition and provides access to its identifying
 * metadata and elements.
 */
public interface ProcessDefinition {
    /**
     * Returns the unique process identifier.
     *
     * @return the process identifier
     */
    String id();

    /**
     * Returns the process name.
     *
     * @return the process name
     */
    String name();

    /**
     * Returns the elements contained in the process definition.
     *
     * @return the process elements
     */
    List<BaseElement> elements();
}
