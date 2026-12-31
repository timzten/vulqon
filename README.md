# Vulqon

[![Maven Central](https://img.shields.io/maven-central/v/io.github.timzten/vulqon-core)](https://central.sonatype.com/artifact/io.github.timzten/vulqon-core)
[![License: MIT](https://img.shields.io/badge/License-MIT-orange.svg)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)

Vulqon is a Java workflow engine that turns process diagrams created in
[draw.io / diagrams.net](https://www.diagrams.net/) into executable workflows.
Define the flow visually, implement its actions as Java tasks, and let Vulqon
load and run the diagram.

---

## How it works

- **Draw the process** in a `.drawio` file using start, end, task, decision, and
  connection elements.
- **Implement tasks** as Java classes that implement `ProcessTask`. Tasks can
  read and update values in a shared `ProcessContext`.
- **Load and run diagrams** with `ProcessRegistry`. It loads diagrams from a
  directory and starts a process by its diagram name. Task elements identify
  their task by class name. Spring Boot applications can use Spring bean names
  through the [starter](./vulqon-spring-boot-starter/README.md).
- **Route decisions** with expressions on outgoing connections. Vulqon evaluates
  these expressions against the process variables; a connection marked as the
  default is used when no condition matches.

---

## Modules

- [`vulqon-core`](vulqon-core/) contains the process API and runtime, including
  Draw.io parsing, task loading, and process execution.
- [`vulqon-spring-boot-starter`](vulqon-spring-boot-starter/) provides optional
  Spring Boot auto-configuration and dependency injection for tasks; see its
  [usage guide](./vulqon-spring-boot-starter/README.md).
- [`vulqon-examples`](vulqon-examples/) contains runnable examples that model
  and solve the first two Project Euler problems, along with custom tasks and
  the sample diagram `processes.drawio`.

## Getting Started

### Installation

---

Add `vulqon-core` as a dependency to your Maven project:
```xml
<dependency>
    <groupId>io.github.timzten</groupId>
    <artifactId>vulqon-core</artifactId>
    <version>0.1.10</version>
</dependency>
```

For Spring Boot applications, use
[`vulqon-spring-boot-starter`](./vulqon-spring-boot-starter/README.md); it includes
`vulqon-core` and provides auto-configuration for the registry and task injection.

---

### Import the Provided Element Library

The repository includes [vulqon-library.xml](vulqon-library.xml), a Draw.io
custom element library with ready-to-use **Start**, **End**, **Task**,
**Decision**, **Connection**, and **Process** elements.
In Draw.io / diagrams.net,
choose **File > Open Library From > Device** and select `vulqon-library.xml` to
add the elements to the editor. The library elements include the Vulqon-specific
`type` and task/connection attributes used when the diagram is loaded.

---

### Draw Your Process

Start by creating your process diagram.

**⚠️ Make sure to use only the elements from the provided element library (including the connection element), as they already contain the necessary properties to be executable.**

The image below shows a minimalist example:

![Minimalist process diagram](docs/images/simple-workflow.png)

Once your diagram is complete, right-click on a task element and choose
`Edit Data...`. With plain `vulqon-core`, enter the fully qualified Java class
name in the `className` field. The Spring Boot starter also supports bean names;
see the [Spring Boot usage guide](./vulqon-spring-boot-starter/README.md).
Here is how the configuration window looks:

![Task element configuration window](docs/images/task-settings.png)

Also, give your process a name so you can reference it later for execution.
Right-click the toolbar at the bottom of draw.io and select `Rename...`.
This is what the rename dialog looks like:

![Rename process dialog](docs/images/rename-process.png)

Save the diagram somewhere in your project, for example under a folder called `processes`.

**⚠️ Make sure to save the file with the `.drawio` extension.**

---

### Run the Process

Now, implement your classes, and then you can start the process by its name. The following example demonstrates how:

📄**IncrementCounter.java**
```java
package vulqon.tasks;

import vulqon.api.ProcessContext;
import vulqon.api.interfaces.ProcessTask;

public class IncrementCounter implements ProcessTask {
  @Override
  public void execute(ProcessContext context) {
    Integer counter = context.getVariable("counter", Integer.class);
    context.setVariable("counter", counter + 1);
  }
}
```

Pass the expected class to `getVariable` to retrieve a process variable without an explicit cast.

📄**Main.java**
```java
package vulqon;

import java.nio.file.Path;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;

public class Main {
    public static void main(String[] args) {
        var registry = new ProcessRegistry();
        registry.setLoggingEnabled(true); // Optional: log each process step at INFO level
        registry.loadDirectory(Path.of("src/main/resources/processes"));

        var context = new ProcessContext();
        context.setVariable("counter", 0);

        registry.startProcessInstanceByName("Test", context);

        System.out.println(context.getVariable("counter")); // Output 1
    }
}
```

Alternatively, the same counter process can be started with the fluent builder:

```java
Integer result = registry.callProcess("Test")
        .withContextVar("counter", 0)
        .andReturn("counter", Integer.class);

System.out.println(result); // Output 1
```

---

## Process Linking

You can reuse existing processes within other processes by using the `Process`
element. It calls another process
definition and continues with the next connected element after that process
returns.

![Process element](docs/images/process-element.png)

To execute another process, right-click the element in draw.io and select `Edit Link...`. In the dialog that appears, you can choose another process to link.

![Process linking dialog](docs/images/process-linking.png)

In the background, the corresponding process ID is stored in the element. The engine then executes the process with the specified ID.

---

## Validate Diagrams

Call `registry.validate()` after loading to find errors such as missing
connections, decisions without exactly one default connection, unreachable
elements, or broken process links. It throws a `ProcessDefinitionException`
listing all problems. Loading and running processes does not validate
automatically, so call it from a test or at application startup.

---

## AI-Assisted Development

The [`vulqon-workflow`](.github/skills/vulqon-workflow/SKILL.md) agent skill guides a
coding assistant through planning the flow directly as a `.drawio` diagram,
having you review it, implementing the tasks, and testing them. No MCP server is
required; the [draw.io MCP server](https://github.com/jgraph/drawio-mcp) can
optionally open the diagram in the editor. Copy the `.github/skills/vulqon-workflow`
folder into the skills directory of your own project, for example
`.github/skills/` for GitHub Copilot or `.claude/skills/` for Claude Code.

The [`vulqon-examples`](vulqon-examples/) were built entirely using this skill.
Only a few diagram adjustments were needed to improve their appearance and
readability.

---

## Element Properties

The following table describes the available element properties, on which elements these can be used, valid values, and descriptions:

| Name       | Element(s)                                                    | Possible Values                                       | Description                                                                                                                                                                                                    |
|------------|---------------------------------------------------------------|-------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| type       | Start, End, Task, Decision, Connection, Process | start, end, task, decision, connection, process | Defines how the element is interpreted by the engine.|
| condition  | Connection                                                    | e.g. `counter % 2 == 0` or `text == 'foo'`          | Controls the flow from a `decision` element. A matching condition selects the connection. All outgoing connections from a decision should either have a condition or one connection should be marked as the default. |
| isDefault  | Connection                                                    | true, false                                           | Marks a connection as the default path. If no condition matches, this path is taken. Exactly one outgoing connection should be marked as the default when a default route is needed. |
| className  | Task                                                          | e.g. `vulqon.tasks.IncrementCounter`                 | Fully qualified task class name. With Spring Boot, a Spring bean name is also supported; see the [starter guide](./vulqon-spring-boot-starter/README.md). |
| data       | Task, Process                          | JSON object, e.g. `{"counter": 1}`                   | Adds the object's entries to the shared process context before the task or linked process executes. Values remain in the context until explicitly replaced or the context is discarded. |

All of these properties are pre-configured in the provided element library.
Only the `type` field is already filled — the rest must be completed manually for each element.

---

## License

This project is licensed under the [MIT License](LICENSE).