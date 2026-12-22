package exception;

public class BoissonIndisponibleException extends DistributeurException {

    public BoissonIndisponibleException(String boisson) {
        super("Boisson indisponible : " + boisson + ".");
    }
}
