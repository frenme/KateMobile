package share;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public final class ShareClient {
    private ShareClient() {
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            usage();
            System.exit(2);
            return;
        }
        try {
            run(args);
        } catch (Exception ex) {
            System.out.println("error: " + ex.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) throws Exception {
        if ("server".equals(args[0])) {
            int port = args.length > 1 ? Integer.parseInt(args[1]) : 6000;
            File root = new File("uploads");
            ShareServer server = new ShareServer(port, root);
            ServerSocket socket = server.listen();
            System.out.println("listening " + socket.getLocalPort());
            server.acceptLoop(socket);
            return;
        }
        if (args.length < 3) {
            usage();
            System.exit(2);
            return;
        }
        String host = args[1];
        int port = Integer.parseInt(args[2]);
        Socket socket = new Socket(host, port);
        try {
        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();
        if ("list".equals(args[0])) {
            LineIO.writeLine(out, "LIST");
            String line;
            while ((line = LineIO.readLine(in)) != null) {
                System.out.println(line);
                if ("END".equals(line) || line.startsWith("ERR")) {
                    break;
                }
            }
        } else if ("put".equals(args[0])) {
            if (args.length != 5) {
                usage();
                System.exit(2);
                return;
            }
            byte[] data = LineIO.readFile(new File(args[4]));
            LineIO.writeLine(out, "PUT " + args[3] + " " + data.length);
            String reply = LineIO.readLine(in);
            if (!"OK".equals(reply)) {
                throw new IOException(reply == null ? "no reply" : reply);
            }
            out.write(data);
            out.flush();
            String done = LineIO.readLine(in);
            if (!"OK stored".equals(done)) {
                throw new IOException(done == null ? "no reply" : done);
            }
            System.out.println("stored");
        } else if ("get".equals(args[0])) {
            if (args.length != 5) {
                usage();
                System.exit(2);
                return;
            }
            LineIO.writeLine(out, "GET " + args[3]);
            String reply = LineIO.readLine(in);
            if (reply == null || !reply.startsWith("OK ")) {
                throw new IOException(reply == null ? "no reply" : reply);
            }
            int size = Integer.parseInt(reply.substring(3));
            byte[] data = new byte[size];
            LineIO.readFully(in, data);
            FileOutputStream stored = new FileOutputStream(args[4]);
            stored.write(data);
            stored.close();
            System.out.println("saved");
        } else {
            usage();
            System.exit(2);
        }
        } finally {
            socket.close();
        }
    }

    private static void usage() {
        System.out.println("usage:");
        System.out.println("  fileshare server [port]");
        System.out.println("  fileshare list <host> <port>");
        System.out.println("  fileshare put <host> <port> <remote-name> <local-file>");
        System.out.println("  fileshare get <host> <port> <remote-name> <local-file>");
    }
}
