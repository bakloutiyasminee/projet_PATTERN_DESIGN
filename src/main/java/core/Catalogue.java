package core;

import decorator.DoubleDose;
import decorator.Lait;
import decorator.Sucre;
import exception.SaisieInvalideException;
import factory.CafeFactory;
import factory.ChocolatFactory;
import factory.CreateurBoisson;
import factory.TheFactory;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import model.Boisson;
import model.Options;
import model.Tarifs;

/** Associe chaque nom du menu à son créateur (Factory Method) ou à son décorateur (Decorator). */
public class Catalogue {

    private final Map<String, CreateurBoisson> createurs = new LinkedHashMap<>();
    private final Map<String, BiFunction<Boisson, BigDecimal, Boisson>> decorateurs = new LinkedHashMap<>();
    private final Tarifs tarifs;

    public Catalogue(Tarifs tarifs) {
        this.tarifs = tarifs;
        enregistrer(new CafeFactory(tarifs));
        enregistrer(new TheFactory(tarifs));
        enregistrer(new ChocolatFactory(tarifs));
        decorateurs.put(Options.SUCRE, Sucre::new);
        decorateurs.put(Options.LAIT, Lait::new);
        decorateurs.put(Options.DOUBLE_DOSE, DoubleDose::new);
    }

    private void enregistrer(CreateurBoisson createur) {
        createurs.put(createur.getNom(), createur);
    }

    public Boisson creerBoisson(String nom) {
        CreateurBoisson createur = createurs.get(nom);
        if (createur == null) {
            throw new SaisieInvalideException("Boisson inconnue : " + nom + ".");
        }
        return createur.creerBoisson();
    }

    public Boisson decorer(Boisson boisson, String option) {
        BiFunction<Boisson, BigDecimal, Boisson> decorateur = decorateurs.get(option);
        if (decorateur == null) {
            throw new SaisieInvalideException("Option inconnue : " + option + ".");
        }
        return decorateur.apply(boisson, tarifs.prixDe(option));
    }

    /** Une boisson neuve de chaque sorte, au prix actuel. */
    public List<Boisson> getBoissons() {
        return createurs.values().stream().map(CreateurBoisson::creerBoisson).toList();
    }

    public List<String> getOptions() {
        return List.copyOf(decorateurs.keySet());
    }

    public BigDecimal prixDe(String article) {
        return tarifs.prixDe(article);
    }
}
