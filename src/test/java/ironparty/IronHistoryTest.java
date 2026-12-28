package ironparty;

import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class IronHistoryTest
{
	@Test
	public void groupsKeepEveryPickupEvenAtTheSameTime()
	{
		IronHistory.Pickup latest = new IronHistory.Pickup(2, "Player", "Raw monkfish");
		IronHistory.Pickup earlier = new IronHistory.Pickup(2, "Player", "Raw monkfish");
		IronHistory.Pickup other = new IronHistory.Pickup(3, "Other", "Raw monkfish");
		IronHistory.Pickup dose = new IronHistory.Pickup(2, "Player", "Brew(4)");
		var groups = IronHistory.group(List.of(latest, other, earlier, dose));
		assertEquals(2, groups.size());
		assertEquals(2, groups.get(2L).size());
		assertEquals(List.of(latest, earlier), groups.get(2L).get("Raw monkfish"));
		assertEquals(List.of(other), groups.get(3L).get("Raw monkfish"));
	}
}
