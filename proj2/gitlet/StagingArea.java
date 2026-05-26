package gitlet;

import java.io.File;
import java.io.Serializable;
import java.util.TreeMap;
import java.util.TreeSet;

import static gitlet.Utils.*;

/**
 * Represent the staging area of the repository.
 *
 * <p>
 * This class represent to the repository's staging area, which stores the added
 * files and files will be untracked in the new commit. The information of
 * staging area is read/write from/to the `INDEX` file in `Repository` class. A
 * `TreeMap` is used to store the added files, including its name and hash of
 * its content. So if user `add`s the same file, the `TreeMap` will deal with it
 * automatically. A `TreeSet` is used to store the names of untracked files.
 * Each name in this set is a reference to a file in the current `Commit`.
 * </p>
 *
 * @author seeleseelebronya
 */
public class StagingArea implements Serializable {
    private TreeMap<String, String> _addedFiles;
    private TreeSet<String> _stagedForRemoval;

    public StagingArea() {
        _addedFiles = new TreeMap<>();
        _stagedForRemoval = new TreeSet<>();
    }

    /** Returns the addedFiles in the staging area. */
    public TreeMap<String, String> getAddedFiles() {
        return _addedFiles;
    }

    /** Returns the stagedForRemoval in the staging area. */
    public TreeSet<String> getStagedForRemoval() {
        return _stagedForRemoval;
    }

    /** Returns whether files have been staged */
    public boolean hasChanges() {
        return !_addedFiles.isEmpty() || !_stagedForRemoval.isEmpty();
    }

    /**
     * Returns {@code true} if the file is added to be tracked in the new
     * commit, or {@code false} otherwise.
     */
    public boolean hasAddedToBeTracked(String filename) {
        return _addedFiles.containsKey(filename);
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
            writeContents(blob, contentOfFile);
        }

        _addedFiles.put(filename, hashOfFile);
    }

    /**
     * Removes the given file from staging area.
     *
     * @param filename The name of file.
     * @return Returns the hash of file's content, or {@code null} if the file
     * does not exist.
     */
    public String removeFromStaging(String filename) {
        return _addedFiles.remove(filename);
    }

    /**
     * Adds the given file to {@code stagingForRemoval} in the staging area.
     * THIS METHOD WILL NOT CHECK IF THE GIVEN FILE IS TRACKED IN THE CURRENT
     * COMMIT.
     *
     * @param filename The name of the file.
     */
    public void addToRemoval(String filename) {
        _stagedForRemoval.add(filename);
    }

    /** Clear the staging area. */
    public void clear() {
        _addedFiles.clear();
        _stagedForRemoval.clear();
    }

    /** Write the staging area to the file */
    public void writeToFile() {
        writeObject(Repository.INDEX, this);
    }

    // ======================== static methods ========================

    /**
     * Returns the staging area stored in the repository.
     *
     * @exception IllegalArgumentException Throws if the file does not exist.
     */
    public static StagingArea readStagingArea() {
        return readObject(Repository.INDEX, StagingArea.class);
    }
}
