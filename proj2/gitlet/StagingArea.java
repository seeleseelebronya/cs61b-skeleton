package gitlet;

import java.io.File;
import java.io.Serializable;
import java.util.TreeMap;
import java.util.TreeSet;

import static gitlet.Utils.*;

public class StagingArea implements Serializable {
    private TreeMap<String, String> _addedFiles;
    private TreeSet<String> _untrackedFiles;

    public StagingArea() {
        _addedFiles = new TreeMap<>();
        _untrackedFiles = new TreeSet<>();
    }

    /** Returns the addedFiles in the staging area. */
    public TreeMap<String, String> getAddedFiles() {
        return _addedFiles;
    }

    /** Returns the untrackedFiles in the staging area. */
    public TreeSet<String> getUntrackedFiles() {
        return _untrackedFiles;
    }

    /** Returns whether files have been staged */
    public boolean hasChanges() {
        return _addedFiles != null || _untrackedFiles != null;
    }

    /**
     * Adds the given file to the staging area so that gitlet can track this
     * file. If the file doesn't exist, a {@code GitletException} will be
     * thrown.
     *
     * @param filename The name of the file.
     */
    public void add(String filename) {
        File f = join(Repository.CWD, filename);
        if (!f.exists()) {
            throw new GitletException("File not exist.");
        }

        String contentOfFile = readContentsAsString(f);
        String hashOfFile = sha1(contentOfFile);

        File blob = join(Repository.OBJECT_DIR, hashOfFile);
        if (!blob.exists()) {
            writeObject(blob, contentOfFile);
        }

        _addedFiles.put(filename, hashOfFile);
    }

    /**
     * TODO
     *
     * @param filename The name of the file.
     */
    public void remove(String filename) {
        File f = join(Repository.CWD, filename);
    }

    /** Clean the staging area. */
    public void clean() {
        _addedFiles = null;
        _untrackedFiles = null;
    }
}
