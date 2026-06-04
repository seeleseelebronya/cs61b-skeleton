package gitlet;

import java.io.File;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import static gitlet.Commit.*;
import static gitlet.Utils.*;
import static gitlet.Repository.*;

public class RemoteHelper {
    /** Returns the path of the remote {@code .gitlet} directory. */
    static String remotePath(String remoteName) {
        return readContentsAsString(localRemoteSourceFile(remoteName));
    }

    /** Returns the remote {@code .gitlet} directory. */
    static File remoteGitletDir(String remoteName) {
        return new File(remotePath(remoteName));
    }

    /** Returns the specified branch head in the given repo. */
    static File branchHeadIn(File gitletDir, String branchName) {
        return join(gitletDir, "refs", "heads", branchName);
    }

    /** Returns the branch head file in the {@code .gitlet} dir of remote. */
    static File remoteHeadFile(String remoteName, String branchName) {
        return branchHeadIn(remoteGitletDir(remoteName), branchName);
    }

    // ======================== methods for commands ========================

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
        File remoteDir = localRemoteDir(remoteName);
        if (remoteDir.exists()) {
            System.out.println("A remote with that name already exists.");
            return;
        }
        remoteDir.mkdir();
        writeContents(localRemoteSourceFile(remoteName),
                parsedPath(sourcePath));
    }

    /**
     * Remove information associated with the given remote name. An error
     * message will be printed if the remote does not exist.
     *
     * @param remoteName The name of the remote.
     */
    public static void rmRemote(String remoteName) {
        File remoteDir = localRemoteDir(remoteName);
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
        File remoteGitletDir = remoteGitletDir(remoteName);
        if (!localRemoteSourceFile(remoteName).exists()
                || !remoteGitletDir.exists()) {
            System.out.println("Remote directory not found.");
            return;
        }

        File remoteHead = remoteHeadFile(remoteName, remoteBranchName);
        if (!remoteHead.exists()) {
            createBranchIn(remoteGitletDir(remoteName), remoteBranchName);
        }

        TreeSet<Commit> localAncestors = ancestors(GITLET_DIR,
                remoteBranchName);
        if (isRemoteFastForwarded(remoteGitletDir, remoteBranchName,
                localAncestors)) {
            System.out.println(
                    "Please pull down remote changes before pushing.");
            return;
        }

        updateTarget(GITLET_DIR, remoteGitletDir, localAncestors);
        writeContents(remoteHead, localAncestors.last().hash());
    }

    /**
     * Brings down commits from the remote Gitlet repository into the local
     * Gitlet repository.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void fetch(String remoteName, String remoteBranchName) {
        File remoteGitletDir = remoteGitletDir(remoteName);
        if (!localRemoteSourceFile(remoteName).exists()
                || !remoteGitletDir.exists()) {
            System.out.println("Remote directory not found.");
            return;
        }

        File branchHeadInRemote = branchHeadIn(remoteGitletDir,
                remoteBranchName);
        if (!branchHeadInRemote.exists()) {
            System.out.println("That remote does not have that branch.");
            return;
        }

        TreeSet<Commit> remoteAncestors = ancestors(remoteGitletDir,
                remoteBranchName);
        updateTarget(remoteGitletDir, GITLET_DIR, remoteAncestors);
        writeContents(localRemoteBranchHead(remoteName, remoteBranchName),
                remoteAncestors.last().hash());
    }

    /**
     * Fetches branch {@code [remote name]/[remote branch name]} as for the
     * fetch command, and then merges that fetch into the current branch.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void pull(String remoteName, String remoteBranchName) {
        fetch(remoteName, remoteBranchName);
        merge(remoteName + File.separator + remoteBranchName);
    }

    // ======================== private methods ========================

    /** Returns the local directory of the given remote. */
    static File localRemoteDir(String remoteName) {
        return join(REMOTES_DIR, remoteName);
    }

    /** Returns the file stores the path of the given remote. */
    static File localRemoteSourceFile(String remoteName) {
        return join(REMOTES_DIR, remoteName, "SOURCE");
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

    /**
     * Create a new branch in the specified gitlet repository.
     *
     * @param gitletDir The {@code .gitlet} dir of the specified repo.
     * @param branchName The name of the branch.
     */
    private static void createBranchIn(File gitletDir, String branchName) {
        File branchHead = branchHeadIn(gitletDir, branchName);
        if (branchHead.exists()) {
            throw new GitletException("The branch does already exist");
        }

        writeContents(branchHead, new Commit().hash());
    }

    /**
     * Returns the latest commit id in the specified branch of the given repo.
     */
    static String latestCommitIdIn(File gitletDir, String branchName) {
        return readContentsAsString(branchHeadIn(gitletDir, branchName));
    }

    /**
     * Returns the head file in local fetched from remote. The
     * {@code heads/[remote name]} directory will be created if it does not
     * exist.
     */
    private static File localRemoteBranchHead(String remoteName,
            String branchName) {
        join(HEADS_DIR, remoteName).mkdir();
        return join(HEADS_DIR, remoteName, branchName);
    }

    /**
     * Returns {@code true} if the latest commit in remote is fast forwarded,
     * otherwise {@code false}.
     */
    private static boolean isRemoteFastForwarded(File remoteGitletDir,
            String remoteBranchName, TreeSet<Commit> localAncestors) {
        String latestCommitIdInRemote = latestCommitIdIn(remoteGitletDir,
                remoteBranchName);
        Commit latestCommitInRemote = readCommit(latestCommitIdInRemote,
                remoteGitletDir);

        return !localAncestors.contains(latestCommitInRemote)
                && !localAncestors.last().equals(latestCommitInRemote);
    }

    /**
     * Updates all the commits and blobs in the target repo from the target
     * repo.
     */
    private static void updateTarget(File sourceRepo, File targetRepo,
            Set<Commit> commits) {
        for (Commit commit : commits) {
            File commitFile = join(targetRepo, "objects", commit.hash());
            if (commitFile.exists()) {
                continue;
            }

            writeObject(commitFile, commit);
            updateBlobsInCommit(sourceRepo, targetRepo, commit);
        }
    }

    /**
     * Copies and pastes all the blobs in given commit from the source repo to
     * the target repo.
     */
    private static void updateBlobsInCommit(File sourceRepo, File targetRepo,
            Commit commit) {
        for (String filename : commit.getTrackedFiles()) {
            String blobId = commit.hashOfTrackedFile(filename);
            File blob = join(targetRepo, "objects", blobId);
            if (blob.exists()) {
                continue;
            }

            String content = readContentsAsString(
                    join(sourceRepo, "objects", blobId));
            writeContents(blob, content);
        }
    }

    /** Sets the branch head in target repo with the given commit id. */
    private static void setHead(File headInTarget, String commitId) {
        writeContents(headInTarget, commitId);
    }
}
