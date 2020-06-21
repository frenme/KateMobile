package share;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public final class ShareServer {
    private final int port;
    private final File root;

    public ShareServer(int port, File root) {
        this.port = port;
        this.root = root;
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
                    try {
                        socket.close();
                    } catch (IOException ex) {
                        return;
                    }
                }
            }).start();
        }
    }
}
