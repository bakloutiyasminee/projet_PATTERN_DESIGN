package ui;

import facade.DistributeurFacade;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Fenêtre unique : en-tête, navigation, état de la machine et écran courant. */
public class FenetrePrincipale extends JFrame {

    private static final int RAFRAICHISSEMENT_MS = 50;

    private final transient DistributeurFacade facade;
    private final CardLayout pages = new CardLayout();
    private final JPanel contenu = new JPanel(pages);
    private final JLabel etat = Theme.texte("", Font.BOLD, 14, Color.WHITE);
    private final Map<Ecran, Bouton> onglets = new LinkedHashMap<>();
    private Ecran courant;

    public FenetrePrincipale(DistributeurFacade facade, Navigation navigation,
                             Ecran accueil, Ecran client, Ecran admin, Ecran technicien) {
        super("Distributeur automatique de boissons");
        this.facade = facade;
        ajouter(accueil, "Accueil", navigation::menuAccueil);
        ajouter(client, "Client", navigation::menuClient);
        ajouter(admin, "Administrateur", navigation::menuAdmin);
        ajouter(technicien, "Technicien", navigation::menuTechnicien);

        add(entete(), BorderLayout.NORTH);
        add(contenu, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 600));
        setSize(1160, 720);
        setLocationRelativeTo(null);
        new Timer(RAFRAICHISSEMENT_MS, e -> actualiserEtat()).start();
    }

    /** L'écran doit être l'un de ceux fournis au constructeur. */
    public void afficher(Ecran ecran) {
        courant = ecran;
        pages.show(contenu, ecran.getClass().getSimpleName());
        onglets.forEach((page, bouton) -> bouton.setPlein(page == ecran));
        actualiser();
    }

    public void actualiser() {
        courant.actualiser();
        actualiserEtat();
    }

    private void ajouter(Ecran ecran, String titre, Runnable ouverture) {
        Bouton bouton = Bouton.contour(titre, Theme.PRINCIPAL, ouverture);
        bouton.setName("menu " + titre);
        onglets.put(ecran, bouton);
        contenu.add(ecran, ecran.getClass().getSimpleName());
    }

    private JPanel entete() {
        JPanel titre = Theme.marges(new JPanel(new BorderLayout()), 14, 22);
        titre.setBackground(Theme.PRINCIPAL);
        titre.add(Theme.texte("DISTRIBUTEUR AUTOMATIQUE DE BOISSONS", Font.BOLD, 22, Color.WHITE),
                BorderLayout.WEST);
        titre.add(etat, BorderLayout.EAST);

        JPanel menu = Theme.marges(Theme.ligne(10, List.copyOf(onglets.values())), 10, 22);
        menu.setOpaque(true);
        menu.setBackground(Theme.SURFACE);

        JPanel entete = new JPanel(new BorderLayout());
        entete.add(titre, BorderLayout.NORTH);
        entete.add(menu, BorderLayout.CENTER);
        return entete;
    }

    /** L'état change aussi pendant la préparation, qui s'exécute en arrière-plan. */
    private void actualiserEtat() {
        etat.setText("État : " + facade.getEtat());
        etat.setForeground(facade.estHorsService() ? Theme.ACCENT : Color.WHITE);
    }
}
