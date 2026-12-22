package exception;

public class OperationImpossibleException extends DistributeurException {

    public OperationImpossibleException(String detail) {
        super("Opération impossible dans l'état actuel : " + detail);
    }
}
