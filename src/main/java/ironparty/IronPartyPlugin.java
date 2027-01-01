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
import net.runelite.api.gameval.VarbitID;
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
	private final CoxDeathSupplies raid = new CoxDeathSupplies();

	private static final class SharedDrop
	{
		final long token;
		final boolean tokenRequired;
		final boolean deathPotion;
		int missingSince = -1;

		SharedDrop(long token, boolean tokenRequired, boolean deathPotion)
		{
			this.token = token;
			this.tokenRequired = tokenRequired;
			this.deathPotion = deathPotion;
		}
	}

	private static final class PendingDrop
	{
		final int id;
		final Set<WorldPoint> positions = new HashSet<>();
		final int deadline;
		final int inventoryBefore;
		TileItem candidate;
		WorldPoint point;

		PendingDrop(int id, WorldPoint origin, int deadline, int inventoryBefore)
		{
			this.id = id;
			positions.add(origin);
			this.deadline = deadline;
			this.inventoryBefore = inventoryBefore;
		}
	}

	private final Map<WorldPoint, Map<Integer, Map<Long, SharedDrop>>> drops = new HashMap<>();
	// Key by inventory slot so several identical supplies can be dropped in one tick.
	private final Map<Integer, PendingDrop> pending = new LinkedHashMap<>();
	private final Map<TileItem, WorldPoint> beforeMovement = new IdentityHashMap<>();
	private final Map<TileItem, WorldPoint> own = new IdentityHashMap<>();
	// Ignore delayed sync replies for a recently removed token, scoped to the sender.
	private final Map<Long, Set<Long>> retired = new HashMap<>();
	private long partyId;
	private int sessionWorld;
	private int requestAt = -1;
	private int nextReply;
	private boolean rebind;
	private boolean replyPending;
	private static final int LEGACY_LIFETIME = 10000;
	private static final String MINE = "<col=84ef91>";
	private static final String DIM = "<col=9f9f9f>";
	private boolean historyVisible;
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
		running = true;
		overlays.add(labels);
	}

	@Override
	protected void shutDown()
	{
		settingsLanguage.stop();
		running = false;
		historyVisible = false;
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
		raid.reset();
		beforeMovement.clear();
		pending.clear();
		own.clear();
		drops.clear();
		retired.clear();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"betterironparty".equals(event.getGroup()) || !running) return;
		if ("language".equals(event.getKey())) history.setLanguage(config.language());
		if ("history".equals(event.getKey()))
		{
			thread.invokeLater(this::updateHistory);
		}
		if ("shareDrops".equals(event.getKey()) && !config.shareDrops())
		{
			thread.invokeLater(() -> {
				raid.reset();
				pending.clear();
				beforeMovement.clear();
				own.clear();
				if (active())
				{
					long local = party.getLocalMember().getMemberId();
					drops.forEach((point, items) -> items.forEach((id, owners) -> {
						SharedDrop drop = owners.remove(local);
						if (drop != null)
						{
							IronPartyDrop removal = announcement(point, id, drop.token);
							removal.removed = true;
							party.send(removal);
						}
					}));
					tracker.forget(0);
				}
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

	private void updateHistory()
	{
		boolean visible = active() && config.history();
		if (visible == historyVisible) return;
		historyVisible = visible;
		if (visible) history.start();
		else history.stop();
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
			raid.reset();
			// Scene rebuilds replace TileItem identities. Preserve the party's world coordinates.
			own.clear();
			pending.clear();
			beforeMovement.clear();
			tracker.cancel();
			rebind = true;
			return;
		}
		if (e.getGameState() != GameState.LOGGED_IN)
		{
			clear();
			updateHistory();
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
		updateHistory();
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
			reconcileOwnItems(tick);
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
		resolveDrops(tick);
		if (isIron() && config.shareDrops() && client.getLocalPlayer() != null)
		{
			raid.tick(client, tick, (item, point) -> trackDrop(item, point, CoxDeathSupplies.isPotion(item.getId())));
		}
		else
		{
			raid.reset();
		}
		drops.values().removeIf(items -> {
			items.values().removeIf(Map::isEmpty);
			return items.isEmpty();
		});
	}

	@Subscribe
	public void onUserPart(UserPart e)
	{
		thread.invokeLater(() -> {
			long member = e.getMemberId();
			retired.remove(member);
			tracker.forget(member);
			drops.values().forEach(items -> items.values().forEach(owners -> owners.remove(member)));
		});
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked e)
	{
		tracker.cancel();
		if (!active() || e.isConsumed()) return;
		MenuEntry entry = e.getMenuEntry();
		if (isTake(entry))
		{
			// A main can deliberately select the gray Take entry. Other irons cannot.
			if (isIron() && reservedPotion(position(entry), entry.getIdentifier()))
			{
				e.consume();
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", config.language().text("Potion reserved for its iron."), null);
				return;
			}
			if (!isIron() && config.report()) startTake(entry);
			return;
		}
		if (e.getWidgetId() == InterfaceID.Inventory.ITEMS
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
	public void onActorDeath(ActorDeath e)
	{
		Player player = client.getLocalPlayer();
		if (player != null && e.getActor() == player && active() && isIron() && config.shareDrops())
		{
			raid.death(client, player.getWorldLocation());
		}
	}

	@Subscribe
	public void onItemSpawned(ItemSpawned e)
	{
		groundSupply(e.getTile(), e.getItem());
	}

	private void groundSupply(Tile tile, TileItem item)
	{
		WorldPoint point = tile.getWorldLocation();
		matchDrop(point, item, true);
		if (CoxDeathSupplies.isSupply(item.getId()) && active() && isIron() && config.shareDrops())
		{
			raid.spawn(client, point, item);
		}
	}

	private void matchDrop(WorldPoint point, TileItem item, boolean deferMovement)
	{
		if (pending.isEmpty() || !config.shareDrops() || !active() || !isIron()
			|| item.getOwnership() == TileItem.OWNERSHIP_OTHER) return;
		Player player = client.getLocalPlayer();
		if (player == null) return;
		WorldPoint current = player.getWorldLocation();
		Iterator<PendingDrop> it = pending.values().iterator();
		while (it.hasNext())
		{
			PendingDrop drop = it.next();
			if (drop.candidate != null || drop.id != item.getId() || drop.deadline < client.getTickCount()) continue;
			if (!point.equals(current) && !drop.positions.contains(point))
			{
				// Ground updates can precede movement. Retry only on the exact tile at tick end.
				if (deferMovement && point.distanceTo(current) <= 2) beforeMovement.put(item, point);
				continue;
			}
			if (deferMovement) beforeMovement.remove(item);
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

	private void resolveDrops(int tick)
	{
		if (!beforeMovement.isEmpty())
		{
			beforeMovement.forEach((item, point) -> matchDrop(point, item, false));
			beforeMovement.clear();
		}
		if (pending.isEmpty()) return;
		Player player = client.getLocalPlayer();
		ItemContainer bag = client.getItemContainer(InventoryID.INVENTORY);
		pending.entrySet().removeIf(entry -> {
			PendingDrop drop = entry.getValue();
			if (drop.deadline < tick || !config.shareDrops() || !isIron()) return true;
			if (player != null) drop.positions.add(player.getWorldLocation());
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
		trackDrop(item, point, false);
	}

	private void trackDrop(TileItem item, WorldPoint point, boolean deathPotion)
	{
		own.put(item, point);
		SharedDrop previous = localDrop(point, item.getId());
		if (previous == null || (deathPotion && !previous.deathPotion))
		{
			share(point, item.getId(), false, deathPotion);
		}
	}

	@Subscribe
	public void onItemDespawned(ItemDespawned e)
	{
		raid.remove(e.getItem());
		beforeMovement.remove(e.getItem());
		pending.values().removeIf(drop -> drop.candidate == e.getItem());
		tracker.removed(e.getTile().getWorldLocation(), e.getItem().getId(), client.getTickCount());
		WorldPoint point = own.remove(e.getItem());
		// Leaving a loaded scene can also dispatch a despawn. Verify that tile on return.
		Player player = client.getLocalPlayer();
		if (point != null && active() && !rebind && player != null && point.distanceTo(player.getWorldLocation()) <= 8
			&& own.entrySet().stream().noneMatch(other ->
			point.equals(other.getValue()) && other.getKey().getId() == e.getItem().getId()))
		{
			share(point, e.getItem().getId(), true, false);
		}
	}

	private void share(WorldPoint point, int id, boolean removed, boolean deathPotion)
	{
		SharedDrop previous = localDrop(point, id);
		if (removed && previous == null) return;
		long token = previous != null ? previous.token : tracker.issue(point, id, client.getTickCount());
		IronPartyDrop msg = announcement(point, id, token);
		msg.removed = removed;
		msg.deathPotion = deathPotion;
		recordDrop(msg, party.getLocalMember().getMemberId());
		if (config.shareDrops()) party.send(msg);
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

	// A scene rebuild can hide a pickup. Only retire a cached drop once the owner
	// has returned within sight of the tile and the scene has settled.
	private void reconcileOwnItems(int tick)
	{
		if (drops.isEmpty() || !isIron() || !config.shareDrops()) return;
		WorldPoint player = client.getLocalPlayer().getWorldLocation();
		long member = party.getLocalMember().getMemberId();
		drops.forEach((point, items) -> {
			Tile tile = point.distanceTo(player) <= 8 ? sceneTile(point) : null;
			List<TileItem> ground = tile == null ? null : tile.getGroundItems();
			items.forEach((id, owners) -> {
				SharedDrop drop = owners.get(member);
				if (drop == null) return;
				if (tile == null)
				{
					drop.missingSince = -1;
					return;
				}
				if (ground != null)
				{
					for (TileItem item : ground)
					{
						if (item.getId() == id && item.getOwnership() != TileItem.OWNERSHIP_OTHER)
						{
							own.put(item, point);
							drop.missingSince = -1;
							return;
						}
					}
				}
				if (drop.missingSince < 0) drop.missingSince = tick;
				if (tick - drop.missingSince >= 3)
				{
					own.entrySet().removeIf(e -> point.equals(e.getValue()) && e.getKey().getId() == id);
					share(point, id, true, false);
				}
			});
		});
	}

	private IronPartyDrop announcement(WorldPoint point, int id, long token)
	{
		IronPartyDrop msg = new IronPartyDrop(client.getWorld(), point.getX(), point.getY(), point.getPlane(), id, false);
		msg.dropId = token;
		msg.untilRemoved = true;
		// Older clients only understand relative lifetimes.
		msg.remainingTicks = LEGACY_LIFETIME;
		return msg;
	}

	@Subscribe
	public void onIronPartySync(IronPartySync request)
	{
		thread.invokeLater(() -> {
			if (!active() || !config.syncDrops() || !config.shareDrops() || request.world != client.getWorld()
				|| request.getMemberId() == party.getLocalMember().getMemberId()
				|| party.getMemberById(request.getMemberId()) == null || drops.isEmpty()) return;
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
		long local = party.getLocalMember().getMemberId();
		drops.forEach((point, items) -> items.forEach((id, owners) -> {
			SharedDrop drop = owners.get(local);
			if (drop == null || drop.missingSince >= 0) return;
			IronPartyDrop reply = announcement(point, id, drop.token);
			reply.replay = true;
			reply.deathPotion = drop.deathPotion;
			party.send(reply);
		}));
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
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		Map<Long, SharedDrop> owners = items == null ? null : items.get(msg.itemId);
		SharedDrop previous = owners == null ? null : owners.get(sender);
		int tick = client.getTickCount();
		long source = sender == party.getLocalMember().getMemberId() ? 0 : sender;
		if (source != 0 && retired.getOrDefault(source, Collections.emptySet()).contains(msg.dropId)) return;
		if (msg.removed)
		{
			if (source != 0 && msg.dropId > 0) rememberRemoval(source, msg.dropId);
			if (previous == null || (previous.tokenRequired && msg.dropId == 0)
				|| (msg.dropId != 0 && previous.token != msg.dropId)) return;
			tracker.retire(source, previous.token, tick);
			owners.remove(sender);
			return;
		}
		if (items == null && drops.size() >= 256) return;
		if (items != null && owners == null && items.size() >= 256) return;
		if (previous != null && previous.token != msg.dropId)
		{
			if (msg.replay) return;
			if (source != 0 && previous.token > 0) rememberRemoval(source, previous.token);
			tracker.retire(source, previous.token, tick);
		}
		if (source != 0 && msg.dropId > 0)
		{
			tracker.observe(source, msg.dropId, point, msg.itemId, tick);
		}
		// A late replay for the same token must not downgrade an already confirmed death.
		boolean deathPotion = msg.dropId > 0 && CoxDeathSupplies.isPotion(msg.itemId)
			&& (msg.deathPotion || (previous != null && previous.token == msg.dropId && previous.deathPotion));
		drops.computeIfAbsent(point, p -> new HashMap<>())
			.computeIfAbsent(msg.itemId, id -> new HashMap<>())
			.put(sender, new SharedDrop(msg.dropId, msg.untilRemoved && msg.dropId > 0, deathPotion));
	}

	private void rememberRemoval(long member, long token)
	{
		Set<Long> tokens = retired.computeIfAbsent(member, key -> new LinkedHashSet<>());
		tokens.add(token);
		if (tokens.size() > 256) tokens.remove(tokens.iterator().next());
	}

	private String ownerLabel(WorldPoint point, int itemId, boolean menu)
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
		if (names.isEmpty()) return "";
		String prefix = config.language().text("Iron: ");
		// A Take entry identifies a tile and item ID, not a specific copy on that tile.
		return prefix + String.join(menu ? "] [" + prefix : ", ", names);
	}

	String groundLabel(WorldPoint point, int itemId)
	{
		String owners = ownerLabel(point, itemId, false);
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
		if (!active()) return;
		boolean names = config.menu() && !drops.isEmpty();
		boolean dim = protectionEnabled();
		if (!names && !dim && (!isIron() || !hasReservedPotions())) return;
		for (MenuEntry entry : e.getMenuEntries())
		{
			if (!isTake(entry)) continue;
			WorldPoint point = position(entry);
			int id = entry.getIdentifier();
			String owners = names ? ownerLabel(point, id, true) : "";
			String target = entry.getTarget();
			TakePriority priority = takePriority(point, id, dim);
			if (priority != TakePriority.NORMAL)
			{
				String color = priority == TakePriority.MINE ? MINE : DIM;
				// Ground Items may already have colored the name, quantity or price.
				String label = Text.removeTags(target);
				String suffix = owners.isEmpty() ? "" : " [" + owners + "]";
				if (!suffix.isEmpty() && !label.endsWith(suffix)) label += suffix;
				entry.setOption(color + Text.removeTags(entry.getOption()) + "</col>");
				entry.setTarget(color + label + "</col>");
			}
			else if (!owners.isEmpty())
			{
				String suffix = " <col=ffc56a>[" + owners + "]</col>";
				if (!target.endsWith(suffix)) entry.setTarget(target + suffix);
			}
		}
	}

	private boolean protectionEnabled()
	{
		return config.takePriority() && ((config.protect() && !drops.isEmpty()) || (config.iron() && isIron()))
			&& !(config.shift() && client.isKeyPressed(KeyCode.KC_SHIFT));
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

	private boolean hasReservedPotions()
	{
		if (drops.isEmpty() || client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 1) return false;
		long local = party.getLocalMember().getMemberId();
		return drops.values().stream().flatMap(items -> items.values().stream())
			.anyMatch(owners -> reservedByAnother(owners, local));
	}

	private enum TakePriority
	{
		NORMAL, MINE, PROTECTED
	}

	private TakePriority takePriority(WorldPoint point, int id, boolean enabled)
	{
		// The Party member ID determines ownership. Two identical copies on the same
		// tile cannot be targeted independently, so never promote a shared entry.
		if (isIron() && reservedPotion(point, id)) return TakePriority.PROTECTED;
		if (!enabled) return TakePriority.NORMAL;
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		Map<Long, SharedDrop> owners = items == null ? null : items.get(id);
		if (owners != null && !owners.isEmpty())
		{
			if (!config.protect()) return TakePriority.NORMAL;
			if (owners.containsKey(party.getLocalMember().getMemberId()))
			{
				return owners.size() == 1 && isIron() ? TakePriority.MINE : TakePriority.NORMAL;
			}
		}
		return protect(point, id, owners != null && !owners.isEmpty()) ? TakePriority.PROTECTED : TakePriority.NORMAL;
	}

	private boolean reservedPotion(WorldPoint point, int id)
	{
		if (!CoxDeathSupplies.isPotion(id)) return false;
		Map<Integer, Map<Long, SharedDrop>> items = drops.get(point);
		if (items == null) return false;
		Map<Long, SharedDrop> owners = items.get(id);
		if (owners == null) return false;
		return reservedByAnother(owners, party.getLocalMember().getMemberId())
			&& client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1;
	}

	private static boolean reservedByAnother(Map<Long, SharedDrop> owners, long local)
	{
		// Take has no per-copy identifier for identical potions on one tile.
		for (Map.Entry<Long, SharedDrop> owner : owners.entrySet())
		{
			if (owner.getKey() != local && owner.getValue().deathPotion) return true;
		}
		return false;
	}

	private boolean protect(WorldPoint point, int id, boolean tracked)
	{
		if (!tracked && (!config.iron() || !isIron())) return false;
		Tile tile = sceneTile(point);
		List<TileItem> ground = tile == null ? null : tile.getGroundItems();
		if (ground == null) return tracked;
		boolean other = tracked;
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
		if (!active()) return;
		boolean dim = protectionEnabled();
		if (!dim && (!isIron() || !hasReservedPotions())) return;
		MenuEntry[] entries = client.getMenu().getMenuEntries();
		List<MenuEntry> protectedTakes = new ArrayList<>();
		List<MenuEntry> mine = new ArrayList<>();
		List<MenuEntry> normal = new ArrayList<>();
		int walk = -1;
		int lastGround = 0;
		for (MenuEntry entry : entries)
		{
			boolean take = isTake(entry);
			TakePriority priority = take ? takePriority(position(entry), entry.getIdentifier(), dim) : TakePriority.NORMAL;
			if (priority == TakePriority.PROTECTED)
			{
				entry.setDeprioritized(true);
				protectedTakes.add(entry);
			}
			else if (priority == TakePriority.MINE)
			{
				entry.setDeprioritized(false);
				mine.add(entry);
				lastGround = normal.size();
			}
			else
			{
				if (entry.getType() == MenuAction.WALK) walk = normal.size();
				normal.add(entry);
				if (take || entry.getType() == MenuAction.WALK) lastGround = normal.size();
			}
		}
		// Reverse display order: keep other actions intact and prefer our Take over Walk
		// and other ground pickups, without jumping ahead of NPCs or objects.
		if (!protectedTakes.isEmpty() || !mine.isEmpty())
		{
			normal.addAll(lastGround, mine);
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
			groundSupply(e.getTile(), e.getItem());
		}
		else if (e.getNewQuantity() < e.getOldQuantity())
		{
			beforeMovement.remove(e.getItem());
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
