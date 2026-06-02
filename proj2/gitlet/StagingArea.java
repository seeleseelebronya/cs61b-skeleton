package gitlet;

import java.io.File;
import java.io.Serializable;
import java.util.*;

import static gitlet.Utils.*;

/**
 * Represent the staging area of the repository.
 *
 * <p>
 * This class represent to the repository's staging area, which stores the added
 * files and files will be untracked in the new commit. The information of
 * staging area is read/write from/to the {@code INDEX} file in
 * {@code Repository} class. A {@code TreeMap} is used to store the added files,
 * including its name and hash of its content. So if user {@code add}s the same
 * file, the {@code TreeMap} will deal with it automatically. A {@code TreeSet}
 * is used to store the names of untracked files. Each name in this set is a
 * reference to a file in the current {@code Commit}.
 * </p>
 *
 * @author seeleseelebronya
 */
public class StagingArea implements Iterable<String>, Serializable {
    private TreeMap<String, String> _addedFiles;
    private TreeSet<String> _stagedForRemoval;

    public StagingArea() {
        _addedFiles = new TreeMap<>();
        _stagedForRemoval = new TreeSet<>();
    }

    /**
     * Reads and formats the {@code status} of the repository, including
     * {@code Branches}, {@code Staged Files} (i.e. files in
     * {@code _addedFiles}), {@code Removed Files} (i.e. files in
     * {@code stagedForRemoval}), {@code Modifications Not Staged For Commit} (
     * including deleted files and modified files) and `Untracked Files`.
     *
     * @return Returns the formatted {@code status} string.
     */
    @Override
    public String toString() {
        Commit currentCommit = Commit.readCommit(Repository.currentCommitId());
        return formattedBranches() + "\n" + formattedStagedFiles() + "\n"
                + formattedRemovedFiles() + "\n" + formattedModifications(
                currentCommit) + "\n" + formattedUntrackedFiles(currentCommit);
    }

    /** Iterate filenames in the buffer. */
    @Override
    public Iterator<String> iterator() {
        return new StagingAreaIterator();
    }

    public class StagingAreaIterator implements Iterator<String> {
        Set<String> allFiles;
        Iterator<String> filesIterator;

        public StagingAreaIterator() {
            allFiles = new HashSet<>();
            allFiles.addAll(_addedFiles.keySet());
            allFiles.addAll(_stagedForRemoval);
            filesIterator = allFiles.iterator();
        }

        @Override
        public boolean hasNext() {
            return filesIterator.hasNext();
        }

        @Override
        public String next() {
            return filesIterator.next();
        }
    }

    /** Returns the addedFiles in the staging area. */
    public TreeMap<String, String> getAddedFiles() {
        return _addedFiles;
    }

    /**
     * Returns the hash of the specified file that staged to be tracked. or
     * {@code null} if the file is not tracked in this commit.
     *
     * @param filename The name of the file.
     */
    public String hashOfAddedFile(String filename) {
        return _addedFiles.get(filename);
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
    public boolean fileIsStagedToBeTracked(String filename) {
        return _addedFiles.containsKey(filename);
    }

    /**
     * Returns {@code true} if the file is added for removal in the new commit,
     * or {@code false} otherwise.
     */
    public boolean fileIsStagedForRemoval(String filename) {
        return _stagedForRemoval.contains(filename);
    }

    /**
     * Adds the given file to the staging area so that gitlet can track this
     * file. If the file is in {@code stagedForRemoval}, it will be just removed
     * from the removal. If the current working version of the file is identical
     * to the version in the current commit, it will not be staged. And it will
     * be removed from the staging area if it is already there (as can happen
     * when a file is changed, added, and then changed back to its original
     * version).
     *
     * @param filename The name of the file.
     * @throws IllegalArgumentException Throw if the file doesn't exist.
     */
    public void add(String filename) {
        String contentOfFile = Repository.contentOfFileInCWD(filename);
        add(filename, contentOfFile);
    }

    /** Similar to {@link #add(String)}, but with the given content. */
    public void add(String filename, String content) {
        if (_stagedForRemoval.remove(filename)) {
            return;
        }

        String hashOfFile = sha1(content);
        Commit currentCommit = Commit.readCommit(Repository.currentCommitId());
        if (hashOfFile.equals(currentCommit.hashOfTrackedFile(filename))) {
            _addedFiles.remove(filename);
            return;
        }

        File blob = join(Repository.OBJECT_DIR, hashOfFile);
        if (!blob.exists()) {
            writeContents(blob, content);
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

    /**
     * Returns {@code true} if the given file is staged and modified,
     * otherwise {@code false}.
     */
    public boolean fileIsStagedAndModified(String filename) {
        String hashOfGivenFile = Repository.hashOfFileInCWD(filename);
        return fileIsStagedToBeTracked(filename) && !hashOfAddedFile(
                filename).equals(hashOfGivenFile);
    }

    // ======================== static methods ========================

    /**
     * Returns the staging area stored in the repository.
     *
     * @throws IllegalArgumentException Throws if the file does not exist.
     */
    public static StagingArea readStagingArea() {
        return readObject(Repository.INDEX, StagingArea.class);
    }

    // ======================== private methods ========================

    /**
     * Returns the formatted {@code Branches}, the current branch will be marked
     * with a {@code *}.
     */
    private String formattedBranches() {
        StringBuilder sb = new StringBuilder("=== Branches ===\n");
        for (String branchName : Objects.requireNonNull(
                plainFilenamesIn(Repository.HEADS_DIR))) {
            if (branchName.equals(Repository.currentBranchName())) {
                sb.append("*");
            }
            sb.append(branchName).append("\n");
        }
        return sb.toString();
    }

    /** Returns the formatted staged files. */
    private String formattedStagedFiles() {
        StringBuilder sb = new StringBuilder("=== Staged Files ===\n");
        for (String filename : _addedFiles.keySet()) {
            sb.append(filename).append("\n");
        }
        return sb.toString();
    }

    /** Returns the formatted removed files. */
    private String formattedRemovedFiles() {
        StringBuilder sb = new StringBuilder("=== Removed Files ===\n");
        for (String filename : _stagedForRemoval) {
            sb.append(filename).append("\n");
        }
        return sb.toString();
    }

    /** Returns the formatted modified files and deleted files */
    private String formattedModifications(Commit currentCommit) {
        ArrayList<String> filenames = new ArrayList<>();

        StringBuilder sb = new StringBuilder(
                "=== Modifications Not Staged For Commit ===\n");
        for (String filename : Objects.requireNonNull(
                plainFilenamesIn(Repository.CWD))) {
            if (Repository.fileIsModifiedInCWD(filename, this, currentCommit)) {
                filenames.add(filename + " (modified)\n");
            }
        }

        for (String filename : Repository.deletedFilesInCWD(this,
                currentCommit)) {
            filenames.add(filename + " (deleted)\n");
        }

        filenames.sort(null);
        for (String filename : filenames) {
            sb.append(filename);
        }

        return sb.toString();
    }

    /** Returns the formatted untracked files. */
    private String formattedUntrackedFiles(Commit currentCommit) {
        StringBuilder sb = new StringBuilder("=== Untracked Files ===\n");
        for (String filename : Objects.requireNonNull(
                plainFilenamesIn(Repository.CWD))) {
            if (!currentCommit.tracks(filename) && !fileIsStagedToBeTracked(
                    filename)) {
                sb.append(filename).append("\n");
            }
        }
        return sb.toString();
    }
}
