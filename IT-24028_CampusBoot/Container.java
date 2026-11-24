import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A tiny IoC container: creates @Component beans and injects @Value fields.
 */
public class Container {

    private final Map<String, Object> beans = new LinkedHashMap<>();

    /** Registers every class that is annotated with @Component. */
    public void scan(Class<?>... classes) {
        for (Class<?> clazz : classes) {
            Component component = clazz.getAnnotation(Component.class);
            if (component == null) {
                System.out.println("[Container] Skipped: " + clazz.getSimpleName() + " (no @Component)");
                continue;
            }

            String name = component.value();
            if (name.isEmpty()) {
                String simple = clazz.getSimpleName();
                name = Character.toLowerCase(simple.charAt(0)) + simple.substring(1);
            }

            try {
                Object instance = clazz.getDeclaredConstructor().newInstance();
                beans.put(name, instance);
                System.out.println("[Container] Registered: " + name + " (" + clazz.getSimpleName() + ")");
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Cannot create bean " + clazz.getName(), e);
            }
        }
    }

    /** Injects configuration values into every @Value field of every bean. */
    public void injectValues(Map<String, String> config) {
        for (Object bean : beans.values()) {
            Class<?> clazz = bean.getClass();
            for (Field field : clazz.getDeclaredFields()) {
                Value annotation = field.getAnnotation(Value.class);
                if (annotation == null) {
                    continue;
                }

                String key = annotation.value();
                if (!config.containsKey(key)) {
                    System.out.println("[Container] Skipped: " + key + " (key not found in config)");
                    continue;
                }

                try {
                    field.setAccessible(true);
                    field.set(bean, convert(config.get(key), field.getType()));
                    System.out.println("[Container] Injected: " + key + " -> "
                            + clazz.getSimpleName() + "." + field.getName());
                } catch (IllegalAccessException | IllegalArgumentException e) {
                    System.out.println("[Container] Skipped: " + key + " (" + e.getMessage() + ")");
                }
            }
        }
    }

    /** Returns the bean registered under the given name (or null). */
    public Object getBean(String name) {
        return beans.get(name);
    }

    /** All registered beans (used by the Router). */
    public Collection<Object> getBeans() {
        return Collections.unmodifiableCollection(beans.values());
    }

    private static Object convert(String raw, Class<?> type) {
        if (type == String.class) {
            return raw;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.parseInt(raw.trim());
        }
        if (type == long.class || type == Long.class) {
            return Long.parseLong(raw.trim());
        }
        if (type == double.class || type == Double.class) {
            return Double.parseDouble(raw.trim());
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.parseBoolean(raw.trim());
        }
        throw new IllegalArgumentException("Unsupported field type: " + type.getSimpleName());
    }
}
