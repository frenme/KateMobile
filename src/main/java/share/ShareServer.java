package share;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ShareServer {
    static final int DEFAULT_MAX = 8 * 1024 * 1024;
    private final int port;
    private final File root;
    int maxBytes;

    public ShareServer(int port, File root) {
        this.port = port;
        this.root = root;
        this.maxBytes = DEFAULT_MAX;
    }

    ServerSocket listen() throws IOException {
        if (!root.isDirectory() && !root.mkdirs()) {
            throw new IOException("cannot create storage");
        }
        return new ServerSocket(port);
    }

    void acceptLoop(ServerSocket listening) throws IOException {
        while (true) {
            final Socket socket = listening.accept();
            new Thread(new Runnable() {
                public void run() {
                    handle(socket);
                }
            }).start();
        }
    }

    void handle(Socket socket) {
        try {
            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();
            String line = LineIO.readLine(in);
            if (line == null) {
                return;
            }
            if ("LIST".equals(line)) {
                doList(out);
            } else if (line.startsWith("PUT ")) {
                doPut(in, out, line.substring(4));
            } else if (line.startsWith("GET ")) {
                doGet(out, line.substring(4).trim());
            } else {
                LineIO.writeLine(out, "ERR command");
            }
        } catch (Exception ex) {
            try {
                LineIO.writeLine(socket.getOutputStream(), "ERR " + ex.getMessage());
            } catch (IOException ignored) {
                return;
            }
        } finally {
            close(socket);
        }
    }

    private void doList(OutputStream out) throws IOException {
        List<File> only = listFiles();
        if (only.isEmpty()) {
            LineIO.writeLine(out, "ERR empty");
            return;
        }
        LineIO.writeLine(out, "OK " + only.size());
        for (int i = 0; i < only.size(); i++) {
            File file = only.get(i);
            LineIO.writeLine(out, "FILE " + file.getName() + " " + file.length());
        }
        LineIO.writeLine(out, "END");
    }

    private List<File> listFiles() {
        File[] files = root.listFiles();
        List<File> only = new ArrayList<File>();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                if (files[i].isFile() && !files[i].getName().startsWith(".")) {
                    only.add(files[i]);
                }
            }
        }
        Collections.sort(only, new Comparator<File>() {
            public int compare(File left, File right) {
                return left.getName().compareTo(right.getName());
            }
        });
        return only;
    }


    private void doPut(InputStream in, OutputStream out, String text) throws IOException {
        String[] parts = text.split(" ");
        if (parts.length != 2) {
            LineIO.writeLine(out, "ERR command");
            return;
        }
        int size;
        try {
            size = Integer.parseInt(parts[1]);
        } catch (NumberFormatException ex) {
            LineIO.writeLine(out, "ERR size");
            return;
        }
        if (size < 0 || size > maxBytes) {
            LineIO.writeLine(out, "ERR size");
            return;
        }
        File file = Storage.resolve(root, parts[0]);
        LineIO.writeLine(out, "OK");
        byte[] data = new byte[size];
        LineIO.readFully(in, data);
        java.io.FileOutputStream stored = new java.io.FileOutputStream(file);
        try {
            stored.write(data);
        } finally {
            stored.close();
        }
        LineIO.writeLine(out, "OK stored");
    }


    private void doGet(OutputStream out, String name) throws IOException {
        File file = Storage.resolve(root, name);
        if (!file.isFile()) {
            LineIO.writeLine(out, "ERR not found");
            return;
        }
        byte[] data = LineIO.readFile(file);
        LineIO.writeLine(out, "OK " + data.length);
        out.write(data);
        out.flush();
    }

    private static void close(Socket socket) {
        try {
            socket.close();
        } catch (IOException ex) {
            return;
        }
    }
}
