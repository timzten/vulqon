package vulqon.internal.core.elements;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class ConnectionElement extends BaseElement {
    private String source;
    private String target;
    private String condition;
    private boolean isDefault;
}
