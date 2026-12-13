package vulqon.api.annotations;

import vulqon.api.interfaces.ProcessTask;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Assigns a short name to a {@link ProcessTask} implementation.
 * If no name is specified, the class's simple name is used.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Task {
    String value() default "";
}
