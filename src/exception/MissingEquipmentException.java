package exception;

public class MissingEquipmentException extends RuntimeException {
    public MissingEquipmentException(String message) {
        super(message);
    }
}
