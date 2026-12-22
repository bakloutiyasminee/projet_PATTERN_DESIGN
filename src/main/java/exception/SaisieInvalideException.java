package exception;

/** Valeur refusée : montant, quantité ou nom inconnu. */
public class SaisieInvalideException extends DistributeurException {

    public SaisieInvalideException(String message) {
        super(message);
    }
}
