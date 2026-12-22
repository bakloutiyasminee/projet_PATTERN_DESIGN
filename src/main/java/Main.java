import core.Preparation;
import facade.DistributeurFacade;
import java.time.Duration;
import javax.swing.SwingUtilities;
import ui.EcranAccueil;
import ui.EcranAdmin;
import ui.EcranClient;
import ui.EcranTechnicien;
import ui.FenetrePrincipale;
import ui.Navigation;
import ui.Theme;

/** Point d'entrée : crée la Facade et l'interface, puis ouvre les différents menus. */
public class Main implements Navigation {

    private static final Duration DUREE_PREPARATION = Duration.ofSeconds(3);

    private final FenetrePrincipale fenetre;
    private final EcranAccueil accueil;
    private final EcranClient client;
    private final EcranAdmin admin;
    private final EcranTechnicien technicien;

    private Main(DistributeurFacade facade) {
        accueil = new EcranAccueil(facade, this);
        client = new EcranClient(facade, this);
        admin = new EcranAdmin(facade);
        technicien = new EcranTechnicien(facade);
        fenetre = new FenetrePrincipale(facade, this, accueil, client, admin, technicien);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            Main application = new Main(new DistributeurFacade(Preparation.temporisee(DUREE_PREPARATION)));
            application.menuAccueil();
            application.fenetre.setVisible(true);
        });
    }

    @Override
    public void menuAccueil() {
        fenetre.afficher(accueil);
    }

    @Override
    public void menuClient() {
        fenetre.afficher(client);
    }

    @Override
    public void menuAdmin() {
        fenetre.afficher(admin);
    }

    @Override
    public void menuTechnicien() {
        fenetre.afficher(technicien);
    }

    @Override
    public void actualiser() {
        fenetre.actualiser();
    }
}
