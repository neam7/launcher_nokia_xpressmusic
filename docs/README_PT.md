<p align="center">
  <a href="../README.md">English</a> ·
  <a href="README_ES.md">Español</a> ·
  <a href="README_IT.md">Italiano</a> ·
  <strong>Português</strong> ·
  <a href="README_FR.md">Français</a> ·
  <a href="README_DE.md">Deutsch</a>
</p>

# XpressMusic Launcher

Um launcher gratuito para Android no estilo dos celulares musicais XpressMusic, com **duas interfaces à escolha**: de teclado (com teclas laterais de música) ou de toque.

> Projeto independente feito por um fã: **não é um produto oficial da Nokia** e não é afiliado nem aprovado pela Nokia. As marcas pertencem aos seus donos.

## Em movimento

<table>
<tr><td><img src="images/en/player.gif" width="200" alt="XpressMusic Launcher: player"></td></tr>
</table>

## Capturas de tela

<table>
<tr><td><img src="images/en/home.png" width="200" alt="XpressMusic Launcher: home"></td><td><img src="images/en/menu.png" width="200" alt="XpressMusic Launcher: menu"></td><td><img src="images/en/music.png" width="200" alt="XpressMusic Launcher: music"></td><td><img src="images/en/playing.png" width="200" alt="XpressMusic Launcher: playing"></td></tr>
</table>

<table>
<tr><td><img src="images/en/touch-home.png" width="200" alt="XpressMusic Launcher: touch-home"></td><td><img src="images/en/touch-menu.png" width="200" alt="XpressMusic Launcher: touch-menu"></td><td><img src="images/en/touch-playing.png" width="200" alt="XpressMusic Launcher: touch-playing"></td></tr>
</table>

## Recursos

- Interface de teclado com a faixa vermelha lateral: ⏮ ⏯ ⏭
- Interface de toque com barra de contatos, atalhos, tecla de mídia e desbloqueio deslizando
- Player próprio: artistas, álbuns, playlists, aleatório, repetição e equalizador
- A música continua com a tela desligada, com controles na notificação
- As teclas de música também controlam outros apps de música
- 7 temas de cores e 3 papéis de parede
- Mensagens, contatos, registro de chamadas e galeria próprios
- 8 jogos, rádio simulado, painel de conexões e códigos secretos
- Funciona em qualquer tamanho de tela, inclusive dobráveis

A interface é trocada em `Settings` → `Interface`. Para ver o título de uma música de outro app é preciso o acesso às notificações.

## Requisitos

Android 12 ou superior. O app está disponível em **inglês e espanhol**.

## Instalação

1. Baixe o APK em [Releases](../../../releases).
2. Abra-o no telefone e permita instalar apps dessa fonte.
3. Abra o app e, se quiser usá-lo como tela inicial, vá em `Settings` → `Set default launcher`.
4. Se o Android mostrar **Configuração restrita** ao ativar o acesso às notificações ou o serviço de bloqueio: abra as informações do app, toque em `⋮`, permita as configurações restritas e tente de novo.

O bloqueio de teclado evita toques acidentais; não é um recurso de segurança. Disso cuida o bloqueio de tela do Android.

## Permissões

As permissões sensíveis são **opcionais**: cada uma é pedida só quando você usa a função, e o launcher continua funcionando se você recusar.

| Permissão | Para que serve |
|---|---|
| Música, serviço de reprodução | Tocar suas músicas, também com a tela desligada. |
| Contatos, SMS, registro de chamadas, telefone | Contatos, mensagens, registro e chamadas próprios. Sempre pergunta antes de enviar um SMS; números de emergência vão para o discador do sistema. |
| Fotos | Galeria própria. |
| Acesso às notificações | Mostrar suas notificações na tela inicial. |
| Serviço de acessibilidade | Apenas para desligar a tela ao bloquear. Não lê a tela. |
| Estado do telefone, Bluetooth, Não perturbe, configurações do sistema | Ícones de dois chips e painel de conexões (perfis, brilho, rotação, Bluetooth). |
| Vibração, estado da rede | Vibração das teclas e ícone de Wi-Fi. |

## Privacidade

O app **não pede acesso à internet**: sem anúncios, análises ou contas. As notificações ficam apenas na memória, não são salvas nem enviadas e não aparecem com o telefone bloqueado.

## Compilar o código

Requer um JDK e o SDK do Android (o Android Studio inclui os dois).

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Autor

Neftalí Angeles Montaño
