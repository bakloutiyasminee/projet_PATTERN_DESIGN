package facade;

import java.math.BigDecimal;
import java.util.List;

/** Commande en cours, en lecture seule, pour l'affichage. */
public record ResumeCommande(String boisson, List<String> options, String description, BigDecimal prixTotal) {
}
