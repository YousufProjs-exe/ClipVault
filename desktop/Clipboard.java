import java.awt.Toolkit;
// import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;

public class Clipboard {
    private static String lastText = "";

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
        history.add(0, current);
        Main.refreshHistory();
        System.out.println("Copied: " + current);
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
}
