package ironparty;

import net.runelite.client.party.messages.PartyMemberMessage;

// A requester never supplies the identity or position of a drop.
public final class IronPartySync extends PartyMemberMessage
{
	int world;
}
