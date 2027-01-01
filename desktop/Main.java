
import javax.sound.sampled.Clip;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.security.PublicKey;
import java.sql.Time;
import java.util.Timer;

public class Main {

    private static JPanel history = new JPanel();
    private static JLabel empty;
    private static JTextField searchField;
    private static boolean showPinnedOnly = false;
    private static volatile boolean monitoringEnabled = true;
    private static  boolean clearOnExit = false;
    private static final java.util.prefs.Preferences settings = java.util.prefs.Preferences.userNodeForPackage(Main.class);

    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ClipVault");
            ImageIcon appIcon = new ImageIcon(Main.class.getResource("/ClipVault.png"));
            frame.setIconImage(appIcon.getImage());
            System.out.println("Icon loaded: " + (appIcon.getIconWidth() > 0));
            frame.setSize(900, 600);
            frame.setMinimumSize(new Dimension(700, 450));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    if (clearOnExit) {
                        Clipboard.clearHistory();
                    }
                }
            });
            frame.setLocationRelativeTo(null);

            clearOnExit = settings.getBoolean("clearOnExit", false);

            Color background = new Color(30, 30, 30);
            Color panel = new Color(37, 37, 38);
            Color foreground = new Color(220, 220, 220);
            Color button = new Color(55, 55, 55);
            Color border = new Color(65, 65, 65);
            Color muted = new Color(150, 150, 150);

            JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
            // mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
            // JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
            mainPanel.setBackground(background);
            mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

            JLabel title = new JLabel("ClipVault");
            title.setForeground(foreground);
            title.setFont(new Font("SansSerif", Font.BOLD, 26));

            JLabel description = new JLabel("Your clipboard history");
            description.setForeground(muted);
            description.setFont(new Font("SansSerif", Font.PLAIN, 13));

            JPanel header = new JPanel();
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            header.setBackground(background);
            
            JPanel heading = new JPanel(new BorderLayout());
            heading.setBackground(background);
            heading.add(title, BorderLayout.NORTH);
            heading.add(description, BorderLayout.SOUTH);
            
            searchField = new JTextField();
            searchField.setBackground(button);
            searchField.setForeground(foreground);
            searchField.setCaretColor(foreground);
            searchField.setSelectionColor(new Color(75, 75, 75));
            searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
            searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            searchField.getInputMap().put(KeyStroke.getKeyStroke("ESCAPE"), "clearSearch");
            searchField.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control F"), "focusSearch");
            searchField.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control shift P"), "togglePinned");
            searchField.getActionMap().put("clearSearch", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    searchField.setText("");
                    searchField.transferFocus();
                }
            });
            searchField.getActionMap().put("focusSearch", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    searchField.requestFocusInWindow();
                    searchField.selectAll();
                }
            });
            searchField.getActionMap().put("togglePinned", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    showPinnedOnly = !showPinnedOnly;
                    refreshHistory();
                }
            });
            searchField.setPreferredSize(new Dimension(240, 38));
            searchField.setToolTipText("Search through Clipboard");
            
            searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    refreshHistory();
                }
                
                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    refreshHistory();
                }
                
                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    refreshHistory();
                }
            });
            
            JButton clearButton = new JButton("Clear All");
            clearButton.setFocusable(false); //hm
            
            clearButton.addActionListener(e -> { 
                Clipboard.clearHistory();
                // refreshHistory(); - doing in method itslef :saves time lol
            });
            
            JButton settingsButton = new JButton("\u2699");
            settingsButton.setFocusable(false);
            settingsButton.addActionListener(e -> openSettings(frame));
            
            JButton pinnedFilter = new JButton("Pinned Only");
            pinnedFilter.setFocusable(false); //hm
            
            pinnedFilter.addActionListener(e -> {
                showPinnedOnly = !showPinnedOnly;
                pinnedFilter.setText(showPinnedOnly ? "Show All" : "Pinned Only");
                refreshHistory();
            });
            
            // for both clr and pin (BUTTONS) 
            Color buttonBG = new Color(55, 55, 55);
            // Color buttonBG = new Color(65, 65, 65);
            Color foregroundColor = new Color(220, 220, 220);
            Color borderColor = new Color(65, 65, 65);
            for (JButton Ibutton : new JButton[]{clearButton, settingsButton, pinnedFilter}) {
                Ibutton.setBackground(buttonBG);
                Ibutton.setForeground(foregroundColor);
                Ibutton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(borderColor),
                    BorderFactory.createEmptyBorder(7, 13, 7, 13)
                ));
                Ibutton.setFont(new Font("SansSerif", Font.PLAIN, 12));
                Ibutton.setFocusable(false); //-hm
                Ibutton.setOpaque(true); 
            }
            
            JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
            searchPanel.setBackground(background);
            searchPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
            searchPanel.add(searchField, BorderLayout.CENTER);
            searchPanel.add(pinnedFilter, BorderLayout.EAST);
            
            JPanel topBar = new JPanel(new BorderLayout(12, 0));
            topBar.setBackground(background);
            topBar.add(heading, BorderLayout.CENTER);
            // topBar.add(clearButton, BorderLayout.EAST);
            
            header.add(topBar);
            header.add(searchPanel);
            
            Clipboard.loadHistory();
            
            history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
            history.setBackground(background);
            history.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control shift DELETE"), "clearHistory");
            history.getActionMap().put("clearHistory", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    int choice = JOptionPane.showConfirmDialog(frame, "Clear all clipboard history?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
                    
                    if (choice == JOptionPane.YES_OPTION) {
                        Clipboard.clearHistory();
                    }
                }
            });
            
            empty = new JLabel("No clpboard item yet - copy something!");
            empty.setForeground(muted);
            empty.setFont(new Font("SansSerif", Font.PLAIN, 14));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            history.add(Box.createVerticalGlue());
            history.add(empty);
            history.add(Box.createVerticalGlue());
            
            // history = new JPanel();
            // history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
            
            // JPanel history = new JPanel();
            // history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
            
            // JPanel empty = new JPanel();
            // empty.setForeground(Color.GRAY);
            // empty.setAlignmentX(JPanel.CENTER_ALIGNMENT);
            
            // history.add(Box.createVerticalGlue());
            // history.add(empty);
            // history.add(Box.createVerticalGlue());
            
            JScrollPane scrollPane = new JScrollPane(history);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setBackground(background);
            scrollPane.getViewport().setBackground(background);
            scrollPane.getVerticalScrollBar().setBackground(panel);
            scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
            scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
            
            JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            headerActions.setBackground(background);
            headerActions.add(settingsButton);
            headerActions.add(clearButton);
            topBar.add(headerActions, BorderLayout.EAST);
            
            mainPanel.add(header, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            
            frame.add(mainPanel);
            frame.setVisible(true);
            new javax.swing.Timer(60000, e -> updateTS()).start();
            refreshHistory();
            
            new Thread(() -> {
                while (true) {
                    if (monitoringEnabled) {
                        Clipboard.checkClipboard();
                    }
                    
                    try {
                        Thread.sleep(500);
                    }
                    catch (InterruptedException e) {
                        break;
                    }
                }
            }, "ClipVault-Monitor").start();
        });
    }

    private static void openSettings(JFrame frame) {
        Color bg = new Color(30, 30, 30);
        Color panel = new Color(37, 37, 38);
        Color fg = new Color(220, 220, 220);
        Color muted = new Color(150, 150, 150);

        JDialog dialog = new JDialog(frame, "Settings", true);
        dialog.setSize(420, 320);
        dialog.setLocationRelativeTo(frame);
        dialog.setResizable(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(bg);
        content.setForeground(fg);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // JButton settingsButton = new JButton("\u2699");
        JLabel heading = new JLabel("\u2699 Settings");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(fg);
        
        JLabel description = new JLabel("Manage how you want ClipVault - your clipboard");
        description.setFont(new Font("SansSerif", Font.PLAIN, 12));
        description.setForeground(muted);

        JLabel historyLabel = new JLabel("Maximum history items");
        historyLabel.setForeground(fg);
        historyLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JSpinner historyLimit = new JSpinner(new SpinnerNumberModel(Clipboard.getMaxHistory(), 10, 1000, 10));

        JCheckBox monitoring = new JCheckBox("Enable Clipboard monitoring");
        monitoring.setSelected(monitoringEnabled);
        monitoring.setBackground(bg);
        monitoring.setForeground(fg);
        monitoring.setFocusable(false);

        JCheckBox clearExit = new JCheckBox("Clear history when Clipvault exits");
        clearExit.setSelected(clearOnExit);
        clearExit.setBackground(bg);
        clearExit.setForeground(fg);
        clearExit.setFocusable(false);

        JButton saveButton = new JButton("Save");
        saveButton.setBackground(bg);
        saveButton.setForeground(fg);
        saveButton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)), BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        saveButton.setFocusable(false);
        saveButton.addActionListener(e -> {
            Clipboard.setMaxHistory((Integer) historyLimit.getValue());
            monitoringEnabled = monitoring.isSelected();
            clearOnExit = clearExit.isSelected();
            
            settings.putBoolean("clearOnExit", clearOnExit);

            dialog.dispose();
            refreshHistory();
        });

        JPanel limitPanel = new JPanel(new BorderLayout(10, 0));
        limitPanel.setBackground(bg);
        limitPanel.add(historyLabel, BorderLayout.CENTER);
        limitPanel.add(historyLimit, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setBackground(bg);
        buttonPanel.add(saveButton);

        content.add(heading);
        content.add(Box.createVerticalStrut(5));
        content.add(description);
        content.add(Box.createVerticalStrut(25));
        content.add(limitPanel);
        content.add(Box.createVerticalStrut(18));
        content.add(monitoring);
        content.add(Box.createVerticalStrut(10));
        content.add(clearExit);
        content.add(Box.createVerticalGlue());
        content.add(buttonPanel);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }
    
    public static void refreshHistory() { 
        SwingUtilities.invokeLater(() -> {
            history.removeAll();

            java.util.List<String> items = Clipboard.getHistory();
            items.sort((a, b) -> Boolean.compare(Clipboard.isPinned(b), Clipboard.isPinned(a)));
            String query = searchField.getText().trim().toLowerCase();
            // items.removeIf(item -> !item.toLowerCase().contains(query));
            items.removeIf(item -> 
                !item.toLowerCase().contains(query) || (showPinnedOnly && !Clipboard.isPinned(item))
            );

            if (items.isEmpty()) {
                empty.setText(searchField.getText().trim().isEmpty() ? "No clipboard items yet — copy something!" : "No matching clipboard items"); 
                empty.setAlignmentX(Component.CENTER_ALIGNMENT);
                empty.setFont(new Font("SansSerif", Font.PLAIN, 14));
                history.add(Box.createVerticalGlue());
                history.add(empty);
                history.add(Box.createVerticalGlue());
            }
            // else {
            //     for(String item : items) {
            else {
                Boolean previousPinned = null;
                for (String item : items ) {
                    boolean itemPinned = Clipboard.isPinned(item);
                    if (previousPinned == null || previousPinned != itemPinned) {
                        JLabel section = new JLabel(itemPinned ? "PINNED" : "HISTORY");

                        section.setFont(new Font("SansSerif", Font.BOLD, 11));
                        // section.setForeground(Color.GRAY);
                        section.setForeground(new Color(150, 150, 150));
                        section.setBorder(BorderFactory.createEmptyBorder(15, 2, 9, 0));
                        section.setAlignmentX(Component.LEFT_ALIGNMENT);

                        history.add(section);
                        // previousPinned = item;
                        previousPinned = itemPinned;
                    }

                    JTextArea text = new JTextArea(item);
                    text.setLineWrap(true);
                    text.setWrapStyleWord(true);
                    text.setEditable(false);
                    text.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    text.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
                    text.setBackground(new Color(37, 37, 38));
                    text.setForeground(new Color(220, 220, 220));
                    text.setCaretColor(new Color(220, 220, 220));
                    text.setRows(3);

                    text.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (e.getClickCount() == 2) {
                                java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(item);

                                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                            }
                        }
                    });

                    JPopupMenu menu = new JPopupMenu();
                    menu.setBackground(new Color(37, 37, 38));
                    menu.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));

                    JMenuItem pinItem = new JMenuItem(Clipboard.isPinned(item) ? "Unpin" : "Pin");
                    pinItem.addActionListener(e -> {
                        Clipboard.togglePin(item);
                        refreshHistory();
                    });

                    JMenuItem editItem = new JMenuItem("Edit");
                    editItem.addActionListener(e -> {
                        JTextArea editor = new JTextArea(item, 10, 40);
                        editor.setLineWrap(true);
                        editor.setWrapStyleWord(true);
                        editor.setFont(new Font("SansSerif", Font.PLAIN, 13));
                        editor.setBackground(new Color(37, 37, 38));
                        editor.setForeground(new Color(220, 220, 220));
                        editor.setCaretColor(new Color(220, 220, 220));
                        editor.setSelectionColor(new Color(75, 75, 75));
                        editor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

                        JScrollPane editorScroll = new JScrollPane(editor);
                        editorScroll.setPreferredSize(new Dimension(450, 220));

                        int choice = JOptionPane.showConfirmDialog(history, editorScroll, "Edit Item?", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                        if (choice == JOptionPane.OK_OPTION) {
                            if (Clipboard.update(item, editor.getText())) {
                                refreshHistory();
                            }
                        }
                    });

                    JMenuItem copyItem = new JMenuItem("Copy");
                    copyItem.addActionListener(e -> {
                        java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(item);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                    });

                    JMenuItem deleteItem = new JMenuItem("Delete");
                    deleteItem.addActionListener(e -> {
                        Clipboard.delete(item);
                        refreshHistory();
                    });

                    for (JMenuItem Mitems : new JMenuItem[]{pinItem, editItem, copyItem, deleteItem}) {
                        Mitems.setBackground(new Color(55, 55, 55));
                        Mitems.setForeground(new Color(220, 220, 220));
                        Mitems.setOpaque(true);
                        menu.add(Mitems);
                    }

                    JButton menuButton = new JButton("⋯");
                    menuButton.setFocusable(false);
                    menuButton.setToolTipText("More actions");
                    menuButton.setFont(new Font("SansSerif", Font.BOLD, 19));
                    menuButton.setBackground(new Color(55, 55, 55));
                    menuButton.setForeground(new Color(220, 220, 220));
                    menuButton.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(65, 65, 65)),
                        BorderFactory.createEmptyBorder(2, 10, 4, 10)
                    ));
                    menuButton.setOpaque(true);

                    menuButton.addActionListener(e -> menu.show(menuButton, 0, menuButton.getHeight()));

                    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
                    actions.setBackground(new Color(37, 37, 38));
                    actions.add(menuButton);

                    JPanel content = new JPanel(new BorderLayout(0, 7));
                    content.setBackground(new Color(37, 37, 38));
                    JLabel time = new JLabel(RelativeTime(Clipboard.timestamp.getOrDefault(item, 0L)));

                    time.setForeground(new Color(150, 150, 150));
                    time.setFont(new Font("SansSerif", Font.PLAIN, 11));

                    content.add(text, BorderLayout.CENTER);
                    content.add(time, BorderLayout.SOUTH);

                    JPanel entry = new JPanel(new BorderLayout(14, 0));
                    entry.setBackground(new Color(37, 37, 38));
                    entry.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(65, 65, 65)),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                    ));

                    entry.add(content, BorderLayout.CENTER);
                    // entry.add(text, BorderLayout.CENTER);
                    entry.add(actions, BorderLayout.EAST);

                    entry.setComponentPopupMenu(menu);
                    text.setComponentPopupMenu(menu);

                    entry.setAlignmentX(Component.LEFT_ALIGNMENT);
                    entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

                    history.add(entry);
                    history.add(Box.createVerticalStrut(8));
                }
            }

            history.revalidate();
            history.repaint();
        });
    }

    private static String RelativeTime(long timestamp) {
        if (timestamp == 0) {
            return "Time unavailable";
        }

        long sec = (System.currentTimeMillis() - timestamp) / 1000;

        if (sec < 60) {
            return "Just now";
        }
        if (sec < 3600) {
            return (sec / 60) + " minutes ago";
        }
        if (sec < 86400) {
            return (sec / 3600) + " hours ago";
        }

        return (sec / 86400) + " days ago";
    }

    public static void updateTS() {
        for (Component component : history.getComponents()) {
            if (component instanceof JPanel entry) {
                if (entry.getLayout() instanceof BorderLayout) {
                    Component contentComponent = ((BorderLayout) entry.getLayout()).getLayoutComponent(BorderLayout.CENTER);

                    if (contentComponent instanceof JPanel content) {
                        Component textComponent = ((BorderLayout) content.getLayout()).getLayoutComponent(BorderLayout.CENTER);
                        Component timeComponent = ((BorderLayout) content.getLayout()).getLayoutComponent(BorderLayout.SOUTH);

                        if (textComponent instanceof JTextArea text && timeComponent instanceof JLabel time) {
                            String item = text.getText();
                            time.setText(RelativeTime(Clipboard.timestamp.getOrDefault(item, 0L)));
                        }
                    }
                }
            }
        }
    }

}
