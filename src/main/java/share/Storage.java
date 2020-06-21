package share;

import java.io.File;

final class Storage {
    private Storage() {
    }

    static File resolve(File root, String name) {
        FileNames.check(name);
        return new File(root, name);
    }
}
