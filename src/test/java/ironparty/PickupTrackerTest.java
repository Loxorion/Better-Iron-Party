package ironparty;

import net.runelite.api.coords.WorldPoint;
import org.junit.Test;
import static org.junit.Assert.*;

public class PickupTrackerTest
{
	private final WorldPoint tile = new WorldPoint(1005, 2007, 0);
	private final PickupTracker tracker = new PickupTracker();

	@Test
	public void inventoryAndRemovalCanArriveInEitherOrder()
	{
		for (boolean inventoryFirst : new boolean[]{false, true})
		{
			tracker.begin(tile, 385, 8L, 53L, 1, 10);
			if (inventoryFirst) tracker.inventory(2, 12);
			tracker.removed(tile, 385, 12);
			if (!inventoryFirst) tracker.inventory(2, 12);
			IronPartyPickup report = tracker.confirm(13, tile);
			assertEquals(8L, report.owner);
			assertEquals(53L, report.dropId);
			assertNull(tracker.confirm(13, tile));
		}
	}

	@Test
	public void disappearanceAloneAndUnrelatedInventoryGainsDoNotCount()
	{
		tracker.begin(tile, 385, 8L, 53L, 1, 10);
		tracker.removed(tile, 385, 12);
		assertNull(tracker.confirm(13, tile));
		tracker.inventory(2, 15);
		assertNull(tracker.confirm(15, tile));
		tracker.begin(tile, 385, 8L, 53L, 1, 20);
		tracker.removed(tile.dx(1), 385, 21);
		tracker.inventory(2, 21);
		assertNull(tracker.confirm(21, tile));
		tracker.removed(tile, 385, 21);
		assertNull(tracker.confirm(21, tile.dx(1)));
		tracker.cancel();
		assertNull(tracker.confirm(21, tile));
	}

	@Test
	public void replayDoesNotDuplicateLongLivedPickup()
	{
		tracker.observe(2L, 11L, tile, 385, 0, 800);
		assertEquals(385, tracker.report(2L, 11L, 400));
		tracker.observe(2L, 11L, tile, 385, 401, 399);
		assertEquals(-1, tracker.report(2L, 11L, 402));
	}

	@Test
	public void partialPickupDoesNotExpireOtherOwnersOrTheRemainingStack()
	{
		tracker.observe(2L, 11L, tile, 385, 1);
		tracker.observe(3L, 12L, tile, 385, 1);
		tracker.removed(tile, 385, 5);
		tracker.retire(2L, 11L, 5);
		assertEquals(-1, tracker.report(2L, 11L, 50000));
		assertEquals(385, tracker.report(3L, 12L, 50000));
	}

	@Test
	public void reportsExpireAndCannotCrossSessions()
	{
		long token = tracker.issue(tile, 385, 1);
		tracker.removed(tile, 385, 10);
		tracker.retire(0, token, 10);
		assertEquals(-1, tracker.report(token, 17));
		long fresh = tracker.issue(tile, 385, 20);
		tracker.reset();
		assertEquals(-1, tracker.report(fresh, 21));
	}
}
