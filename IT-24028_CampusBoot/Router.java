import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Maps request paths to @Route methods of the registered beans.
 */
public class Router {

    public static String dispatch(Container c, String path) {
        for (Object bean : c.getBeans()) {
            for (Method method : bean.getClass().getDeclaredMethods()) {
                Route route = method.getAnnotation(Route.class);
                if (route != null && resolvePath(route).equals(path)) {
                    try {
                        method.setAccessible(true);
                        return (String) method.invoke(bean);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        throw new RuntimeException("Cannot invoke " + method.getName(), e);
                    }
                }
            }
        }
        return "404 Not Found: " + path;
    }

    /** path() wins; value() supports the @Route("/x") shorthand. */
    private static String resolvePath(Route route) {
        return route.path().isEmpty() ? route.value() : route.path();
    }
}
