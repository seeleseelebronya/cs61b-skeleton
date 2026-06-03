package gitlet;

import java.io.File;
import java.util.Objects;

import static gitlet.Utils.*;
import static gitlet.Repository.*;

public class RemoteHelper {
    /** The file name of the file stores the source of a remote */
    private static final String SOURCE = "SOURCE";

    /**
     * Saves the given login information under the given remote name. Attempts
     * to push or pull from the given remote name will then attempt to use this
     * {@code .gitlet} directory. Prints an error message if the remote does
     * already exist.
     *
     * @param remoteName The name of the remote.
     * @param sourcePath The given path with the forward slash separator.
     */
    public static void addRemote(String remoteName, String sourcePath) {
        File remoteDir = remoteDir(remoteName);
        if (remoteDir.exists()) {
            System.out.println("A remote with that name already exists.");
            return;
        }
        remoteDir.mkdir();
        writeContents(remoteSource(remoteName), parsedPath(sourcePath));
    }

    /**
     * Remove information associated with the given remote name. An error
     * message will be printed if the remote does not exist.
     *
     * @param remoteName The name of the remote.
     */
    public static void rmRemote(String remoteName) {
        File remoteDir = remoteDir(remoteName);
        if (!remoteDir.exists()) {
            System.out.println("A remote with that name does not exist.");
            return;
        }
        for (String filename : Objects.requireNonNull(
                plainFilenamesIn(remoteDir))) {
            join(remoteDir, filename).delete();
        }
        remoteDir.delete();
    }

    /**
     * Attempts to append the current branch’s commits to the end of the given
     * branch at the given remote.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void push(String remoteName, String remoteBranchName) {
        // TODO
    }

    /**
     * Brings down commits from the remote Gitlet repository into the local
     * Gitlet repository.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void fetch(String remoteName, String remoteBranchName) {
        // TODO
    }

    /**
     * Fetches branch {@code [remote name]/[remote branch name]} as for the
     * fetch command, and then merges that fetch into the current branch.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void pull(String remoteName, String remoteBranchName) {
        // TODO
    }

    // ======================== private methods ========================

    /** Returns the local directory of the given remote. */
    private static File remoteDir(String remoteName) {
        return join(REMOTES_DIR, remoteName);
    }

    /** Returns the source of the given remote. */
    private static File remoteSource(String remoteName) {
        return join(REMOTES_DIR, remoteName, SOURCE);
    }

    /**
     * Transform the given path to separated parts. Please always use forward
     * slashes ({@code /}) in these commands.
     *
     * @param path The path like {@code ../testing/otherdir/.gitlet}.
     * @return The parsed paths with the correct separator ({@code /} in Unix
     * and {@code \} in Windows), or {@code null} if the path is {@code null}.
     */
    private static String parsedPath(String path) {
        if (path == null) {
            return null;
        }
        String[] parts = path.split("/");
        return String.join(File.separator, parts);
    }
}
