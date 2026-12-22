package maintenance;

public enum Niveau {
    OK("OK"), AVERTISSEMENT("Avertissement"), BLOQUANT("Bloquant");

    private final String libelle;

    Niveau(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
