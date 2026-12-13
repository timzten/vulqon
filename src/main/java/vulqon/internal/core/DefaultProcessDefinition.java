package vulqon.internal.core;

import vulqon.api.ProcessDefinition;
import vulqon.internal.core.elements.BaseElement;

import java.util.List;

public record DefaultProcessDefinition(
        String id,
        String name,
        List<BaseElement> elements
) implements ProcessDefinition { }