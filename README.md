<div align="center">

# UNIZO

**La marketplace étudiante pour vendre, acheter et échanger du matériel universitaire.**

![Android](https://img.shields.io/badge/Android-7.0%2B-2E7D6B?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-E54826?style=flat-square&logo=openjdk&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-1.14.0-1C1B1F?style=flat-square&logo=materialdesign&logoColor=white)
![Statut](https://img.shields.io/badge/statut-en%20d%C3%A9veloppement-B83214?style=flat-square)

[Fonctionnalités](#fonctionnalités) · [Installation](#installation) · [Architecture](#architecture) · [Contribuer](#contribuer) · [Équipe](#équipe)

</div>

---

## Fonctionnalités

| Écran | Ce qu'on peut y faire |
|---|---|
| **Catalogue** | Rechercher un produit, filtrer par catégorie, trier par prix |
| **Détails** | Voir la photo, le prix et la description, ajouter aux favoris, contacter le vendeur |
| **Favoris** | Retrouver les produits enregistrés et les retirer |
| **Publier** | Créer une annonce avec photo, prix, catégorie et description |
| **Messagerie** | Échanger avec le vendeur à propos d'un produit |
| **Profil** | Consulter ses informations et se déconnecter |

## Installation

**Prérequis :** une version d'Android Studio compatible avec l'Android Gradle Plugin 9.5, le SDK Android 37, et un appareil ou émulateur sous Android 7.0 (API 24) ou plus.

```bash
git clone https://github.com/ObaidDev-Ait/UNIZO-APP.git
```

1. Ouvrez le dossier `UNIZO-APP` dans Android Studio.
2. Attendez la fin de la synchronisation Gradle.
3. Choisissez un appareil, puis cliquez sur **Run**.

En ligne de commande :

```bash
./gradlew assembleDebug        # génère l'APK de debug
./gradlew testDebugUnitTest    # lance les tests unitaires
```

L'APK est créé dans `app/build/outputs/apk/debug/`.

## Architecture

```mermaid
flowchart LR
    Login[Connexion] --> Home[Catalogue]
    Home --> Details[Détails]
    Home --> Add[Publier]
    Home --> Fav[Favoris]
    Home --> Profile[Profil]
    Fav --> Details
    Details --> Chat[Messagerie]
    Chat --> Details
    Profile --> Login
```

<details>
<summary><b>Organisation du code</b></summary>

```
app/src/main/
├── java/com/example/unizoapp/
│   ├── MainActivity              Redirection au démarrage
│   ├── LoginActivity             Connexion
│   ├── HomeActivity              Catalogue, recherche, filtres
│   ├── ProductDetailsActivity    Fiche produit
│   ├── FavoritesActivity         Favoris
│   ├── AddProductActivity        Publication d'une annonce
│   ├── ChatActivity              Messagerie
│   ├── ProfileActivity           Profil
│   ├── ProductAdapter            Cartes produits
│   ├── MessageAdapter            Bulles de messages
│   ├── ProductRepository         Catalogue et favoris (en mémoire)
│   ├── DatabaseHelper            Utilisateurs et messages (SQLite)
│   ├── ProductImages             Import et affichage des photos
│   └── Constants                 Clés partagées
└── res/
    ├── layout/                   activity_xxx.xml, item_xxx.xml
    └── values/                   strings, colors, dimens, styles
```

</details>

### État des données

| Données | Stockage actuel | Conservées après fermeture |
|---|---|---|
| Annonces et favoris | Mémoire (données de test) | Non |
| Messages et utilisateurs | SQLite | Oui |
| Session | SharedPreferences | Oui |

## Feuille de route

- [x] Catalogue, recherche et filtres
- [x] Détails, favoris et publication
- [x] Profil et messagerie
- [ ] Inscription et authentification Firebase
- [ ] Bascule des données vers Firebase
- [ ] Tests du parcours complet et APK final

## Contribuer

1. Créez une branche : `feature/<lot>-<sujet>`, par exemple `feature/auth-login`.
2. Faites des commits courts : `feat: ...` ou `fix: ...`.
3. Ouvrez une Pull Request. Une relecture est nécessaire avant la fusion.

**Conventions**

- Identifiants XML préfixés : `btn_login`, `et_email`, `tv_price`, `rv_products`
- Textes dans `strings.xml`, couleurs dans `colors.xml`
- Extras d'Intent uniquement via `Constants`

## Équipe

**Imane Benaddi** · **Lina Belarbi** · **Achraf Rharrab** · **Obaid Ait Mattou**

---

<div align="center">
<sub>La page de présentation du projet se trouve dans <a href="docs/index.html"><code>docs/</code></a>.</sub>
</div>
