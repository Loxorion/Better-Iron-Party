# Better Iron Party

[English](#english) · [Português](#pt-br) · [Español](#es)

<a id="english"></a>

## English

Open RuneLite → Configuration, search for **Better Iron Party**, then open its settings. In **Language / Idioma**, choose **English** (default), **Português** or **Español**. Each plugin remembers its own choice. Switch languages without leaving the party. RuneLite supplies the English settings labels. Use the same labels in the guides below to find each switch.

Click **Developed by LoxorionIron** at the bottom of the sidebar to open this version's source on GitHub. Hover over the credit in Configuration to see its URL.

Keep track of supplies an Ironman or Group Ironman drops during a group activity. Better Iron Party labels the item for teammates, moves protected **Take** entries below **Walk here** and records matching pickups reported by regular accounts.

[Latest guide](https://github.com/Loxorion/Better-Iron-Party/blob/main/README.md) · [Plugin Hub submission](https://github.com/runelite/plugin-hub/pull/23335) · [Settings](#settings) · [History](#read-the-sidebar) · [Troubleshooting](#troubleshooting)

> A link containing a long commit ID opens the documentation saved with that revision. Use **Latest guide** above to read the current instructions.

## Keep Take normal

Open **Better Iron Party** and turn **Change Take priority** off. This one switch stops the plugin from moving **Take** on both regular and iron accounts. The two protection switches keep their saved values for when you turn it back on.

If you want the original menu wording as well, disable **Right-click names**. You can still see the owner on the ground, mark tiles and use pickup history. A separate menu plugin may also change the order.

## Quick answers

| I want to… | Where to look |
| --- | --- |
| Make walking safer around supplies | [Take protection](#how-take-protection-works) |
| Check who dropped an item and who picked it up | [Owner and picker example](#what-each-player-sees) |
| Hide tiles but keep protection | [All settings](#settings) |
| Understand why a pickup was missed | [Matching rules](#what-counts-as-a-pickup) |
| Check what leaves my client | [Party messages](#party-messages-and-privacy) |

## Check the version

Open the plugin settings. If **Change Take priority** and **Sync existing drops** are missing, you have an earlier build. This guide follows the current repository. Clients using the older build can receive new announcements, but their settings and fixed three-minute timer differ.

## Before the first drop

1. In RuneLite, enable **Party** and **Better Iron Party** on the iron's client and each teammate's client. Join the same **RuneLite Party** and use the same world. Joining a raid or friends chat by itself does not connect the plugins.
2. Wait until everyone is logged in and visible in the party list. Have the iron manually choose **Drop** on one spare inventory item while standing still on an empty tile. The plugin watches for the matching ground item at the iron's position within three game ticks.
3. Once the item is visible to a teammate, check the label and right-click menu. Test with one item per tile before dropping a pile of supplies.
4. If the iron wants it back, they can pick it up normally. Reclaiming their own item creates no pickup report.

The drop detector uses the inventory action, item ID, position and game ownership. It works with manually dropped items beyond potions and food. Monster loot, items already on the floor when you joined and items from a player without the plugin can lack an owner label.

## Joining a room after a drop

**Already in the party?** Walking into another room can reload the scene. Better Iron Party keeps the party's drop records during that load. When the game shows the item at the matching tile, the plugin can draw its label again. Hopping worlds, logging out or changing parties starts a new tracking session.

**Joined late or missed the announcement?** Enable **Sync existing drops** on both clients. Three game ticks after joining or rebuilding the scene, the client requests current drops in the same world. The iron can reply with items it still tracks. Nearby requests share a short cooldown. To request a fresh check, turn **Sync existing drops** off and back on.

**Example.** An iron drops a supply with 900 game ticks left. A teammate's client requests the drop 410 ticks later. The reply carries the original identifier and about 490 ticks of remaining time. It does not start a fresh 900-tick timer. A repeated report for the same identifier counts once.

| Situation | What to expect |
| --- | --- |
| The game reports a despawn time | The plugin uses the remaining time, capped at 10,000 ticks per announcement. An observed removal can end the mark earlier. |
| The game has no useful timer | A 300-tick fallback applies. Near expiry the owner's client can renew the record if it still sees the very same ground object. |
| The item is outside your loaded scene or private | The owner record can be cached. The marker appears only when the item is visible on the tile. |
| The owner leaves the party, stops tracking or goes out of range | A new client may be unable to recover the drop. A mark alone cannot make the game reveal an item. |

Use the updated plugin on both sides for synchronization. Older senders can still announce new drops but cannot answer a sync request. For the clearest attribution, put identical items from different owners on separate tiles.

## What each player sees

Suppose **Alex** is an iron, **Sam** is a regular account and **Lee** is another iron. Alex drops a raw monkfish.

| Player | Ground label | Menu and history |
| --- | --- | --- |
| Alex | `Raw monkfish` | No extra owner suffix or Take protection for their own tracked fish. Reclaiming it creates no report. |
| Sam | `Raw monkfish - Iron: Alex` | The owner's name appears on the Take entry. With protection enabled, walking has priority. A confirmed manual pickup can be reported under Sam's name. |
| Lee | `Raw monkfish - Iron: Alex` | The tracked party drop is protected. Iron accounts do not send pickup reports. |
| Party member without Better Iron Party | No Better Iron Party label | This client cannot supply the plugin's pickup confirmation. |

**Read the name in context.** The name on the ground identifies the player who dropped the item. The name in the sidebar identifies the player whose client reported picking it up. Both Sam and Alex can see Sam's report if they have history enabled and received the drop details.

## How Take protection works

**Change Take priority** is the main switch. With it enabled, the rules below apply.

The plugin changes menu priority. You can still open the menu and choose **Take** manually. When **Walk here** is available, protected Take entries move below it. The game decides whether the account may take the item. A changed menu order does not grant ownership or prevent another player from picking something up.

* **Tracked party drop.** The plugin uses the party's drop record first. **Protect party drops** controls this case for both regular and iron accounts. If the local player is listed as an owner, the plugin preserves the usual priority.
* **Other ground item.** For Ironman and Group Ironman accounts, **Protect other items as iron** also checks the game's ownership flags. Items marked as other or group can be deprioritized. Items recognized as your own are exempt. The plugin needs a tracked party drop to display an owner's name.
* **Intentional pickup.** Hold **Shift** before opening the menu or clicking to bypass this plugin's priority change. Other menu plugins may still affect the order. Shift leaves labels and reporting active. Release Shift to restore protection.

## Settings

Open **RuneLite → Configuration → Better Iron Party**. All eleven switches start on. Changes apply while the plugin is running.

| Option | When enabled | When to turn it off |
| --- | --- | --- |
| **Change Take priority** | Allows the two protection settings to reorder Take. | Keep normal Take priority for everyone and retain the visual features. |
| **Protect party drops** | Lowers Take priority for another party iron's tracked drops. | Keep owner labels while leaving tracked Take entries in their usual order. |
| **Protect other items as iron** | Applies the additional ownership check to untracked ground items on iron accounts while in a party. | Limit protection to shared iron drops. Regular accounts ignore this extra check. |
| **Shift override** | Lets you temporarily bypass the priority change. | Keep protection when you use Shift for another menu action. |
| **Mark drop tiles** | Draws an outline around tiles containing visible tracked items. | Keep the item labels without a ground outline. |
| **Ground labels** | Shows item names above the tile and identifies other owners. | Use the right-click menu to read ownership in crowded rooms. |
| **Right-click names** | Appends the owner's name to a teammate's Take entry. | Keep your usual menu text while retaining protection and ground labels. |
| **Share pickups** | Sends your matching pickup reports to RuneLite Party as a regular account. | Stop sending your own pickup reports. You can still receive teammates' reports. |
| **Pickup history** | Adds recognized reports to your sidebar, including your own eligible pickups. | Hide the sidebar and clear its local history. Sending pickups remains a separate setting. |
| **Share iron drops** | Announces new tracked iron drops, removals and remaining lifetimes to the party. | Stop sharing your own iron drops. Previously announced records can persist until expiry. |
| **Sync existing drops** | Requests existing drops and allows owners to answer same-world requests. | Skip recovery of earlier announcements while continuing to receive new live drops. |

### Example setups

* **Regular account helping at CoX.** Leave **Protect party drops** and **Right-click names** on. Keep **Shift override** on for deliberate pickups. Disable **Mark drop tiles** if your floor already has many markers.
* **Iron sharing a crowded room.** Keep both protection options on. Disable **Shift override** if you frequently hold Shift while walking. Check that your own supply shows only its item name before taking it.
* **Labels with regular Take priority.** Turn off **Change Take priority** and **Share pickups**. Keep **Ground labels** and **Right-click names**. Iron drops are still announced when **Share iron drops** is on.
* **No sidebar.** Turn off **Pickup history** to remove the bottle icon and clear the local panel. Keep **Share pickups** on if your team still wants your reports.

## Read the sidebar

Click the gold bottle icon labeled **Better Iron Party**. **Waiting for party pickups** means the current history is empty. After the first matching report the header shows the number of pickups and distinct reporting players.

For example, if Sam picks up two fish and a potion in three separate actions, the panel groups them like this.

```text
Pickups 3     Players 1
Sam
  Raw monkfish ×2
    15:10:36
    15:10:35
  Prayer potion(4) ×1
    15:07:20
```

Each timestamp uses the receiving client's local clock. **×2** counts two reports. Picking up one stack in one action produces at most one report. The panel keeps the latest 60 events across all players, so the oldest timestamps disappear as new ones arrive.

**Clear history** empties your local list. It leaves existing ground marks and other members' histories alone. Hopping, returning to the login screen, leaving or changing party, and disabling the plugin clear the session history. There is no screenshot, inventory image, external upload or permanent pickup log.

## What counts as a pickup?

The reporting client must be a regular account with **Share pickups** on. It checks the following sequence.

1. The player chooses **Take** for a tracked item. The tile must have one tracked owner for that item ID and a single matching ground entry. The tracker follows one attempt at a time.
2. The amount of that item in the inventory increases and the ground item disappears or its stack decreases. These updates can arrive in either order. The player must be on the target tile when the plugin confirms the pickup.
3. The attempt expires after 20 game ticks. Once either change arrives, the tracker allows through the next tick for the other evidence. Another menu click can cancel the pending attempt.
4. Each receiving client matches the report to a drop it observed. A matched drop identifier is consumed locally so a repeated message cannot add another row for that identifier.

A ground item disappearing by itself is insufficient. Two identical items on the same tile, delayed messages or simultaneous changes can leave a gap. Use the history to coordinate supplies. It records client observations and cannot establish server-verified ownership or intent.

## Party messages and privacy

| Message | Contents | Trigger |
| --- | --- | --- |
| Drop or removal | World, tile coordinates and plane, item ID, removal flag, and a temporary drop identifier, remaining game ticks and a replay flag. | An iron manually drops an item that the client matches, or the tracked item leaves the tile. |
| Sync request | Current world. | Joining the party, loading the scene or turning sync back on. Participating owners can resend their active drops. |
| Pickup | Owner's party member ID and the drop identifier. | A regular account confirms a matching Take with sharing enabled. |

RuneLite Party supplies the sender identity and display name. Each client resolves item names locally. The plugin compares inventory quantities locally. Party messages do not include the contents of the inventory. The plugin uses RuneLite Party for delivery and keeps the history in memory.

**Share pickups** controls pickup reports. Iron drop announcements are a separate part of the plugin. Turn off **Share iron drops** to stop announcing your drops. Turn off **Sync existing drops** to stop sending requests and answering them. Disable the plugin to stop all Better Iron Party activity. Turning off labels only changes your display.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| My teammate sees no name | Check the world and RuneLite party, enable **Ground labels** on the viewer and **Share iron drops** on the iron. For earlier drops, use [room sync](#joining-a-room-after-a-drop). Wait until the game makes it visible. |
| A tile has a name but Take still comes first | Release Shift and check **Change Take priority** and **Protect party drops**. Inspect the normal ground menu for Take and Walk here. Temporarily check for other menu swaps. |
| My own item has no owner suffix | This is the expected owner view. Ask another participant to check their label. |
| An iron sees a protected item without a name | The game's ownership flag can trigger extra iron protection even without a party drop message. |
| A pickup is absent from the sidebar | Confirm the picker was a regular account with sharing on. Check that the viewer had **Pickup history** on when the report arrived and had received the drop details. Try one item on an empty tile without another menu action. |
| A mark disappears | Check whether the item is still visible. Confirm the owner is still connected and has **Share iron drops** enabled. Toggle **Sync existing drops** off and on to request a refresh. |

## Build and test

Use Gradle 8 and a JDK supporting Java 11. From the repository root run `gradle clean test jar`. The JAR is written to `build/libs/`. See [LICENSE](LICENSE) for distribution terms.

<a id="pt-br"></a>

## Português

### Preparar o grupo

1. Cada participante ativa **Party** e **Better Iron Party**. Entrem na mesma RuneLite Party e no mesmo mundo. O grupo formado dentro da raid por si só não transmite os dados.
2. Na engrenagem do Better Iron Party, escolha **Language / Idioma → Português**. O painel e as indicações de dono mudam de idioma. Os nomes dos itens, jogadores e ações do jogo são preservados.
3. Para testar, um iron usa **Drop** em uma poção, parado em um piso vazio. Quando o item ficar visível, o dono vê só o nome do item. O colega vê também o nome do iron. Clique com o botão direito para conferir antes de pegar.
4. Clique no crédito no rodapé do painel lateral para abrir o código no GitHub. Passe o mouse sobre o crédito das configurações para consultar o endereço.

### Escolher como pegar itens

Para manter a ordem habitual do menu e ver as marcações, desligue **Change Take priority**. As preferências individuais continuam salvas. Para proteger o drop de outro iron, ligue essa opção e **Protect party drops**. Confira se **Walk here** aparece antes de **Take**. Com **Shift override**, segure Shift antes de abrir o menu para recuperar a prioridade normal temporariamente.

| Opção | Efeito |
| --- | --- |
| Protect other items as iron | Na conta iron, também reduz a prioridade de itens de terceiros que ficaram fora da lista sincronizada. Desative para limitar a proteção aos drops rastreados. |
| Mark drop tiles | Contorna o piso do item. Desative se preferir só os nomes. |
| Ground labels | Exibe o item no chão e identifica o dono para os colegas. |
| Right-click names | Acrescenta o dono ao alvo de Take no menu. |
| Share iron drops | Anuncia ao grupo os drops rastreados do iron e suas remoções. |
| Sync existing drops | Solicita e reenvia drops ativos ao entrar no grupo ou carregar uma sala. Mantenha ligado nos dois clientes para chegadas tardias. |
| Share pickups | Envia as coletas confirmadas do jogador normal para a party. |
| Pickup history | Abre o histórico no painel lateral. O botão Limpar histórico apaga a lista local. |

### Conferir quem pegou

O painel guarda até 60 eventos e agrupa por jogador e depois por item. Duas coletas de tubarão pelo mesmo jogador aparecem juntas com dois horários locais. O contador representa eventos. Quando o iron recolhe o próprio item, o histórico ignora a ação.

O cliente procura um único dono e uma única entrada daquele item no piso. Depois de **Take**, confirma o aumento no inventário e a redução da pilha ou o desaparecimento no chão, com o jogador no piso. A tentativa expira em 20 ticks. Depois da primeira mudança, a segunda precisa chegar até o tick seguinte. Itens iguais misturados, outro clique ou atraso podem impedir a confirmação.

Se a marca sumir, confira o mundo, a party, a visibilidade do item e as duas opções de sincronização. Se o item aparece e o histórico fica vazio, verifique **Share pickups** em quem pegou e **Pickup history** em quem consulta. O grupo recebe mensagens de drops e coletas. O histórico serve para coordenar a equipe.

[↑ Idiomas](#english)

<a id="es"></a>

## Español

### Preparar el grupo

1. Activa **Party** y **Better Iron Party** en cada cliente. Entra en el mismo mundo y en la misma RuneLite Party que tus compañeros. El grupo del juego por sí solo no comparte esos datos.
2. Abre el engranaje del plugin y elige **Language / Idioma → Español**. Cambian el panel y las indicaciones del propietario. Se conservan los nombres de jugadores, objetos y acciones del juego.
3. Pide a un iron que use **Drop** con una poción, sin moverse en una casilla vacía. Cuando sea visible, el dueño verá solo el objeto. Los demás verán también el nombre del iron. Comprueba el menú con clic derecho.
4. Haz clic en la firma del panel lateral para abrir el código en GitHub. En la configuración, coloca el cursor sobre la firma para consultar la dirección.

### Controlar la prioridad de Take

Desactiva **Change Take priority** para conservar el menú habitual y las etiquetas. El plugin guarda las preferencias individuales. Para proteger los objetos de otros irons, activa esa opción y **Protect party drops**. Comprueba que **Walk here** aparezca antes de **Take**. Con **Shift override**, mantén Shift antes de abrir el menú para recuperar la prioridad normal temporalmente.

| Opción | Efecto |
| --- | --- |
| Protect other items as iron | En cuentas iron, también baja la prioridad de objetos ajenos sin registro compartido. Desactívala para proteger solo los objetos registrados. |
| Mark drop tiles | Dibuja el contorno de la casilla. |
| Ground labels | Muestra el objeto en el suelo y su dueño a los compañeros. |
| Right-click names | Añade el propietario al objetivo de Take en el menú. |
| Share iron drops | Comunica al grupo los objetos registrados que deja el iron y sus retiradas. |
| Sync existing drops | Solicita y reenvía objetos activos al entrar en el grupo o cargar una sala. Actívala en ambos clientes si llegan en momentos distintos. |
| Share pickups | Envía al grupo las recogidas confirmadas de la cuenta normal. |
| Pickup history | Muestra el historial lateral. Borrar historial limpia la lista local. |

### Comprobar quién recogió un objeto

El panel guarda hasta 60 eventos y agrupa primero por jugador y luego por objeto. Dos recogidas de tiburón del mismo jugador muestran dos horas locales. El contador mide eventos. Si el iron recupera su propio objeto, se omite esa acción.

El cliente busca un único dueño y una única entrada de ese objeto en la casilla. Tras **Take**, comprueba el aumento en el inventario y la disminución o desaparición en el suelo con el jugador en esa casilla. El intento caduca a los 20 ticks. Una vez observado un cambio, el otro debe llegar como máximo en el tick siguiente. Objetos idénticos mezclados, otro clic o retrasos pueden impedir la confirmación.

Si falta la marca, comprueba el mundo, la party, la visibilidad y las dos opciones de sincronización. Si ves el objeto pero falta el registro, revisa **Share pickups** en quien lo recogió y **Pickup history** en quien consulta. Los mensajes compartidos sobre objetos y recogidas sirven para coordinar al grupo.

## Support · Apoie · Apoya

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Official site · Loxorion.com](https://www.loxorion.com)

**English** — Thanks for following the channel, subscribing on Twitch and supporting the project. Every coffee helps me set aside time to test fixes and improve these guides.

**Português** — Obrigado por seguir o canal, se inscrever, dar sub na Twitch e contribuir com o projeto. Cada cafezinho me ajuda a dedicar mais tempo aos testes e aos guias da comunidade.

**Español** — Gracias por seguir el canal, suscribirte, regalar subs en Twitch y contribuir al proyecto. Cada café me ayuda a dedicar más tiempo a las pruebas y a mejorar estas guías.

---

<sub>[Developed by LoxorionIron](https://github.com/Loxorion/Better-Iron-Party)</sub>
