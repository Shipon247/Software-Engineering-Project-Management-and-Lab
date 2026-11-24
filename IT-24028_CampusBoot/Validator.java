import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates objects using the @Range annotation.
 */
public class Validator {

    public static List<String> validate(Object obj) {
        List<String> violations = new ArrayList<>();

        for (Field field : obj.getClass().getDeclaredFields()) {
            Range range = field.getAnnotation(Range.class);
            if (range == null || (field.getType() != int.class && field.getType() != Integer.class)) {
                continue;
            }

            try {
                field.setAccessible(true);
                int value = field.getInt(obj);
                if (value < range.min() || value > range.max()) {
                    violations.add(field.getName() + " - " + range.message() + " (actual: " + value + ")");
                }
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Cannot read field " + field.getName(), e);
            }
        }
        return violations;
    }
}
