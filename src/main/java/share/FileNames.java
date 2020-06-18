package share;

final class FileNames {
    private FileNames() {
    }

    static void check(String name) {
        if (name == null || name.length() < 1 || name.length() > 64) {
            throw new IllegalArgumentException("bad name");
        }
        if (".".equals(name) || "..".equals(name)) {
            throw new IllegalArgumentException("bad name");
        }
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            boolean letter = (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
            boolean digit = ch >= '0' && ch <= '9';
            boolean mark = ch == '.' || ch == '_' || ch == '-';
            if (!letter && !digit && !mark) {
                throw new IllegalArgumentException("bad name");
            }
        }
    }
}
