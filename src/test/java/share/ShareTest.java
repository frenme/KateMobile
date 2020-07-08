package share;

import org.junit.Test;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ShareTest {
    @Test
    public void rejectsBadNames() {
        try {
            FileNames.check("../secret");
            fail("slash should fail");
        } catch (IllegalArgumentException ex) {
            assertEquals("bad name", ex.getMessage());
        }
        try {
            FileNames.check("..");
            fail("dots should fail");
        } catch (IllegalArgumentException ex) {
            assertEquals("bad name", ex.getMessage());
        }
    }

    @Test
    public void uploadDownloadAndEmptyList() throws Exception {
        File root = new File("target/share-test-" + System.nanoTime());
        root.mkdirs();
        ShareServer server = new ShareServer(0, root);
        server.maxBytes = 32;
        ServerSocket listening = server.listen();
        Thread thread = new Thread(new Runnable() {
            public void run() {
                try {
                    server.acceptLoop(listening);
                } catch (Exception ex) {
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        int port = listening.getLocalPort();
        Socket listSocket = new Socket("127.0.0.1", port);
        listSocket.setSoTimeout(3000);
        OutputStream listOut = listSocket.getOutputStream();
        InputStream listIn = listSocket.getInputStream();
        LineIO.writeLine(listOut, "LIST");
        assertEquals("OK 0", LineIO.readLine(listIn));
        assertEquals("END", LineIO.readLine(listIn));
        listSocket.close();

        byte[] payload = "hello file".getBytes("UTF-8");
        Socket putSocket = new Socket("127.0.0.1", port);
        putSocket.setSoTimeout(3000);
        OutputStream putOut = putSocket.getOutputStream();
        InputStream putIn = putSocket.getInputStream();
        LineIO.writeLine(putOut, "PUT note.txt " + payload.length);
        assertEquals("OK", LineIO.readLine(putIn));
        putOut.write(payload);
        putOut.flush();
        assertEquals("OK stored", LineIO.readLine(putIn));
        putSocket.close();

        Socket getSocket = new Socket("127.0.0.1", port);
        getSocket.setSoTimeout(3000);
        OutputStream getOut = getSocket.getOutputStream();
        InputStream getIn = getSocket.getInputStream();
        LineIO.writeLine(getOut, "GET note.txt");
        assertEquals("OK " + payload.length, LineIO.readLine(getIn));
        byte[] back = new byte[payload.length];
        LineIO.readFully(getIn, back);
        assertArrayEquals(payload, back);
        getSocket.close();

        Socket missing = new Socket("127.0.0.1", port);
        missing.setSoTimeout(3000);
        LineIO.writeLine(missing.getOutputStream(), "GET gone.txt");
        assertEquals("ERR missing", LineIO.readLine(missing.getInputStream()));
        missing.close();

        Socket tooBig = new Socket("127.0.0.1", port);
        tooBig.setSoTimeout(3000);
        LineIO.writeLine(tooBig.getOutputStream(), "PUT big.txt 100");
        assertEquals("ERR size", LineIO.readLine(tooBig.getInputStream()));
        tooBig.close();
        listening.close();
    }
}
