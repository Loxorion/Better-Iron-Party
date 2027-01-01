package ironparty;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;
import net.runelite.api.Client;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.TileItem;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

// Death drops do not have a manual Drop click. Match the local iron's lost supplies
// to fresh ground events on the death tile. Only confirmed drops leave this client.
final class CoxDeathSupplies
{
	private static final int DEATH_WINDOW = 6;
	private final Map<Integer, Integer> carried = new HashMap<>();
	private final Map<TileItem, WorldPoint> spawned = new IdentityHashMap<>();
	private WorldPoint deathTile;
	private int deadline;

	static boolean isPotion(int id)
	{
		return (id >= ItemID.RAIDS_VIAL_ELDER_WEAK_1 && id <= ItemID.RAIDS_VIAL_OVERLOAD_STRONG_4)
			|| (id >= ItemID.RAIDS_VIAL_ANTIPOISON_WEAK_1 && id <= ItemID.RAIDS_VIAL_ANTIPOISON_STRONG_4);
	}

	static boolean isSupply(int id)
	{
		return isPotion(id)
			|| (id >= ItemID.RAIDS_FISH0_COOKED && id <= ItemID.RAIDS_FISH6_COOKED && (id & 1) == 0)
			|| (id >= ItemID.RAIDS_BAT0_COOKED && id <= ItemID.RAIDS_BAT6_COOKED && (id & 1) == 1);
	}

	void reset()
	{
		carried.clear();
		spawned.clear();
		deathTile = null;
	}

	void death(Client client, WorldPoint point)
	{
		if (deathTile != null || client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 1) return;
		if (carried.isEmpty()) snapshot(client.getItemContainer(InventoryID.INVENTORY));
		if (carried.isEmpty()) return;
		deathTile = point;
		deadline = client.getTickCount() + DEATH_WINDOW;
		spawned.values().removeIf(tile -> !point.equals(tile));
	}

	void spawn(Client client, WorldPoint point, TileItem item)
	{
		// Ground packets may arrive before ActorDeath within the same game tick.
		if (item.getOwnership() == TileItem.OWNERSHIP_OTHER || !carried.containsKey(item.getId())) return;
		if (deathTile != null && !deathTile.equals(point)) return;
		if (client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 1) return;
		spawned.put(item, point);
	}

	void remove(TileItem item)
	{
		spawned.remove(item);
	}

	void tick(Client client, int tick, BiConsumer<TileItem, WorldPoint> track)
	{
		if (client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 1)
		{
			reset();
			return;
		}
		ItemContainer bag = client.getItemContainer(InventoryID.INVENTORY);
		if (deathTile == null || tick > deadline)
		{
			reset();
			snapshot(bag);
			return;
		}
		if (bag == null) return;
		Iterator<TileItem> it = spawned.keySet().iterator();
		while (it.hasNext())
		{
			TileItem item = it.next();
			int id = item.getId();
			int before = carried.get(id);
			if (item.getOwnership() == TileItem.OWNERSHIP_OTHER)
			{
				it.remove();
				continue;
			}
			if (bag.count(id) >= before) continue;
			it.remove();
			carried.put(id, before - 1);
			track.accept(item, deathTile);
		}
	}

	private void snapshot(ItemContainer bag)
	{
		if (bag == null) return;
		for (Item item : bag.getItems())
		{
			if (item != null && isSupply(item.getId())) carried.merge(item.getId(), item.getQuantity(), Integer::sum);
		}
	}
}
