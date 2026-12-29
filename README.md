# Better Iron Party

Keep track of supplies an Ironman or Group Ironman drops during a group activity. Better Iron Party labels the item for teammates, moves protected **Take** entries below **Walk here** and records matching pickups reported by regular accounts.

[Latest guide](https://github.com/Loxorion/Better-Iron-Party/blob/main/README.md) · [Plugin Hub submission](https://github.com/runelite/plugin-hub/pull/23335) · [Settings](#settings) · [History](#read-the-sidebar) · [Troubleshooting](#troubleshooting)

> A link containing a long commit ID opens the documentation saved with that revision. Use **Latest guide** above to read the current instructions.

## Quick answers

| I want to… | Where to look |
| --- | --- |
| Make walking safer around supplies | [Take protection](#how-take-protection-works) |
| Check who dropped an item and who picked it up | [Owner and picker example](#what-each-player-sees) |
| Hide tiles but keep protection | [Eight settings](#settings) |
| Understand why a pickup was missed | [Matching rules](#what-counts-as-a-pickup) |
| Check what leaves my client | [Party messages](#party-messages-and-privacy) |

## Before the first drop

1. In RuneLite, enable **Party** and **Better Iron Party** on the iron's client and each teammate's client. Join the same **RuneLite Party** and use the same world. Joining a raid or friends chat by itself does not connect the plugins.
2. Wait until everyone is logged in and visible in the party list. Have the iron manually choose **Drop** on one spare inventory item while standing still on an empty tile. The plugin watches for the matching ground item at the iron's position within three game ticks.
3. Once the item is visible to a teammate, check the label and right-click menu. Test with one item per tile before dropping a pile of supplies.
4. If the iron wants it back, they can pick it up normally. Reclaiming their own item creates no pickup report.

The drop detector uses the inventory action, item ID, position and game ownership. It works with manually dropped items beyond potions and food. Monster loot, items already on the floor when you joined and items from a player without the plugin can lack an owner label.

## What each player sees

Suppose **Alex** is an iron, **Sam** is a regular account and **Lee** is another iron. Alex drops a raw monkfish.

| Player | Ground label | Menu and history |
| --- | --- | --- |
| Alex | `Raw monkfish` | No extra owner suffix or Take protection for their own tracked fish. Reclaiming it creates no report. |
| Sam | `Raw monkfish - Iron: Alex` | The owner's name appears on the Take entry. With protection enabled, walking has priority. A confirmed manual pickup can be reported under Sam's name. |
| Lee | `Raw monkfish - Iron: Alex` | The tracked party drop is protected. Iron accounts do not send pickup reports. |
| Party member without Better Iron Party | No Better Iron Party label | This client cannot supply the plugin's pickup confirmation. |

**Read the name in context.** The name on the ground identifies the player who dropped the item. The name in the sidebar identifies the player whose client reported picking it up. Both Sam and Alex can see Sam's report if they have history enabled and observed Alex's original drop.

## How Take protection works

The plugin changes menu priority. You can still open the menu and choose **Take** manually. When **Walk here** is available, protected Take entries move below it. The game decides whether the account may take the item. A changed menu order does not grant ownership or prevent another player from picking something up.

* **Tracked party drop.** The plugin uses the party's drop record first. **Protect party drops** controls this case for both regular and iron accounts. If the local player is listed as an owner, the plugin preserves the usual priority.
* **Other ground item.** For Ironman and Group Ironman accounts, **Protect other items as iron** also checks the game's ownership flags. Items marked as other or group can be deprioritized. Items recognized as your own are exempt. The plugin needs a tracked party drop to display an owner's name.
* **Intentional pickup.** Hold **Shift** before opening the menu or clicking to bypass this plugin's priority change. Other menu plugins may still affect the order. Shift leaves labels and reporting active. Release Shift to restore protection.

## Settings

Open **RuneLite → Configuration → Better Iron Party**. All eight switches are on by default.

| Option | When enabled | When to turn it off |
| --- | --- | --- |
| **Protect party drops** | Lowers Take priority for another party iron's tracked drops. | Keep owner labels while leaving tracked Take entries in their usual order. |
| **Protect other items as iron** | Applies the additional ownership check to untracked ground items on iron accounts while in a party. | Limit protection to shared iron drops. Regular accounts ignore this extra check. |
| **Shift override** | Lets you temporarily bypass the priority change. | Keep protection when you use Shift for another menu action. |
| **Mark drop tiles** | Draws an outline around tiles containing visible tracked items. | Keep the item labels without a ground outline. |
| **Ground labels** | Shows item names above the tile and identifies other owners. | Use the right-click menu to read ownership in crowded rooms. |
| **Right-click names** | Appends the owner's name to a teammate's Take entry. | Keep your usual menu text while retaining protection and ground labels. |
| **Share pickups** | Sends your matching pickup reports to RuneLite Party as a regular account. | Stop sending your own pickup reports. You can still receive teammates' reports. |
| **Pickup history** | Adds recognized reports to your sidebar, including your own eligible pickups. | Stop adding rows locally while retaining the other features. Existing rows can be cleared manually. |

### Example setups

* **Regular account helping at CoX.** Leave **Protect party drops** and **Right-click names** on. Keep **Shift override** on for deliberate pickups. Disable **Mark drop tiles** if your floor already has many markers.
* **Iron sharing a crowded room.** Keep both protection options on. Disable **Shift override** if you frequently hold Shift while walking. Check that your own supply shows only its item name before taking it.
* **Labels only.** Turn off both protection options and **Share pickups**. Keep **Ground labels** and **Right-click names**. Drop messages still travel through the party while the plugin is active on an iron account.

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
| Drop or removal | World, tile coordinates and plane, item ID, removal flag, and a temporary identifier for a new drop. | An iron manually drops an item that the client matches, or the tracked item leaves the tile. |
| Pickup | Owner's party member ID and the drop identifier. | A regular account confirms a matching Take with sharing enabled. |

RuneLite Party supplies the sender identity and display name. Each client resolves item names locally. The plugin compares inventory quantities locally. Party messages do not include the contents of the inventory. The plugin uses RuneLite Party for delivery and keeps the history in memory.

**Share pickups** controls pickup reports. Iron drop announcements are a separate part of the plugin. To stop sharing drops, disable Better Iron Party or leave the RuneLite party. Turning off labels only changes your display.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| My teammate sees no name | Join the same world and RuneLite party, enable the plugin on both clients, then try a fresh inventory drop. Wait until the game makes it visible. |
| A tile has a name but Take still comes first | Release Shift and check **Protect party drops**. Inspect the normal ground menu for Take and Walk here. Temporarily check for other menu swaps. |
| My own item has no owner suffix | This is the expected owner view. Ask another participant to check their label. |
| An iron sees a protected item without a name | The game's ownership flag can trigger extra iron protection even without a party drop message. |
| A pickup is absent from the sidebar | Confirm the picker was a regular account with sharing on. Check that the viewer had **Pickup history** on before the drop. Try one item on an empty tile without another menu action. |
| A mark disappears | Tracked locations expire after 300 game ticks or earlier on removal or a session change. The game controls how long the item itself stays on the floor. |

## Build and test

Use Gradle 8 and a JDK supporting Java 11. From the repository root run `gradle clean test jar`. The JAR is written to `build/libs/`. See [LICENSE](LICENSE) for distribution terms.
