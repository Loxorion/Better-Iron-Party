package ironparty;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.runelite.api.coords.WorldPoint;

// One manual Take at a time. The inventory and ground updates may arrive in either order.
final class PickupTracker
{
	private static final class Drop
	{
		final WorldPoint point;
		final int item;
		final long member;
		int expiry;
		boolean reported;

		Drop(long member, WorldPoint point, int item, int expiry)
		{
			this.member = member;
			this.point = point;
			this.item = item;
			this.expiry = expiry;
		}
	}

	private final Map<Long, Drop> issued = new HashMap<>();
	private WorldPoint target;
	private int item;
	private int before;
	private int deadline;
	private long owner;
	private long token;
	private boolean disappeared;
	private boolean gained;

	void reset()
	{
		issued.clear();
		cancel();
	}

	void cancel()
	{
		target = null;
		disappeared = false;
		gained = false;
	}

	long issue(WorldPoint point, int id, int tick)
	{
		long key = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
		observe(0, key, point, id, tick);
		return key;
	}

	void observe(long member, long key, WorldPoint point, int id, int tick)
	{
		observe(member, key, point, id, tick, 0);
	}

	void observe(long member, long key, WorldPoint point, int id, int tick, int lifetime)
	{
		if (key != 0 && (issued.size() < 2048 || issued.containsKey(key)))
		{
			int expiry = lifetime == 0 ? Integer.MAX_VALUE : tick + lifetime;
			Drop existing = issued.putIfAbsent(key, new Drop(member, point, id, expiry));
			if (existing != null && existing.member == member && existing.point.equals(point) && existing.item == id)
			{
				existing.expiry = Math.max(existing.expiry, expiry);
			}
		}
	}

	void begin(WorldPoint point, int id, long member, long key, int count, int tick)
	{
		cancel();
		target = point;
		item = id;
		before = count;
		owner = member;
		token = key;
		deadline = tick + 20;
	}

	void removed(WorldPoint point, int id, int tick)
	{
		if (point.equals(target) && id == item)
		{
			disappeared = true;
			deadline = Math.min(deadline, tick + 1);
		}
	}

	// Allow a teammate's confirmation to arrive just after the owner's removal.
	void retire(long member, long key, int tick)
	{
		Drop drop = issued.get(key);
		if (drop != null && drop.member == member)
		{
			drop.expiry = Math.min(drop.expiry, tick + 6);
		}
	}

	void forget(long member)
	{
		issued.values().removeIf(d -> d.member == member);
	}

	int pendingItem()
	{
		return target == null ? -1 : item;
	}

	void inventory(int count, int tick)
	{
		if (target != null && count > before)
		{
			gained = true;
			deadline = Math.min(deadline, tick + 1);
		}
	}

	IronPartyPickup confirm(int tick, WorldPoint player)
	{
		issued.values().removeIf(d -> d.expiry < tick);
		if (target == null) return null;
		if (tick > deadline)
		{
			cancel();
			return null;
		}
		if (!gained || !disappeared || !target.equals(player)) return null;
		cancel();
		return new IronPartyPickup(owner, token);
	}

	int report(long key, int tick)
	{
		return report(0, key, tick);
	}

	int report(long member, long key, int tick)
	{
		Drop d = issued.get(key);
		if (d == null || d.reported || d.member != member || d.expiry < tick) return -1;
		d.reported = true;
		return d.item;
	}
}
