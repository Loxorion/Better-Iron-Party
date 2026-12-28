package ironparty;

import net.runelite.client.party.messages.PartyMemberMessage;

// Each client correlates the report with a previously observed drop.
public final class IronPartyPickup extends PartyMemberMessage
{
	long owner;
	long dropId;

	public IronPartyPickup()
	{
	}

	IronPartyPickup(long owner, long dropId)
	{
		this.owner = owner;
		this.dropId = dropId;
	}
}
