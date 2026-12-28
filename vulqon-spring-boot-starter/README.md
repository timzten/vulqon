# Vulqon Spring Boot Starter

The starter integrates Vulqon with Spring Boot. It lets workflow tasks use Spring dependency injection while keeping Spring dependencies out of `vulqon-core`.

## Requirements

- Java 21 or newer
- Spring Boot 4.2.x
- Vulqon 0.1.9

## Installation

Add the starter to a Spring Boot application's `pom.xml`:

```xml
<dependency>
    <groupId>io.github.timzten</groupId>
    <artifactId>vulqon-spring-boot-starter</artifactId>
    <version>0.1.9</version>
</dependency>
```

The starter brings in `vulqon-core`. It auto-configures a `ProcessTaskResolver` and a `ProcessRegistry`, unless the application provides its own bean of either type.

## Create an injectable task

Define a Spring-managed service for the task; `@Service` registers it as a bean:

📄**CounterService.java**
```java
import org.springframework.stereotype.Service;

@Service
public class CounterService {
    public Integer increment(Integer counter) {
        return counter + 1;
    }
}
```

Register the task as a Spring bean and inject the service through its constructor:

📄**IncrementCounter.java**
```java
import org.springframework.stereotype.Component;
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

@Component("incrementCounter")
public class IncrementCounter implements ProcessTask {
    private final CounterService counterService;

    public IncrementCounter(CounterService counterService) {
        this.counterService = counterService;
    }

    @Override
    public void execute(ProcessContext context) {
        Integer counter = context.getVariable("counter", Integer.class);
        context.setVariable("counter", counterService.increment(counter));
    }
}
```

Spring injects `CounterService` through the task constructor. The service can be any Spring bean, such as a `@Service` or a bean declared with `@Bean`.

In the Draw.io task element's `className` field, enter the bean name:

```text
incrementCounter
```

Using the bean name is the recommended and stable way to identify a task. The resolver also supports existing diagrams whose `className` is a fully qualified `ProcessTask` class name, provided exactly one matching Spring bean exists. This compatibility fallback loads the class with the application context's classloader without initializing it. It can fail for tasks exposed only through JDK proxies, so use the bean name in that case as well. If several beans match, use a bean name to disambiguate them.

Only load diagrams from trusted sources, and ensure that users who can start processes are authorized to run them.

The task's package must be included in Spring's component scan. You can also register a task with a `@Bean` method instead of `@Component`.

## Load process diagrams at startup

The auto-configured registry is available for injection, but diagrams are not loaded automatically. `loadDirectory` takes a filesystem **directory** and loads `.drawio` files directly inside it (not an individual file path):

📄**VulqonConfiguration.java**
```java
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vulqon.api.ProcessRegistry;

@Configuration
public class VulqonConfiguration {
    @Bean
    ApplicationRunner loadVulqonProcesses(
            ProcessRegistry processRegistry,
            @Value("${vulqon.processes-directory:processes}") String directory) {
        return args -> {
            processRegistry.setLoggingEnabled(true);
            processRegistry.loadDirectory(Path.of(directory));
        };
    }
}
```

For local development, create a `processes` directory in the application's working directory and put the diagrams in it. Configure a different path in `application.properties` when needed:

📄**application.properties**
```properties
vulqon.processes-directory=/opt/my-app/processes
```

A path such as `src/main/resources/processes` is a source-tree path, not a reliable filesystem path after packaging the application as a JAR. For packaged deployments, use an external directory. The current `ProcessRegistry.loadDirectory(Path)` API reads from the filesystem.

## Use the registry

Inject the registry into a controller and pass process input/output through a `ProcessContext`:

📄**WorkflowController.java**
```java
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

@RestController
public class WorkflowController {
    private final ProcessRegistry processRegistry;

    public WorkflowController(ProcessRegistry processRegistry) {
        this.processRegistry = processRegistry;
    }

    @PostMapping("/test-process")
    public Integer runTestProcess() {
        var context = new ProcessContext();
        context.setVariable("counter", 0);
        processRegistry.startProcessInstanceByName("Test", context);
        return context.getVariable("counter", Integer.class);
    }
}
```

Send a `POST` request to `/test-process` to run the process. `Test` must match the name of the process in the Draw.io diagram. The process should start with `counter` set to `0` and connect to the `IncrementCounter` task; after execution, the endpoint returns `1`. Process data is passed through `ProcessContext`, while services such as `CounterService` are injected into the task.

## Task scope and concurrency

Spring's default scope is singleton, and the resolver returns that managed bean. Keep tasks stateless and safe for concurrent workflow executions. Store per-execution state in `ProcessContext`, not in task fields. If a task genuinely needs a new instance per run, use Spring's prototype scope; Vulqon asks Spring to resolve the bean each time the task executes.

## Troubleshooting

- **No task bean found:** check that the task is registered as a bean and included in component scanning; check that the diagram's `className` matches `incrementCounter` exactly.
- **Multiple beans for a class name:** configure a unique bean name in the diagram.
- **No process loaded:** call `loadDirectory` with the directory containing the `.drawio` files before starting the process.
- **Registry configuration cycle:** avoid defining a registry bean that constructor-injects the registry it is meant to create. Either use the auto-configured registry or construct your own from `ProcessTaskResolver`.


