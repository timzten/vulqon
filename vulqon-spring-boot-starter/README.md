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
            @Value("${vulqon.processes-directory}") String directory,
            @Value("${vulqon.logging-enabled}") boolean loggingEnabled) {
        return args -> {
            processRegistry.setLoggingEnabled(loggingEnabled);
            processRegistry.loadDirectory(Path.of(directory));
        };
    }
}
```

For local development, create a `processes` directory in the application's working directory and put the diagrams in it. Configure a different path in `application.properties` when needed:

📄**application.properties**
```properties
vulqon.processes-directory=/opt/my-app/processes
vulqon.logging-enabled=true
```

A path such as `src/main/resources/processes` is a source-tree path, not a reliable filesystem path after packaging the application as a JAR. For packaged deployments, use an external directory. The current `ProcessRegistry.loadDirectory(Path)` API reads from the filesystem.

## Inject Spring beans into tasks

Register the task itself as a Spring bean with `@Component`. Its constructor dependencies are injected by Spring, so you don't need to retrieve services from `ProcessContext`. `ProcessContext` is still the task API for reading and writing workflow data. The service below is just an example dependency; a task does not need one to be Spring-managed.

Define a service bean:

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

Inject the service through the task constructor:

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

Any Spring bean can be injected this way, including a `@Service` or a bean declared with `@Bean`.

In the Draw.io task element's `className` field, enter the bean name:

```text
incrementCounter
```

Use the bean name as `className`. For compatibility, fully qualified task class names are also supported when exactly one Spring bean matches; tasks exposed through JDK proxies or with multiple matching beans must be referenced by bean name. Ensure task classes are included in Spring's component scan, or register them with a `@Bean` method. Only load trusted diagrams and authorize users who can start processes.

## Use the registry

Inject the registry into a controller and pass process input/output through a `ProcessContext`:

📄**WorkflowController.java**
```java
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import vulqon.api.ProcessRegistry;

@RestController
public class WorkflowController {
    private final ProcessRegistry processRegistry;

    public WorkflowController(ProcessRegistry processRegistry) {
        this.processRegistry = processRegistry;
    }

    @PostMapping("/test-process")
    public Integer runTestProcess() {
        return processRegistry.callProcess("Test")
                .withContextVar("counter", 0)
                .andReturn("counter", Integer.class);
    }
}
```

Send a `POST` request to `/test-process` to run the process. `Test` must match the name of the process in the Draw.io diagram. The builder passes `counter` as input and returns its value after the process runs; with the `IncrementCounter` task, the endpoint returns `1`. Services such as `CounterService` are injected into the task.

## Task scope and concurrency

Spring's default scope is singleton, and the resolver returns that managed bean. Keep tasks stateless and safe for concurrent workflow executions. Store per-execution state in `ProcessContext`, not in task fields. If a task genuinely needs a new instance per run, use Spring's prototype scope; Vulqon asks Spring to resolve the bean each time the task executes.

## Troubleshooting

- **No task bean found:** check that the task is registered as a bean and included in component scanning; check that the diagram's `className` matches `incrementCounter` exactly.
- **Multiple beans for a class name:** configure a unique bean name in the diagram.
- **No process loaded:** call `loadDirectory` with the directory containing the `.drawio` files before starting the process.
- **Registry configuration cycle:** avoid defining a registry bean that constructor-injects the registry it is meant to create. Either use the auto-configured registry or construct your own from `ProcessTaskResolver`.


