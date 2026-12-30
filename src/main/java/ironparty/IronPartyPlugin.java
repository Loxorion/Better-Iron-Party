package ironparty;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.*;
import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.api.*;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.party.*;
import net.runelite.client.party.events.UserPart;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.*;
import net.runelite.client.util.Text;

@PluginDescriptor(
	name = "Better Iron Party",
	description = "Protect iron supplies and see pickups shared by your RuneLite party",
	tags = {"ironman", "group", "cox", "supplies"}
)
public class IronPartyPlugin extends Plugin
{
	private final SettingsLanguage settingsLanguage = new SettingsLanguage();

	@Inject private IronPartyConfig config;
	@Inject private IronHistory history;
	@Inject private Client client;

	@Provides
	IronPartyConfig provideConfig(ConfigManager manager)
	{
		return manager.getConfig(IronPartyConfig.class);
	}

	@Inject private ClientThread thread;
	@Inject private PartyService party;
	@Inject private WSClient ws;
	@Inject private OverlayManager overlays;

	private final PickupTracker tracker = new PickupTracker();

	private static final class SharedDrop
	{
		final long token;
		final int expires;

		SharedDrop(long token, int expires)
		{
			this.token = token;
			this.expires = expires;
		}
	}

	private static final class PendingDrop
	{
		final int id;
		final WorldPoint origin;
		final int deadline;
		final int inventoryBefore;
		TileItem candidate;
		WorldPoint point;

		PendingDrop(int id, WorldPoint origin, int deadline, int inventoryBefore)
		{
			this.id = id;
			this.origin = origin;
			this.deadline = deadline;
			this.inventoryBefore = inventoryBefore;
		}
	}

	private final Map<WorldPoint, Map<Integer, Map<Long, SharedDrop>>> drops = new HashMap<>();
	// Key by inventory slot so several identical supplies can be dropped in one tick.
	private final Map<Integer, PendingDrop> pending = new LinkedHashMap<>();
	private final Map<TileItem, WorldPoint> own = new IdentityHashMap<>();
	private long partyId;
	private int sessionWorld;
	private int requestAt = -1;
	private int nextReply;
	private boolean rebind;
	private boolean replyPending;
	private static final int MAX_LIFE = 10000;
	private static final int FALLBACK_LIFE = 300;
	private volatile boolean running;
	private final Overlay labels = new Overlay()
	{
		{
			setLayer(OverlayLayer.ABOVE_SCENE);
			setPosition(OverlayPosition.DYNAMIC);
		}

		@Override
		public Dimension render(Graphics2D g)
		{
			if (active() && (config.tiles() || config.labels()))
			{
				drops.forEach((point, items) -> draw(g, point, items));
			}
			return null;
		}
	};

	@Override
	protected void startUp()
	{
		settingsLanguage.start(client.getCanvas());
		ws.registerMessage(IronPartyDrop.class);
		ws.registerMessage(IronPartyPickup.class);
		ws.registerMessage(IronPartySync.class);
		history.setLanguage(config.language());
		if (config.history()) history.start();
		running = true;
		overlays.add(labels);
	}

	@Override
	protected void shutDown()
	{
		settingsLanguage.stop();
		running = false;
		history.stop();
		ws.unregisterMessage(IronPartySync.class);
		ws.unregisterMessage(IronPartyPickup.class);
		overlays.remove(labels);
		ws.unregisterMessage(IronPartyDrop.class);
		thread.invokeLater(() -> { if (!running) clear(); });
	}

