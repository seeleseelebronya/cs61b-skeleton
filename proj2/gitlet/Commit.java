package gitlet;


import java.io.Serializable;
import java.time.Instant;
import java.util.TreeMap;
import java.util.TreeSet;

import static gitlet.Utils.*;

/** Represents a gitlet commit object.
 *  TODO: It's a good idea to give a description here of what else this Class
 *  does at a high level.
 *
 *  @author seeleseelebronya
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
            TreeSet<String> untrackedFiles, String hashOfParent) {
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
        this.untrackFiles(untrackedFiles);
    }

    /**
     * Adds all the files in the given {@code trackedFiles} to this commit.
     *
     * @param trackedFiles The new files will be tracked in this commit.
     */
    public void addTrackedFiles(TreeMap<String, String> trackedFiles) {
        if (trackedFiles == null) {
            return;
        }
        _trackedFiles.putAll(trackedFiles);
    }

    /**
     * Removes all the files in the given {@code trackedFiles} from this commit.
     *
     * @param untrackedFiles The files to be untracked in this commit.
     */
    public void untrackFiles(TreeSet<String> untrackedFiles) {
        if (untrackedFiles == null) {
            return;
        }
        for (String filename : untrackedFiles) {
            _trackedFiles.remove(filename);
        }
    }
}
