package ironparty;

import net.runelite.client.party.messages.PartyMemberMessage;

// Identity comes from the Party envelope, never from a supplied player name.
public final class IronPartyDrop extends PartyMemberMessage
{
	long dropId;
	// Updated clients keep the record until removal. The timer is for older clients.
	boolean untilRemoved;
	boolean deathPotion;
	int remainingTicks;
	boolean replay;
	int world;
	int x;
	int y;
	int plane;
	int itemId;
	boolean removed;

	public IronPartyDrop()
	{
	}

	IronPartyDrop(int world, int x, int y, int plane, int itemId, boolean removed)
	{
		this.world = world;
		this.x = x;
		this.y = y;
		this.plane = plane;
		this.itemId = itemId;
		this.removed = removed;
	}
}
