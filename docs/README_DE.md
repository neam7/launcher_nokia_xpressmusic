<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_IT.md">Italiano</a> ·
  <a href="README_PT.md">Português</a> ·
  <a href="README_FR.md">Français</a> ·
  <strong>Deutsch</strong>
</p>

# XpressMusic Launcher

Ein kostenloser Android-Launcher im Stil der XpressMusic-Musikhandys mit **zwei wählbaren Oberflächen**: mit Tasten (samt seitlichen Musiktasten) oder per Touch.

> Unabhängiges Fanprojekt: **kein offizielles Nokia-Produkt**, weder mit Nokia verbunden noch von Nokia unterstützt. Alle Marken gehören ihren Inhabern.

## In Bewegung

<table>
<tr><td><img src="images/en/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Screenshots

<table>
<tr><td><img src="images/en/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="images/en/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="images/en/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="images/en/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="images/en/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="images/en/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="images/en/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Funktionen

- Tastenoberfläche mit der roten Seitenleiste: ⏮ ⏯ ⏭
- Touch-Oberfläche mit Kontaktleiste, Verknüpfungen, Medientaste und Entsperren per Wischen
- Eigener Player: Interpreten, Alben, Wiedergabelisten, Zufall, Wiederholen und Equalizer
- Die Musik läuft bei ausgeschaltetem Bildschirm weiter, mit Steuerung in der Benachrichtigung
- Die Musiktasten steuern auch andere Musik-Apps
- 7 Farbthemen und 3 Hintergründe
- Eigene Nachrichten, Kontakte, Anrufliste und Galerie
- 8 Spiele, simuliertes Radio, Verbindungsmenü und Geheimcodes
- Passt sich jeder Bildschirmgröße an, auch Foldables

Die Oberfläche wechselst du unter `Settings` → `Interface`. Für den Titel eines Songs aus einer anderen App ist der Benachrichtigungszugriff nötig.

## Voraussetzungen

Android 12 oder neuer. Die App selbst gibt es auf **Englisch und Spanisch**.

## Installation

1. Lade die APK unter [Releases](../../../releases) herunter.
2. Öffne sie auf dem Telefon und erlaube die Installation aus dieser Quelle.
3. Öffne die App und wähle, wenn du sie als Startbildschirm nutzen willst, `Settings` → `Set default launcher`.
4. Zeigt Android **Eingeschränkte Einstellung**, wenn du den Benachrichtigungszugriff oder den Sperrdienst aktivierst: Öffne die App-Info, tippe auf `⋮`, erlaube eingeschränkte Einstellungen und versuche es erneut.

Die Tastensperre verhindert versehentliche Eingaben; sie ist kein Sicherheitsmerkmal. Dafür ist die Bildschirmsperre von Android da.

## Berechtigungen

Die sensiblen Berechtigungen sind **freiwillig**: Jede wird erst angefragt, wenn du die Funktion nutzt, und der Launcher läuft auch, wenn du ablehnst.

| Berechtigung | Wofür |
|---|---|
| Musik, Wiedergabedienst | Deine Titel abspielen, auch bei ausgeschaltetem Bildschirm. |
| Kontakte, SMS, Anrufliste, Telefon | Eigene Kontakte, Nachrichten, Anrufliste und Anrufe. Vor jedem SMS-Versand wird nachgefragt; Notrufnummern gehen an die System-Telefon-App. |
| Fotos | Eigene Galerie. |
| Benachrichtigungszugriff | Benachrichtigungen auf dem Startbildschirm anzeigen. |
| Bedienungshilfe-Dienst | Nur um beim Sperren den Bildschirm auszuschalten. Er liest den Bildschirm nicht. |
| Telefonstatus, Bluetooth, Nicht stören, Systemeinstellungen | Dual-SIM-Symbole und Verbindungsmenü (Profile, Helligkeit, Drehung, Bluetooth). |
| Vibration, Netzwerkstatus | Tastenvibration und WLAN-Symbol. |

## Datenschutz

Die App **verlangt keinen Internetzugriff**: keine Werbung, keine Analyse, keine Konten. Benachrichtigungen bleiben nur im Arbeitsspeicher, werden weder gespeichert noch gesendet und erscheinen nicht bei gesperrtem Telefon.

## Aus dem Quellcode bauen

Benötigt ein JDK und das Android SDK (Android Studio enthält beides).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Autor

Neftalí Angeles Montaño
