package vulqon.internal.core.elements;

import lombok.Data;
import lombok.experimental.SuperBuilder;


@Data
@SuperBuilder
public class BaseElement {
    private String id;
    private String label;
    private String type;
}
