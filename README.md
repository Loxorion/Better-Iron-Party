# Better Iron Party

[English](README.md) · [Português](README.pt-BR.md) · [Español](README.es.md)

Keep track of supplies an Ironman or Group Ironman drops during a group activity. Better Iron Party labels the item for teammates, moves protected **Take** entries below **Walk here** and records matching pickups reported by regular accounts.

![Anglerfish on the ground and the Take entry both show LoxorionIron as the owner.](docs/images/anglerfish.png)

**In-game example.** LoxorionIron dropped the Anglerfish. Their name appears above the fish and beside **Take** in the right-click menu. A teammate in the party sees a gray **Take** entry below **Walk here** with protection enabled.

Open RuneLite → Configuration, search for **Better Iron Party**, then open its settings. In **Language / Idioma**, choose **English** (default), **Português** or **Español**. Each plugin remembers its own choice. Switch languages without leaving the party. The settings panel follows the selection while the plugin is active. Hover over a setting for help.

Click **Developed by Loxorion** at the bottom of the sidebar to open this version's source on GitHub. Hover over the credit in Configuration to see its URL.

[Latest guide](https://github.com/Loxorion/Better-Iron-Party/blob/main/README.md) · [Plugin Hub submission](https://github.com/runelite/plugin-hub/pull/23335) · [Settings](#settings) · [History](#read-the-sidebar) · [Troubleshooting](#troubleshooting)

> A link containing a long commit ID opens the documentation saved with that revision. Use **Latest guide** above to read the current instructions.

## Keep Take normal

Open **Better Iron Party** and turn off **Change Take priority** to restore the usual order for ordinary drops. The plugin still cancels another iron’s **Take** on confirmed CoX death potions.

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

This guide covers **1.1.1**. Check the version on each player’s Plugin Hub card. A teammate running 1.1.0 can see an owner’s name and still have **Take** first on a regular account. The iron and the teammate both need the update for death drops in Chambers of Xeric (CoX).

## Choose how to handle Take

| What you want | Set these switches | How to check |
| --- | --- | --- |
| Keep the usual menu and see who owns the supplies | Turn off **Change Take priority**. Leave **Ground labels** and **Right-click names** on. | Right-click a visible drop. The owner's name appears beside Take and the entry keeps its usual priority. |
| Protect another iron's supplies | Turn on **Change Take priority** and **Protect party drops**. | If Walk here is available, it appears above the protected Take entry. |
| Use the normal priority for one pickup | Enable **Shift override** and hold Shift before opening the menu. | Release Shift and reopen the menu to check that protection returns. |

## Before the first drop

1. In RuneLite, enable **Party** and **Better Iron Party** on the iron's client and each teammate's client. Join the same **RuneLite Party** and use the same world. Joining a raid or friends chat by itself does not connect the plugins.
2. Wait until you can see everyone in the party list. Ask the iron to choose **Drop** on one spare item on an empty tile. The plugin checks for a matching item for up to three ticks, including tiles the iron moves across.
3. Once the item is visible to a teammate, check the label and right-click menu. Test with one item per tile before dropping a pile of supplies.
4. If the iron wants it back, they can pick it up normally. Reclaiming their own item creates no pickup report.

The drop detector matches the inventory action, item ID and tile for a manually dropped item, including a spade, Xeric's aid, food or an addition to a stack. When the game provides no ownership flag, the item must also leave the selected slot and its total inventory count must decrease. Monster loot, items already on the floor when you joined and items from a player without the plugin can lack an owner label.

## What changed in 1.1.1

### Why a teammate picked up a potion at Vespula

At Vespula, an iron died and a teammate on a regular account picked up one of the potions by accident. **Take** was still the first option. In 1.1.0, the plugin looked for a **Drop** click to identify the owner. Death puts supplies on the floor automatically. Even when the party knew who dropped an item, the plugin only moved **Take** down the menu on iron accounts.

In CoX, the iron’s client now checks which raid potions and cooked raid food left the inventory and appeared on the death tile within six game ticks. It shares the matches with the party. This works even if the item appears before the death event in the same tick. If the client misses the ground or inventory update, the item may go unmarked.

### What happens when you click

Everyone needs **Party** and **Better Iron Party** in the same RuneLite Party and world. The iron enables **Share iron drops**. Teammates enable **Change Take priority** and **Protect party drops**. Turn on **Right-click names** to see the owner. Protection begins when the message arrives.

| Who is looking at Alex’s potion? | What they see and can do |
| --- | --- |
| Alex, the only tracked owner | Green `Take Xeric's aid (4) [Iron: Alex]` appears above **Walk here** and other ground pickups. Alex can reclaim it with a left click. |
| Ben, another iron or group iron | **Take** appears in gray below **Walk here**. For a confirmed CoX death potion, the plugin cancels Ben’s **Take** even with Shift or the priority switch off. |
| Sam, a regular account | **Walk here** comes before the gray **Take**. Sam can right-click and choose **Take**, or hold Shift and click with **Shift override** enabled. |

If Ben also dies, he sees his own supplies in green and Alex’s in gray. Alex sees the reverse. Different doses or tiles get separate labels. Two identical potions on one tile share a menu target. You’ll see `[Iron: Alex] [Iron: Ben]`. The client cannot choose a particular copy, so both irons can be blocked while both records are active.

The click restriction applies only to confirmed **death potions in CoX**. Food and manual drops use menu priority. Each client applies its own protection. Anyone outside the RuneLite Party or using a client without this update may still be able to pick up the item.

### Why a name could disappear while running

The old check could miss a drop if the iron moved between clicking **Drop** and seeing the item appear. The plugin now remembers the tiles the iron crossed during the three-tick check and handles several identical drops from different inventory slots. Once confirmed, the mark stays at the original tile until removal or the end of the tracking session. The six-tick death check only identifies a new drop. It never sets the lifetime of a label.

## Joining a room after a drop

**Already in the party?** Walking into another room can reload the scene. Better Iron Party keeps the party's drop records during that load. When the game shows the item at the matching tile, the plugin can draw its label again. Hopping worlds, logging out or changing parties starts a new tracking session.

**Joined late or missed the announcement?** Enable **Sync existing drops** on both clients. Three game ticks after joining or rebuilding the scene, the client requests current drops in the same world. The iron can reply with items it still tracks. Nearby requests share a short cooldown. To request a fresh check, turn **Sync existing drops** off and back on.

Each client keeps the owner, world, tile (X, Y and plane), item ID and drop token in session memory. Updated clients keep the same token until removal, even across room loads. Identical copies from one iron on one tile share a mark until the last copy leaves.

| Situation | What to expect |
| --- | --- |
| The iron picks up the item or it disappears | The owner sends a removal for that exact token. An older removal cannot erase a newer drop on the same tile. |
| The owner returns to an empty tile | The owner checks the loaded tile for three ticks before announcing a missed removal. |
| The item is outside your loaded scene or private | The owner record can be cached. The marker appears only when the item is visible on the tile. |
| The owner leaves the party | The client clears that member's marks. While still in the party, the owner can replay cached drops from another room. |

Use the updated plugin on both sides for synchronization. Older senders can still announce new drops but cannot answer a sync request. For the clearest attribution, put identical items from different owners on separate tiles.

## What each player sees

Suppose **Alex** is an iron, **Sam** is a regular account and **Lee** is another iron. Alex drops a raw monkfish.

| Player | Ground label | Menu and history |
| --- | --- | --- |
| Alex | `Raw monkfish - Iron: Alex` | Take appears in green above Walk here. Reclaiming the item creates no report. |
| Sam | `Raw monkfish - Iron: Alex` | The owner's name appears on the Take entry. Take appears in gray below Walk here with party protection on. A confirmed manual pickup can be reported under Sam's name. |
| Lee | `Raw monkfish - Iron: Alex` | Take and the item name appear in gray below Walk here with protection enabled. Iron accounts do not send pickup reports. |
| Party member without Better Iron Party | No Better Iron Party label | This client cannot supply the plugin's pickup confirmation. |

**Read the name in context.** The name on the ground identifies the player who dropped the item. The name in the sidebar identifies the player whose client reported picking it up. Both Sam and Alex can see Sam's report if they have history enabled and received the drop details.

## How Take protection works

In a RuneLite Party, **Protect party drops** puts a gray **Take** below **Walk here** for supplies shared by another iron. This works on regular accounts too. Outside the party the menu stays unchanged.

On a regular account you can select a gray **Take** manually. On an iron account the plugin also cancels **Take** on [another iron’s confirmed CoX death potion](#what-happens-when-you-click).

* **Tracked party drop.** With **Protect party drops** enabled, the sole tracked iron owner sees a green Take above Walk here and other ground pickups. Other party members see a gray Take below Walk here.
* **Other ground item.** For Ironman and Group Ironman accounts, **Protect other items as iron** also checks the game's ownership flags. Items marked as other or group can be deprioritized. Items recognized as your own are exempt. The plugin needs a tracked party drop to display an owner's name.
* **Intentional pickup on a regular account.** Hold **Shift** before opening the menu or clicking to bypass this plugin's priority change. Other menu plugins may still affect the order. Shift leaves labels and reporting active. Release Shift to restore protection.

## Settings

Open **RuneLite → Configuration → Better Iron Party**. All eleven switches start on. Changes apply while the plugin is running.

| Option | When enabled | When to turn it off |
| --- | --- | --- |
| **Change Take priority** | Reorders Take for ordinary drops in a party. | Restore the usual order for ordinary drops. Other irons still cannot take confirmed CoX death potions. |
| **Protect party drops** | Highlights your own tracked iron supplies in green and lowers other irons’ shared Take entries in gray, including on regular accounts. | Keep names without changing the usual order of ordinary party drops. |
| **Protect other items as iron** | Applies the additional ownership check to untracked ground items on iron accounts while in a party. | Limit protection to shared iron drops. Regular accounts ignore this extra check. |
| **Shift override** | Hold Shift to restore normal pickup priority. Other irons still cannot take a confirmed CoX death potion. | Keep the usual protection while holding Shift. |
| **Mark drop tiles** | Draws an outline around tiles containing visible tracked items. | Keep the item labels without a ground outline. |
| **Ground labels** | Shows the item and its owners above the tile, including your own name. | Use the right-click menu to read ownership in crowded rooms. |
| **Right-click names** | Appends the owners' names to Take for every tracked item. | Keep your usual menu text while retaining protection and ground labels. |
| **Share pickups** | Sends your matching pickup reports to RuneLite Party as a regular account. | Stop sending your own pickup reports. You can still receive teammates' reports. |
| **Pickup history** | Adds recognized reports to your sidebar, including your own eligible pickups. | Hide the sidebar and clear its local history. Sending pickups remains a separate setting. |
| **Share iron drops** | Shares manual drops, matched CoX death supplies and removals. | Stop sharing your iron’s drops and withdraw its current marks. |
| **Sync existing drops** | Requests existing drops and allows owners to answer same-world requests. | Skip recovery of earlier announcements while continuing to receive new live drops. |

### Example setups

* **Regular account helping at CoX.** Enable **Change Take priority** and **Protect party drops**. Keep **Right-click names** on to see the owner. Release Shift before opening the menu.
* **Iron sharing a crowded room.** Keep both protection options on. Disable **Shift override** if you frequently hold Shift while walking. Check for your name beside the supply before taking it.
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
| Drop or removal | World, tile coordinates, plane, item ID, drop identifier, removal and sync flags, whether the item is a CoX death potion, and a timer for older clients. | The iron drops an item, loses a matching supply on death in CoX, or the item leaves the tile. |
| Sync request | Current world. | Joining the party, loading the scene or turning sync back on. Participating owners can resend their active drops. |
| Pickup | Owner's party member ID and the drop identifier. | A regular account confirms a matching Take with sharing enabled. |

RuneLite Party supplies the sender identity and display name. Each client resolves item names locally. The plugin compares inventory quantities locally. Party messages do not include the contents of the inventory. The plugin uses RuneLite Party for delivery and keeps the history in memory.

**Share pickups** controls pickup reports. Iron drop announcements are a separate part of the plugin. Turn off **Share iron drops** to stop announcing your drops. Turn off **Sync existing drops** to stop sending requests and answering them. Disable the plugin to stop all Better Iron Party activity. Turning off labels only changes your display.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| My teammate sees no name | Check the world and RuneLite party, enable **Ground labels** on the viewer and **Share iron drops** on the iron. For earlier drops, use [room sync](#joining-a-room-after-a-drop). Wait until the game makes it visible. |
| A teammate still sees Take first | Check the version on the teammate’s client, release Shift and enable **Change Take priority** and **Protect party drops** there. Check other menu swaps. The owner normally sees their own Take first. |
| My own item has no owner suffix | Check **Share iron drops**, **Ground labels** and **Right-click names**. Earlier versions hid the owner's own name. |
| An iron sees a protected item without a name | The game's ownership flag can trigger extra iron protection even without a party drop message. |
| A pickup is absent from the sidebar | Confirm the picker was a regular account with sharing on. Check that the viewer had **Pickup history** on when the report arrived and had received the drop details. Try one item on an empty tile without another menu action. |
| A mark disappears | Check whether the item is still visible. Confirm the owner is still connected and has **Share iron drops** enabled. Toggle **Sync existing drops** off and on to request a refresh. |

## Build and test

Use Gradle 8 and a JDK supporting Java 11. From the repository root run `gradle clean test jar`. The JAR is written to `build/libs/`. See [LICENSE](LICENSE) for distribution terms.

## Check the language and saved preferences

Switch to Português, hover over the first checkbox and check that the tooltip explains Take in Portuguese. Select English again. Your previous priority and the items in your sidebar should still be there.

## Support

[![Buy me a coffee](https://img.shields.io/badge/Buy_me_a_coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=222222)](https://streamlabs.com/loxorion) &nbsp; [Twitch · Loxorion](https://www.twitch.tv/Loxorion) · [Official site · Loxorion.com](https://www.loxorion.com)

Thanks for following the channel, subscribing on Twitch and supporting the project. Every coffee helps me set aside time to test fixes and improve these guides.

---

<sub>[Developed by Loxorion](https://github.com/Loxorion/Better-Iron-Party)</sub>
