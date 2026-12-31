package vulqon;

import vulqon.api.ProcessRegistry;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        ProcessRegistry registry = new ProcessRegistry();
        registry.loadDirectory(Path.of("vulqon-examples/src/main/resources"));
        registry.validate();

        Integer sumOfMultiples = registry.callProcess(ProcessNames.PROJECT_EULER_1)
                .andReturn(ProcessVariables.SUM, Integer.class);
        System.out.println(sumOfMultiples);

        Integer sumOfEvenFibonacciTerms = registry.callProcess(ProcessNames.PROJECT_EULER_2)
                .andReturn(ProcessVariables.SUM, Integer.class);
        System.out.println(sumOfEvenFibonacciTerms);

        Long largestPrimeFactor = registry.callProcess(ProcessNames.PROJECT_EULER_3)
                .andReturn(ProcessVariables.LARGEST_PRIME_FACTOR, Long.class);
        System.out.println(largestPrimeFactor);
    }
}
