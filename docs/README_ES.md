<p align="center">
  <a href="../README.md">English</a> ·
  <strong>Español</strong> ·
  <a href="README_IT.md">Italiano</a> ·
  <a href="README_PT.md">Português</a> ·
  <a href="README_FR.md">Français</a> ·
  <a href="README_DE.md">Deutsch</a>
</p>

# XpressMusic Launcher

Un launcher gratuito para Android al estilo de los teléfonos musicales XpressMusic, con **dos interfaces a elegir**: de teclado (con teclas laterales de música) o táctil.

> Proyecto independiente de aficionado: **no es un producto oficial de Nokia** ni está afiliado ni avalado por Nokia. Las marcas son de sus dueños.

## En movimiento

<table>
<tr><td><img src="images/es/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Pantallas

<table>
<tr><td><img src="images/es/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="images/es/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="images/es/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="images/es/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="images/es/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="images/es/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="images/es/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Funciones

- Interfaz de teclado con la franja roja lateral: ⏮ ⏯ ⏭
- Interfaz táctil con barra de contactos, accesos directos, tecla multimedia y desbloqueo deslizando
- Reproductor propio: artistas, álbumes, listas, aleatorio, repetir y ecualizador
- La música sigue con la pantalla apagada, con controles en la notificación
- Las teclas de música también controlan otras apps
- 7 temas de color y 3 fondos
- Mensajes, contactos, registro de llamadas y galería propios
- 8 juegos, radio simulada, panel de conexiones y códigos secretos
- Se adapta a cualquier pantalla, también plegables

La interfaz se cambia en `Ajustes` → `Interfaz`. Para ver el título de una canción de otra app hace falta el acceso a notificaciones.

## Requisitos

Android 12 o posterior. La app está disponible en **inglés y español**.

## Instalación

1. Descarga el APK desde [Releases](../../../releases).
2. Ábrelo en tu teléfono y permite instalar apps de ese origen.
3. Abre la app y, si la quieres como pantalla de inicio, entra en `Ajustes` → `Launcher predeterminado`.
4. Si Android muestra **Ajuste restringido** al activar el acceso a notificaciones o el servicio de bloqueo: abre la información de la app, toca `⋮` → `Permitir ajustes restringidos` y vuelve a intentarlo.

El bloqueo de teclado evita pulsaciones accidentales; no es una medida de seguridad. De eso se encarga el bloqueo de Android.

## Permisos

Los permisos delicados son **opcionales**: cada uno se pide solo al usar esa función, y el launcher sigue funcionando si dices que no.

| Permiso | Para qué se usa |
|---|---|
| Música, servicio de reproducción | Reproducir tus canciones, también con la pantalla apagada. |
| Contactos, SMS, registro de llamadas, teléfono | Contactos, mensajes, registro y llamadas propios. Siempre pregunta antes de enviar un SMS; los números de emergencia pasan al marcador del sistema. |
| Fotos | Galería propia. |
| Acceso a notificaciones | Mostrar tus avisos en la pantalla de inicio. |
| Servicio de accesibilidad | Solo para apagar la pantalla al bloquear. No lee la pantalla. |
| Estado del teléfono, Bluetooth, No molestar, ajustes del sistema | Iconos de dos SIM y panel de conexiones (perfiles, brillo, giro, Bluetooth). |
| Vibración, estado de la red | Vibración de las teclas e icono de Wi-Fi. |

## Privacidad

La app **no pide acceso a internet**: sin anuncios, sin analítica y sin cuentas. Las notificaciones solo viven en memoria, no se guardan ni se envían, y no aparecen con el teléfono bloqueado.

## Compilar el código

Necesita un JDK y el SDK de Android (Android Studio incluye ambos).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Autor

Neftalí Angeles Montaño
