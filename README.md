# Distributeur automatique de boissons

Application de bureau Java (Swing) qui simule un distributeur de café, thé et chocolat, avec un espace client, un espace administrateur et un espace technicien. Elle met en œuvre 7 Design Patterns.

![Espace client](docs/client.png)

## Installation

Il faut :

- un JDK 17 ou plus récent (`java -version`) ;
- Maven 3.8 ou plus récent (`mvn -version`) ;
- une connexion Internet au premier lancement, pour que Maven télécharge JUnit et ses plugins.

## Exécution

### Depuis Visual Studio Code

1. Installer l'extension **Extension Pack for Java** (VS Code la propose à l'ouverture du projet).
2. **Fichier > Ouvrir le dossier**, puis choisir le dossier qui contient `pom.xml`.
3. Attendre la fin de l'import Maven.
4. Ouvrir `src/main/java/Main.java` et cliquer sur **Run**, ou appuyer sur **F5**.
5. Pour les tests : icône **Testing** (erlenmeyer), puis **Run Tests**.

### Depuis le terminal

```bash
mvn test                                    # exécuter les tests
mvn package                                 # compiler, tester et créer le .jar
java -jar target/distributeur-boissons.jar  # lancer l'application
mvn compile exec:java                       # ou compiler et lancer directement
```

## Architecture

```
Interface Swing (ui)  ->  DistributeurFacade  ->  Distributeur, Stock, Paiement, gestions...
```

| Package | Responsabilité |
|---|---|
| `model` | Boissons, commande, vente, tarifs, pièces et caisse |
| `factory` | Création des boissons (Factory Method) |
| `decorator` | Options et calcul du prix (Decorator) |
| `state` | États de la machine (State) |
| `strategy` | Rendu de monnaie (Strategy) |
| `observer` | Alertes de stock et comptabilité (Observer) |
| `core` | Distributeur, stock (Singleton), paiement, catalogue |
| `facade` | Point d'entrée unique de l'interface (Facade) |
| `admin` | Gestion des stocks, des prix et des ventes |
| `maintenance` | Diagnostic et opérations du technicien |
| `exception` | Erreurs métier, avec un message affichable |
| `ui` | Écrans Swing, sans règle métier |

### Déroulement d'un achat

1. `insererArgent` : `EnAttente` crédite le paiement et passe la machine à `ArgentInsere`.
2. `choisirBoisson` : le stock et le crédit sont vérifiés, puis la Factory crée la boisson.
3. `ajouterOption` : un décorateur enveloppe la boisson et la commande recalcule son prix.
4. `confirmerCommande` : crédit, stock et monnaie sont vérifiés, puis la machine passe à `Distribution`.
5. Après la préparation, le stock est diminué et les observateurs sont notifiés une seule fois.
6. La stratégie choisie donne les pièces à rendre et la machine revient à `EnAttente`.

## Les 7 Design Patterns

**1. State** (`state`). `Distributeur` confie chaque opération à son état courant. Dans l'interface `EtatDistributeur`, tout est refusé par défaut ; chaque état ne redéfinit que ce qu'il autorise. Il n'y a donc pas de grand bloc `if/else`. Les états agissent sur la machine à travers `ContexteDistributeur`, qui n'est pas accessible de l'extérieur.

**2. Factory Method** (`factory`). `CreateurBoisson` déclare `creerBoisson()` ; `CafeFactory`, `TheFactory` et `ChocolatFactory` la redéfinissent. Le distributeur et la Facade ne connaissent que l'interface `Boisson`. Pour ajouter un cappuccino : une classe, son créateur, son prix dans `Tarifs`, son stock initial et une ligne dans `Catalogue`.

**3. Decorator** (`decorator`). `Sucre`, `Lait` et `DoubleDose` enveloppent une `Boisson` et ajoutent leur prix, leur nom et leur ingrédient. Café + sucre + double dose = 1,50 + 0,20 + 0,50 = 2,20 DT, dans n'importe quel ordre.

