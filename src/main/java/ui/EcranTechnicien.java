package ui;

import facade.DistributeurFacade;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import maintenance.Controle;
import maintenance.GestionMaintenance;
import model.Monnaie;
import model.Montants;

/** Espace technicien : état, diagnostic et opérations de maintenance. */
public class EcranTechnicien extends Ecran {

    private final transient GestionMaintenance maintenance;
    private final JLabel etat = Theme.texte("", Font.BOLD, 26, Theme.SUCCES);
    private final JLabel nombreAlertes = Theme.texte("", Font.BOLD, 26, Theme.SUCCES);
    private final Tableau controles = new Tableau("table controles", "Élément", "Niveau", "Détail")
            .avecLargeurs(110, 120, 420);
    private final Tableau journal = new Tableau("table journal", "Date", "Intervention")
            .avecLargeurs(180, 470);
    private final JTextField panne = new JTextField();

    public EcranTechnicien(DistributeurFacade facade) {
        super(facade, "Mettez la machine hors service avant toute intervention.");
        this.maintenance = facade.getGestionMaintenance();
        add(message, BorderLayout.NORTH);
        add(panneauSuivi(), BorderLayout.CENTER);
        add(Defilement.vertical(panneauOperations()), BorderLayout.EAST);
        actualiser();
    }

    // ----- Construction -----

    private JPanel panneauSuivi() {
        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 14));
        tables.setOpaque(false);
        tables.add(section("Contrôles de la machine", controles));
        tables.add(section("Journal de maintenance", journal));

        JPanel panneau = new JPanel(new BorderLayout(0, 14));
        panneau.setOpaque(false);
        panneau.add(Theme.ligne(12, List.of(
                Carte.indicateur("État de la machine", etat),
                Carte.indicateur("Alertes techniques", nombreAlertes))), BorderLayout.NORTH);
        panneau.add(tables, BorderLayout.CENTER);
        return panneau;
    }

    private static JPanel section(String titre, Tableau tableau) {
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setOpaque(false);
        section.add(Theme.titre(titre), BorderLayout.NORTH);
        section.add(tableau, BorderLayout.CENTER);
        return section;
    }

    private JPanel panneauOperations() {
        panne.setName("panne");
        JPanel boutons = new JPanel(new GridLayout(0, 1, 0, 8));
        boutons.setOpaque(false);
        boutons.add(Theme.titre("Opérations"));
        boutons.add(bouton("Lancer un diagnostic", false, this::diagnostiquer));
        boutons.add(bouton("Mettre hors service", true, this::mettreHorsService));
        boutons.add(bouton("Nettoyer la machine", false, () -> operation(
                maintenance::nettoyer, "Nettoyage effectué.")));
        boutons.add(bouton("Recharger la monnaie", false, () -> operation(
                maintenance::rechargerMonnaie, "Réserve de monnaie rechargée.")));
        boutons.add(bouton("Réparer les pannes", false, () -> operation(
                maintenance::reparerPannes, "Pannes réparées. La machine peut être remise en service.")));
        boutons.add(bouton("Remettre en service", true, () -> operation(
                maintenance::remettreEnService, "Machine vérifiée et remise en service.")));
        boutons.add(Theme.texte("Panne constatée", Font.PLAIN, 13, Theme.TEXTE_DOUX));
        boutons.add(panne);
        boutons.add(bouton("Déclarer la panne", false, this::declarerPanne));

        Carte carte = new Carte(new BorderLayout());
        carte.add(boutons, BorderLayout.NORTH);
        return carte.avecLargeur(270);
    }

    private static Bouton bouton(String texte, boolean plein, Runnable action) {
        Bouton bouton = plein
                ? Bouton.plein(texte, Theme.PRINCIPAL, action)
                : Bouton.contour(texte, Theme.PRINCIPAL, action);
        bouton.setName(texte);
        return bouton;
    }

    // ----- Actions -----

    private void operation(Runnable action, String confirmation) {
        executer(() -> {
            action.run();
            message.succes(confirmation);
        });
    }

    private void diagnostiquer() {
        executer(() -> {
            List<Controle> alertes = maintenance.diagnostiquer();
            if (alertes.isEmpty()) {
                message.succes("Diagnostic terminé : aucun problème détecté.");
            } else {
                message.information("Diagnostic terminé : " + alertes.size() + " point(s) à traiter. "
                        + alertes.get(0).detail());
            }
        });
    }

    private void mettreHorsService() {
        executer(() -> annoncerArret("Machine mise hors service.", maintenance.mettreHorsService()));
    }

    private void declarerPanne() {
        executer(() -> {
            annoncerArret("Panne enregistrée, machine hors service.", maintenance.declarerPanne(panne.getText()));
            panne.setText("");
        });
    }

    private void annoncerArret(String texte, Monnaie remboursement) {
        boolean clientRembourse = !remboursement.pieces().isEmpty();
        message.succes(texte + (clientRembourse
                ? " Le client a été remboursé de " + Montants.formater(remboursement.total()) + "." : ""));
    }

    // ----- Affichage -----

    @Override
    public final void actualiser() {
        int alertes = maintenance.consulterAlertes().size();
        etat.setText(maintenance.consulterEtat());
        etat.setForeground(facade.estHorsService() ? Theme.ERREUR : Theme.SUCCES);
        nombreAlertes.setText(String.valueOf(alertes));
        nombreAlertes.setForeground(alertes > 0 ? Theme.ATTENTION : Theme.SUCCES);
        controles.remplir(maintenance.consulterControles().stream()
                .map(c -> new Object[] {c.element(), c.niveau(), c.detail()}).toList());
        journal.remplir(maintenance.consulterJournal().stream()
                .map(i -> new Object[] {i.date().format(Theme.DATE), i.description()}).toList());
    }
}
