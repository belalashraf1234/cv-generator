package upcareer.app.response;

public class FileType {
    private String name;

    private String file;

    private int index;

    public FileType(String name, String file, int index) {
        this.name = name;
        this.file = file;
        this.index = index;
    }

    public FileType() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFile(String file) {
        this.file = file;
    }

    public String getFile() {
        return file;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}
