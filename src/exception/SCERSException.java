package exception;

public class SCERSException extends Exception {
    public SCERSException(String message) {
        super(message);
    }

    /* Wraps another exception and keeps it as the cause */
    public SCERSException(String message, Throwable cause) {
        super(message, cause);
    }
}