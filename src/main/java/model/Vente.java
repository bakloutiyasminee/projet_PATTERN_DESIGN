package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Vente terminée, telle qu'elle est comptabilisée. */
public record Vente(LocalDateTime date, String boisson, String description, BigDecimal montant) {
}
