package vulqon.internal.drawio;

import io.github.timzten.vulqon.drawio.generated.MxfileType;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;

import java.nio.file.Path;
import java.util.Objects;

public class DrawioParser {
    private final JAXBContext context;

    public DrawioParser() {
        try {
            this.context = JAXBContext.newInstance(MxfileType.class);
        } catch (JAXBException e) {
            throw new IllegalStateException("Could not initialize JAXB context", e);
        }
    }

    public MxfileType parse(Path file) {
        Objects.requireNonNull(file, "file must not be null");

        try {
            var unmarshaller = context.createUnmarshaller();
            var result = unmarshaller.unmarshal(file.toFile());

            if (result instanceof JAXBElement<?> element
                    && element.getValue() instanceof MxfileType mxfile) {
                return mxfile;
            }

            throw new IllegalArgumentException("XML file does not contain an mxfile root element: " + file);
        } catch (JAXBException e) {
            throw new IllegalArgumentException("Could not parse XML file: " + file, e);
        }
    }
}
