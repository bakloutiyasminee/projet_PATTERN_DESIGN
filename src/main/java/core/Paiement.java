package core;

import exception.CreditInsuffisantException;
import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import model.Caisse;
import model.Monnaie;
import model.Montants;
import model.Piece;
import strategy.RenduMonnaieStrategy;

/** Crédit du client : insertion, débit, remboursement et rendu de monnaie. */
public class Paiement {

    public static final BigDecimal CREDIT_MAXIMUM = new BigDecimal("20.00");

    private final Caisse caisse;
    private final Map<Piece, Integer> piecesInserees = new EnumMap<>(Piece.class);
    private BigDecimal credit = Montants.ZERO;

    public Paiement(Caisse caisse) {
        this.caisse = caisse;
    }

    public void inserer(BigDecimal montant) {
        BigDecimal valide = Montants.valider(montant);
        BigDecimal nouveauCredit = credit.add(valide);
        if (nouveauCredit.compareTo(CREDIT_MAXIMUM) > 0) {
            throw new SaisieInvalideException("Montant refusé : le crédit est limité à "
                    + Montants.formater(CREDIT_MAXIMUM) + ".");
        }
        Map<Piece, Integer> pieces = Piece.decomposer(valide);
        caisse.deposer(pieces);
        pieces.forEach((piece, nombre) -> piecesInserees.merge(piece, nombre, Integer::sum));
        credit = nouveauCredit;
    }

    public BigDecimal getCredit() {
        return credit;
    }

    public boolean estSuffisant(BigDecimal prix) {
        return credit.compareTo(prix) >= 0;
    }

    public void exigerSuffisant(BigDecimal prix) {
        if (!estSuffisant(prix)) {
            throw new CreditInsuffisantException(prix, credit);
        }
    }

    /** Calcule la monnaie d'un achat sans rien modifier. */
    public Monnaie calculerMonnaie(BigDecimal prix, RenduMonnaieStrategy strategie) {
        exigerSuffisant(prix);
        return strategie.calculerRendu(credit.subtract(prix));
    }

    /** Encaisse le prix : les pièces insérées appartiennent désormais à la machine. */
    public void debiter(BigDecimal prix) {
        exigerSuffisant(prix);
        credit = credit.subtract(prix);
        piecesInserees.clear();
    }

    /** Restitue le reste du crédit après un débit. */
    public void rendreMonnaie(Monnaie monnaie) {
        if (monnaie.total().compareTo(credit) != 0) {
            throw new IllegalArgumentException("La monnaie ne correspond pas au crédit restant.");
        }
        caisse.retirer(monnaie);
        credit = Montants.ZERO;
    }

    /** Rend exactement les pièces insérées : un remboursement est donc toujours possible. */
    public Monnaie rembourser() {
        Monnaie remboursement = new Monnaie(piecesInserees);
        rendreMonnaie(remboursement);
        piecesInserees.clear();
        return remboursement;
    }
}
