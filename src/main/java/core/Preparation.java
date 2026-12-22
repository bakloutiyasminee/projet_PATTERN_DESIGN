package core;

import java.time.Duration;
import model.Boisson;

/** Fabrication physique de la boisson, exécutée pendant l'état Distribution. */
@FunctionalInterface
public interface Preparation {

    void preparer(Boisson boisson);

    /** Simule le temps de préparation de la machine. */
    static Preparation temporisee(Duration duree) {
        return boisson -> {
            try {
                Thread.sleep(duree.toMillis());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("préparation interrompue", e);
            }
        };
    }
}
