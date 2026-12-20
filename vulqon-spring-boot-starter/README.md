# Vulqon Spring Boot Starter

The starter integrates Vulqon with Spring Boot. It lets workflow tasks use Spring dependency injection while keeping Spring dependencies out of `vulqon-core`.

## Requirements

- Java 21 or newer
- Spring Boot 4.2.x
- Vulqon 0.1.8

## Installation

Add the starter to a Spring Boot application's `pom.xml`:

```xml
<dependency>
    <groupId>io.github.timzten</groupId>
    <artifactId>vulqon-spring-boot-starter</artifactId>
    <version>0.1.8</version>
</dependency>
```

The starter brings in `vulqon-core`. It auto-configures a `ProcessTaskResolver` and a `ProcessRegistry`, unless the application provides its own bean of either type.

## Create an injectable task

Register each Spring-managed task as a bean. The simplest approach is `@Component` with an explicit, stable bean name:

```java
import org.springframework.stereotype.Service;

@Service
public class CounterService {
    public Integer increment(Integer counter) {
        return counter + 1;
    }
}
```

Inject the service into the task with a constructor:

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
        Integer counter = (Integer) context.getVariable("counter");
        context.setVariable("counter", counterService.increment(counter));
    }
}
```

`CounterService` can be any Spring bean, for example a `@Service` or a bean declared with `@Bean`. Spring injects it through the task constructor.

In the Draw.io task element's `className` field, enter the bean name:

```text
incrementCounter
```

The resolver looks up that bean when the task runs. It also supports existing diagrams whose `className` is a fully qualified `ProcessTask` class name, provided exactly one Spring bean of that type exists. If several beans match, use a bean name to disambiguate them.

The task's package must be included in Spring's component scan. You can also register a task with a `@Bean` method instead of `@Component`.

## Load process diagrams at startup

The auto-configured registry is available for injection, but diagrams are not loaded automatically. `loadDirectory` takes a filesystem **directory** and loads `.drawio` files directly inside it (not an individual file path):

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

```properties
vulqon.processes-directory=/opt/my-app/processes
```

A path such as `src/main/resources/processes` is a source-tree path, not a reliable filesystem path after packaging the application as a JAR. For packaged deployments, use an external directory. The current `ProcessRegistry.loadDirectory(Path)` API reads from the filesystem.

## Use the registry

Inject the registry into a service or controller and pass process input/output through a `ProcessContext`:

```java
import org.springframework.stereotype.Service;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

@Service
public class WorkflowService {
    private final ProcessRegistry processRegistry;

    public WorkflowService(ProcessRegistry processRegistry) {
        this.processRegistry = processRegistry;
    }

    public Integer runTestProcess() {
        var context = new ProcessContext();
        context.setVariable("counter", 0);
        processRegistry.startProcessInstanceByName("Test", context);
        return (Integer) context.getVariable("counter");
    }
}
```

`Test` must match the name of the process in the Draw.io diagram. The process should start with `counter` set to `0` and connect to the `IncrementCounter` task; after execution, `runTestProcess()` returns `1`. Process data is passed through `ProcessContext`, while services such as `CounterService` are injected into the task.

## Provide a custom registry

If the application needs to configure the registry itself, declare a `ProcessRegistry` bean that accepts the starter's resolver. The auto-configuration backs off when it sees this bean:

```java
import org.springframework.context.annotation.Bean;
import vulqon.api.ProcessRegistry;
import vulqon.spi.ProcessTaskResolver;

@Bean
ProcessRegistry processRegistry(ProcessTaskResolver taskResolver) {
    var registry = new ProcessRegistry(taskResolver);
    registry.setLoggingEnabled(true);
    return registry;
}
```

Load diagrams separately with an `ApplicationRunner` as above. Do not inject a `ProcessRegistry` into the `@Configuration` class that is currently creating that same registry bean; that creates a dependency cycle.

## Task scope and concurrency

Spring's default scope is singleton, and the resolver returns that managed bean. Keep tasks stateless and safe for concurrent workflow executions. Store per-execution state in `ProcessContext`, not in task fields. If a task genuinely needs a new instance per run, use Spring's prototype scope; Vulqon asks Spring to resolve the bean each time the task executes.

## Troubleshooting

- **No task bean found:** check that the task is registered as a bean and included in component scanning; check that the diagram's `className` matches `incrementCounter` exactly.
- **Multiple beans for a class name:** configure a unique bean name in the diagram.
- **No process loaded:** call `loadDirectory` with the directory containing the `.drawio` files before starting the process.
- **Registry configuration cycle:** avoid defining a registry bean that constructor-injects the registry it is meant to create. Either use the auto-configured registry or construct your own from `ProcessTaskResolver`.


