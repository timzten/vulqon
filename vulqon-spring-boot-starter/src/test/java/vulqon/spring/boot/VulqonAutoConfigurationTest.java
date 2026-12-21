package vulqon.spring.boot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.StaticApplicationContext;
import vulqon.api.ProcessContext;
import vulqon.api.ProcessRegistry;
import vulqon.api.exceptions.TaskResolutionException;
import vulqon.api.interfaces.ProcessTask;
import vulqon.internal.core.elements.TaskElement;
import vulqon.spi.ProcessTaskResolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void shouldResolveParentContextTaskByClassName() {
        var parent = new StaticApplicationContext();
        var task = new InjectedTask(() -> "parent");
        parent.getBeanFactory().registerSingleton("parentTask", task);
        var child = new StaticApplicationContext(parent);

        try {
            var resolver = new SpringProcessTaskResolver(child);

            assertSame(task, resolver.resolve(InjectedTask.class.getName()));
        } finally {
            child.close();
            parent.close();
        }
    }

    @Test
    void shouldResolveJdkProxiedTaskByBeanName() {
        var context = new StaticApplicationContext();
        var proxy = (ProcessTask) java.lang.reflect.Proxy.newProxyInstance(
                ProcessTask.class.getClassLoader(),
                new Class<?>[]{ProcessTask.class},
                (instance, method, arguments) -> null);
        context.getBeanFactory().registerSingleton("proxiedTask", proxy);

        try {
            assertSame(proxy, new SpringProcessTaskResolver(context).resolve("proxiedTask"));
        } finally {
            context.close();
        }
    }

    @Test
    void shouldUseApplicationContextClassLoaderForClassNameFallback() throws Exception {
        String className = IsolatedTask.class.getName();
        ClassLoader applicationClassLoader = new ClassLoader(getClass().getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.equals(className)) {
                    Class<?> loadedClass = findLoadedClass(name);
                    if (loadedClass == null) {
                        String resourceName = "/" + name.replace('.', '/') + ".class";
                        try (var input = IsolatedTask.class.getResourceAsStream(resourceName)) {
                            if (input == null) {
                                throw new ClassNotFoundException(name);
                            }
                            byte[] bytes = input.readAllBytes();
                            loadedClass = defineClass(name, bytes, 0, bytes.length);
                        } catch (java.io.IOException e) {
                            throw new ClassNotFoundException(name, e);
                        }
                    }
                    if (resolve) {
                        resolveClass(loadedClass);
                    }
                    return loadedClass;
                }
                return super.loadClass(name, resolve);
            }
        };
        var context = new StaticApplicationContext();
        context.setClassLoader(applicationClassLoader);
        var isolatedTaskClass = Class.forName(className, false, applicationClassLoader);
        var task = (ProcessTask) isolatedTaskClass.getDeclaredConstructor().newInstance();
        context.getBeanFactory().registerSingleton("isolatedTask", task);

        try {
            assertSame(task, new SpringProcessTaskResolver(context).resolve(className));
        } finally {
            context.close();
        }
    }

    @Test
    void shouldWrapLinkageErrorsDuringClassLoading() {
        var context = new StaticApplicationContext();
        context.setClassLoader(new ClassLoader(getClass().getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.equals("missing.DependencyTask")) {
                    throw new NoClassDefFoundError("missing dependency");
                }
                return super.loadClass(name, resolve);
            }
        });

        try {
            var exception = assertThrows(
                    TaskResolutionException.class,
                    () -> new SpringProcessTaskResolver(context).resolve("missing.DependencyTask"));

            assertEquals("No Spring task bean or ProcessTask class found for 'missing.DependencyTask'",
                    exception.getMessage());
            assertEquals(NoClassDefFoundError.class, exception.getCause().getClass());
        } finally {
            context.close();
        }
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

    public static class IsolatedTask implements ProcessTask {
        @Override
        public void execute(ProcessContext context) {
        }
    }
}
