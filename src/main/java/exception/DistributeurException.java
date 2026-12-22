package exception;

/** Erreur métier du distributeur ; son message est destiné à être affiché à l'utilisateur. */
public class DistributeurException extends RuntimeException {

    public DistributeurException(String message) {
        super(message);
    }
}
