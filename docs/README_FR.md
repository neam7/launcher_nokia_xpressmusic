<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_IT.md">Italiano</a> ·
  <a href="README_PT.md">Português</a> ·
  <strong>Français</strong> ·
  <a href="README_DE.md">Deutsch</a>
</p>

# XpressMusic Launcher

Un launcher Android gratuit dans le style des téléphones musicaux XpressMusic, avec **deux interfaces au choix** : à clavier (avec touches musicales latérales) ou tactile.

> Projet indépendant réalisé par un passionné : **ce n'est pas un produit officiel Nokia**, il n'est ni affilié à Nokia ni approuvé par Nokia. Les marques appartiennent à leurs propriétaires.

## En mouvement

<table>
<tr><td><img src="images/en/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Captures d'écran

<table>
<tr><td><img src="images/en/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="images/en/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="images/en/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="images/en/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="images/en/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="images/en/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="images/en/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Fonctions

- Interface à clavier avec la bande rouge latérale : ⏮ ⏯ ⏭
- Interface tactile avec barre de contacts, raccourcis, touche multimédia et déverrouillage par glissement
- Lecteur intégré : artistes, albums, listes, lecture aléatoire, répétition et égaliseur
- La musique continue écran éteint, avec commandes dans la notification
- Les touches musicales contrôlent aussi les autres applications de musique
- 7 thèmes de couleur et 3 fonds d'écran
- Messages, contacts, journal d'appels et galerie intégrés
- 8 jeux, radio simulée, panneau des connexions et codes secrets
- S'adapte à toutes les tailles d'écran, y compris les pliables

L'interface se change dans `Settings` → `Interface`. Pour voir le titre d'un morceau d'une autre application, l'accès aux notifications est nécessaire.

## Configuration requise

Android 12 ou version ultérieure. L'application est disponible en **anglais et en espagnol**.

## Installation

1. Téléchargez l'APK depuis [Releases](../../../releases).
2. Ouvrez-le sur votre téléphone et autorisez l'installation depuis cette source.
3. Ouvrez l'application et, pour l'utiliser comme écran d'accueil, allez dans `Settings` → `Set default launcher`.
4. Si Android affiche **Paramètre restreint** lors de l'activation de l'accès aux notifications ou du service de verrouillage : ouvrez les informations de l'application, touchez `⋮`, autorisez les paramètres restreints et réessayez.

Le verrouillage du clavier évite les appuis accidentels ; ce n'est pas une protection. C'est le rôle du verrouillage d'écran d'Android.

## Autorisations

Les autorisations sensibles sont **facultatives** : chacune n'est demandée qu'au moment d'utiliser la fonction, et le launcher continue de marcher si vous refusez.

| Autorisation | Utilité |
|---|---|
| Musique, service de lecture | Lire vos morceaux, même écran éteint. |
| Contacts, SMS, journal d'appels, téléphone | Contacts, messages, journal et appels intégrés. Une confirmation est toujours demandée avant d'envoyer un SMS ; les numéros d'urgence passent par le clavier du système. |
| Photos | Galerie intégrée. |
| Accès aux notifications | Afficher vos notifications sur l'écran d'accueil. |
| Service d'accessibilité | Uniquement pour éteindre l'écran au verrouillage. Il ne lit pas l'écran. |
| État du téléphone, Bluetooth, Ne pas déranger, paramètres système | Icônes double SIM et panneau des connexions (profils, luminosité, rotation, Bluetooth). |
| Vibreur, état du réseau | Vibration des touches et icône Wi-Fi. |

## Confidentialité

L'application **ne demande pas l'accès à internet** : ni publicité, ni statistiques, ni compte. Les notifications restent uniquement en mémoire, ne sont ni enregistrées ni envoyées et n'apparaissent pas quand le téléphone est verrouillé.

## Compiler le code

Nécessite un JDK et le SDK Android (Android Studio inclut les deux).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Auteur

Neftalí Angeles Montaño
