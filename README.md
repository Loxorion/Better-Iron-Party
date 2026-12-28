# Better Iron Party

Better Iron Party helps a RuneLite party keep track of supplies dropped by Ironman and Group Ironman players. It labels the owner's items, lowers the priority of **Take** for other players and shows reported pickups in the sidebar.

## Start with a party

1. Have the iron and each teammate who wants to participate enable **Party** and **Better Iron Party** in RuneLite. Join the same RuneLite party and game world before dropping items.
2. On the iron account, use **Drop** on an inventory item. The plugin looks for a matching item on the player's tile. This works for manually dropped items beyond food and potions.
3. Check the label and menu. The owner sees the item name alone. Other participants see a label such as `Raw monkfish - Iron: Alex` and the owner's name in the right-click menu.
4. To take a protected item intentionally, right-click and choose **Take**, or hold **Shift** with **Shift override** enabled. The game still determines whether you can pick it up.

For example, if an iron drops a raw monkfish and a teammate walks over it, **Walk here** takes priority over the protected **Take** entry when both are available. If the iron picks up their own fish, the history stays unchanged.

## Settings

All eight options start enabled. You can change them independently in **Better Iron Party**.

| Setting | What it controls |
| --- | --- |
| Protect party drops | Places **Take** below **Walk here** for tracked drops from another iron in the party. |
| Protect other items as iron | On an iron account, also lowers **Take** for ground items the client identifies as belonging to others or the group. Your own tracked drops keep their usual priority. |
| Shift override | Restores normal menu priority while you hold Shift. Turn this off to keep protection active while holding Shift. |
| Mark drop tiles | Outlines the tile under a tracked drop. |
| Ground labels | Shows the item name above the tile, with the owner's name for teammates. |
| Right-click names | Adds the iron's name to the ground item menu for teammates. |
| Share pickups | Sends reports of your own matching pickups as a regular account to the party. |
| Pickup history | Displays received and locally observed reports in your sidebar. |

## Read the pickup history

Open the **Better Iron Party** icon in the RuneLite sidebar. The panel groups the last **60 reports** by player and item. Each timestamp is the local time when that client recorded the event. For example, **Raw monkfish ×3** means three recorded pickups. A single pickup of a stack counts as one event.

Use **Clear history** to clear your own panel. Changing parties, hopping worlds, returning to the login screen or disabling the plugin clears the session history. The Hub version keeps the history in memory and collects no screenshots or inventory images.

## How a report is matched

A regular account with **Share pickups** enabled must choose **Take** on a tracked drop. The plugin checks for a matching inventory increase and removal of the item from the ground. Party members use the original drop message to identify the item and its owner.

Reports can be missing if someone joined after the drop, uses a different world, disabled sharing or lacks the plugin. The tracker skips ambiguous pickups when multiple owners or identical ground items share the same tile. Treat the history as a record of events observed by participating clients. The server does not verify the attribution.

## Party data and privacy

Drop messages include the world, tile coordinates, item ID, a temporary drop ID and whether the item disappeared. Pickup reports reference the owner and drop ID. Names come from RuneLite party membership.

Turning off **Pickup history** hides new reports locally. Turn off **Share pickups** to stop reporting your own pickups. Iron accounts still share matching drops while the plugin is active in a party, even with the visual indicators disabled.

## Build from source

Run `gradle test jar` with Gradle 8 and Java 11 or newer. Find the JAR in `build/libs/`.
