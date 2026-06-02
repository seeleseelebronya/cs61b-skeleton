package gitlet;


import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static gitlet.Utils.*;

/**
 * Represents a gitlet commit object.
 *
 * <p>
 * A commit is a combination of a message, the timestamp and the references to
 * objects (files), including the name of file and the hash code of it's
 * content. It also contains the hash code of it's parent (commit). I use hash
 * code instead of references because the object that the reference correspond
 * to will be also written into the file in Java's file manipulation.
 * </p>
 *
 * @author seeleseelebronya
 */
public class Commit implements Comparable<Commit>, Serializable {
    /** The message of this Commit. */
    private final String _message;

    /** The timestamp when this Commit created. */
    private final Instant _timestamp;

    /** The mapping of file names (key) and file contents (value). */
    private final TreeMap<String, String> _trackedFiles;

    /** The hash code of the parents commit of this commit. */
    private final String[] _hashOfParents;

    /** Create an initial commit. */
    public Commit() {
        _message = "initial commit";
        _timestamp = Instant.EPOCH;
        _trackedFiles = new TreeMap<>();
        _hashOfParents = null;
    }

    /** Instantiate a commit base on one parent commit. */
    public Commit(String message, StagingArea s, String hashOfParent) {
        _hashOfParents = new String[]{hashOfParent};
        _message = message;
        _timestamp = Instant.now();

        Commit parent = readCommit(hashOfParent);
        _trackedFiles = parent._trackedFiles;
        this.addNewTracks(s.getAddedFiles());
        this.stopTrackingFiles(s.getStagedForRemoval());
    }

    /**
     * Instantiate a commit base on two branches (i.e. merge two branches).
     *
     * @param givenBranchName The name of the given branch.
     * @param currentBranchName The name of the current branch.
     * @param stagingArea The staging area storing the changes.
     */
    public Commit(String givenBranchName, String currentBranchName,
            StagingArea stagingArea) {
        _timestamp = Instant.now();

        _hashOfParents = new String[2];
        _hashOfParents[0] = Repository.latestCommitIdOf(currentBranchName);
        _hashOfParents[1] = Repository.latestCommitIdOf(givenBranchName);

        Commit current = readCommit(_hashOfParents[0]);
        Commit given = readCommit(_hashOfParents[1]);
        _trackedFiles = current._trackedFiles;
        _trackedFiles.putAll(given._trackedFiles);
        _trackedFiles.putAll(stagingArea.getAddedFiles());
        for (String filename : stagingArea.getStagedForRemoval()) {
            _trackedFiles.remove(filename);
        }

        _message = "Merged " + givenBranchName + " into " + currentBranchName
                + ".";
    }

    /**
     * Compares the timestamp of this commit with the timestamp of the given
     * commit.
     */
    @Override
    public int compareTo(Commit commit) {
        return this._timestamp.compareTo(commit._timestamp);
    }

    /** Returns formatted commit string. */
    @Override
    public String toString() {
        String commitId = this.hash();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "E MMM d HH:mm:ss yyyy Z").withZone(ZoneId.systemDefault());
        String date = formatter.format(_timestamp);

        return String.format("===\n" + "commit %s\n" + "Date: %s\n" + "%s\n",
                commitId, date, _message);
    }

    public String hash() {
        return sha1((Object) serialize(this));
    }

    /** Returns the hash of the parent commits of this commit. */
    public String[] getParents() {
        return _hashOfParents;
    }

    /** Returns the message of this commit. */
    public String getMessage() {
        return _message;
    }

    /** Returns a set view of the names of files tracked by this commit. */
    public Set<String> getTrackedFiles() {
        return _trackedFiles.keySet();
    }

    /**
     * Return {@code true} if this commit tracks the given file, otherwise
     * {@code false}.
     *
     * @param filename The name of file.
     */
    public boolean tracks(String filename) {
        return _trackedFiles.containsKey(filename);
    }

    /**
     * Write the files tracked be this commit to CWD. The files have same names
     * will be overwritten.
     */
    public void writeTrackedFilesToCWD() {
        for (String filename : _trackedFiles.keySet()) {
            writeContents(join(Repository.CWD, filename), readFile(filename));
        }
    }

    /**
     * Returns the hash of the specified file that tracked in this commit, or
     * {@code null} if the file is not tracked in this commit.
     *
     * @param filename The name of the file.
     */
    public String hashOfTrackedFile(String filename) {
        return _trackedFiles.get(filename);
    }

    /**
     * Returns the file content, or {@code null} if the file is not tracked by
     * this commit.
     *
     * @param filename The name of the file.
     */
    public String readFile(String filename) {
        String fileId = hashOfTrackedFile(filename);
        if (fileId == null) {
            return null;
        }
        return readContentsAsString(join(Repository.OBJECT_DIR, fileId));
    }

    /**
     * Write this commit to {@link Repository#OBJECT_DIR} with the file name
     * that is the hash of this commit and update the current head. Assume that
     * the branch head file does exist.
     */
    public void writeToFileAndUpdateHead() {
        String hash = this.hash();
        writeObject(join(Repository.OBJECT_DIR, hash), this);
        writeContents(Repository.currentBranchHeadFile(), hash);
    }

    public boolean fileIsModified(String filename) {
        if (!this.tracks(filename)) {
            return false;
        }
        return !Repository.hashOfFileInCWD(filename).equals(
                hashOfTrackedFile(filename));
    }

    // ======================== static methods ========================

    /**
     * Returns the commit from file with the given commit id.
     *
     * @param commitId The id of the commit.
     * @throws IllegalArgumentException Throws if the commit does not exist.
     */
    public static Commit readCommit(String commitId) {
        return readObject(join(Repository.OBJECT_DIR, commitId), Commit.class);
    }

    // ======================== private methods ========================

    /**
     * Adds all the files in the given {@code trackedFiles} to this commit. If
     * the {@code tracked Files} is {@code null}, nothing will be changed.
     *
     * @param trackedFiles The new files will be tracked in this commit.
     */
    private void addNewTracks(TreeMap<String, String> trackedFiles) {
        _trackedFiles.putAll(trackedFiles);
    }

    /**
     * Removes all the files in the given {@code stagedFroRemoval} from this
     * commit. If the {@code stagedFroRemoval} is {@code null}, nothing will be
     * changed.
     *
     * @param stagedFroRemoval The files to be untracked in this commit.
     */
    private void stopTrackingFiles(TreeSet<String> stagedFroRemoval) {
        for (String filename : stagedFroRemoval) {
            _trackedFiles.remove(filename);
        }
    }

    /**
     * Tracks the given files and writes them to {@code OBJECT_DIR}.
     *
     * @param mergedFiles The map with files' name as keys and contents as
     * values.
     */
    private void trackingMergedFiles(Map<String, String> mergedFiles) {
        for (Map.Entry<String, String> file : mergedFiles.entrySet()) {
            String fileContent = file.getValue();
            String hashOfFile = sha1(fileContent);
            _trackedFiles.put(file.getKey(), hashOfFile);
            writeContents(join(Repository.OBJECT_DIR, hashOfFile), fileContent);
        }
    }
}
