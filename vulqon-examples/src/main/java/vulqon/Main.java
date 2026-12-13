package vulqon;

import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

public class Main {
    private static ProcessRegistry registry;

    public static void main(String[] args) {
        registry = new ProcessRegistry();
        registry.loadDirectory(Path.of("vulqon-examples/src/main/resources"));

        startProblem1();
        startProblem2();
    }

    private static void startProblem1() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.PV_COUNTER, 1);
        context.setVariable(ProcessVariables.PV_RESULT, 0);
        context.setVariable(ProcessVariables.PV_LIMIT, 1000);

        registry.startProcessInstanceByName("Problem 1", context);

        System.out.println("Result for problem 1: " + context.getVariable(ProcessVariables.PV_RESULT));
    }

    private static void startProblem2() {
        var context = new ProcessContext();
        context.setVariable(ProcessVariables.PV_PREVIOUS, 1);
        context.setVariable(ProcessVariables.PV_CURRENT, 1);
        context.setVariable(ProcessVariables.PV_RESULT, 0);
        context.setVariable(ProcessVariables.PV_LIMIT, 4000000);

        registry.startProcessInstanceByName("Problem 2", context);

        System.out.println("Result for problem 2: " + context.getVariable(ProcessVariables.PV_RESULT));
    }
}
