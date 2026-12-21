package io.github.noahhhx.toolleprechaun.familiar;

import io.github.noahhhx.toolleprechaun.familiar.backend.AgentBackend;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.ChatMessage;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import io.github.noahhhx.toolleprechaun.common.CharacterFile;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.border.EmptyBorder;
import javax.swing.text.View;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

/** A messaging-style view of agent sessions: pick a conversation, read the replies, type the next message. */
public class FamiliarPanel extends PluginPanel
{
	private static final Color USER_BUBBLE = new Color(0x2F6FDB);
	private static final Color AGENT_BUBBLE = ColorScheme.DARKER_GRAY_HOVER_COLOR;

	private final FamiliarConfig config;
	private final ExecutorService actions;
	private final Executor poller;
	private final Supplier<AgentBackend> backend;
	private final JCheckBox shareCharacter = new JCheckBox("Share character info");

	private final DefaultComboBoxModel<AgentSession> sessions = new DefaultComboBoxModel<>();
	private final JComboBox<AgentSession> picker = new JComboBox<>(sessions);
	private final ChatView chat = new ChatView();
	private final JScrollPane chatScroll = new JScrollPane(chat);
	private final JTextField cwd = new JTextField()
	{
		@Override
		public String getToolTipText(MouseEvent event)
		{
			return "Working directory (default: " + FamiliarPanel.this.config.workingDirectory() + ")";
		}
	};
	private final JPanel options;
	private final JPanel cwdRow = new JPanel(new BorderLayout(4, 0));
	private final JTextArea composer = new JTextArea(3, 1);
	private final JButton send = new JButton("Send");
	private final JLabel status = new JLabel(" ");

	private List<AgentSession> shown = new ArrayList<>();
	private List<ChatMessage> shownMessages = new ArrayList<>();
	private String pending;
	private boolean updatingPicker;
	private boolean refreshError;
	private volatile String selectedId;

	public FamiliarPanel(FamiliarConfig config, ExecutorService actions, Executor poller, Supplier<AgentBackend> backend,
		Consumer<Boolean> setCharacterInfo)
	{
		super(false);
		this.config = config;
		this.actions = actions;
		this.poller = poller;
		this.backend = backend;
		setLayout(new BorderLayout(0, 6));
		setBorder(new EmptyBorder(8, 8, 8, 8));

		picker.setRenderer((list, session, index, selected, focus) -> renderSession(session, selected && index >= 0));
		picker.addActionListener(e ->
		{
			if (!updatingPicker)
			{
				AgentSession s = (AgentSession) picker.getSelectedItem();
				select(s == null ? null : s.getId());
			}
		});
		JButton newChat = new JButton("+");
		newChat.setToolTipText("New conversation");
		newChat.addActionListener(e -> select(null));
		JButton more = new JButton("\u22EF");
		more.setToolTipText("Session actions");
		JPopupMenu menu = new JPopupMenu();
		JMenuItem open = new JMenuItem("Open in Herdr");
		open.addActionListener(e -> withSelected(id -> backend.get().reveal(id)));
		JMenuItem dismiss = new JMenuItem("Dismiss…");
		dismiss.addActionListener(e -> dismiss());
		menu.add(open);
		menu.add(dismiss);
		more.addActionListener(e -> menu.show(more, 0, more.getHeight()));
		JPanel headerButtons = new JPanel(new BorderLayout(4, 0));
		headerButtons.add(newChat, BorderLayout.WEST);
		headerButtons.add(more, BorderLayout.EAST);
		JPanel header = new JPanel(new BorderLayout(4, 0));
		header.add(picker, BorderLayout.CENTER);
		header.add(headerButtons, BorderLayout.EAST);

		chatScroll.setBorder(BorderFactory.createEmptyBorder());
		chatScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		chatScroll.getVerticalScrollBar().setUnitIncrement(16);
		chatScroll.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);

		ToolTipManager.sharedInstance().registerComponent(cwd);
		cwdRow.add(new JLabel("Dir"), BorderLayout.WEST);
		cwdRow.add(cwd, BorderLayout.CENTER);

