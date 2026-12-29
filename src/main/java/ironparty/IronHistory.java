package ironparty;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.inject.Inject;
import javax.swing.*;
import net.runelite.client.ui.*;

class IronHistory
{
	@Inject private ClientToolbar toolbar;
	private NavigationButton button;
	private JPanel rows;
	private JLabel count;
	private JButton reset;
	private UiLanguage language = UiLanguage.ENGLISH;

	void setLanguage(UiLanguage next)
	{
		SwingUtilities.invokeLater(() -> {
			language = next;
			if (rows != null)
			{
				reset.setText(language.text("Clear history"));
				renderRows();
			}
		});
	}


	void start()
	{
		SwingUtilities.invokeLater(() -> {
			PluginPanel panel = new PluginPanel() {};
			panel.setLayout(new BorderLayout(0, 8));
			rows = new JPanel();
			rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
			JLabel title = new JLabel("Better Iron Party");
			title.setForeground(new Color(255, 197, 106));
			title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
			JPanel header = new JPanel(new BorderLayout(0, 6));
			header.add(title, BorderLayout.NORTH);
			count = new JLabel();
			header.add(count, BorderLayout.CENTER);
			reset = new JButton(language.text("Clear history"));
			reset.addActionListener(e -> clearRows());
			header.add(reset, BorderLayout.SOUTH);
			panel.add(header, BorderLayout.NORTH);
			panel.add(rows, BorderLayout.CENTER);
			panel.add(PluginCredit.create(), BorderLayout.SOUTH);
			clearRows();
			button = NavigationButton.builder().tooltip("Better Iron Party").icon(icon()).panel(panel).build();
			toolbar.addNavigation(button);
		});
	}

	private static BufferedImage icon()
	{
		BufferedImage image = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(255, 197, 106));
		g.fillRect(9, 2, 6, 7);
		g.fillRoundRect(5, 8, 14, 14, 8, 8);
		g.setColor(new Color(47, 55, 65));
		g.fillOval(7, 10, 10, 10);
		g.setColor(new Color(100, 230, 187));
		g.fillArc(7, 10, 10, 10, 0, -180);
		g.dispose();
		return image;
	}

	void stop()
	{
		SwingUtilities.invokeLater(() -> {
			if (button != null)
			{
				toolbar.removeNavigation(button);
				recent.clear();
				button = null;
				rows = null;
			}
		});
	}

	void clear()
	{
		SwingUtilities.invokeLater(() -> { if (rows != null) clearRows(); });
	}

	private void clearRows()
	{
		recent.clear();
		count.setText(language.text("Waiting for party pickups"));
		rows.removeAll();
		rows.revalidate();
		rows.repaint();
	}

	private final java.util.LinkedList<Pickup> recent = new java.util.LinkedList<>();
	private static final Color GOLD = new Color(255, 197, 106);

	static final class Pickup
	{
		final long sender;
		final String name;
		final String item;
		final String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

		Pickup(long sender, String name, String item)
		{
			this.sender = sender;
			this.name = name;
			this.item = item;
		}
	}

	static java.util.Map<Long, java.util.Map<String, java.util.List<Pickup>>> group(Iterable<Pickup> newestFirst)
	{
		java.util.Map<Long, java.util.Map<String, java.util.List<Pickup>>> groups = new java.util.LinkedHashMap<>();
		for (Pickup event : newestFirst)
		{
			groups.computeIfAbsent(event.sender, key -> new java.util.LinkedHashMap<>())
				.computeIfAbsent(event.item, key -> new java.util.ArrayList<>()).add(event);
		}
		return groups;
	}

	private void renderRows()
	{
		if (rows == null) return;
		rows.removeAll();
		var groups = group(recent);
		count.setText(recent.isEmpty() ? language.text("Waiting for party pickups")
			: language.text("Pickups") + "  " + recent.size() + "   " + language.text("Players") + "  " + groups.size());
		for (var items : groups.values())
		{
			Pickup latest = items.values().iterator().next().get(0);
			JPanel card = new JPanel(new BorderLayout(0, 5));
			card.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
			card.setBackground(new Color(39, 43, 48));
			JLabel name = new JLabel(latest.name);
			name.setForeground(GOLD);
			name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
			card.add(name, BorderLayout.NORTH);
			JPanel list = new JPanel();
			list.setOpaque(false);
			list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
			for (var events : items.values())
			{
				JLabel label = new JLabel(events.get(0).item + "  \u00d7" + events.size());
				label.setForeground(Color.WHITE);
				label.setAlignmentX(Component.LEFT_ALIGNMENT);
				label.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
				list.add(label);
				for (Pickup event : events)
				{
					JLabel time = new JLabel(event.time);
					time.setForeground(new Color(195, 203, 211));
					time.setAlignmentX(Component.LEFT_ALIGNMENT);
					time.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
					list.add(time);
				}
			}
			card.add(list, BorderLayout.CENTER);
			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
			rows.add(card);
			rows.add(Box.createVerticalStrut(7));
		}
		rows.revalidate();
		rows.repaint();
	}

	void pickup(long sender, String player, String item)
	{
		Pickup event = new Pickup(sender, player, item);
		SwingUtilities.invokeLater(() -> {
			if (rows == null) return;
			recent.addFirst(event);
			if (recent.size() > 60) recent.removeLast();
			renderRows();
		});
	}
}
