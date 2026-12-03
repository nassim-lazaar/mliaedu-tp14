# TP 14 — Client SOAP Android en Kotlin

**Nassim Lazaar · EMSI**

Application Android de gestion de comptes bancaires : consultation, création d’un compte courant ou épargne, et suppression après confirmation. Les appels SOAP 1.1 utilisent **ksoap2-android** ; l’interface utilise **RecyclerView**, **Material Components** et les **coroutines Kotlin**.

## Origine et contributions

Projet dérivé de [AhmedLabchiri/mliaedu-tp14](https://github.com/AhmedLabchiri/mliaedu-tp14), conservé dans l’historique Git. Réalisation accompagnée par un assistant de programmation. Les modifications portent sur le fonctionnement et la compréhension du TP : correction des fichiers Kotlin portant l’extension `.java`, remplacement de l’écran Compose de démonstration, configuration réseau, gestion des erreurs SOAP, validation des montants et tests.

## Fonctionnement

- `beans/Compte.kt` : modèle métier, types de compte et validation de la saisie.
- `ws/Service.kt` : construction des enveloppes, transport HTTP, parsing des comptes et erreurs SOAP.
- `adapter/CompteAdapter.kt` : affichage et mises à jour avec `ListAdapter` / `DiffUtil`.
- `MainActivity.kt` : formulaires, confirmation, états de chargement et appels sur `Dispatchers.IO`.

Une erreur réseau n’est jamais présentée comme une liste vide. Un montant invalide ne devient pas automatiquement zéro. Le formulaire reste ouvert si la saisie est incorrecte. Le bouton Modifier du squelette est retiré : aucune opération de modification n’est spécifiée dans le contrat SOAP fourni.

## Exécution

1. Ouvrir le projet dans Android Studio, installer le SDK 35 et utiliser un JDK 17.
2. Démarrer le backend SOAP du cours sur le port **8082**.
3. Vérifier son WSDL : namespace `http://ws.soapAcount/`, opérations `getComptes`, `createCompte(solde, type)`, `deleteCompte(id)`.
4. Démarrer un émulateur Android puis exécuter `app`.

L’URL est définie par `SOAP_URL` dans `app/build.gradle.kts` : `http://10.0.2.2:8082/services/ws`. `10.0.2.2` désigne l’ordinateur hôte depuis l’émulateur Android. Sur téléphone physique, remplacer cette adresse par l’IP locale du PC accessible sur le même réseau.

Le HTTP non chiffré est activé pour le serveur local du TP. Pour une application réelle, utiliser HTTPS et restreindre la configuration réseau.

### Serveur de démonstration

Le backend du cours n’est pas fourni dans ce dépôt. Un petit serveur **de test**, en mémoire, permet de vérifier le flux SOAP sans le remplacer :

```bash
python3 tools/soap_fixture.py
```

Il contient deux comptes fictifs au démarrage. Les données disparaissent à son arrêt. Les captures automatisées utilisent ce serveur ; elles ne prouvent pas une intégration avec le backend du professeur.

## Vérification

```bash
./gradlew testDebugUnitTest assembleDebug
# Avec le serveur de test et un émulateur démarrés :
./gradlew connectedDebugAndroidTest
```

`SoldeTest` vérifie les montants français, zéro et les entrées invalides. `CompteFlowTest` vérifie une liste initiale de deux comptes, la création d’un troisième compte puis la suppression. Les captures proviennent de `UiAutomation.takeScreenshot()` sur Android, pas d’une maquette HTML.

Le workflow GitHub Actions compile l’APK, lance les tests puis intègre les captures ci-dessous uniquement après réussite du scénario. Les APK et rapports sont disponibles dans l’artefact `android-results` du workflow.

## Captures d’écran

<!-- SCREENSHOTS:START -->
### Liste initiale des comptes

<img src="docs/screenshots/01-liste.png" width="320" alt="Liste initiale des comptes" />

### Ajout d’un compte épargne

<img src="docs/screenshots/02-ajout.png" width="320" alt="Ajout d’un compte épargne" />

### Liste actualisée après création

<img src="docs/screenshots/03-apres-ajout.png" width="320" alt="Liste actualisée après création" />

### Confirmation de suppression

<img src="docs/screenshots/04-confirmation.png" width="320" alt="Confirmation de suppression" />

### Liste actualisée après suppression

<img src="docs/screenshots/05-apres-suppression.png" width="320" alt="Liste actualisée après suppression" />
<!-- SCREENSHOTS:END -->