	private void clear()
	{
		sessionWorld = 0;
		requestAt = -1;
		nextReply = 0;
		rebind = false;
		replyPending = false;
		tracker.reset();
		pending.clear();
		own.clear();
		drops.clear();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"betterironparty".equals(event.getGroup()) || !running) return;
		if ("language".equals(event.getKey())) history.setLanguage(config.language());
		if ("history".equals(event.getKey()))
		{
			if (config.history()) history.start();
			else history.stop();
		}
		if ("shareDrops".equals(event.getKey()) && !config.shareDrops())
		{
			thread.invokeLater(() -> {
				pending.clear();
				own.clear();
			});
		}
		if ("report".equals(event.getKey()) && !config.report())
		{
			thread.invokeLater(tracker::cancel);
		}
		if ("syncDrops".equals(event.getKey()) && config.syncDrops())
		{
			thread.invokeLater(() -> requestAt = client.getTickCount() + 1);
		}
	}

	private boolean isIron()
	{
		return client.getAccountType().isIronman() || client.getAccountType().isGroupIronman();
	}

	private boolean active()
	{
		return running && party.isInParty() && partyId == party.getPartyId()
			&& client.getGameState() == GameState.LOGGED_IN && party.getLocalMember() != null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged e)
	{
		if (e.getGameState() == GameState.LOGIN_SCREEN || e.getGameState() == GameState.HOPPING)
		{
			history.clear();
		}
		if (e.getGameState() == GameState.LOADING)
		{
			// Scene rebuilds replace TileItem identities. Preserve the party's world coordinates.
			own.clear();
			pending.clear();
			tracker.cancel();
			rebind = true;
			return;
		}
		if (e.getGameState() != GameState.LOGGED_IN)
		{
			clear();
		}
	}

	@Subscribe
	public void onGameTick(GameTick e)
	{
		if (partyId != party.getPartyId() || (!party.isInParty() && sessionWorld != 0))
		{
			clear();
			history.clear();
			partyId = party.getPartyId();
		}
		if (!active()) return;
		int tick = client.getTickCount();
		if (sessionWorld != client.getWorld())
		{
			if (sessionWorld != 0) clear();
			sessionWorld = client.getWorld();
			requestAt = tick + 3;
		}
		if (client.getLocalPlayer() != null)
		{
			if (rebind)
			{
				rebind = false;
				rebindOwnItems();
				requestAt = tick + 3;
			}
			if (requestAt >= 0 && tick >= requestAt)
			{
				requestAt = -1;
				if (config.syncDrops())
				{
					IronPartySync request = new IronPartySync();
					request.world = sessionWorld;
					party.send(request);
				}
			}
			refreshOwnItems(tick);
			if (replyPending && tick >= nextReply)
			{
				sendExisting(tick);
			}
			IronPartyPickup confirmed = tracker.confirm(tick, client.getLocalPlayer().getWorldLocation());
			if (confirmed != null && config.report() && !isIron() && party.getMemberById(confirmed.owner) != null)
			{
				party.send(confirmed);
				long local = party.getLocalMember().getMemberId();
				showPickup(confirmed, local);
			}
		}
		confirmPublicDrops(tick);
		drops.values().removeIf(items -> {
			items.values().removeIf(owners -> {
				owners.values().removeIf(drop -> drop.expires <= tick);
				return owners.isEmpty();
			});
			return items.isEmpty();
		});
	}

	@Subscribe
	public void onUserPart(UserPart e)
	{
		thread.invokeLater(() -> drops.values().forEach(items ->
			items.values().forEach(owners -> owners.remove(e.getMemberId()))));
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked e)
	{
		tracker.cancel();
		if (active() && config.report() && isTake(e.getMenuEntry()) && !isIron())
		{
			startTake(e.getMenuEntry());
		}
		if (active() && e.getWidgetId() == InterfaceID.Inventory.ITEMS && !e.isConsumed()
			&& "Drop".equalsIgnoreCase(Text.removeTags(e.getMenuOption()))
			&& config.shareDrops() && isIron() && client.getLocalPlayer() != null)
		{
			int slot = e.getParam0();
			if (slot < 0) return;
			ItemContainer bag = client.getItemContainer(InventoryID.INVENTORY);
			Item held = bag == null ? null : bag.getItem(slot);
			int id = e.getItemId();
			if (id <= 0 && held != null) id = held.getId();
			if (id <= 0 || (held != null && held.getId() != id)) return;
			pending.put(slot, new PendingDrop(id, client.getLocalPlayer().getWorldLocation(),
				client.getTickCount() + 3, held == null ? 0 : bag.count(id)));
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned e)
	{
		matchDrop(e.getTile(), e.getItem());
	}

	private void matchDrop(Tile tile, TileItem item)
	{
		if (pending.isEmpty() || !config.shareDrops() || !active() || !isIron()
			|| item.getOwnership() == TileItem.OWNERSHIP_OTHER) return;
		Player player = client.getLocalPlayer();
		if (player == null) return;
		WorldPoint point = tile.getWorldLocation();
		Iterator<PendingDrop> it = pending.values().iterator();
		while (it.hasNext())
		{
			PendingDrop drop = it.next();
			if (drop.candidate != null || drop.id != item.getId() || drop.deadline < client.getTickCount()
				|| (!point.equals(drop.origin) && !point.equals(player.getWorldLocation()))) continue;
			if (item.getOwnership() == TileItem.OWNERSHIP_NONE)
			{
				// Wait for the inventory update before claiming an unowned ground item.
				drop.candidate = item;
				drop.point = point;
			}
			else
			{
				it.remove();
				trackDrop(item, point);
			}
			return;
		}
	}

	private void confirmPublicDrops(int tick)
	{
		if (pending.isEmpty()) return;
		ItemContainer bag = client.getItemContainer(InventoryID.INVENTORY);
		pending.entrySet().removeIf(entry -> {
			PendingDrop drop = entry.getValue();
			if (drop.deadline < tick || !config.shareDrops() || !isIron()) return true;
			if (drop.candidate == null || bag == null || bag.count(drop.id) >= drop.inventoryBefore) return false;
			Item held = bag.getItem(entry.getKey());
			if (held != null && held.getId() == drop.id) return false;
			if (drop.candidate.getOwnership() != TileItem.OWNERSHIP_OTHER)
			{
				trackDrop(drop.candidate, drop.point);
			}
			return true;
		});
	}

	private void trackDrop(TileItem item, WorldPoint point)
	{
		if (own.put(item, point) == null)
		{
			share(point, item.getId(), false, item.getDespawnTime());
		}
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned e)
	{
		pending.values().removeIf(drop -> drop.candidate == e.getItem());
		tracker.removed(e.getTile().getWorldLocation(), e.getItem().getId(), client.getTickCount());
		WorldPoint point = own.remove(e.getItem());
		if (point != null && active() && !rebind && own.entrySet().stream().noneMatch(other ->
			point.equals(other.getValue()) && other.getKey().getId() == e.getItem().getId()))
		{
			share(point, e.getItem().getId(), true, 0);
		}
	}

	private void share(WorldPoint point, int id, boolean removed, int despawn)
	{
		IronPartyDrop msg = new IronPartyDrop(client.getWorld(), point.getX(), point.getY(), point.getPlane(), id, removed);
		if (!removed)
		{
			int tick = client.getTickCount();
			msg.remainingTicks = lifetime(despawn, tick);
			msg.dropId = tracker.issue(point, id, tick, msg.remainingTicks);
		}
		recordDrop(msg, party.getLocalMember().getMemberId());
		if (config.shareDrops()) party.send(msg);
	}

	private static int lifetime(int despawn, int tick)
	{
		return despawn > tick ? Math.min(MAX_LIFE, despawn - tick) : FALLBACK_LIFE;
	}

	private SharedDrop localDrop(WorldPoint point, int id)
	{
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		return items == null ? null : items.getOrDefault(id, Collections.emptyMap())
			.get(party.getLocalMember().getMemberId());
	}

	private void rebindOwnItems()
	{
		if (!isIron() || !config.shareDrops()) return;
		for (WorldPoint point : drops.keySet())
		{
			Tile tile = sceneTile(point);
			List<TileItem> ground = tile == null ? null : tile.getGroundItems();
			if (ground == null) continue;
			for (TileItem item : ground)
			{
				if (localDrop(point, item.getId()) != null && item.getOwnership() != TileItem.OWNERSHIP_OTHER)
				{
					own.put(item, point);
				}
			}
		}
	}

	private void refreshOwnItems(int tick)
	{
		Iterator<Map.Entry<TileItem, WorldPoint>> it = own.entrySet().iterator();
		while (it.hasNext())
		{
			Map.Entry<TileItem, WorldPoint> entry = it.next();
			TileItem item = entry.getKey();
			WorldPoint point = entry.getValue();
			SharedDrop drop = localDrop(point, item.getId());
			int end = item.getDespawnTime();
			if (drop == null || (end > 0 && end <= tick))
			{
				it.remove();
				continue;
			}
			// Some rooms initially provide no deadline, or extend it after the spawn.
			if (drop.expires - tick > 20 || !config.shareDrops()) continue;
			Tile tile = sceneTile(point);
			List<TileItem> ground = tile == null ? null : tile.getGroundItems();
			if (ground == null || !ground.contains(item)) continue;
			int remaining = lifetime(end, tick);
			if (remaining <= drop.expires - tick) continue;
			IronPartyDrop update = announcement(point, item.getId(), drop.token, remaining);
			recordDrop(update, party.getLocalMember().getMemberId());
			party.send(update);
		}
	}

	private IronPartyDrop announcement(WorldPoint point, int id, long token, int ticks)
	{
		IronPartyDrop msg = new IronPartyDrop(client.getWorld(), point.getX(), point.getY(), point.getPlane(), id, false);
		msg.dropId = token;
		msg.remainingTicks = ticks;
		return msg;
	}

	@Subscribe
	public void onIronPartySync(IronPartySync request)
	{
		thread.invokeLater(() -> {
			if (!active() || !config.syncDrops() || !config.shareDrops() || request.world != client.getWorld()
				|| request.getMemberId() == party.getLocalMember().getMemberId()
				|| party.getMemberById(request.getMemberId()) == null || own.isEmpty()) return;
			int tick = client.getTickCount();
			if (tick < nextReply)
			{
				replyPending = true;
				return;
			}
			sendExisting(tick);
		});
	}

	private void sendExisting(int tick)
	{
		replyPending = false;
		if (!config.shareDrops() || !config.syncDrops() || !isIron()) return;
		nextReply = tick + 10;
		Set<Long> tokens = new HashSet<>();
		for (Map.Entry<TileItem, WorldPoint> entry : own.entrySet())
		{
			WorldPoint point = entry.getValue();
			TileItem item = entry.getKey();
			SharedDrop drop = localDrop(point, item.getId());
			if (drop == null || drop.expires <= tick) continue;
			if (item.getDespawnTime() > 0 && item.getDespawnTime() <= tick) continue;
			if (!tokens.add(drop.token)) continue;
			IronPartyDrop reply = announcement(point, item.getId(), drop.token, drop.expires - tick);
			reply.replay = true;
			party.send(reply);
		}
	}

	@Subscribe
	public void onIronPartyDrop(IronPartyDrop msg)
	{
		thread.invokeLater(() -> {
			if (active() && (!msg.replay || config.syncDrops())
				&& msg.getMemberId() != party.getLocalMember().getMemberId()
				&& party.getMemberById(msg.getMemberId()) != null)
			{
				recordDrop(msg, msg.getMemberId());
			}
		});
	}

	private void recordDrop(IronPartyDrop msg, long sender)
	{
		if (msg.world != client.getWorld() || msg.itemId <= 0 || msg.plane < 0 || msg.plane > 3
			|| msg.x < 0 || msg.x > 16383 || msg.y < 0 || msg.y > 16383)
		{
			return;
		}
		WorldPoint point = new WorldPoint(msg.x, msg.y, msg.plane);
		if (msg.removed)
		{
			tracker.expire(point, msg.itemId, client.getTickCount());
			Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
			if (items != null && items.containsKey(msg.itemId))
			{
				items.get(msg.itemId).remove(sender);
			}
			return;
		}
		int life = msg.remainingTicks > 0 ? Math.min(MAX_LIFE, msg.remainingTicks) : FALLBACK_LIFE;
		if (drops.size() < 256 || drops.containsKey(point))
		{
			if (sender != party.getLocalMember().getMemberId() && msg.dropId > 0)
			{
				tracker.observe(sender, msg.dropId, point, msg.itemId, client.getTickCount(), life);
			}
			drops.computeIfAbsent(point, p -> new HashMap<>())
				.computeIfAbsent(msg.itemId, id -> new HashMap<>())
				.put(sender, new SharedDrop(msg.dropId, client.getTickCount() + life));
		}
	}

	private String ownerLabel(WorldPoint point, int itemId)
	{
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		if (items == null || !items.containsKey(itemId)) return "";
		PartyMember local = party.getLocalMember();
		Set<String> names = new TreeSet<>();
		for (long id : items.get(itemId).keySet())
		{
			boolean mine = id == local.getMemberId();
			PartyMember member = mine ? local : party.getMemberById(id);
			String name = member == null ? null : member.getDisplayName();
			if (mine && (name == null || name.isBlank()) && client.getLocalPlayer() != null)
			{
				name = client.getLocalPlayer().getName();
			}
			if (name != null && !name.isBlank()) names.add(Text.removeTags(name));
		}
		return names.isEmpty() ? "" : config.language().text("Iron: ") + String.join(", ", names);
	}

	String groundLabel(WorldPoint point, int itemId)
	{
		String owners = ownerLabel(point, itemId);
		return owners.isEmpty() ? "" : client.getItemDefinition(itemId).getName() + " - " + owners;
	}

	private void draw(Graphics2D g, WorldPoint point, Map<Integer, Map<Long, SharedDrop>> items)
	{
		Tile tile = sceneTile(point);
		List<TileItem> ground = tile == null ? null : tile.getGroundItems();
		if (ground == null)
		{
			return;
		}
		int offset = 20;
		boolean marked = false;
		Set<Integer> drawn = new HashSet<>();
		for (TileItem item : ground)
		{
			if (!items.containsKey(item.getId()) || items.get(item.getId()).isEmpty() || !drawn.add(item.getId()))
			{
				continue;
			}
			if (config.tiles() && !marked)
			{
				java.awt.Polygon polygon = Perspective.getCanvasTilePoly(client, tile.getLocalLocation());
				if (polygon != null)
				{
					OverlayUtil.renderPolygon(g, polygon, new Color(255, 197, 106, 145),
						new Color(255, 197, 106, 22), new java.awt.BasicStroke(1f));
					marked = true;
				}
			}
			if (!config.labels()) continue;
			String label = groundLabel(point, item.getId());
			if (label.isEmpty()) continue;
			Point pos = Perspective.getCanvasTextLocation(client, g, tile.getLocalLocation(), label, 0);
			if (pos != null)
			{
				OverlayUtil.renderTextLocation(g, new Point(pos.getX(), pos.getY() - offset), label, new Color(255, 197, 106));
				offset += g.getFontMetrics().getHeight();
			}
		}
	}

	@Subscribe(priority = -100)
	public void onMenuOpened(MenuOpened e)
	{
		if (!active() || !config.menu() || drops.isEmpty())
		{
			return;
		}
		for (MenuEntry entry : e.getMenuEntries())
		{
			if (!isTake(entry))
			{
				continue;
			}
			String owners = ownerLabel(position(entry), entry.getIdentifier());
			if (!owners.isEmpty())
			{
				String suffix = " <col=ffc56a>[" + owners + "]</col>";
				if (!entry.getTarget().endsWith(suffix)) entry.setTarget(entry.getTarget() + suffix);
			}
		}
	}

	private boolean isTake(MenuEntry entry)
	{
		if (entry == null) return false;
		MenuAction action = entry.getType();
		return (action == MenuAction.GROUND_ITEM_FIRST_OPTION || action == MenuAction.GROUND_ITEM_SECOND_OPTION
			|| action == MenuAction.GROUND_ITEM_THIRD_OPTION || action == MenuAction.GROUND_ITEM_FOURTH_OPTION
			|| action == MenuAction.GROUND_ITEM_FIFTH_OPTION)
			&& entry.getWorldViewId() == client.getTopLevelWorldView().getId()
			&& "Take".equalsIgnoreCase(Text.removeTags(entry.getOption()));
	}

	private WorldPoint position(MenuEntry entry)
	{
		WorldView view = client.getTopLevelWorldView();
		return new WorldPoint(view.getBaseX() + entry.getParam0(), view.getBaseY() + entry.getParam1(), view.getPlane());
	}

	private Tile sceneTile(WorldPoint point)
	{
		WorldView view = client.getTopLevelWorldView();
		int x = point.getX() - view.getBaseX();
		int y = point.getY() - view.getBaseY();
		if (point.getPlane() != view.getPlane() || x < 0 || y < 0 || x >= view.getSizeX() || y >= view.getSizeY())
		{
			return null;
		}
		return view.getScene().getTiles()[view.getPlane()][x][y];
	}

	private boolean protect(MenuEntry entry, boolean otherItems)
	{
		WorldPoint point = position(entry);
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		int id = entry.getIdentifier();
		if (items != null && items.containsKey(id) && !items.get(id).isEmpty())
		{
			return config.protect() && !items.get(id).containsKey(party.getLocalMember().getMemberId());
		}
		if (!otherItems) return false;
		Tile tile = sceneTile(point);
		List<TileItem> ground = tile == null ? null : tile.getGroundItems();
		if (ground == null) return false;
		boolean other = false;
		for (TileItem item : ground)
		{
			if (item.getId() != id) continue;
			if (item.getOwnership() == TileItem.OWNERSHIP_SELF || own.containsKey(item)) return false;
			other |= item.getOwnership() == TileItem.OWNERSHIP_OTHER || item.getOwnership() == TileItem.OWNERSHIP_GROUP;
		}
		return other;
	}

	@Subscribe(priority = -100)
	public void onPostMenuSort(PostMenuSort e)
	{
		if (!config.takePriority() || !active() || (drops.isEmpty() && !config.iron())
			|| (config.shift() && client.isKeyPressed(KeyCode.KC_SHIFT))) return;
		boolean otherItems = config.iron() && isIron();
		if (!otherItems && (!config.protect() || drops.isEmpty())) return;
		MenuEntry[] entries = client.getMenu().getMenuEntries();
		List<MenuEntry> protectedTakes = new ArrayList<>();
		List<MenuEntry> normal = new ArrayList<>();
		int walk = -1;
		for (MenuEntry entry : entries)
		{
			if (isTake(entry) && protect(entry, otherItems))
			{
				entry.setDeprioritized(true);
				protectedTakes.add(entry);
			}
			else
			{
				if (entry.getType() == MenuAction.WALK) walk = normal.size();
				normal.add(entry);
			}
		}
		// RuneLite stores the visible menu in reverse order.
		if (!protectedTakes.isEmpty())
		{
			normal.addAll(Math.max(0, walk), protectedTakes);
			client.getMenu().setMenuEntries(normal.toArray(entries));
		}
	}

	private void startTake(MenuEntry entry)
	{
		WorldPoint point = position(entry);
		int id = entry.getIdentifier();
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		if (items == null || !items.containsKey(id) || items.get(id).size() != 1) return;
		long owner = items.get(id).keySet().iterator().next();
		long token = items.get(id).get(owner).token;
		ItemContainer inventory = client.getItemContainer(InventoryID.INVENTORY);
		Tile tile = sceneTile(point);
		List<TileItem> ground = tile == null ? null : tile.getGroundItems();
		if (token == 0 || inventory == null || ground == null
			|| ground.stream().filter(item -> item.getId() == id).count() != 1)
		{
			return;
		}
		tracker.begin(point, id, owner, token, inventory.count(id), client.getTickCount());
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged e)
	{
		if (tracker.pendingItem() > 0 && e.getContainerId() == InventoryID.INVENTORY.getId())
		{
			tracker.inventory(e.getItemContainer().count(tracker.pendingItem()), client.getTickCount());
		}
	}

	@Subscribe
	public void onItemQuantityChanged(ItemQuantityChanged e)
	{
		if (e.getNewQuantity() > e.getOldQuantity())
		{
			matchDrop(e.getTile(), e.getItem());
		}
		else if (e.getNewQuantity() < e.getOldQuantity())
		{
			tracker.removed(e.getTile().getWorldLocation(), e.getItem().getId(), client.getTickCount());
		}
	}

	@Subscribe
	public void onIronPartyPickup(IronPartyPickup msg)
	{
		thread.invokeLater(() -> {
			if (active()) showPickup(msg, msg.getMemberId());
		});
	}

	private void showPickup(IronPartyPickup msg, long sender)
	{
		long local = party.getLocalMember().getMemberId();
		if (!config.history() || sender == msg.owner
			|| (msg.owner != local && party.getMemberById(msg.owner) == null)) return;
		PartyMember member = sender == local ? party.getLocalMember() : party.getMemberById(sender);
		if (member == null || member.getDisplayName() == null) return;
		long source = msg.owner == local ? 0 : msg.owner;
		int id = tracker.report(source, msg.dropId, client.getTickCount());
		if (id > 0)
		{
			history.pickup(sender, Text.removeTags(member.getDisplayName()),
				client.getItemDefinition(id).getName());
		}
	}
}
