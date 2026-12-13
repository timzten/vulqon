package vulqon;

import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        var registry = ProcessRegistry.createDefault();
        registry.loadDirectory(Path.of("vulqon-exmaples/src/main/resources"));

        var context = new ProcessContext();
        context.setVariable(ProcessVariables.PV_COUNTER, 1);
        context.setVariable(ProcessVariables.PV_RESULT, 0);

        registry.startProcessInstance("iA6IYvzRRrlZhYkj0Fr5", context);

        System.out.println("Result: " + context.getVariable(ProcessVariables.PV_RESULT));
    }
}
