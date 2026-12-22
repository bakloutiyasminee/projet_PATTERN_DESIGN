package ui;

import exception.DistributeurException;
import facade.DistributeurFacade;
import java.awt.BorderLayout;
import javax.swing.JPanel;

/** Base des écrans : accès à la Facade, zone de message et gestion commune des erreurs. */
public abstract class Ecran extends JPanel {

    protected final transient DistributeurFacade facade;
    final ZoneMessage message;

    protected Ecran(DistributeurFacade facade, String messageAccueil) {
        super(new BorderLayout(18, 14));
        this.facade = facade;
        this.message = new ZoneMessage(messageAccueil);
        setBackground(Theme.FOND);
        Theme.marges(this, 18, 22);
    }

    /** Relit toutes les données affichées. */
    public abstract void actualiser();

    /** Exécute une action, affiche l'erreur métier éventuelle, puis met l'écran à jour. */
    protected final void executer(Runnable action) {
        try {
            action.run();
        } catch (DistributeurException e) {
            message.erreur(e.getMessage());
        }
        actualiser();
    }
}
