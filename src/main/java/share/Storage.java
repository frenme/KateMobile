package share;

import java.io.File;
import java.io.IOException;

final class Storage {
    private Storage() {
    }

    static File resolve(File root, String name) throws IOException {
        FileNames.check(name);
        File file = new File(root, name);
        String rootPath = root.getCanonicalPath();
        String filePath = file.getCanonicalPath();
        if (!filePath.equals(rootPath) && !filePath.startsWith(rootPath + File.separator)) {
            throw new IOException("bad path");
        }
        return file;
    }
}
