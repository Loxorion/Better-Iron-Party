package ironparty;

import net.runelite.api.*;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.*;
import net.runelite.api.vars.AccountType;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.party.*;
import net.runelite.client.party.events.UserPart;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class IronPartyPluginTest
{
	@Mock IronPartyConfig config;
	@Mock IronHistory history;
	@Mock Client client;
	@Mock ClientThread thread;
	@Mock PartyService party;
	@Mock WSClient ws;
	@Mock OverlayManager overlays;
	@Mock WorldView view;
	@Mock Player player;
	@Mock Tile tile;
	@Mock TileItem item;
	@Mock MenuEntry take;
	@Mock PartyMember local;
	@InjectMocks IronPartyPlugin plugin;

	@Before
	public void setup()
	{
		doAnswer(call -> {
			((Runnable) call.getArgument(0)).run();
			return null;
		}).when(thread).invokeLater(any(Runnable.class));
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		when(client.getWorld()).thenReturn(490);
		when(client.getTopLevelWorldView()).thenReturn(view);
		when(client.getLocalPlayer()).thenReturn(player);
		when(client.getAccountType()).thenReturn(AccountType.IRONMAN);
		when(party.isInParty()).thenReturn(true);
		when(party.getLocalMember()).thenReturn(local);
		when(local.getMemberId()).thenReturn(1L);
		when(local.getDisplayName()).thenReturn("Alex");
		when(party.getPartyId()).thenReturn(10L);
		when(view.getBaseX()).thenReturn(1000);
		when(view.getBaseY()).thenReturn(2000);
		when(take.getType()).thenReturn(MenuAction.GROUND_ITEM_THIRD_OPTION);
		when(take.getOption()).thenReturn("Take");
		when(take.getIdentifier()).thenReturn(385);
		when(take.getTarget()).thenReturn("Shark");
		when(take.getParam0()).thenReturn(5);
		when(take.getParam1()).thenReturn(7);
		when(item.getId()).thenReturn(385);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_SELF);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1005, 2007, 0));
		when(tile.getWorldLocation()).thenReturn(new WorldPoint(1005, 2007, 0));
		when(config.language()).thenReturn(UiLanguage.ENGLISH);
		when(config.menu()).thenReturn(true);
		when(config.protect()).thenReturn(true);
		when(config.shift()).thenReturn(true);
		when(config.iron()).thenReturn(true);
		when(config.takePriority()).thenReturn(true);
		when(config.shareDrops()).thenReturn(true);
		when(config.syncDrops()).thenReturn(true);
		plugin.startUp();
		plugin.onGameTick(new GameTick());
	}

	private void drop()
	{
		clickDrop(0, item.getId());
		plugin.onItemSpawned(new ItemSpawned(tile, item));
	}

	private void clickDrop(int slot, int id)
	{
		MenuOptionClicked click = mock(MenuOptionClicked.class);
		when(click.getMenuOption()).thenReturn("Drop");
		when(click.getWidgetId()).thenReturn(InterfaceID.Inventory.ITEMS);
		when(click.getParam0()).thenReturn(slot);
		when(click.getItemId()).thenReturn(id);
		plugin.onMenuOptionClicked(click);
	}

	private void selectItem(int id, String name)
	{
		ItemComposition definition = mock(ItemComposition.class);
		when(definition.getName()).thenReturn(name);
		when(client.getItemDefinition(id)).thenReturn(definition);
		when(item.getId()).thenReturn(id);
		when(take.getIdentifier()).thenReturn(id);
		when(take.getTarget()).thenReturn(name);
	}

	private void receive(long id, String name)
	{
		PartyMember member = mock(PartyMember.class);
		when(member.getDisplayName()).thenReturn(name);
		when(party.getMemberById(id)).thenReturn(member);
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, 385, false);
		msg.dropId = 12345L;
		msg.setMemberId(id);
		plugin.onIronPartyDrop(msg);
	}

	private void menu()
	{
		MenuOpened menu = new MenuOpened();
		menu.setMenuEntries(new MenuEntry[]{take});
		plugin.onMenuOpened(menu);
	}

	@Test
	public void sendsOnlyAfterOwnSpawnAndReportsRemoval()
	{
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		verify(party, never()).send(any());
		drop();
		verify(party).send(argThat((IronPartyDrop d) -> d.itemId == 385 && d.x == 1005 && d.y == 2007 && !d.removed));
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		verify(party).send(argThat((IronPartyDrop d) -> d.removed));
	}

	@Test
	public void runningAnglerfishDropKeepsTheIntermediateTileInBothLabels()
	{
		selectItem(ItemID.ANGLERFISH, "Anglerfish");
		WorldPoint middle = tile.getWorldLocation();
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1005, 2005, 0));
		clickDrop(4, ItemID.ANGLERFISH);
		when(player.getWorldLocation()).thenReturn(middle);
		when(client.getTickCount()).thenReturn(1);
		plugin.onGameTick(new GameTick());
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1005, 2009, 0));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		menu();
		verify(take).setTarget(contains("[Iron: Alex]"));
		assertEquals("Anglerfish - Iron: Alex", plugin.groundLabel(middle, ItemID.ANGLERFISH));
	}

	@Test
	public void spawnBeforeMovementUpdateWaitsForExactTileAndInventoryLoss()
	{
		selectItem(ItemID.ANGLERFISH, "Anglerfish");
		ItemContainer bag = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.INVENTORY)).thenReturn(bag);
		when(bag.getItem(4)).thenReturn(new Item(ItemID.ANGLERFISH, 1));
		when(bag.count(ItemID.ANGLERFISH)).thenReturn(1);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_NONE);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1005, 2005, 0));
		clickDrop(4, ItemID.ANGLERFISH);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		when(bag.getItem(4)).thenReturn(null);
		when(bag.count(ItemID.ANGLERFISH)).thenReturn(0);
		WorldPoint destination = tile.getWorldLocation();
		when(player.getWorldLocation()).thenReturn(destination);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take).setTarget(contains("[Iron: Alex]"));
		assertEquals("Anglerfish - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.ANGLERFISH));
	}

	@Test
	public void nearbyFishOutsideTheRouteIsNotClaimed()
	{
		selectItem(ItemID.ANGLERFISH, "Anglerfish");
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1004, 2007, 0));
		drop();
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1004, 2009, 0));
		plugin.onGameTick(new GameTick());
		when(client.getTickCount()).thenReturn(4);
		plugin.onGameTick(new GameTick());
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), ItemID.ANGLERFISH));
		verify(party, never()).send(isA(IronPartyDrop.class));
	}

	@Test
	public void normalAndUnrelatedItemsAreIgnored()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		drop();
		when(client.getAccountType()).thenReturn(AccountType.GROUP_IRONMAN);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_OTHER);
		drop();
		verify(party, never()).send(any());
	}

	@Test
	public void prioritySwitchLeavesTakeUntouchedEvenForIrons()
	{
		receive(2, "Ali");
		when(config.takePriority()).thenReturn(false);
		plugin.onPostMenuSort(new PostMenuSort());
		verify(client, never()).getMenu();
		menu();
		verify(take).setTarget(contains("Ali"));
		when(config.menu()).thenReturn(false);
		clearInvocations(take);
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void loadingKeepsSharedMarksButHoppingDiscardsThem()
	{
		receive(2, "Ali");
		GameStateChanged change = new GameStateChanged();
		change.setGameState(GameState.LOADING);
		plugin.onGameStateChanged(change);
		change.setGameState(GameState.LOGGED_IN);
		plugin.onGameStateChanged(change);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take).setTarget(contains("Ali"));
		clearInvocations(take);
		change.setGameState(GameState.HOPPING);
		plugin.onGameStateChanged(change);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void lateMemberGetsOriginalTokenEvenAfterTheDespawnEstimate()
	{
		when(client.getTickCount()).thenReturn(3);
		plugin.onGameTick(new GameTick());
		verify(party).send(isA(IronPartySync.class));
		clearInvocations(party);
		when(item.getDespawnTime()).thenReturn(900);
		drop();
		when(client.getTickCount()).thenReturn(50000);
		plugin.onGameTick(new GameTick());
		PartyMember late = mock(PartyMember.class);
		when(party.getMemberById(3L)).thenReturn(late);
		IronPartySync request = new IronPartySync();
		request.setMemberId(3L);
		request.world = 490;
		plugin.onIronPartySync(request);
		plugin.onIronPartySync(request);
		org.mockito.ArgumentCaptor<IronPartyDrop> sent = org.mockito.ArgumentCaptor.forClass(IronPartyDrop.class);
		verify(party, times(2)).send(sent.capture());
		IronPartyDrop first = sent.getAllValues().get(0);
		IronPartyDrop replay = sent.getValue();
		org.junit.Assert.assertTrue(first.untilRemoved);
		org.junit.Assert.assertEquals(first.dropId, replay.dropId);
		org.junit.Assert.assertTrue(replay.untilRemoved && replay.replay);
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		verify(party).send(argThat((IronPartyDrop msg) -> msg.removed));
	}

	@Test
	public void legacyTimerCannotEraseAnItemThatRemainsOnTheTile()
	{
		when(party.getMemberById(2L)).thenReturn(mock(PartyMember.class));
		when(party.getMemberById(2L).getDisplayName()).thenReturn("Ali");
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, 385, false);
		msg.setMemberId(2L);
		msg.remainingTicks = 750;
		plugin.onIronPartyDrop(msg);
		when(client.getTickCount()).thenReturn(749);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take).setTarget(contains("Ali"));
		clearInvocations(take);
		when(client.getTickCount()).thenReturn(100000);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take).setTarget(contains("Ali"));
		clearInvocations(take);
		msg.removed = true;
		plugin.onIronPartyDrop(msg);
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void ownerKeepsPotThroughUnloadedRoomAndReplaysFromCache()
	{
		int id = ItemID.RAIDS_VIAL_XERICAID_4;
		selectItem(id, "Xeric's aid (4)");
		drop();
		GameStateChanged load = new GameStateChanged();
		load.setGameState(GameState.LOADING);
		plugin.onGameStateChanged(load);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(2000, 3000, 0));
		when(client.getTickCount()).thenReturn(80000);
		plugin.onGameTick(new GameTick());
		assertEquals("Xeric's aid (4) - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), id));
		when(party.getMemberById(2L)).thenReturn(mock(PartyMember.class));
		IronPartySync sync = new IronPartySync();
		sync.world = 490;
		sync.setMemberId(2L);
		plugin.onIronPartySync(sync);
		org.mockito.ArgumentCaptor<IronPartyDrop> sent = org.mockito.ArgumentCaptor.forClass(IronPartyDrop.class);
		verify(party, times(2)).send(sent.capture());
		IronPartyDrop reply = sent.getValue();
		assertEquals(sent.getAllValues().get(0).dropId, reply.dropId);
		assertEquals(id, reply.itemId);
		assertEquals(1005, reply.x);
		assertEquals(2007, reply.y);
		assertEquals(0, reply.plane);
		assertEquals(490, reply.world);
	}

	@Test
	public void remoteMarkSurvivesTimerAndOnlyMatchingRemovalClearsIt()
	{
		PartyMember member = mock(PartyMember.class);
		when(member.getDisplayName()).thenReturn("Ali");
		when(party.getMemberById(2L)).thenReturn(member);
		selectItem(ItemID.ANGLERFISH, "Anglerfish");
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, ItemID.ANGLERFISH, false);
		msg.setMemberId(2L);
		msg.untilRemoved = true;
		msg.remainingTicks = 1;
		msg.dropId = 123L;
		plugin.onIronPartyDrop(msg);
		when(client.getTickCount()).thenReturn(1000000);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take).setTarget(contains("[Iron: Ali]"));
		msg.removed = true;
		msg.dropId = 122L;
		plugin.onIronPartyDrop(msg);
		assertEquals("Anglerfish - Iron: Ali", plugin.groundLabel(tile.getWorldLocation(), msg.itemId));
		msg.dropId = 123L;
		plugin.onIronPartyDrop(msg);
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), msg.itemId));
		msg.removed = false;
		msg.replay = true;
		plugin.onIronPartyDrop(msg);
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), msg.itemId));
		msg.replay = false;
		msg.dropId = 124L;
		plugin.onIronPartyDrop(msg);
		assertEquals("Anglerfish - Iron: Ali", plugin.groundLabel(tile.getWorldLocation(), msg.itemId));
	}

	@Test
	public void missingItemAfterReloadIsRetiredOnlyAfterOwnerReturns()
	{
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		selectItem(ItemID.SHARK, "Shark");
		drop();
		GameStateChanged load = new GameStateChanged();
		load.setGameState(GameState.LOADING);
		plugin.onGameStateChanged(load);
		when(client.getTickCount()).thenReturn(100);
		plugin.onGameTick(new GameTick());
		when(client.getTickCount()).thenReturn(102);
		plugin.onGameTick(new GameTick());
		assertEquals("Shark - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		when(client.getTickCount()).thenReturn(103);
		plugin.onGameTick(new GameTick());
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		verify(party).send(argThat(message -> message instanceof IronPartyDrop
			&& ((IronPartyDrop) message).removed && ((IronPartyDrop) message).dropId > 0));
	}

	@Test
	public void replayIsOptionalAndDoesNotDisableNewDrops()
	{
		when(config.syncDrops()).thenReturn(false);
		PartyMember owner = mock(PartyMember.class);
		when(owner.getDisplayName()).thenReturn("Ali");
		when(party.getMemberById(2L)).thenReturn(owner);
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, 385, false);
		msg.setMemberId(2L);
		msg.replay = true;
		plugin.onIronPartyDrop(msg);
		menu();
		verify(take, never()).setTarget(anyString());
		msg.replay = false;
		plugin.onIronPartyDrop(msg);
		menu();
		verify(take).setTarget(contains("Ali"));
	}

	@Test
	public void sameWorldLoadingRequestsSyncOnlyAfterSceneSettles()
	{
		GameStateChanged loading = new GameStateChanged();
		loading.setGameState(GameState.LOADING);
		plugin.onGameStateChanged(loading);
		when(client.getTickCount()).thenReturn(50);
		plugin.onGameTick(new GameTick());
		when(client.getTickCount()).thenReturn(52);
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(any());
		when(client.getTickCount()).thenReturn(53);
		plugin.onGameTick(new GameTick());
		plugin.onGameTick(new GameTick());
		verify(party).send(argThat((IronPartySync sync) -> sync.world == 490));
	}

	@Test
	public void disablingHistoryRemovesOnlyTheSidebar()
	{
		net.runelite.client.events.ConfigChanged changed = new net.runelite.client.events.ConfigChanged();
		changed.setGroup("betterironparty");
		changed.setKey("history");
		when(config.history()).thenReturn(true);
		plugin.onGameTick(new GameTick());
		clearInvocations(history);
		when(config.history()).thenReturn(false);
		plugin.onConfigChanged(changed);
		verify(history).stop();
		when(config.history()).thenReturn(true);
		plugin.onConfigChanged(changed);
		verify(history).start();
	}

	@Test
	public void lateArrivalCanSeeReplayedItemAndRemoval()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		PartyMember owner = mock(PartyMember.class);
		when(owner.getDisplayName()).thenReturn("Iron");
		when(party.getMemberById(2L)).thenReturn(owner);
		IronPartyDrop replay = new IronPartyDrop(490, 1005, 2007, 0, 385, false);
		replay.replay = true;
		replay.dropId = 27L;
		replay.remainingTicks = 55;
		replay.setMemberId(2L);
		when(client.getTickCount()).thenReturn(400);
		plugin.onIronPartyDrop(replay);
		menu();
		verify(take).setTarget(contains("Iron: Iron"));
		clearInvocations(take);
		replay.removed = true;
		replay.replay = false;
		plugin.onIronPartyDrop(replay);
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void requestFromDifferentWorldCannotTriggerReplay()
	{
		drop();
		clearInvocations(party);
		when(party.getMemberById(3L)).thenReturn(mock(PartyMember.class));
		IronPartySync request = new IronPartySync();
		request.setMemberId(3L);
		request.world = 491;
		plugin.onIronPartySync(request);
		request.world = 490;
		when(config.syncDrops()).thenReturn(false);
		plugin.onIronPartySync(request);
		verify(party, never()).send(any());
	}

	@Test
	public void afterSceneReloadRemovalUsesTheNewGroundObject()
	{
		when(item.getDespawnTime()).thenReturn(900);
		drop();
		GameStateChanged loading = new GameStateChanged();
		loading.setGameState(GameState.LOADING);
		plugin.onGameStateChanged(loading);
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		TileItem fresh = mock(TileItem.class);
		when(fresh.getId()).thenReturn(385);
		when(fresh.getOwnership()).thenReturn(TileItem.OWNERSHIP_SELF);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(fresh));
		plugin.onGameTick(new GameTick());
		plugin.onItemDespawned(new ItemDespawned(tile, fresh));
		verify(party).send(argThat((IronPartyDrop msg) -> msg.removed));
	}

	@Test
	public void disablingDropSharingKeepsTheDropPrivate()
	{
		when(config.shareDrops()).thenReturn(false);
		drop();
		verify(party, never()).send(any());
	}

	@Test
	public void mainSeesIronNamesAndDepartures()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		receive(2, "Ali");
		receive(3, "Ben");
		menu();
		verify(take).setTarget(contains("[Iron: Ali] [Iron: Ben]"));
		clearInvocations(take);
		plugin.onUserPart(new UserPart(2));
		menu();
		verify(take).setTarget(contains("[Iron: Ben]"));
	}

	@Test
	public void rejectsUnknownMembersAndOtherWorlds()
	{
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, 385, false);
		msg.setMemberId(8);
		plugin.onIronPartyDrop(msg);
		menu();
		receive(2, "Ali");
		msg.world = 492;
		msg.setMemberId(2);
		when(client.getWorld()).thenReturn(491);
		GameStateChanged hop = new GameStateChanged();
		hop.setGameState(GameState.HOPPING);
		plugin.onGameStateChanged(hop);
		plugin.onIronPartyDrop(msg);
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void filtersOtherTilesItemsAndParties()
	{
		receive(2, "Ali");
		when(take.getIdentifier()).thenReturn(386);
		menu();
		when(take.getIdentifier()).thenReturn(385);
		when(take.getParam0()).thenReturn(6);
		menu();
		when(take.getParam0()).thenReturn(5);
		when(party.getPartyId()).thenReturn(11L);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void ownSpadeShowsNameInBothPlacesAndKeepsTakePriority()
	{
		selectItem(ItemID.SPADE, "Spade");
		when(local.getDisplayName()).thenReturn(null);
		when(player.getName()).thenReturn("Alex");
		drop();
		Menu actions = mock(Menu.class);
		when(client.getMenu()).thenReturn(actions);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{take});
		plugin.onPostMenuSort(new PostMenuSort());
		verify(take, never()).setDeprioritized(true);
		menu();
		verify(take).setTarget("<col=84ef91>Spade [Iron: Alex]</col>");
		assertEquals("Spade - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.SPADE));
	}

	@Test
	public void localAndRemoteFoodOwnersAppearTogetherUntilRemoval()
	{
		selectItem(ItemID.SHARK, "Shark");
		when(config.language()).thenReturn(UiLanguage.PORTUGUESE);
		drop();
		receive(2, "Ben");
		menu();
		verify(take).setTarget("Shark <col=ffc56a>[Ironman: Alex] [Ironman: Ben]</col>");
		assertEquals("Shark - Ironman: Alex, Ben", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		assertEquals("Shark - Ironman: Ben", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		plugin.onUserPart(new UserPart(2));
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
	}

	@Test
	public void publicXericsAidRequiresMatchingDropAndInventoryLoss()
	{
		int id = ItemID.RAIDS_VIAL_XERICAID_4;
		selectItem(id, "Xeric's aid (4)");
		when(client.getAccountType()).thenReturn(AccountType.GROUP_IRONMAN);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_NONE);
		ItemContainer bag = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.INVENTORY)).thenReturn(bag);
		when(bag.getItem(6)).thenReturn(new Item(id, 1));
		when(bag.count(id)).thenReturn(1);
		clickDrop(6, -1);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		menu();
		verify(take, never()).setTarget(anyString());
		verify(party, never()).send(any());
		when(bag.getItem(6)).thenReturn(null);
		when(bag.count(id)).thenReturn(0);
		when(client.getTickCount()).thenReturn(1);
		plugin.onGameTick(new GameTick());
		verify(party).send(argThat((IronPartyDrop d) -> d.itemId == id && !d.removed));
		assertEquals("Xeric's aid (4) - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), id));
		when(take.getType()).thenReturn(MenuAction.GROUND_ITEM_FIRST_OPTION);
		when(take.getOption()).thenReturn("<col=ffffff>Take</col>");
		menu();
		verify(take).setTarget(contains("[Iron: Alex]"));
	}

	@Test
	public void publicDropWithoutInventoryLossExpiresAndCannotClaimAnotherItem()
	{
		ItemContainer bag = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.INVENTORY)).thenReturn(bag);
		when(bag.getItem(0)).thenReturn(new Item(ItemID.SHARK, 1));
		when(bag.count(ItemID.SHARK)).thenReturn(1);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_NONE);
		when(config.syncDrops()).thenReturn(false);
		drop();
		when(bag.getItem(0)).thenReturn(null);
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(any());
		when(client.getTickCount()).thenReturn(4);
		when(bag.count(ItemID.SHARK)).thenReturn(0);
		plugin.onGameTick(new GameTick());
		menu();
		verify(take, never()).setTarget(anyString());
		verify(party, never()).send(any());
	}

	@Test
	public void remoteSpadeAppearsOnBothLabelsWithoutDuplicatingTheMenuSuffix()
	{
		selectItem(ItemID.SPADE, "Spade");
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		when(config.takePriority()).thenReturn(false);
		PartyMember member = mock(PartyMember.class);
		when(member.getDisplayName()).thenReturn("<img=2>Ben");
		when(party.getMemberById(2L)).thenReturn(member);
		IronPartyDrop msg = new IronPartyDrop(490, 1005, 2007, 0, ItemID.SPADE, false);
		msg.setMemberId(2L);
		plugin.onIronPartyDrop(msg);
		assertEquals("Spade - Iron: Ben", plugin.groundLabel(tile.getWorldLocation(), ItemID.SPADE));
		String target = "Spade <col=ffc56a>[Iron: Ben]</col>";
		menu();
		when(take.getTarget()).thenReturn(target);
		menu();
		verify(take).setTarget(target);
		verify(take, times(1)).setTarget(anyString());
	}

	@Test
	public void visiblePotionSurvivesOldDespawnEstimateAndLongWaitUntilFinalPickup()
	{
		int id = ItemID.RAIDS_VIAL_XERICAID_4;
		selectItem(id, "Xeric's aid (4)");
		when(item.getDespawnTime()).thenReturn(50);
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		drop();
		for (int tick : new int[]{50, 301, 10001, 2000000})
		{
			when(client.getTickCount()).thenReturn(tick);
			plugin.onGameTick(new GameTick());
			assertEquals("Xeric's aid (4) - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), id));
		}
		menu();
		verify(take).setTarget("<col=84ef91>Xeric's aid (4) [Iron: Alex]</col>");
		verify(take).setOption("<col=84ef91>Take</col>");
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), id));
	}

	@Test
	public void outOfRangeDespawnKeepsTheOriginalTile()
	{
		selectItem(ItemID.SHARK, "Shark");
		drop();
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1090, 2090, 0));
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		when(client.getTickCount()).thenReturn(250000);
		plugin.onGameTick(new GameTick());
		assertEquals("Shark - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		verify(party, times(1)).send(isA(IronPartyDrop.class));
	}

	@Test
	public void repeatedDropsStayMarkedUntilLastCopyIsGone()
	{
		selectItem(ItemID.SHARK, "Shark");
		TileItem second = mock(TileItem.class);
		when(second.getId()).thenReturn(ItemID.SHARK);
		when(second.getOwnership()).thenReturn(TileItem.OWNERSHIP_GROUP);
		clickDrop(2, ItemID.SHARK);
		clickDrop(3, ItemID.SHARK);
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1006, 2007, 0));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onItemSpawned(new ItemSpawned(tile, second));
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		assertEquals("Shark - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
		plugin.onItemDespawned(new ItemDespawned(tile, second));
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), ItemID.SHARK));
	}

	@Test
	public void increasedStackMatchesDropButExamineIsUntouched()
	{
		selectItem(ItemID.COINS, "Coins");
		clickDrop(0, ItemID.COINS);
		plugin.onItemQuantityChanged(new ItemQuantityChanged(item, tile, 12, 20));
		assertEquals("Coins - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), ItemID.COINS));
		when(take.getType()).thenReturn(MenuAction.EXAMINE_ITEM_GROUND);
		when(take.getOption()).thenReturn("Examine");
		menu();
		verify(take, never()).setTarget(anyString());
	}

	@Test
	public void mainKeepsUntrackedGroundItemsAtNormalPriority()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_OTHER);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		receive(2, "Ali");
		when(take.getIdentifier()).thenReturn(ItemID.SPADE);
		Menu actions = mock(Menu.class);
		when(client.getMenu()).thenReturn(actions);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{take});
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take, never()).setOption(anyString());
		verify(take, never()).setDeprioritized(true);
		verify(take, never()).setTarget(anyString());
	}

	private ItemContainer enterChambersWithPotion()
	{
		int id = ItemID.RAIDS_VIAL_XERICAID_4;
		selectItem(id, "Xeric's aid (4)");
		when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(1);
		ItemContainer bag = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.INVENTORY)).thenReturn(bag);
		when(bag.getItems()).thenReturn(new Item[]{new Item(id, 1)});
		when(bag.count(id)).thenReturn(1);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_NONE);
		plugin.onGameTick(new GameTick());
		clearInvocations(party);
		return bag;
	}

	@Test
	public void vespulaDeathProtectsXericsAidOnMainWithoutADropClick()
	{
		ItemContainer bag = enterChambersWithPotion();
		int id = item.getId();
		plugin.onActorDeath(new ActorDeath(player));
		when(player.getWorldLocation()).thenReturn(new WorldPoint(1081, 2043, 0));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(isA(IronPartyDrop.class));
		when(bag.count(id)).thenReturn(0);
		when(client.getTickCount()).thenReturn(2);
		plugin.onGameTick(new GameTick());
		org.mockito.ArgumentCaptor<IronPartyDrop> sent = org.mockito.ArgumentCaptor.forClass(IronPartyDrop.class);
		verify(party).send(sent.capture());
		IronPartyDrop msg = sent.getValue();
		assertEquals(id, msg.itemId);
		assertEquals(1005, msg.x);
		assertEquals(2007, msg.y);
		assertEquals(490, msg.world);

		org.junit.Assert.assertTrue(msg.deathPotion);
		verify(attemptTake(), never()).consume();

		// Receive the owner's actual message on a regular teammate's fresh session.
		when(party.getPartyId()).thenReturn(12L);
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		plugin.onGameTick(new GameTick());
		PartyMember iron = mock(PartyMember.class);
		when(party.getMemberById(2L)).thenReturn(iron);
		when(iron.getDisplayName()).thenReturn("Ali");
		msg.setMemberId(2L);
		plugin.onIronPartyDrop(msg);
		Menu actions = mock(Menu.class);
		MenuEntry walk = mock(MenuEntry.class);
		when(walk.getType()).thenReturn(MenuAction.WALK);
		when(client.getMenu()).thenReturn(actions);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{walk, take});
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take).setDeprioritized(true);
		verify(take).setOption("<col=9f9f9f>Take</col>");
		verify(take).setTarget("<col=9f9f9f>Xeric's aid (4) [Iron: Ali]</col>");
		verify(actions).setMenuEntries(argThat(entries -> entries[0] == take && entries[1] == walk));
		// Choosing the gray menu entry is intentional. Shift also restores the usual left click.
		verify(attemptTake(), never()).consume();
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		clearInvocations(actions, take);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(actions, never()).setMenuEntries(any(MenuEntry[].class));
		verify(take, never()).setDeprioritized(true);
		verify(take, never()).setOption(anyString());
		verify(attemptTake(), never()).consume();
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(false);
		when(client.getAccountType()).thenReturn(AccountType.IRONMAN);
		verify(attemptTake()).consume();
		when(client.getAccountType()).thenReturn(AccountType.GROUP_IRONMAN);
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		when(config.takePriority()).thenReturn(false);
		when(config.report()).thenReturn(false);
		verify(attemptTake()).consume();
		when(take.getParam0()).thenReturn(6);
		verify(attemptTake(), never()).consume();
		when(take.getParam0()).thenReturn(5);
		when(take.getOption()).thenReturn("Examine");
		verify(attemptTake(), never()).consume();
		when(take.getOption()).thenReturn("Take");
		when(party.isInParty()).thenReturn(false);
		verify(attemptTake(), never()).consume();
		when(party.isInParty()).thenReturn(true);
		when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(0);
		verify(attemptTake(), never()).consume();
		when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(1);
		clearInvocations(take);
		msg.removed = true;
		plugin.onIronPartyDrop(msg);
		verify(attemptTake(), never()).consume();
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take, never()).setDeprioritized(true);
		verify(take, never()).setOption(anyString());
	}

	private MenuOptionClicked attemptTake()
	{
		MenuOptionClicked click = mock(MenuOptionClicked.class);
		when(click.getMenuEntry()).thenReturn(take);
		plugin.onMenuOptionClicked(click);
		return click;
	}

	@Test
	public void latePartyReplayKeepsDeathProtectionUntilMatchingRemoval()
	{
		ItemContainer bag = enterChambersWithPotion();
		int id = item.getId();
		plugin.onActorDeath(new ActorDeath(player));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		when(bag.count(id)).thenReturn(0);
		plugin.onGameTick(new GameTick());
		when(party.getMemberById(2L)).thenReturn(mock(PartyMember.class));
		IronPartySync request = new IronPartySync();
		request.setMemberId(2L);
		request.world = 490;
		plugin.onIronPartySync(request);
		org.mockito.ArgumentCaptor<IronPartyDrop> sent = org.mockito.ArgumentCaptor.forClass(IronPartyDrop.class);
		verify(party, times(2)).send(sent.capture());
		IronPartyDrop replay = sent.getValue();
		org.junit.Assert.assertTrue(replay.replay && replay.deathPotion);
		when(party.getPartyId()).thenReturn(12L);
		plugin.onGameTick(new GameTick());
		replay.setMemberId(2L);
		plugin.onIronPartyDrop(replay);
		verify(attemptTake()).consume();
		replay.deathPotion = false;
		plugin.onIronPartyDrop(replay);
		verify(attemptTake()).consume();
		replay.removed = true;
		replay.replay = false;
		plugin.onIronPartyDrop(replay);
		verify(attemptTake(), never()).consume();
	}

	private IronPartyDrop deathMessage(long memberId, String name, int id, int x)
	{
		PartyMember owner = mock(PartyMember.class);
		when(owner.getDisplayName()).thenReturn(name);
		when(party.getMemberById(memberId)).thenReturn(owner);
		IronPartyDrop msg = new IronPartyDrop(490, x, 2007, 0, id, false);
		msg.setMemberId(memberId);
		msg.dropId = memberId * 10000 + id;
		msg.deathPotion = true;
		msg.untilRemoved = true;
		plugin.onIronPartyDrop(msg);
		return msg;
	}

	@Test
	public void alexAndBenEachSeeTheirOwnPotionFirstAndTheOthersInGray()
	{
		for (String me : new String[]{"Alex", "Ben"})
		{
			String other = me.equals("Alex") ? "Ben" : "Alex";
			when(local.getDisplayName()).thenReturn(me);
			when(client.getAccountType()).thenReturn(me.equals("Alex") ? AccountType.IRONMAN : AccountType.GROUP_IRONMAN);
			ItemContainer bag = enterChambersWithPotion();
			int id = item.getId();
			plugin.onActorDeath(new ActorDeath(player));
			plugin.onItemSpawned(new ItemSpawned(tile, item));
			when(bag.count(id)).thenReturn(0);
			plugin.onGameTick(new GameTick());
			deathMessage(2L, other, id, 1006);
			MenuEntry theirs = mock(MenuEntry.class);
			when(theirs.getType()).thenReturn(MenuAction.GROUND_ITEM_THIRD_OPTION);
			when(theirs.getOption()).thenReturn("Take");
			when(theirs.getTarget()).thenReturn("Xeric's aid (4)");
			when(theirs.getIdentifier()).thenReturn(id);
			when(theirs.getParam0()).thenReturn(6);
			when(theirs.getParam1()).thenReturn(7);
			MenuEntry walk = mock(MenuEntry.class);
			when(walk.getType()).thenReturn(MenuAction.WALK);
			MenuEntry examine = mock(MenuEntry.class);
			when(examine.getType()).thenReturn(MenuAction.EXAMINE_ITEM_GROUND);
			Menu actions = mock(Menu.class);
			when(client.getMenu()).thenReturn(actions);
			when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{examine, take, walk, theirs});
			plugin.onPostMenuSort(new PostMenuSort());
			verify(actions).setMenuEntries(argThat(entries -> entries[0] == examine && entries[1] == theirs
				&& entries[2] == walk && entries[3] == take));
			MenuOpened opened = new MenuOpened();
			opened.setMenuEntries(new MenuEntry[]{take, theirs});
			plugin.onMenuOpened(opened);
			verify(take).setDeprioritized(false);
			verify(take).setOption("<col=84ef91>Take</col>");
			verify(take).setTarget("<col=84ef91>Xeric's aid (4) [Iron: " + me + "]</col>");
			verify(theirs).setDeprioritized(true);
			verify(theirs).setTarget("<col=9f9f9f>Xeric's aid (4) [Iron: " + other + "]</col>");
			verify(attemptTake(), never()).consume();
			when(take.getParam0()).thenReturn(6);
			verify(attemptTake()).consume();
			when(take.getParam0()).thenReturn(5);
			// An identical supply on the same square is ambiguous. Never give it left-click priority.
			clearInvocations(take, actions);
			deathMessage(2L, other, id, 1005);
			plugin.onPostMenuSort(new PostMenuSort());
			menu();
			verify(take).setDeprioritized(true);
			verify(take).setTarget(contains("[Iron: Alex] [Iron: Ben]"));
			verify(attemptTake()).consume();
			when(party.getPartyId()).thenReturn(me.equals("Alex") ? 99L : 100L);
			plugin.onGameTick(new GameTick());
			clearInvocations(take);
		}
	}

	@Test
	public void twoDeathsTagEachDoseAndTileAndShowBothNamesForIdenticalCopies()
	{
		enterChambersWithPotion();
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		int full = item.getId();
		int partial = ItemID.RAIDS_VIAL_XERICAID_3;
		deathMessage(2L, "Ali", full, 1005);
		deathMessage(3L, "Ben", partial, 1005);
		menu();
		verify(take).setTarget(contains("[Iron: Ali]"));
		verify(take, never()).setTarget(contains("Ben"));
		clearInvocations(take);
		when(take.getIdentifier()).thenReturn(partial);
		when(take.getTarget()).thenReturn("Xeric's aid (3)");
		menu();
		verify(take).setTarget(contains("[Iron: Ben]"));
		verify(take, never()).setTarget(contains("Ali"));
		clearInvocations(take);
		selectItem(full, "Xeric's aid (4)");
		deathMessage(3L, "Ben", full, 1006);
		when(take.getParam0()).thenReturn(6);
		menu();
		verify(take).setTarget(contains("[Iron: Ben]"));
		verify(take, never()).setTarget(contains("Ali"));
		clearInvocations(take);
		when(take.getParam0()).thenReturn(5);
		IronPartyDrop ben = deathMessage(3L, "Ben", full, 1005);
		menu();
		verify(take).setTarget(contains("[Iron: Ali] [Iron: Ben]"));
		verify(attemptTake(), never()).consume();
		ben.removed = true;
		plugin.onIronPartyDrop(ben);
		clearInvocations(take);
		menu();
		verify(take).setTarget(contains("[Iron: Ali]"));
		verify(take, never()).setTarget(contains("Ben"));
	}

	@Test
	public void manualCoXPotionAndNonPotionAnnouncementsDoNotBlockClicks()
	{
		enterChambersWithPotion();
		when(party.getMemberById(2L)).thenReturn(mock(PartyMember.class));
		IronPartyDrop manual = new IronPartyDrop(490, 1005, 2007, 0, item.getId(), false);
		manual.setMemberId(2L);
		manual.dropId = 111L;
		plugin.onIronPartyDrop(manual);
		verify(attemptTake(), never()).consume();
		manual.itemId = ItemID.SHARK;
		manual.deathPotion = true;
		manual.dropId = 112L;
		when(take.getIdentifier()).thenReturn(ItemID.SHARK);
		plugin.onIronPartyDrop(manual);
		verify(attemptTake(), never()).consume();
	}

	@Test
	public void sameTickSpawnBeforeDeathAndIdenticalPotsShareOneMark()
	{
		ItemContainer bag = enterChambersWithPotion();
		int id = item.getId();
		when(bag.getItems()).thenReturn(new Item[]{new Item(id, 1), new Item(id, 1)});
		plugin.onGameTick(new GameTick());
		TileItem second = mock(TileItem.class);
		when(second.getId()).thenReturn(id);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onActorDeath(new ActorDeath(player));
		plugin.onItemSpawned(new ItemSpawned(tile, second));
		when(bag.count(id)).thenReturn(0);
		plugin.onGameTick(new GameTick());
		verify(party, times(1)).send(isA(IronPartyDrop.class));
		clearInvocations(party);
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		assertEquals("Xeric's aid (4) - Iron: Alex", plugin.groundLabel(tile.getWorldLocation(), id));
		verify(party, never()).send(isA(IronPartyDrop.class));
		plugin.onItemDespawned(new ItemDespawned(tile, second));
		verify(party).send(argThat((IronPartyDrop removal) -> removal.removed && removal.dropId > 0));
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), id));
	}

	@Test
	public void deathCannotClaimOtherTilesForeignPotsOrLaterBossLoot()
	{
		ItemContainer bag = enterChambersWithPotion();
		plugin.onActorDeath(new ActorDeath(player));
		when(bag.count(ItemID.RAIDS_VIAL_XERICAID_4)).thenReturn(0);
		when(tile.getWorldLocation()).thenReturn(new WorldPoint(1006, 2007, 0));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		when(tile.getWorldLocation()).thenReturn(new WorldPoint(1005, 2007, 0));
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_OTHER);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		when(client.getTickCount()).thenReturn(10);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_NONE);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(isA(IronPartyDrop.class));
	}

	@Test
	public void potionAlreadyOnTheFloorOrPickedUpBeforeConfirmationIsIgnored()
	{
		ItemContainer bag = enterChambersWithPotion();
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		plugin.onActorDeath(new ActorDeath(player));
		when(bag.count(ItemID.RAIDS_VIAL_XERICAID_4)).thenReturn(0);
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(isA(IronPartyDrop.class));
		TileItem transientPot = mock(TileItem.class);
		int id = item.getId();
		when(transientPot.getId()).thenReturn(id);
		plugin.onItemSpawned(new ItemSpawned(tile, transientPot));
		plugin.onItemDespawned(new ItemDespawned(tile, transientPot));
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(isA(IronPartyDrop.class));
	}

	@Test
	public void mainKeepsPersonalCopyOnSameTileAtNormalPriority()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		receive(2, "Ali");
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		Menu actions = mock(Menu.class);
		when(client.getMenu()).thenReturn(actions);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{take});
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take, never()).setDeprioritized(true);
		verify(take, never()).setOption(anyString());
		verify(take).setTarget(contains("[Iron: Ali]"));
	}

	@Test
	public void anotherPlayersDeathAndDeathOutsideChambersAreIgnored()
	{
		ItemContainer bag = enterChambersWithPotion();
		plugin.onActorDeath(new ActorDeath(mock(Player.class)));
		when(bag.count(ItemID.RAIDS_VIAL_XERICAID_4)).thenReturn(0);
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		when(client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON)).thenReturn(0);
		plugin.onActorDeath(new ActorDeath(player));
		plugin.onItemSpawned(new ItemSpawned(tile, item));
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(isA(IronPartyDrop.class));
	}

	@Test
	public void partyMainCanOverridePriorityOrDisablePartyProtection()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		receive(2, "Ali");
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(false);
		when(config.protect()).thenReturn(false);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(client, never()).getMenu();
		verify(take, never()).setOption(anyString());
		verify(take, never()).setDeprioritized(true);
		verify(take, times(2)).setTarget("Shark <col=ffc56a>[Iron: Ali]</col>");
	}

	@Test
	public void partyIronDimsWholeTakeAndKeepsWalkAheadOfIt()
	{
		receive(2, "Ali");
		Menu actions = mock(Menu.class);
		MenuEntry walk = mock(MenuEntry.class);
		when(walk.getType()).thenReturn(MenuAction.WALK);
		when(client.getMenu()).thenReturn(actions);
		MenuEntry cancel = mock(MenuEntry.class);
		when(cancel.getType()).thenReturn(MenuAction.CANCEL);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{cancel, walk, take});
		when(take.getOption()).thenReturn("<col=ffffff>Take</col>");
		when(take.getTarget()).thenReturn("<col=ff9040>Shark</col> (3)");
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take).setDeprioritized(true);
		verify(take).setOption("<col=9f9f9f>Take</col>");
		verify(take).setTarget("<col=9f9f9f>Shark (3) [Iron: Ali]</col>");
		verify(actions).setMenuEntries(argThat(entries -> entries[0] == cancel && entries[1] == take && entries[2] == walk));
		verify(walk, never()).setOption(anyString());
	}

	@Test
	public void shiftAndDisabledProtectionKeepNormalColorAndPriority()
	{
		receive(2, "Ali");
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(false);
		when(config.protect()).thenReturn(false);
		Menu actions = mock(Menu.class);
		when(client.getMenu()).thenReturn(actions);
		when(actions.getMenuEntries()).thenReturn(new MenuEntry[]{take});
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take, never()).setDeprioritized(true);
		verify(take, never()).setOption(anyString());
		verify(take, times(2)).setTarget("Shark <col=ffc56a>[Iron: Ali]</col>");
	}

	@Test
	public void leavingPartyStopsMenuChangesBeforeNextTickAndHidesHistory()
	{
		when(config.history()).thenReturn(true);
		plugin.onGameTick(new GameTick());
		verify(history).start();
		receive(2, "Ali");
		when(party.isInParty()).thenReturn(false);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		drop();
		plugin.onGameTick(new GameTick());
		verify(history).stop();
		verify(take, never()).setTarget(anyString());
		verify(take, never()).setOption(anyString());
		verify(take, never()).setDeprioritized(true);
		verify(client, never()).getMenu();
		verify(party, never()).send(any());
		assertEquals("", plugin.groundLabel(tile.getWorldLocation(), 385));
	}

	@Test
	public void groupIronSeesDimmedUntrackedPotionButOwnCopyTakesPrecedence()
	{
		selectItem(ItemID.RAIDS_VIAL_XERICAID_4, "Xeric's aid (4)");
		when(client.getAccountType()).thenReturn(AccountType.GROUP_IRONMAN);
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_GROUP);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		menu();
		verify(take).setTarget("<col=9f9f9f>Xeric's aid (4)</col>");
		clearInvocations(take);
		TileItem mine = mock(TileItem.class);
		when(mine.getId()).thenReturn(ItemID.RAIDS_VIAL_XERICAID_4);
		when(mine.getOwnership()).thenReturn(TileItem.OWNERSHIP_SELF);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item, mine));
		menu();
		verify(take, never()).setTarget(anyString());
		verify(take, never()).setOption(anyString());
	}

	@Test
	public void otherPlayersSuppliesAreProtectedForIronOnly()
	{
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		Menu menu = mock(Menu.class);
		when(client.getMenu()).thenReturn(menu);
		when(menu.getMenuEntries()).thenReturn(new MenuEntry[]{take});
		plugin.onPostMenuSort(new PostMenuSort());
		verify(take, never()).setDeprioritized(true);
		when(item.getOwnership()).thenReturn(TileItem.OWNERSHIP_OTHER);
		when(config.menu()).thenReturn(false);
		plugin.onPostMenuSort(new PostMenuSort());
		menu();
		verify(take).setDeprioritized(true);
		verify(take).setTarget("<col=9f9f9f>Shark</col>");
		verify(take).setOption("<col=9f9f9f>Take</col>");
		when(config.iron()).thenReturn(false);
		plugin.onPostMenuSort(new PostMenuSort());
		verify(take, times(1)).setDeprioritized(true);
	}

	@Test
	public void ownerSeesConfirmedPartyReportOnce()
	{
		when(config.history()).thenReturn(true);
		drop();
		org.mockito.ArgumentCaptor<IronPartyDrop> capture = org.mockito.ArgumentCaptor.forClass(IronPartyDrop.class);
		verify(party).send(capture.capture());
		IronPartyPickup msg = new IronPartyPickup(1L, capture.getValue().dropId);
		msg.setMemberId(1);
		plugin.onIronPartyPickup(msg);
		msg.setMemberId(2);
		plugin.onIronPartyPickup(msg);
		verify(history, never()).pickup(anyLong(), anyString(), anyString());
		PartyMember member = mock(PartyMember.class);
		when(party.getMemberById(2L)).thenReturn(member);
		when(member.getDisplayName()).thenReturn("Main");
		ItemComposition shark = mock(ItemComposition.class);
		when(client.getItemDefinition(385)).thenReturn(shark);
		when(shark.getName()).thenReturn("Shark");
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		plugin.onIronPartyPickup(msg);
		plugin.onIronPartyPickup(msg);
		verify(history, times(1)).pickup(2L, "Main", "Shark");
	}

	@Test
	public void manualTakeReportsOnlyMatchingInventoryGainOnTheCorrectTile()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		when(config.report()).thenReturn(true);
		receive(2, "Ali");
		Scene scene = mock(Scene.class);
		Tile[][][] tiles = new Tile[1][6][8];
		tiles[0][5][7] = tile;
		when(view.getSizeX()).thenReturn(6);
		when(view.getSizeY()).thenReturn(8);
		when(view.getScene()).thenReturn(scene);
		when(scene.getTiles()).thenReturn(tiles);
		when(tile.getGroundItems()).thenReturn(java.util.List.of(item));
		ItemContainer bag = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.INVENTORY)).thenReturn(bag);
		MenuOptionClicked click = mock(MenuOptionClicked.class);
		when(click.getMenuEntry()).thenReturn(take);
		plugin.onMenuOptionClicked(click);
		plugin.onItemDespawned(new ItemDespawned(tile, item));
		plugin.onGameTick(new GameTick());
		verify(party, never()).send(any());
		when(bag.count(385)).thenReturn(1);
		plugin.onItemContainerChanged(new ItemContainerChanged(InventoryID.INVENTORY.getId(), bag));
		plugin.onGameTick(new GameTick());
		plugin.onGameTick(new GameTick());
		verify(party).send(argThat((IronPartyPickup report) -> report.owner == 2 && report.dropId == 12345L));
	}

	@Test
	public void sameIdWithTwoIronOwnersDoesNotCreatePickupReport()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		when(config.report()).thenReturn(true);
		receive(2, "Ali");
		receive(3, "Ben");
		MenuOptionClicked click = mock(MenuOptionClicked.class);
		when(click.getMenuEntry()).thenReturn(take);
		plugin.onMenuOptionClicked(click);
		verify(client, never()).getItemContainer(InventoryID.INVENTORY);
		verify(party, never()).send(any());
	}

	@Test
	public void spectatorMatchesPickerOnce()
	{
		when(client.getAccountType()).thenReturn(AccountType.NORMAL);
		when(config.history()).thenReturn(true);
		receive(3, "Iron");
		PartyMember other = mock(PartyMember.class);
		when(party.getMemberById(2L)).thenReturn(other);
		when(other.getDisplayName()).thenReturn("Picker");
		ItemComposition food = mock(ItemComposition.class);
		when(client.getItemDefinition(385)).thenReturn(food);
		when(food.getName()).thenReturn("Raw monkfish");
		IronPartyPickup report = new IronPartyPickup(3L, 12345L);
		report.setMemberId(2L);
		plugin.onIronPartyPickup(report);
		plugin.onIronPartyPickup(report);
		verify(history).pickup(2L, "Picker", "Raw monkfish");
	}
}
