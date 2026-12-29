package ironparty;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("betterironparty")
public interface IronPartyConfig extends Config
{
	String CREDIT = "Develope by LoxorionIron.";

	@ConfigItem(keyName = "takePriority", name = "Change Take priority", description = "Turn off to leave Take in its normal position for every account, including irons", position = -1)
	default boolean takePriority() { return true; }

	@ConfigItem(keyName = "protect", name = "Protect party drops", description = "Move Take below Walk here for another iron's drops", position = 0)
	default boolean protect() { return true; }

	@ConfigItem(keyName = "iron", name = "Protect other items as iron", description = "Also deprioritize other players' ground items on iron accounts", position = 1)
	default boolean iron() { return true; }

	@ConfigItem(keyName = "shift", name = "Shift override", description = "Hold Shift to restore the usual Take priority", position = 2)
	default boolean shift() { return true; }

	@ConfigItem(keyName = "tiles", name = "Mark drop tiles", description = "Outline tiles containing iron drops", position = 3)
	default boolean tiles() { return true; }

	@ConfigItem(keyName = "labels", name = "Ground labels", description = "Show the item and its owner above the tile", position = 4)
	default boolean labels() { return true; }

	@ConfigItem(keyName = "menu", name = "Right-click names", description = "Add the iron's name to the ground menu", position = 5)
	default boolean menu() { return true; }

	@ConfigItem(keyName = "report", name = "Share pickups", description = "Share your confirmed pickups with all RuneLite party members", position = 6)
	default boolean report() { return true; }

	@ConfigItem(keyName = "history", name = "Pickup history", description = "Show pickups by everyone in this RuneLite party", position = 7)
	default boolean history() { return true; }

	@ConfigItem(keyName = "shareDrops", name = "Share iron drops", description = "Announce your matching iron drops and removals to the party", position = 8)
	default boolean shareDrops() { return true; }

	@ConfigItem(keyName = "syncDrops", name = "Sync existing drops", description = "Request and resend active iron drops when a client joins or loads a room", position = 9)
	default boolean syncDrops() { return true; }

	@ConfigSection(name = CREDIT, description = "Better Iron Party", position = 100, closedByDefault = true)
	String credit = "credit";
}
