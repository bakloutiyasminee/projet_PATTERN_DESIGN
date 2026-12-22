package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import decorator.Sucre;
import exception.OperationImpossibleException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommandeTest {

    private final Commande commande = new Commande(new Cafe(new BigDecimal("1.50")));

    private void ajouterSucre() {
        commande.ajouterOption(Options.SUCRE, new Sucre(commande.getBoisson(), new BigDecimal("0.20")));
    }

    @Test
    void recalculeLePrixAChaqueOption() {
        assertEquals(new BigDecimal("1.50"), commande.getPrixTotal());
        ajouterSucre();
        assertEquals(new BigDecimal("1.70"), commande.getPrixTotal());
        assertEquals(List.of(Options.SUCRE), commande.getOptions());
    }

    @Test
    void refuseDeuxFoisLaMemeOption() {
        ajouterSucre();
        assertThrows(OperationImpossibleException.class, this::ajouterSucre);
        assertEquals(new BigDecimal("1.70"), commande.getPrixTotal());
    }

    @Test
    void suitLeCycleDeVie() {
        assertEquals(StatutCommande.EN_COURS, commande.getStatut());
        assertThrows(OperationImpossibleException.class, commande::marquerDistribuee);
        commande.confirmer();
        assertEquals(StatutCommande.CONFIRMEE, commande.getStatut());
        assertThrows(OperationImpossibleException.class, this::ajouterSucre);
        commande.marquerDistribuee();
        assertEquals(StatutCommande.DISTRIBUEE, commande.getStatut());
        assertThrows(OperationImpossibleException.class, commande::annuler);
    }

    @Test
    void peutEtreAnnuleeAvantDistribution() {
        commande.annuler();
        assertEquals(StatutCommande.ANNULEE, commande.getStatut());
        assertThrows(OperationImpossibleException.class, commande::confirmer);
    }
}
