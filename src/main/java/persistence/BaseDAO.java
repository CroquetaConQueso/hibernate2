package persistence;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

public abstract class BaseDAO<T> {
    private static final Validator validator;

    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * Valida la entidad según las anotaciones de Hibernate Validator.
     * Si falla, lanza una excepción con los mensajes de error amigables.
     */
    protected void validar(T entidad) {
        Set<ConstraintViolation<T>> violations = validator.validate(entidad);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder("Errores de validación:\n");
            for (ConstraintViolation<T> v : violations) {
                sb.append(" • ").append(v.getMessage()).append("\n");
            }
            throw new RuntimeException(sb.toString());
        }
    }
}