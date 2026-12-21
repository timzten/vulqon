package vulqon.spring.boot;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.context.ApplicationContext;
import vulqon.api.exceptions.TaskResolutionException;
import vulqon.api.interfaces.ProcessTask;
import vulqon.spi.ProcessTaskResolver;

import java.util.Objects;

/**
 * Resolves Vulqon tasks from Spring beans.
 *
 * <p>Bean names are preferred. For backward compatibility, a fully qualified
 * {@link ProcessTask} class name is also accepted when exactly one matching
 * Spring bean exists.</p>
 */
public final class SpringProcessTaskResolver implements ProcessTaskResolver {
    private final ApplicationContext applicationContext;

    public SpringProcessTaskResolver(ApplicationContext applicationContext) {
        this.applicationContext = Objects.requireNonNull(applicationContext, "applicationContext must not be null");
    }

    @Override
    public ProcessTask resolve(String identifier) {
        Objects.requireNonNull(identifier, "identifier must not be null");

        if (applicationContext.containsBean(identifier)) {
            try {
                return applicationContext.getBean(identifier, ProcessTask.class);
            } catch (BeansException e) {
                throw new TaskResolutionException(
                        "Spring bean '" + identifier + "' is not a usable ProcessTask", e);
            }
        }

        Class<? extends ProcessTask> taskClass;
        try {
            ClassLoader classLoader = applicationContext.getClassLoader();
            if (classLoader == null) {
                classLoader = SpringProcessTaskResolver.class.getClassLoader();
            }
            taskClass = Class.forName(identifier, false, classLoader).asSubclass(ProcessTask.class);
        } catch (ClassNotFoundException | ClassCastException | LinkageError e) {
            throw new TaskResolutionException(
                    "No Spring task bean or ProcessTask class found for '" + identifier + "'", e);
        }

        String[] beanNames = BeanFactoryUtils.beanNamesForTypeIncludingAncestors(applicationContext, taskClass);
        if (beanNames.length == 0) {
            throw new TaskResolutionException(
                    "No Spring bean found for task class '" + identifier + "'");
        }
        if (beanNames.length > 1) {
            throw new TaskResolutionException(
                    "Multiple Spring beans found for task class '" + identifier + "': "
                            + String.join(", ", beanNames));
        }

        try {
            return applicationContext.getBean(beanNames[0], ProcessTask.class);
        } catch (BeansException e) {
            throw new TaskResolutionException(
                    "Could not get Spring task bean '" + beanNames[0] + "'", e);
        }
    }
}
