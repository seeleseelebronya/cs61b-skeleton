package gitlet;


import java.io.Serializable;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.TreeMap;
import java.util.TreeSet;

import static gitlet.Utils.*;

/**
 * Represents a gitlet commit object.
 *
 * <p>
 * A commit is a combination of a message, the timestamp and the references to
 * objects (files), including the name of file and the hash code of it's content.
 * It also contains the hash code of it's parent (commit). I use hash code
 * instead of references because the object that the reference correspond to
 * will be also written into the file in Java's file manipulation.
 * </p>
 *
 * @author seeleseelebronya
 */
public class Commit implements Serializable {
    /** The message of this Commit. */
    private final String _message;

    /** The timestamp when this Commit created. */
    private final Instant _timestamp;

    /** The mapping of file names (key) and file contents (value). */
    private TreeMap<String, String> _trackedFiles;

    /** The hash code of the parents commit of this commit. */
    private final String[] _hashOfParents;

    /** Create an initial commit. */
    public Commit() {
        _message = "initial commit";
        _timestamp = Instant.EPOCH;
        _trackedFiles = null;
        _hashOfParents = null;
    }

    /** Create a new commit based on only a single parent commit. */
    public Commit(String message, TreeMap<String, String> newTrackedFiles,
            TreeSet<String> stagedForRemoval, String hashOfParent) {
        _hashOfParents = new String[]{hashOfParent};
        _message = message;
        _timestamp = Instant.now();

        Commit parent = readObject(
                join(Repository.OBJECT_DIR, hashOfParent), Commit.class);
        _trackedFiles = parent._trackedFiles;
        if (_trackedFiles == null) {
            _trackedFiles = new TreeMap<>();
        }
        this.addTrackedFiles(newTrackedFiles);
        this.StopTrackingFiles(stagedForRemoval);
    }

    @Override
    public String toString() {
        String commitId = sha1((Object) serialize(this));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "E MMM d HH:mm:ss yyyy Z").withZone(ZoneId.systemDefault());
        String date = formatter.format(_timestamp);

        return String.format(
                "===\n" +
                "commit %s\n" +
                "Date: %s\n" +
                "%s\n",
                commitId, date, _message);
    }

    /** Returns the hash of the parent commits of this commit. */
    public String[] getParents() {
        return _hashOfParents;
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
     * Returns the hash of the specified file that tracked in this commit,
     * or {@code null} if the file is not tracked in this commit.
     *
     * @param filename The name of the file.
     */
    public String getHashOfFile(String filename) {
        return _trackedFiles.get(filename);
    }

    /**
     * Adds all the files in the given {@code trackedFiles} to this commit.
     * If the {@code tracked Files} is {@code null}, nothing will be changed.
     *
     * @param trackedFiles The new files will be tracked in this commit.
     */
    private void addTrackedFiles(TreeMap<String, String> trackedFiles) {
        if (trackedFiles == null) {
            return;
        }
        _trackedFiles.putAll(trackedFiles);
    }

    /**
     * Removes all the files in the given {@code stagedFroRemoval} from this
     * commit.
     * If the {@code stagedFroRemoval} is {@code null}, nothing will be changed.
     *
     * @param stagedFroRemoval The files to be untracked in this commit.
     */
    private void StopTrackingFiles(TreeSet<String> stagedFroRemoval) {
        if (stagedFroRemoval == null) {
            return;
        }
        for (String filename : stagedFroRemoval) {
            _trackedFiles.remove(filename);
        }
    }
}
