package maintenance;

/** Résultat d'un point vérifié par le diagnostic. */
public record Controle(String element, Niveau niveau, String detail) {
}
