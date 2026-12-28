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
        System.out.println("Copied: " + current);
    }
}
