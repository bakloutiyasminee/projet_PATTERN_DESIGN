package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.Catalogue;
import core.Distributeur;
import core.Paiement;
import core.Preparation;
import core.Stock;
import core.StockDeTest;
import exception.MachineHorsServiceException;
import exception.OperationImpossibleException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import model.Caisse;
import model.Cafe;
import model.Montants;
import model.Options;
import model.Recu;
import model.Tarifs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import state.ArgentInsere;
import state.Distribution;
import state.EnAttente;
import state.HorsService;
import strategy.RenduGlouton;

class StateTest {

    private static final BigDecimal TROIS = new BigDecimal("3");

    private Stock stock;
    private Caisse caisse;
    private Distributeur machine;

    @BeforeEach
    void preparer() {
        stock = StockDeTest.neuf();
        caisse = new Caisse();
        machine = machineAvec(boisson -> { });
    }

    private Distributeur machineAvec(Preparation preparation) {
        return new Distributeur(stock, new Catalogue(new Tarifs()), new Paiement(caisse),
                new RenduGlouton(caisse), preparation);
    }

    private static void refuse(Class<? extends Throwable> erreur, Executable... operations) {
        for (Executable operation : operations) {
            assertThrows(erreur, operation);
        }
    }

    private void payerUnCafe(Distributeur distributeur) {
        distributeur.insererArgent(TROIS);
        distributeur.choisirBoisson(Cafe.NOM);
    }

    @Test
    void cycleNormal() {
        assertInstanceOf(EnAttente.class, machine.getEtat());
        machine.insererArgent(TROIS);
        assertInstanceOf(ArgentInsere.class, machine.getEtat());
        machine.choisirBoisson(Cafe.NOM);
        assertInstanceOf(ArgentInsere.class, machine.getEtat());
        machine.valider();
        assertInstanceOf(EnAttente.class, machine.getEtat());
    }

    @Test
    void enAttenteNAutoriseQueLaConsultationEtLInsertion() {
        assertEquals(3, machine.consulterBoissons().size());
        refuse(OperationImpossibleException.class, () -> machine.choisirBoisson(Cafe.NOM),
                () -> machine.ajouterOption(Options.SUCRE), () -> machine.valider(), () -> machine.annuler(),
                () -> machine.remettreEnService());
        assertInstanceOf(EnAttente.class, machine.getEtat());
    }

    @Test
    void unMontantInvalideNeChangePasLEtat() {
        assertThrows(RuntimeException.class, () -> machine.insererArgent(BigDecimal.ZERO));
        assertInstanceOf(EnAttente.class, machine.getEtat());
    }

    @Test
    void pendantLaDistributionToutEstRefuse() {
        AtomicInteger controles = new AtomicInteger();
        Distributeur[] reference = new Distributeur[1];
        reference[0] = machineAvec(boisson -> {
            Distributeur m = reference[0];
            assertInstanceOf(Distribution.class, m.getEtat());
            refuse(OperationImpossibleException.class, () -> m.insererArgent(TROIS),
                    () -> m.choisirBoisson(Cafe.NOM), () -> m.ajouterOption(Options.LAIT),
                    m::valider, m::annuler, m::mettreHorsService);
            controles.incrementAndGet();
        });
        payerUnCafe(reference[0]);

        Recu recu = reference[0].valider();

        assertEquals(1, controles.get());
        assertEquals(new BigDecimal("1.50"), recu.monnaie().total());
        assertEquals(19, StockDeTest.quantite(Cafe.NOM));
        assertInstanceOf(EnAttente.class, reference[0].getEtat());
    }

    @Test
    void horsServiceRefuseToutPuisReprend() {
        machine.mettreHorsService();
        assertInstanceOf(HorsService.class, machine.getEtat());
        refuse(MachineHorsServiceException.class, () -> machine.insererArgent(TROIS),
                () -> machine.choisirBoisson(Cafe.NOM), () -> machine.ajouterOption(Options.SUCRE),
                () -> machine.valider(), () -> machine.annuler(), () -> machine.mettreHorsService());
        assertEquals(3, machine.consulterBoissons().size());
        machine.remettreEnService();
        assertInstanceOf(EnAttente.class, machine.getEtat());
    }

    @Test
    void lArretRembourseLeClientPresent() {
        payerUnCafe(machine);
        assertEquals(new BigDecimal("3.00"), machine.mettreHorsService().total());
        assertEquals(Montants.ZERO, machine.getCredit());
        assertTrue(machine.getCommande().isEmpty());
    }

    @Test
    void unIncidentDePreparationNeCouteNiArgentNiStock() {
        Distributeur enPanne = machineAvec(boisson -> {
            throw new IllegalStateException("pompe bloquée");
        });
        payerUnCafe(enPanne);
        Map<String, Integer> stockAvant = StockDeTest.quantites();

        MachineHorsServiceException erreur = assertThrows(MachineHorsServiceException.class, enPanne::valider);

        assertTrue(erreur.getMessage().contains("3,00 DT remboursés"));
        assertEquals(stockAvant, StockDeTest.quantites());
        assertEquals(new Caisse().getPieces(), caisse.getPieces());
        assertEquals(Montants.ZERO, enPanne.getCredit());
        assertInstanceOf(HorsService.class, enPanne.getEtat());
        assertEquals(1, enPanne.getPannes().size());
    }
}
