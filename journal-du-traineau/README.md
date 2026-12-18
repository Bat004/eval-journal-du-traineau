# 🛷 Le journal du traîneau · mise en pratique (1 h 30 · 35 points)

Dans la nuit du 24 au 25 décembre, chaque traîneau envoie ses livraisons au Pôle Nord. Les elfes de la logistique reçoivent un fichier de **5 000 lignes**, mal ordonné, rempli d'heures locales du monde entier et de quelques dizaines de lignes corrompues.

Ta mission : écrire un programme qui lit ce fichier et produit **le rapport de la nuit**.

**Règles** : **IA autorisée** (chat, agent, autocomplétion). Langage au choix. Documentation autorisée. Un dépôt Git, des commits réguliers.

L'IA écrit vite, pas forcément juste : **c'est toi qui réponds du code rendu**. Tu dois pouvoir expliquer n'importe quelle ligne, et c'est à toi de vérifier qu'elle respecte les règles ci-dessous. Indique dans ton README l'outil utilisé.

---

## Les fichiers

| Fichier | Taille | Usage |
|---|---|---|
| `livraisons-exemple.csv` | 17 lignes | développer et tester : il contient tous les cas piégeux |
| `livraisons.csv` | 5 001 lignes | le vrai fichier de la nuit, pour le rapport final |

## Le format

```
horodatage;code;ville;cadeaux
2026-12-24T23:30:00+01:00;SLD-0042-A;Dijon;12
...
```

- La **première ligne** est un en-tête, à ignorer.
- Les **lignes vides** sont ignorées.
- Chaque ligne contient **4 champs** séparés par `;`. Le fichier est en UTF-8 (`Montréal`, `São Paulo`…).

## Les règles métier

| # | Règle |
|---|---|
| R1 | L'**horodatage** est au format `AAAA-MM-JJTHH:MM:SS` suivi d'un décalage obligatoire (`+01:00`, `-05:00`, `+05:45` ou `Z`). Heures de 00 à 23, jours de 01 à 31. Une date impossible ou un décalage absent rend la ligne invalide. |
| R2 | Le **code traîneau** respecte le format `SLD-` + 4 chiffres + `-` + 1 lettre **majuscule**. Exemple : `SLD-0042-A`. |
| R3 | Le nombre de **cadeaux** est un entier **strictement positif**, écrit uniquement avec des chiffres (`3.5`, `1e2`, `douze` ou un champ vide sont invalides). |
| R4 | La **fenêtre de livraison** va du **24 décembre 18:00 UTC inclus** au **25 décembre 06:00 UTC exclu**. Une livraison valide en dehors de la fenêtre est classée **en avance** ou **en retard**. |
| R5 | Toute ligne qui ne respecte pas R1, R2, R3 ou le format (exactement 4 champs) est une **erreur**, avec son **numéro de ligne** dans le fichier (l'en-tête est la ligne 1, les lignes vides comptent) et **une seule raison** : la première vérification qui échoue, dans l'ordre `format`, `horodatage`, `code`, `cadeaux`. Une ligne en erreur ne fait pas planter le programme. |

## Le rapport attendu

1. **Livraisons de la nuit** : leur nombre, puis les **5 premières** et les **5 dernières** dans l'ordre chronologique **UTC** (numéro de ligne, heure UTC, code, ville, cadeaux). À horodatage égal, l'ordre du fichier est conservé.
2. **Top 10 des villes** : total des cadeaux livrés dans la fenêtre, du plus grand au plus petit. À égalité, ordre alphabétique.
3. **Total** de cadeaux livrés dans la fenêtre.
4. **Hors fenêtre** : nombre de livraisons en avance et en retard, puis les 5 premières dans l'ordre du fichier (numéro de ligne, ville, `avance` ou `retard`).
5. **Erreurs** : nombre d'erreurs par raison, puis les 5 premières dans l'ordre du fichier (numéro de ligne et raison).

Le format d'affichage est libre (console, Markdown, JSON). Vérifie ton programme sur `livraisons-exemple.csv` : 7 livraisons, 74 cadeaux, 3 hors fenêtre, 5 erreurs.

## Contraintes techniques

- **Aucun `throw`, aucun `null` retourné** dans ton code : les erreurs de parsing sont des valeurs (`Result`, `Either`, `Optional`…).
- Le calcul du rapport se fait par **des fonctions pures, sans mutation** des données reçues. Les lectures de fichier et l'affichage restent en bordure du programme.
- Le code traîneau est validé par une **expression régulière**.
- Le programme est **testé**. Les cas limites des règles sont couverts, sur de petites entrées construites dans les tests.

## Déroulé conseillé

| Durée | Étape | Livrable |
|---|---|---|
| 70 min | Code + tests sur `livraisons-exemple.csv`, une règle à la fois, puis passage sur `livraisons.csv` | code, tests, rapport |
| 20 min | Relecture du code généré, README de quelques lignes (lancer le programme et les tests, outil d'IA utilisé) | `README.md` |

## Bonus

**+2 points** : lance un outil de mutation testing (Stryker, PIT, Stryker.NET, mutmut…) et joins le rapport. Score attendu ≥ 80 %.

## À rendre

Le lien de ton dépôt, avec : le code, les tests, `README.md`.

---

## Lancer le programme

Prérequis : Java 17 et Maven.

Depuis la racine du projet :

```bash
mvn test
mvn package
java -cp target/classes journaldutraineau.Main
```

Le programme lit `livraisons.csv` par défaut. Pour utiliser un autre fichier :

```bash
java -cp target/classes journaldutraineau.Main livraisons-exemple.csv
```

## Résultat sur le fichier de la nuit

Le rapport calculé pour `livraisons.csv` contient :

- 4 073 livraisons dans la fenêtre et 123 189 cadeaux ;
- 360 livraisons en avance et 517 en retard ;
- 47 erreurs : 9 de format, 11 d’horodatage, 14 de code et 13 de cadeaux.

## IA utilisée

Mammouth Code 
