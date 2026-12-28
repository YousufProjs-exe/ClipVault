import java.awt.Toolkit;
// import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;

public class Clipboard {
    private static String lastText = "";
    private static final int MAX_HISTORY = 100;

    public static String read() {
        try {
            java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            Transferable content = clipboard.getContents(null);

            if (content != null && content.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String) content.getTransferData(DataFlavor.stringFlavor);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void checkClipboard() {
        String current = read();

        if (current == null || current.isBlank() || current.equals(lastText)) {
            return;
        }

        lastText = current;
        synchronized (history) {
            history.remove(current);
            history.add(0, current);

            if (history.size() > MAX_HISTORY) {
                history.remove(history.size() - 1);
            }

            System.out.println("Copied: " + current);
        }

        Main.refreshHistory();
    }

    public static final java.util.List<String> history = new java.util.ArrayList<>();
    public static java.util.List<String> getHistory() {
        synchronized (history) {
            return new java.util.ArrayList<>(history);
        }
    }

    public static void delete(String item) {
        synchronized (history) {
            System.out.println("Deleted: " + item);
            history.remove(item);
        }
    }

    public static void clearHistory() {
        String current = read();

        synchronized (history) {
            history.clear();
            lastText = current;
        }

        Main.refreshHistory();
    }
}
