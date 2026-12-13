# Vulqon

[![Maven Central](https://img.shields.io/maven-central/v/io.github.timzten/vulqon-core)](https://central.sonatype.com/artifact/io.github.timzten/vulqon-core)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Vulqon is a Java workflow engine that turns process diagrams created in
[draw.io / diagrams.net](https://www.diagrams.net/) into executable workflows.
Define the flow visually, implement its actions as Java tasks, and let Vulqon
load and run the diagram.

## How it works

- **Draw the process** in a `.drawio` file using start, end, task, decision, and
  connection elements.
- **Implement tasks** as Java classes that implement `ProcessTask`. Tasks can
  read and update values in a shared `ProcessContext`.
- **Load and run diagrams** with `ProcessRegistry`. It scans the classpath for
  task implementations, loads diagrams from a directory, and starts a process
  by its diagram ID.
- **Route decisions** with expressions on outgoing connections. Vulqon evaluates
  these expressions against the process variables; a connection marked as the
  default is used when no condition matches.

Vulqon is a Maven multi-module project and requires Java 21.

## Modules

- [`vulqon-core`](vulqon-core/) contains the process API and runtime, including
  Draw.io parsing, task discovery, and process execution.
- [`vulqon-examples`](vulqon-examples/) contains a runnable example, custom
  tasks, and the sample diagram `processes.drawio`.

## Build and run the example

From the repository root, build the example and its core dependency:

```shell
mvn package
```

Then run `vulqon.Main` from your IDE with the repository root as the working
directory. It uses [Project Euler Problem 1](https://projecteuler.net/problem=1)
as a workflow example: it loads the diagram from
`vulqon-examples`, initializes the process variables, and
starts the process with the diagram ID.

The example's `IncrementCounter` and `UpdateResult` classes show how to implement
tasks. Their `@Task` names are referenced by the `className` fields of task
elements in the diagram.

## Use Vulqon in a process

Add `vulqon-core` as a dependency to your Maven project:

```xml
<dependency>
    <groupId>io.github.timzten</groupId>
    <artifactId>vulqon-core</artifactId>
    <version>0.1.2</version>
</dependency>
```

The `0.1.2` artifact will be available from Maven Central after that release is
published. For a local checkout, build and install the modules first with
`mvn install`.

Implement a task with a public no-argument constructor, for example:

```java
import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;
import vulqon.api.annotations.Task;

@Task("Greet")
public class Greet implements ProcessTask {
    @Override
    public void execute(ProcessContext context) {
        context.setVariable("message", "Hello from Vulqon");
    }
}
```

Create a Draw.io diagram with a start element, task elements, connections, and
an end element. Set each task element's `className` to its `@Task` name (here,
`Greet`). Give the diagram a process ID, then load and start it:

```java
import java.nio.file.Path;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

var registry = ProcessRegistry.createDefault();
registry.loadDirectory(Path.of("src/main/resources/processes"));

var context = new ProcessContext();
registry.startProcessInstance("your-diagram-id", context);

System.out.println(context.getVariable("message"));
```

The directory may contain one or more `.drawio` files. Use the ID of the
diagram you want to execute as the first argument to `startProcessInstance`.

## Draw.io shape library

The repository includes [`vulqon-library.xml`](vulqon-library.xml), a Draw.io
custom shape library with ready-to-use **Start**, **End**, **Task**,
**Decision**, **Connection**, and **Process** elements. In Draw.io / diagrams.net,
choose **File > Open Library From > Device** and select `vulqon-library.xml` to
add the shapes to the editor. The library elements include the Vulqon-specific
`type` and task/connection attributes used when the diagram is loaded.

## Releases

Releases are published to Maven Central by pushing a `vMAJOR.MINOR.PATCH` Git
tag. See [docs/RELEASING.md](docs/RELEASING.md) for the one-time setup and
release procedure.
