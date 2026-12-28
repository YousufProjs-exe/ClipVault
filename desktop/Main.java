import javax.swing.*;
import java.awt.*;
import java.awt.BorderLayout;

public class Main {
    
    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ClipVault");
            frame.setSize(900, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

            JLabel title = new JLabel("ClipVault");
            title.setFont(new Font("SansSerif", Font.BOLD, 25));

            JLabel description = new JLabel("Your clipboard history");
            description.setForeground(Color.GRAY);

            JPanel header = new JPanel(new BorderLayout());
            header.add(title, BorderLayout.NORTH);
            header.add(description, BorderLayout.SOUTH);

            JPanel history = new JPanel();
            history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));

            JPanel empty = new JPanel();
            empty.setForeground(Color.GRAY);
            empty.setAlignmentX(JPanel.CENTER_ALIGNMENT);

            history.add(Box.createVerticalGlue());
            history.add(empty);
            history.add(Box.createVerticalGlue());

            JScrollPane scrollPane = new JScrollPane(history);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());

            mainPanel.add(header, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            frame.add(mainPanel);
            frame.setVisible(true);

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
}
