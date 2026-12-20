package vulqon.spring.boot;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import vulqon.api.ProcessRegistry;
import vulqon.spi.ProcessTaskResolver;

/**
 * Auto-configuration for Vulqon applications using Spring Boot.
 */
@AutoConfiguration
public class VulqonAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(ProcessTaskResolver.class)
    ProcessTaskResolver vulqonProcessTaskResolver(ApplicationContext applicationContext) {
        return new SpringProcessTaskResolver(applicationContext);
    }

    @Bean
    @ConditionalOnMissingBean(ProcessRegistry.class)
    ProcessRegistry processRegistry(ProcessTaskResolver taskResolver) {
        return new ProcessRegistry(taskResolver);
    }
}
