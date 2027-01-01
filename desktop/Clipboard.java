import java.io.*;
import java.nio.file.*;
import java.awt.Toolkit;
// import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.nio.file.StandardCopyOption;
import java.awt.datatransfer.Transferable;

public class Clipboard {

    private static String lastText = "";
    private static int maxHistory = java.util.prefs.Preferences.userNodeForPackage(Clipboard.class).getInt("maxHistory", 100);
    public static final java.util.Map<String, Long> timestamp = new java.util.HashMap<>();
    public static final java.util.Set<String> pinned = new java.util.HashSet<>();
    public static final Path HISTORY_FILE = Paths.get(System.getProperty("user.home"), ".clipvault", "history.txt");
    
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
            timestamp.put(current, System.currentTimeMillis());
            
            if (history.size() > maxHistory) {
                // history.remove(history.size() - 1);
                String removed = history.remove(history.size() - 1);
                timestamp.remove(removed);
                // pinned.clear();
                pinned.remove(removed);
            }
            
            System.out.println("Copied: " + current);
        }
        
        Main.refreshHistory();
        saveHistory();
    }
    
    public static final java.util.List<String> history = new java.util.ArrayList<>();
    public static java.util.List<String> getHistory() {
        synchronized (history) {
            return new java.util.ArrayList<>(history);
        }
    }
    
    public static void saveHistory() {
        Path tempFile = HISTORY_FILE.resolveSibling("history.tmp");

        try {
            Files.createDirectories(HISTORY_FILE.getParent());

            synchronized (history) {
                try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(tempFile))) {
                    out.writeInt(history.size());

                    for (String item : history) {
                        byte[] data = item.getBytes(java.nio.charset.StandardCharsets.UTF_8);

                        out.writeInt(data.length);
                        out.write(data);
                        out.writeLong(timestamp.getOrDefault(item, 0L));
                    }

                    out.writeInt(pinned.size());

                    for (String item : pinned) {
                        byte[] data = item.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                        out.writeInt(data.length);
                        out.write(data);
                    }
                }

                Files.move(tempFile, HISTORY_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadHistory() {
        if (!Files.exists(HISTORY_FILE)) {
            return;
        }

        try (DataInputStream in = new DataInputStream(
                Files.newInputStream(HISTORY_FILE))) {

            synchronized (history) {
                history.clear();
                timestamp.clear();

                int size = in.readInt();

                if (size < 0 || size > 1000) {
                    throw new IOException("Invalid clipboard history size");
                }

                for (int i = 0; i < size; i++) {
                    int length = in.readInt();

                    if (length < 0 || length > 10_000_000) {
                        throw new IOException("Invalid clipboard entry size");
                    }

                    byte[] data = new byte[length];
                    in.readFully(data);

                    String item = new String(data, java.nio.charset.StandardCharsets.UTF_8);
                    long time = in.readLong();

                    history.add(item);
                    timestamp.put(item, time);
                }

                pinned.clear();

                if (in.available() > 0) {
                    int pinCount = in.readInt();

                    if (pinCount < 0 || pinCount > maxHistory) {
                        throw new IOException("Invalid pinned item count");
                    }

                    for (int i = 0; i < pinCount; i++ ) {
                        int len = in.readInt();

                        if (len < 0 || len > 10_000_000) {
                            throw new IOException("Invalid pinned item size");
                        }

                        byte[] data = new byte[len];
                        in.readFully(data);

                        pinned.add(new String(data, java.nio.charset.StandardCharsets.UTF_8));
                        
                    }
                }

                lastText = read();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void delete(String item) {
        synchronized (history) {
            System.out.println("Deleted: " + item);
            history.remove(item);
            timestamp.remove(item);
            pinned.remove(item);
        }
        saveHistory();
    }

    public static boolean update(String oldText, String newText) {
        if (newText == null || newText.isBlank()) {
            return false;
        }

        newText = newText.trim();

        synchronized (history) {
            if (!history.contains(oldText)) {
                return false;  
            }

            if (oldText.equals(newText)) {
                return true;    
            }

            int index = history.indexOf(oldText);
            boolean wasPinned = pinned.remove(oldText);

            history.remove(oldText);
            timestamp.remove(oldText);

            history.remove(newText);
            timestamp.remove(newText);

            history.add(Math.min(index, history.size()), newText);
            timestamp.put(newText, System.currentTimeMillis());

            // pinned.add(oldText);
            if (wasPinned) {
                pinned.add(newText);
            }

            System.out.println("Edit:" + oldText + " to " + newText);
        }

        saveHistory();
        return true;
    }

    public static int getMaxHistory() {
        return maxHistory;
    }

    public static void setMaxHistory(int limit) {
        if (limit < 10 || limit > 1000) {
            return;
        }

        synchronized (history) {
            maxHistory = limit;

            while (history.size() > maxHistory) {
                String removed = history.remove(history.size() - 1);
                timestamp.remove(removed);
                pinned.remove(removed);
            }
        }

        java.util.prefs.Preferences.userNodeForPackage(Clipboard.class).putInt("maxHistory", maxHistory);
        saveHistory();
    }

    public static void clearHistory() {
        String current = read();

        synchronized (history) {
            history.clear();
            timestamp.clear();
            pinned.clear();
            lastText = current;

            System.out.println("Cleared All");
        }

        Main.refreshHistory();
        saveHistory();
    }

    public static boolean isPinned(String item) {
        synchronized (history) {
            return pinned.contains(item);
        }
    }
    public static void togglePin(String item) {
        synchronized (history) {
            if (!pinned.remove(item)) {
                pinned.add(item);
            }
        }

        System.out.println("Pin/Unpin:" + item);
        saveHistory();
    }

}
