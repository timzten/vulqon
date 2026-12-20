package vulqon.spring.boot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.interfaces.ProcessTask;
import vulqon.spi.ProcessTaskResolver;
import vulqon.internal.core.elements.TaskElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class VulqonAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(BootApplicationConfiguration.class, TaskConfiguration.class);

    @Test
    void shouldAutoConfigureRegistryAndExecuteSpringTaskByBeanName() {
        contextRunner.run(context -> {
            // Arrange
            var registry = context.getBean(ProcessRegistry.class);
            var resolver = context.getBean(ProcessTaskResolver.class);
            var processContext = new ProcessContext();
            var taskElement = TaskElement.builder()
                    .id("task-1")
                    .className("injectedTask")
                    .build();

            // Act
            taskElement.executeWithTaskResolver(processContext, registry, resolver);

            // Assert
            assertNotNull(context.getBean("vulqonProcessTaskResolver"));
            assertEquals("injected", processContext.getVariable("result"));
        });
    }

    @Test
    void shouldResolveExistingClassNameToSpringBean() {
        contextRunner.run(context -> {
            // Arrange
            var registry = context.getBean(ProcessRegistry.class);
            var resolver = context.getBean(ProcessTaskResolver.class);
            var processContext = new ProcessContext();
            var taskElement = TaskElement.builder()
                    .id("task-1")
                    .className(InjectedTask.class.getName())
                    .build();

            // Act
            taskElement.executeWithTaskResolver(processContext, registry, resolver);

            // Assert
            assertEquals("injected", processContext.getVariable("result"));
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class TaskConfiguration {
        @Bean
        TaskService taskService() {
            return () -> "injected";
        }

        @Bean
        InjectedTask injectedTask(TaskService taskService) {
            return new InjectedTask(taskService);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class BootApplicationConfiguration {
    }

    @FunctionalInterface
    interface TaskService {
        String result();
    }

    static class InjectedTask implements ProcessTask {
        private final TaskService taskService;

        InjectedTask(TaskService taskService) {
            this.taskService = taskService;
        }

        @Override
        public void execute(ProcessContext context) {
            context.setVariable("result", taskService.result());
        }
    }
}
