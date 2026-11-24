import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Maps a URL path to a method.
 *
 * The specification asks for an element named path(), but the starter code
 * uses the shorthand form @Route("/hello"). Java only allows that shorthand
 * for an element called value(), so both elements are declared:
 *   @Route("/hello")        -> value()
 *   @Route(path = "/hello") -> path()
 * The Router reads path() first and falls back to value().
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Route {
    String path() default "";
    String value() default "";
}
