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
    
    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ClipVault");
            frame.setSize(900, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
            // mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
            // JPanel mainPanel = new JPanel(new BorderLayout(0, 18));
            mainPanel.setBackground(new Color(30, 30, 30));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

            JLabel title = new JLabel("ClipVault");
            title.setForeground(new Color(220, 220, 220));
            title.setFont(new Font("SansSerif", Font.BOLD, 25));

            JLabel description = new JLabel("Your clipboard history");
            description.setForeground(new Color(150, 150, 150));

            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(new Color(37, 37, 38));

            JPanel heading = new JPanel(new BorderLayout());
            heading.setBackground(new Color(37, 37, 38));
            heading.add(title, BorderLayout.NORTH);
            heading.add(description, BorderLayout.SOUTH);

            searchField = new JTextField();
            searchField.setBackground(new Color(55, 55, 55));
            searchField.setForeground(new Color(220, 220, 220));
            searchField.setCaretColor(new Color(220, 220, 220));
            searchField.setSelectionColor(new Color(65, 65, 65));
            searchField.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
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
            searchField.setPreferredSize(new Dimension(240, 32));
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

            JButton clearButton = new JButton("Clear ALL");
            clearButton.setFocusable(false); //hm

            clearButton.addActionListener(e -> { 
                Clipboard.clearHistory();
                // refreshHistory(); - doing in method itslef :saves time lol
            });
            
            JButton pinnedFilter = new JButton("Show Pinned");
            pinnedFilter.setFocusable(false); //hm
            
            pinnedFilter.addActionListener(e -> {
                showPinnedOnly = !showPinnedOnly;
                pinnedFilter.setText(showPinnedOnly ? "Show All" : "Pinned Only");
                refreshHistory();
            });

            // for both clr and pin (BUTTONS) 
            Color buttonBG = new Color(55, 55, 55);
            // Color buttonBG = new Color(65, 65, 65);
            Color foreground = new Color(220, 220, 220);
            Color border = new Color(65, 65, 65);
            for (JButton button : new JButton[]{clearButton, pinnedFilter}) {
                button.setBackground(buttonBG);
                button.setForeground(foreground);
                button.setBorder(BorderFactory.createLineBorder(border));
                button.setFocusable(false); //-hm
                button.setOpaque(true); 
            }
            
            JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
            searchPanel.add(searchField, BorderLayout.CENTER);
            searchPanel.add(pinnedFilter, BorderLayout.EAST);
            
            header.add(heading, BorderLayout.CENTER);
            header.add(clearButton, BorderLayout.EAST);
            header.add(searchPanel, BorderLayout.SOUTH);

            Clipboard.loadHistory();

            history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
            history.setBackground(new Color(30, 30, 30));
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
            empty.setForeground(new Color(150, 150, 150));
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
            scrollPane.setBackground(new Color(30, 30, 30));
            scrollPane.getViewport().setBackground(new Color(30, 30, 30));
            scrollPane.getVerticalScrollBar().setBackground(new Color(37, 37, 38));

            mainPanel.add(header, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            frame.add(mainPanel);
            frame.setVisible(true);
            new javax.swing.Timer(60000, e -> updateTS()).start();
            refreshHistory();

            new Thread(() -> {
                while (true) {
                    Clipboard.checkClipboard();

                    try {
                        Thread.sleep(500);
                    }
                    catch (InterruptedException e) {
                        break;
                    }
                }
            }).start();
        });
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
                empty.setText(searchField.getText().trim().isEmpty() ? "No Clipboard item yet" : "No matching clipboard items"); 
                empty.setAlignmentX(Component.CENTER_ALIGNMENT);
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
                        JLabel section = new JLabel(itemPinned ? "Pinned" : "History");
                        
                        section.setFont(new Font("SansSerif", Font.BOLD, 15));
                        // section.setForeground(Color.GRAY);
                        section.setForeground(new Color(150, 150, 150));
                        section.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
                        section.setAlignmentX(Component.LEFT_ALIGNMENT);

                        history.add(section);
                        // previousPinned = item;
                        previousPinned = itemPinned;
                    }
                    JTextArea text = new JTextArea(item);
                    text.setLineWrap(true);
                    text.setWrapStyleWord(true);
                    text.setEditable(false);
                    text.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    text.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
                    text.setBackground(new Color(55, 55, 55));
                    text.setForeground(new Color(220, 220, 220));
                    text.setCaretColor(new Color(220, 220, 220));

                    text.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (e.getClickCount() == 2) {
                                java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(item);

                                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                            }
                        }
                    });

                    JButton copyButton = new JButton("Copy");
                    copyButton.setFocusable(false);

                    copyButton.addActionListener(e -> {
                        java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(item);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                    });

                    JButton deleteButton = new JButton("Delete");
                    deleteButton.setFocusable(false);

                    deleteButton.addActionListener(e -> {
                        Clipboard.delete(item);
                        refreshHistory();
                    });

                    JMenuItem pinItem = new JMenuItem(Clipboard.isPinned(item) ? "Unpin" : "Pin");
                    pinItem.addActionListener(e -> {
                        Clipboard.togglePin(item);
                        refreshHistory();
                    });

                    // JButton pinButton = new JButton("pin");
                    JButton pinButton = new JButton(Clipboard.isPinned(item) ? "Unpin" : "Pin");
                    pinButton.setFocusable(false);
                    pinButton.addActionListener(e -> {
                        Clipboard.togglePin(item);
                        refreshHistory();
                    });

                    // for freq buttons 
                    Color buttonBG = new Color(55, 55, 55);
                    Color buttonFG = new Color(220, 220, 220);
                    Color buttonBorder = new Color(65, 65, 65);
                    for (JButton button : new JButton[]{pinButton, copyButton, deleteButton}) {
                        button.setBackground(buttonBG);
                        button.setForeground(buttonFG);
                        button.setBorder(BorderFactory.createLineBorder(buttonBorder));
                        button.setFocusable(false);
                        button.setOpaque(true);
                    }

                    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                    actions.setBackground(new Color(37, 37, 38));
                    actions.add(pinButton);
                    actions.add(copyButton);
                    actions.add(deleteButton);

                    JPanel entry = new JPanel(new BorderLayout(12, 0));
                    entry.setBackground(new Color(37, 37, 38));
                    entry.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)), BorderFactory.createEmptyBorder(8, 8, 8, 8)));

                    JPanel content = new JPanel(new BorderLayout(0, 5));
                    JLabel time = new JLabel(RelativeTime(Clipboard.timestamp.getOrDefault(item, 0L)));
                    
                    time.setForeground(new Color(150, 150, 150));
                    time.setFont(new Font("SansSerif",  Font.PLAIN, 11));

                    content.setBackground(new Color(37, 37, 38));
                    content.add(text, BorderLayout.CENTER);
                    content.add(time, BorderLayout.SOUTH);
                    
                    entry.add(content, BorderLayout.CENTER);
                    // entry.add(text, BorderLayout.CENTER);
                    entry.add(actions, BorderLayout.EAST);

                    JPopupMenu menu = new JPopupMenu();
                    menu.setBackground(new Color(37, 37, 38));
                    menu.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));

                    JMenuItem copyItem =new JMenuItem("Copy");
                    copyItem.addActionListener(e -> {
                        java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(item);

                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                    });

                    JMenuItem deleteItem = new JMenuItem("Delete");
                    deleteItem.addActionListener(e -> {
                        Clipboard.delete(item);
                        refreshHistory();
                    });

                    for (JMenuItem Mitems : new JMenuItem[]{copyItem, pinItem, deleteItem}) {
                        Mitems.setBackground(new Color(55, 55, 55));
                        Mitems.setForeground(new Color(220, 220, 220));
                        Mitems.setOpaque(true);
                    }

                    menu.add(copyItem);
                    menu.add(pinItem);
                    menu.add(deleteItem);

                    entry.setComponentPopupMenu(menu);
                    text.setComponentPopupMenu(menu);

                    history.add(entry);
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
            return (sec / 60) + "minutes ago";
        }
        if (sec < 86400) {
            return (sec / 3600) + "hours ago";
        }

        return (sec / 86400) + "days ago";
    }

    public static void updateTS() {
        for (Component component : history.getComponents()) {
            if (component instanceof JPanel entry) {
                JPanel content = (JPanel) entry.getComponent(0);
                JLabel time = (JLabel) content.getComponent(1);
                JTextArea text = (JTextArea) content.getComponent(0);
                String item = text.getText();

                time.setText(RelativeTime(Clipboard.timestamp.getOrDefault(item, 0L)));
            }
        }
    }

}
