package eu.ibagroup.evaluator;

public class EvaluatorException extends RuntimeException {

    public EvaluatorException(Throwable cause) {
        super(cause);
    }

    public EvaluatorException(String message) {
        super(message);
    }

    public EvaluatorException(String message, Throwable cause) {
        super(message, cause);
    }
}