**4. Singleton** (`core/Stock`). Constructeur privé et instance unique créée au chargement de la classe, ce que Java garantit sûr entre threads. Les méthodes qui modifient les quantités sont synchronisées.

**5. Observer** (`observer`). `Stock` notifie ses `StockListener` après chaque vente ou modification. `AlerteStock` signale les articles à 5 unités ou moins, `Comptabilite` enregistre les ventes et `CompteurEntretien` (package `maintenance`) compte les boissons depuis le dernier nettoyage. Ce troisième observateur montre qu'on en ajoute un sans toucher à la vente.

**6. Strategy** (`strategy`). `RenduGlouton` rend les plus grandes pièces d'abord ; `RenduEquilibre` rend la pièce la plus abondante pour n'épuiser aucun type. L'administrateur change de stratégie dans l'onglet **Monnaie**.

**7. Facade** (`facade/DistributeurFacade`). Seul accès de l'interface au backend. Elle assemble les composants et délègue ; elle ne contient pas de règle métier.

## Choix faits lorsque la fiche ne précise pas

- **Interface** : la fiche décrit des menus console et cite Swing comme extension. Le projet utilise Swing ; `Main` conserve `menuClient()`, `menuAdmin()` et `menuTechnicien()` du diagramme UML, qui ouvrent les écrans.
- **Pièces** : 5, 2 et 1 DT, puis 500, 200, 100 et 50 millimes, avec 20 pièces de chaque au départ. Tout montant et tout prix est donc un multiple de 0,05 DT.
- **Montant libre** : 3 DT saisis en une fois sont traités comme les pièces 2 DT + 1 DT.
- **Crédit** : limité à 20 DT. **Stock** : limité à 200 unités par article.
- **Monnaie impossible** : si la machine ne peut pas rendre la somme exacte, la confirmation est refusée et le crédit conservé.
- **Options** : chacune s'ajoute une seule fois par boisson. La double dose consomme une deuxième unité de café, thé ou chocolat.
- **Consommables** : chaque boisson utilise aussi une unité d'eau et un gobelet.
- **Prix modifié pendant une commande** : le client garde le prix annoncé lors de son choix.
- **Mise hors service** : un client qui avait inséré de l'argent est remboursé. L'arrêt est refusé pendant une distribution.
- **Incident pendant la préparation** : client remboursé, stock intact, machine hors service avec une panne à réparer.
- **Préparation** : elle dure 3 secondes, pour que l'état `Distribution` soit visible.
- **Données** : stocks et ventes repartent de zéro à chaque lancement (la sauvegarde est une extension de la fiche). Les espaces administrateur et technicien n'ont pas de mot de passe, la fiche n'en demandant pas.

## Tests

87 tests JUnit 5, tous réussis (`mvn clean package`, Java 21, code compilé pour Java 17).

| Classe | Tests | Vérifie |
|---|---|---|
| `MontantsTest`, `CommandeTest` | 13 | Montants invalides, prix total, statuts de la commande |
| `PaiementTest` | 5 | Crédit, débit, remboursement, rendu |
| `FactoryMethodTest` | 2 | Création des boissons |
| `DecoratorTest` | 8 | Prix de 2,20 DT, options dans tous les ordres |
| `SingletonStockTest` | 5 | Instance unique, retraits simultanés, quantités |
| `ObserverTest` | 4 | Notifications, alertes, comptabilité |
| `StrategyTest` | 7 | Rendu exact sur 2 000 caisses tirées au hasard |
| `StateTest` | 7 | Transitions, refus pendant la distribution, incident |
| `FacadeClientTest` | 16 | Scénario complet, annulation, ruptures |
| `AdministrationTest` | 7 | Stocks, prix, ventes |
| `MaintenanceTest` | 9 | Hors service, pannes, diagnostic |
| `EcransTest` | 4 | Vrais écrans : boutons, saisies, messages |

`ObserverTest` provoque volontairement une erreur : le message « Observateur de stock défaillant » affiché pendant les tests est normal.
