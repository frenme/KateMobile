package share;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

final class LineIO {
    private LineIO() {
    }

    static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        while (true) {
            int value = in.read();
            if (value < 0) {
                if (buffer.size() == 0) {
                    return null;
                }
                break;
            }
            if (value == '\n') {
                break;
            }
            if (value != '\r') {
                buffer.write(value);
            }
        }
        return new String(buffer.toByteArray(), "UTF-8");
    }

    static void writeLine(OutputStream out, String line) throws IOException {
        out.write(line.getBytes("UTF-8"));
        out.write('\n');
        out.flush();
    }

    static void readFully(InputStream in, byte[] data) throws IOException {
        int offset = 0;
        while (offset < data.length) {
            int count = in.read(data, offset, data.length - offset);
            if (count < 0) {
                throw new IOException("truncated transfer");
            }
            offset += count;
        }
    }

    static byte[] readFile(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        try {
            byte[] data = new byte[(int) file.length()];
            readFully(input, data);
            return data;
        } finally {
            input.close();
        }
    }
}
