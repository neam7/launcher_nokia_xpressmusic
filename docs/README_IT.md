<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <strong>Italiano</strong> ·
  <a href="README_PT.md">Português</a> ·
  <a href="README_FR.md">Français</a> ·
  <a href="README_DE.md">Deutsch</a>
</p>

# XpressMusic Launcher

Un launcher Android gratuito nello stile dei telefoni musicali XpressMusic, con **due interfacce a scelta**: a tastiera (con tasti musicali laterali) o touch.

> Progetto indipendente di un appassionato: **non è un prodotto ufficiale Nokia** e non è affiliato né approvato da Nokia. I marchi appartengono ai rispettivi proprietari.

## In movimento

<table>
<tr><td><img src="images/en/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Schermate

<table>
<tr><td><img src="images/en/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="images/en/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="images/en/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="images/en/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="images/en/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="images/en/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="images/en/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Funzioni

- Interfaccia a tastiera con la fascia rossa laterale: ⏮ ⏯ ⏭
- Interfaccia touch con barra contatti, scorciatoie, tasto multimediale e sblocco a scorrimento
- Lettore proprio: artisti, album, playlist, casuale, ripetizione ed equalizzatore
- La musica continua a schermo spento, con controlli nella notifica
- I tasti musicali controllano anche altre app di musica
- 7 temi a colori e 3 sfondi
- Messaggi, contatti, registro chiamate e galleria propri
- 8 giochi, radio simulata, pannello connessioni e codici segreti
- Si adatta a qualsiasi schermo, anche pieghevole

L'interfaccia si cambia in `Settings` → `Interface`. Per vedere il titolo di un brano di un'altra app serve l'accesso alle notifiche.

## Requisiti

Android 12 o successivo. L'app è disponibile in **inglese e spagnolo**.

## Installazione

1. Scarica l'APK da [Releases](../../../releases).
2. Aprilo sul telefono e consenti l'installazione di app da quella fonte.
3. Apri l'app e, se la vuoi come schermata Home, vai in `Settings` → `Set default launcher`.
4. Se Android mostra **Impostazione con limitazioni** quando attivi l'accesso alle notifiche o il servizio di blocco: apri le informazioni sull'app, tocca `⋮`, consenti le impostazioni con limitazioni e riprova.

Il blocco tastiera evita pressioni accidentali; non è una funzione di sicurezza. A quella pensa il blocco schermo di Android.

## Autorizzazioni

Le autorizzazioni sensibili sono **facoltative**: ognuna viene richiesta solo quando usi quella funzione, e il launcher continua a funzionare se rifiuti.

| Autorizzazione | A cosa serve |
|---|---|
| Musica, servizio di riproduzione | Riprodurre i tuoi brani, anche a schermo spento. |
| Contatti, SMS, registro chiamate, telefono | Contatti, messaggi, registro e chiamate integrati. Chiede sempre conferma prima di inviare un SMS; i numeri di emergenza passano al tastierino di sistema. |
| Foto | Galleria integrata. |
| Accesso alle notifiche | Mostrare le notifiche nella schermata Home. |
| Servizio di accessibilità | Solo per spegnere lo schermo quando si blocca. Non legge lo schermo. |
| Stato del telefono, Bluetooth, Non disturbare, impostazioni di sistema | Icone dual SIM e pannello connessioni (profili, luminosità, rotazione, Bluetooth). |
| Vibrazione, stato della rete | Vibrazione dei tasti e icona Wi-Fi. |

## Privacy

L'app **non richiede l'accesso a internet**: niente pubblicità, analisi o account. Le notifiche restano solo in memoria, non vengono salvate né inviate e non compaiono a telefono bloccato.

## Compilare il codice

Servono un JDK e l'SDK di Android (Android Studio li include entrambi).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Autore

Neftalí Angeles Montaño
