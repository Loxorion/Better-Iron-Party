# Better Iron Party

Enable RuneLite Party and Better Iron Party on both accounts, join the same party and world, then drop a supply manually from the iron inventory. The owner sees the item name. Others see the owner's name and can hold Shift to use the usual Take priority. Right-click remains available.

The sidebar shows the last 60 reports observed in this party, grouped by player and item. Each pickup retains its own timestamp. Protected Take entries appear immediately below Walk here when available.

Normal accounts share a report after manual Take, inventory increase and matching ground removal. The picker and observers resolve the item using a drop they saw in the same world. Missing messages, identical items on one tile or clients without the plugin can cause gaps. The reports are client observations, not server-verified. Reclaiming your own drop produces no report.

Party messages include world, tile coordinates, item ID and a random drop identifier. Pickup messages identify the drop and its owner. The plugin resolves names from party membership. The session history stays in memory until cleared or the session ends.

Build with Java 11+ and Gradle 8 using gradle test jar.
