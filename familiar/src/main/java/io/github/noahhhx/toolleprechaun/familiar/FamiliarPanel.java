package io.github.noahhhx.toolleprechaun.familiar;

import io.github.noahhhx.toolleprechaun.familiar.backend.AgentBackend;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class FamiliarPanel extends PluginPanel
{
	private static final int PREVIEW_LINES = 40;

	private final FamiliarConfig config;
	private final ExecutorService executor;
	private final Supplier<AgentBackend> backend;

	private final JTextArea prompt = new JTextArea(4, 1);
	private final JTextField name = new JTextField();
	private final JTextField cwd = new JTextField();
	private final DefaultListModel<AgentSession> model = new DefaultListModel<>();
	private final JList<AgentSession> list = new JList<>(model);
	private final JTextArea preview = new JTextArea(12, 1);
	private final JTextField reply = new JTextField();
	private final JLabel status = new JLabel(" ");
	private boolean updatingList;
	private boolean refreshError;
	private volatile String selectedId;

	public FamiliarPanel(FamiliarConfig config, ExecutorService executor, Supplier<AgentBackend> backend)
	{
		this.config = config;
		this.executor = executor;
		this.backend = backend;
		setLayout(new BorderLayout(0, 6));
		setBorder(new EmptyBorder(8, 8, 8, 8));

		prompt.setLineWrap(true);
		prompt.setWrapStyleWord(true);
		cwd.setToolTipText("Working directory (default: " + config.workingDirectory() + ")");
		name.setToolTipText("Optional session name");
		prompt.setToolTipText("Prompt for a new agent session");
		JButton summon = new JButton("Summon");
		summon.addActionListener(e -> summon());

		JPanel top = new JPanel(new BorderLayout(0, 4));
		top.add(new JScrollPane(prompt), BorderLayout.CENTER);
		JPanel fields = new JPanel(new GridLayout(3, 1, 0, 4));
		fields.add(labelled("Name", name));
		fields.add(labelled("Dir", cwd));
		fields.add(summon);
		top.add(fields, BorderLayout.SOUTH);

		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setCellRenderer((l, session, index, selected, focus) -> renderCell(session, selected));
		list.addListSelectionListener(e ->
		{
			if (!e.getValueIsAdjusting() && !updatingList)
			{
				AgentSession selected = list.getSelectedValue();
				selectedId = selected == null ? null : selected.getId();
				preview.setText("");
				executor.execute(this::refreshPreview);
			}
		});
		JScrollPane listScroll = new JScrollPane(list);
		listScroll.setPreferredSize(new Dimension(0, 120));

		preview.setEditable(false);
		preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
		JButton send = new JButton("Send");
		send.addActionListener(e -> sendReply());
		reply.addActionListener(e -> sendReply());
		JPanel replyRow = new JPanel(new BorderLayout(4, 0));
		replyRow.add(reply, BorderLayout.CENTER);
		replyRow.add(send, BorderLayout.EAST);
		JButton open = new JButton("Open");
		open.setToolTipText("Show the session in the backend's own UI");
		open.addActionListener(e -> withSelected(id -> backend.get().reveal(id)));
		JButton dismiss = new JButton("Dismiss");
		dismiss.addActionListener(e -> dismiss());
		JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
		buttons.add(open);
		buttons.add(dismiss);

		JPanel detail = new JPanel(new BorderLayout(0, 4));
		detail.add(new JScrollPane(preview), BorderLayout.CENTER);
		JPanel actions = new JPanel(new GridLayout(2, 1, 0, 4));
		actions.add(replyRow);
		actions.add(buttons);
		detail.add(actions, BorderLayout.SOUTH);

		JPanel middle = new JPanel(new BorderLayout(0, 6));
		middle.add(listScroll, BorderLayout.NORTH);
		middle.add(detail, BorderLayout.CENTER);

		add(top, BorderLayout.NORTH);
		add(middle, BorderLayout.CENTER);
		add(status, BorderLayout.SOUTH);
	}

	void showSessions(List<AgentSession> sessions)
	{
		String selected = selectedId;
		boolean found = false;
		updatingList = true;
		model.clear();
		for (AgentSession session : sessions)
		{
			model.addElement(session);
			if (session.getId().equals(selected))
			{
				list.setSelectedIndex(model.size() - 1);
				found = true;
			}
		}
		updatingList = false;
		if (!found)
		{
			selectedId = null;
		}
		if (refreshError)
		{
			showError(" ");
		}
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

	void refreshPreview()
	{
		String id = selectedId;
		if (id == null)
		{
			return;
		}
		try
		{
			String text = backend.get().read(id, PREVIEW_LINES);
			SwingUtilities.invokeLater(() ->
			{
				if (id.equals(selectedId))
				{
					preview.setText(text);
					preview.setCaretPosition(preview.getDocument().getLength());
				}
			});
		}
		catch (BackendException e)
		{
			SwingUtilities.invokeLater(() -> showError(e.getMessage()));
		}
	}

	private void summon()
	{
		String text = prompt.getText().trim();
		if (text.isEmpty())
		{
			showError("Enter a prompt first.");
			return;
		}
		String dir = cwd.getText().trim().isEmpty() ? config.workingDirectory() : cwd.getText().trim();
		SessionRequest request = new SessionRequest(text, name.getText().trim(), Paths.get(dir));
		executor.execute(() ->
		{
			try
			{
				backend.get().start(request);
				SwingUtilities.invokeLater(() ->
				{
					prompt.setText("");
					name.setText("");
					showError(" ");
				});
			}
			catch (BackendException | RuntimeException e)
			{
				SwingUtilities.invokeLater(() -> showError(e.getMessage()));
			}
		});
	}

	private void sendReply()
	{
		String text = reply.getText().trim();
		if (text.isEmpty())
		{
			return;
		}
		withSelected(id ->
		{
			backend.get().send(id, text);
			SwingUtilities.invokeLater(() -> reply.setText(""));
		});
	}

	private void dismiss()
	{
		AgentSession selected = list.getSelectedValue();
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
			showError("Select a session first.");
			return;
		}
		executor.execute(() ->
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

	private static JPanel labelled(String label, Component field)
	{
		JPanel row = new JPanel(new BorderLayout(4, 0));
		JLabel l = new JLabel(label);
		l.setPreferredSize(new Dimension(44, 0));
		row.add(l, BorderLayout.WEST);
		row.add(field, BorderLayout.CENTER);
		return row;
	}

	private static Component renderCell(AgentSession session, boolean selected)
	{
		JLabel label = new JLabel(session.getName() + "  [" + session.getStatus().name().toLowerCase() + "]");
		label.setOpaque(true);
		label.setBorder(new EmptyBorder(2, 4, 2, 4));
		label.setBackground(selected ? ColorScheme.DARKER_GRAY_HOVER_COLOR : ColorScheme.DARKER_GRAY_COLOR);
		label.setForeground(colorFor(session.getStatus()));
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
}
