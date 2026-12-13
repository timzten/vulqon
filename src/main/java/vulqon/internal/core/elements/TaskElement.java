package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class TaskElement extends BaseElement {
    private String className;
}
