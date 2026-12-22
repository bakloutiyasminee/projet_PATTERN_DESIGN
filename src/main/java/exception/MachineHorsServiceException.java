package exception;

public class MachineHorsServiceException extends DistributeurException {

    public MachineHorsServiceException(String detail) {
        super("Machine hors service : " + detail);
    }
}