		shareCharacter.setSelected(config.characterInfo());
		shareCharacter.setToolTipText("<html>Tell new conversations where your character's data is (Character Info plugin).<br>"
			+ "Applies to conversations started after you change it.</html>");
		shareCharacter.addActionListener(e -> setCharacterInfo.accept(shareCharacter.isSelected()));
		options = new JPanel(new BorderLayout(0, 4));
		options.add(cwdRow, BorderLayout.NORTH);
		options.add(shareCharacter, BorderLayout.SOUTH);

		composer.setLineWrap(true);
		composer.setWrapStyleWord(true);
		composer.setBorder(new EmptyBorder(4, 6, 4, 6));
		composer.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "familiar-send");
		composer.getInputMap().put(KeyStroke.getKeyStroke("shift ENTER"), "insert-break");
		composer.getActionMap().put("familiar-send", new AbstractAction()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				submit();
			}
		});
		send.setPreferredSize(new Dimension(58, 0));
		send.addActionListener(e -> submit());
		JPanel input = new JPanel(new BorderLayout(4, 0));
		input.add(new JScrollPane(composer), BorderLayout.CENTER);
		input.add(send, BorderLayout.EAST);

		JPanel footer = new JPanel(new BorderLayout(0, 4));
		footer.add(options, BorderLayout.NORTH);
		footer.add(input, BorderLayout.CENTER);
		footer.add(status, BorderLayout.SOUTH);

		add(header, BorderLayout.NORTH);
		add(chatScroll, BorderLayout.CENTER);
		add(footer, BorderLayout.SOUTH);
		select(null);
	}

	void showSessions(List<AgentSession> latest)
	{
		if (!latest.equals(shown))
		{
			String selected = selectedId;
			AgentSession match = null;
			updatingPicker = true;
			sessions.removeAllElements();
			for (AgentSession session : latest)
			{
				sessions.addElement(session);
				if (session.getId().equals(selected))
				{
					match = session;
				}
			}
			sessions.setSelectedItem(match);
			updatingPicker = false;
			shown = new ArrayList<>(latest);
			if (match == null && selected != null)
			{
				select(null);
			}
			else
			{
				renderChat(false);
			}
		}
		if (refreshError)
		{
			showError(" ");
		}
	}

	/** Mirrors the config-panel toggle; call on the EDT. */
	void setShareCharacter(boolean enabled)
	{
		shareCharacter.setSelected(enabled);
	}

	void showRefreshError(String message)
	{
		showError(message);
		refreshError = true;
	}

	void showError(String message)
	{
		refreshError = false;
		status.setText(message == null || message.isEmpty() ? " " : message);
		status.setForeground(ColorScheme.PROGRESS_ERROR_COLOR);
		status.setToolTipText(message);
	}

	/** Runs off the EDT. */
	void refreshTranscript()
	{
		String id = selectedId;
		if (id == null)
		{
			return;
		}
		try
		{
			List<ChatMessage> messages = backend.get().transcript(id);
			SwingUtilities.invokeLater(() ->
			{
				if (id.equals(selectedId) && !messages.equals(shownMessages))
				{
					shownMessages = messages;
					pending = null;
					renderChat(false);
				}
			});
		}
		catch (BackendException e)
		{
			SwingUtilities.invokeLater(() -> showError(e.getMessage()));
		}
	}

	private void select(String id)
	{
		selectedId = id;
		shownMessages = new ArrayList<>();
		pending = null;
		if (id == null)
		{
			updatingPicker = true;
			picker.setSelectedItem(null);
			updatingPicker = false;
		}
		options.setVisible(id == null);
		send.setText(id == null ? "Start" : "Send");
		renderChat(true);
		composer.requestFocusInWindow();
		if (id != null)
		{
			poller.execute(this::refreshTranscript);
		}
	}

	private AgentSession selectedSession()
	{
		String id = selectedId;
		for (AgentSession s : shown)
		{
			if (s.getId().equals(id))
			{
				return s;
			}
		}
		return null;
	}

	private void renderChat(boolean forceBottom)
	{
		JScrollBar bar = chatScroll.getVerticalScrollBar();
		boolean atBottom = forceBottom || bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - 4;

		chat.removeAll();
		List<ChatMessage> messages = new ArrayList<>(shownMessages);
		if (pending != null)
		{
			messages.add(new ChatMessage(ChatMessage.Role.USER, pending));
		}
		if (messages.isEmpty())
		{
			chat.addNote(selectedId == null ? "Type a message to summon a familiar." : "Waiting for the first message…");
		}
		for (ChatMessage m : messages)
		{
			chat.addBubble(m);
		}
		AgentSession session = selectedSession();
		if (session != null && (session.getStatus() == SessionStatus.WORKING || session.getStatus() == SessionStatus.STARTING))
		{
			chat.addNote("working…");
		}
		else if (session != null && session.getStatus() == SessionStatus.BLOCKED)
		{
			chat.addNote("needs you — open it in Herdr");
		}
		chat.revalidate();
		chat.repaint();
		if (atBottom)
		{
			SwingUtilities.invokeLater(() -> bar.setValue(bar.getMaximum()));
		}
	}

	private void submit()
	{
		String text = composer.getText().trim();
		if (text.isEmpty())
		{
			return;
		}
		if (selectedId == null)
		{
			summon(text);
			return;
		}
		String id = selectedId;
		composer.setText("");
		pending = text;
		renderChat(true);
		actions.execute(() ->
		{
			try
			{
				backend.get().send(id, text);
				poller.execute(this::refreshTranscript);
			}
			catch (BackendException | RuntimeException e)
			{
				SwingUtilities.invokeLater(() ->
				{
					if (id.equals(selectedId) && text.equals(pending))
					{
						pending = null;
						composer.setText(text);
						renderChat(false);
					}
					showError(e.getMessage());
				});
			}
		});
	}

	private void summon(String text)
	{
		String dir = PathUtil.expandHome(cwd.getText().trim().isEmpty() ? config.workingDirectory() : cwd.getText().trim());
		SessionRequest request = new SessionRequest(text, null, Paths.get(dir), config.characterInfo()
			? CharacterContext.instructions(CharacterFile.path()) : null);
		send.setEnabled(false);
		send.setText("…");
		actions.execute(() ->
		{
			try
			{
				AgentSession session = backend.get().start(request);
				SwingUtilities.invokeLater(() ->
				{
					composer.setText("");
					showError(" ");
					shown = new ArrayList<>(shown);
					shown.add(session);
					updatingPicker = true;
					sessions.addElement(session);
					sessions.setSelectedItem(session);
					updatingPicker = false;
					select(session.getId());
					pending = text;
					renderChat(true);
				});
			}
			catch (BackendException | RuntimeException e)
			{
				SwingUtilities.invokeLater(() -> showError(e.getMessage()));
			}
			finally
			{
				SwingUtilities.invokeLater(() ->
				{
					send.setText(selectedId == null ? "Start" : "Send");
					send.setEnabled(true);
				});
			}
		});
	}

	private void dismiss()
	{
		AgentSession selected = selectedSession();
		if (selected == null)
		{
			return;
		}
		int choice = JOptionPane.showConfirmDialog(this, "Stop and remove " + selected.getName() + "?",
			"Dismiss session", JOptionPane.OK_CANCEL_OPTION);
		if (choice == JOptionPane.OK_OPTION)
		{
			withSelected(id -> backend.get().stop(id));
		}
	}

	private interface BackendCall
	{
		void run(String id) throws BackendException;
	}

	private void withSelected(BackendCall call)
	{
		String id = selectedId;
		if (id == null)
		{
			showError("Pick a conversation first.");
			return;
		}
		actions.execute(() ->
		{
			try
			{
				call.run(id);
			}
			catch (BackendException | RuntimeException e)
			{
				SwingUtilities.invokeLater(() -> showError(e.getMessage()));
			}
		});
	}

	private static Component renderSession(AgentSession session, boolean selected)
	{
		JLabel label = new JLabel(session == null ? "New conversation"
			: "\u25CF " + session.getName());
		label.setOpaque(true);
		label.setBorder(new EmptyBorder(2, 4, 2, 4));
		label.setBackground(selected ? ColorScheme.DARKER_GRAY_HOVER_COLOR : ColorScheme.DARKER_GRAY_COLOR);
		label.setForeground(session == null ? Color.LIGHT_GRAY : colorFor(session.getStatus()));
		if (session != null)
		{
			label.setToolTipText(session.getStatus().name().toLowerCase() + " · " + session.getCwd());
		}
		return label;
	}

	private static Color colorFor(SessionStatus status)
	{
		switch (status)
		{
			case WORKING:
			case STARTING:
				return ColorScheme.PROGRESS_INPROGRESS_COLOR;
			case DONE:
				return ColorScheme.PROGRESS_COMPLETE_COLOR;
			case BLOCKED:
			case ERROR:
				return ColorScheme.PROGRESS_ERROR_COLOR;
			default:
				return Color.LIGHT_GRAY;
		}
	}

	/** Stacks bubbles bottom-up and wraps them to the viewport width. */
	private static final class ChatView extends JPanel implements Scrollable
	{
		private int rows;

		ChatView()
		{
			super(new GridBagLayout());
			setBackground(ColorScheme.DARK_GRAY_COLOR);
			setBorder(new EmptyBorder(4, 0, 4, 0));
		}

		@Override
		public void removeAll()
		{
			super.removeAll();
			rows = 0;
			GridBagConstraints filler = new GridBagConstraints();
			filler.gridy = rows++;
			filler.weighty = 1;
			add(new JLabel(), filler);
		}

		void addBubble(ChatMessage message)
		{
			boolean user = message.getRole() == ChatMessage.Role.USER;
			GridBagConstraints c = row();
			c.anchor = user ? GridBagConstraints.EAST : GridBagConstraints.WEST;
			c.insets = new Insets(3, user ? 24 : 0, 3, user ? 0 : 24);
			add(new Bubble(message.getText(), user ? USER_BUBBLE : AGENT_BUBBLE, () -> getWidth() - 24), c);
		}

		void addNote(String text)
		{
			JLabel note = new JLabel(text, SwingConstants.CENTER);
			note.setForeground(Color.GRAY);
			GridBagConstraints c = row();
			c.fill = GridBagConstraints.HORIZONTAL;
			c.insets = new Insets(6, 0, 6, 0);
			add(note, c);
		}

		private GridBagConstraints row()
		{
			GridBagConstraints c = new GridBagConstraints();
			c.gridy = rows++;
			c.weightx = 1;
			return c;
		}

		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction)
		{
			return visible.height - 16;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return getParent() != null && getParent().getHeight() > getPreferredSize().height;
		}
	}

	/** Selectable, wrapped text on a rounded background that shrinks to short messages. */
	private static final class Bubble extends JTextArea
	{
		private static final int ARC = 14;
		private final Color fill;
		private final IntSupplier maxWidth;

		Bubble(String text, Color fill, IntSupplier maxWidth)
		{
			super(text);
			this.fill = fill;
			this.maxWidth = maxWidth;
			setEditable(false);
			setLineWrap(true);
			setWrapStyleWord(true);
			setOpaque(false);
			setForeground(Color.WHITE);
			setBorder(new EmptyBorder(6, 9, 6, 9));
		}

		@Override
		public Dimension getPreferredSize()
		{
			FontMetrics fm = getFontMetrics(getFont());
			Insets in = getInsets();
			int natural = 0;
			for (String line : getText().split("\n", -1))
			{
				natural = Math.max(natural, fm.stringWidth(line));
			}
			int max = Math.max(40, maxWidth.getAsInt());
			int width = Math.min(max, natural + in.left + in.right + 2);
			View root = getUI().getRootView(this);
			root.setSize(width - in.left - in.right, Integer.MAX_VALUE);
			return new Dimension(width, (int) Math.ceil(root.getPreferredSpan(View.Y_AXIS)) + in.top + in.bottom);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
			g2.dispose();
			super.paintComponent(g);
		}
	}
}
