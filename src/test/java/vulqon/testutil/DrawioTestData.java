package vulqon.testutil;

import io.github.timzten.vulqon.drawio.generated.DiagramType;
import io.github.timzten.vulqon.drawio.generated.MxCellType;
import io.github.timzten.vulqon.drawio.generated.MxGraphModelType;
import io.github.timzten.vulqon.drawio.generated.MxfileType;
import io.github.timzten.vulqon.drawio.generated.ObjectFactory;
import io.github.timzten.vulqon.drawio.generated.RootType;
import io.github.timzten.vulqon.drawio.generated.UserObjectType;
import jakarta.xml.bind.JAXBElement;

import javax.xml.namespace.QName;
import java.util.List;

public final class DrawioTestData {
    private static final ObjectFactory OBJECT_FACTORY = new ObjectFactory();

    private DrawioTestData() {
    }

    public static MxfileType mxfileWith(DiagramType... diagrams) {
        var mxfile = new MxfileType();
        mxfile.getDiagram().addAll(List.of(diagrams));
        return mxfile;
    }

    public static DiagramType diagram(String id, String name) {
        var diagram = new DiagramType();
        diagram.setId(id);
        diagram.setName(name);
        return diagram;
    }

    public static DiagramType diagram(String id, String name, MxGraphModelType graph) {
        var diagram = diagram(id, name);
        diagram.setMxGraphModel(graph);
        return diagram;
    }

    public static MxGraphModelType graphWith(RootType root) {
        var graph = new MxGraphModelType();
        graph.setRoot(root);
        return graph;
    }

    public static RootType rootWith(JAXBElement<?>... entries) {
        var root = new RootType();
        root.getMxCellOrUserObjectOrObject().addAll(List.of(entries));
        return root;
    }

    public static JAXBElement<MxCellType> mxCell(
            String id, String parent, String value, boolean vertex) {
        var cell = new MxCellType();
        cell.setId(id);
        cell.setParent(parent);
        cell.setValue(value);
        cell.setVertex(vertex ? "1" : "0");
        return OBJECT_FACTORY.createRootTypeMxCell(cell);
    }

    public static JAXBElement<UserObjectType> object(
            String id, String label, MxCellType cell, String... attributes) {
        if (attributes.length % 2 != 0) {
            throw new IllegalArgumentException("Custom attributes must be supplied as name/value pairs");
        }

        var object = new UserObjectType();
        object.setId(id);
        object.setLabel(label);
        object.setMxCell(cell);
        for (int i = 0; i < attributes.length; i += 2) {
            object.getOtherAttributes().put(new QName(attributes[i]), attributes[i + 1]);
        }
        return OBJECT_FACTORY.createRootTypeObject(object);
    }

    public static MxCellType cell(String source, String target) {
        var cell = new MxCellType();
        cell.setSource(source);
        cell.setTarget(target);
        return cell;
    }
}
