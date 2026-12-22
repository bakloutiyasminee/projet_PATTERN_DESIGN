package ui;

/** Changements d'écran, mis à la disposition des composants graphiques. */
public interface Navigation {

    void menuAccueil();

    void menuClient();

    void menuAdmin();

    void menuTechnicien();

    /** Relit les données de l'écran affiché. */
    void actualiser();
}
