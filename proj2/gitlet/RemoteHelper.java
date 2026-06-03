package gitlet;

import java.io.File;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static gitlet.Utils.*;
import static gitlet.Repository.*;

public class RemoteHelper {
    /** The file name of the file stores the source of a remote. */
    private static final String SOURCE = "SOURCE";

    /** The file name of the directory stores the commits and blobs. */
    private static final String OBJECTS = "OBJECTS";

    /** The parts of paths from {@code .gitlet} to the heads directory. */
    private static final String[] HEADS = new String[]{"refs", "heads"};

    /** The parts of paths from {@code .gitlet} to the remotes directory. */
    private static final String[] REMOTES = new String[]{"refs", "remotes"};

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
        if (!remoteDir(remoteName).exists() || !remoteSource(
                remoteName).exists()) {
            System.out.println("Remote directory not found.");
            return;
        }

        File headInTarget = join(join(remoteSource(remoteName), HEADS),
                remoteBranchName);
        if (sync(remoteBranchName, headInTarget, GITLET_DIR,
                remoteSource(remoteName), true) == 2) {
            System.out.println(
                    "Please pull down remote changes before pushing.");
        }
    }

    /**
     * Brings down commits from the remote Gitlet repository into the local
     * Gitlet repository.
     *
     * @param remoteName The name of the remote.
     * @param remoteBranchName The name of the branch in the remote.
     */
    public static void fetch(String remoteName, String remoteBranchName) {
        if (!remoteDir(remoteName).exists()) {
            System.out.println("Remote directory not found.");
            return;
        }

        if (sync(remoteBranchName, cachedRemoteHead(remoteName,
                remoteBranchName), remoteSource(remoteName), GITLET_DIR,
                false) == 1) {
            System.out.println("That remote does not have that branch.");
        }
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

    /**
     * Let the target repo synchronized with the source repo in the given
     * branch. If the {@code targetBranch} does not exist in target repo, it
     * will be created.
     *
     * @param sourceBranchName The source branch in the source repo.
     * @param headInTarget The target branch head in the target repo.
     * @param sourceRepo The {@code .gitlet} dir of the source repo.
     * @param targetRepo The {@code .gitlet} dir of the target repo.
     * @param isPushing Whether the method is used for push command.
     * @return <p>
     * {@code 0} if sync successes.
     * </p>
     * <p>
     * {@code 1} if the branch does not exist in source repo.
     * </p>
     * <p>
     * {@code 2} if the target branch’s head is not in the history of the source
     * branch's head.
     * </p>
     */
    private static int sync(String sourceBranchName, File headInTarget,
            File sourceRepo, File targetRepo, boolean isPushing) {
        File headInSource = join(join(sourceRepo, HEADS), sourceBranchName);
        if (!headInSource.exists()) {
            return 1;
        }

        if (!headInTarget.exists()) {
            writeContents(headInTarget, new Commit().hash());
        }

        String latestIdInTarget = readContentsAsString(headInTarget);
        Commit latestInTarget = readCommit(latestIdInTarget, targetRepo);

        String latestIdInSource = readContentsAsString(headInSource);
        Set<Commit> historyOfSource = history(latestIdInSource, sourceRepo);
        if (isPushing && !isSourceFastForwarded(historyOfSource,
                latestInTarget)) {
            return 2;
        }

        historyOfSource.add(readCommit(latestIdInSource, sourceRepo));
        updateTarget(sourceRepo, targetRepo, historyOfSource);
        setHead(headInTarget, latestIdInSource);
        return 0;
    }

    /** Returns the head file caching from remote. */
    private static File cachedRemoteHead(String remoteName, String branchName) {
        return join(REMOTES_DIR, remoteName, branchName);
    }

    /**
     * Returns {@code true} if the latest commit in source is fast forwarded,
     * otherwise {@code false}.
     */
    private static boolean isSourceFastForwarded(Set<Commit> historyOfSource,
            Commit latestCommitInTarget) {
        return historyOfSource.contains(latestCommitInTarget);
    }

    /**
     * Finds the history of the given commit in the given repo (Not including
     * the given commit).
     *
     * @param commitId The id of the commit.
     * @param repo The given {@code .gitlet} repo.
     * @return A set view of the parents' id of the given commit in the given
     * repo.
     */
    private static Set<Commit> history(String commitId, File repo) {
        Commit commit = readCommit(commitId, repo);
        String[] parents = commit.getParents();

        HashSet<Commit> returnSet = new HashSet<>();
        if (parents == null) {
            return returnSet;
        }

        for (String parentId : parents) {
            returnSet.add(Commit.readCommit(parentId));
            returnSet.addAll(history(parentId, repo));
        }
        return returnSet;
    }

    /** Returns the given commit in the given repo. */
    private static Commit readCommit(String commitId, File repo) {
        return readObject(join(repo, OBJECTS, commitId), Commit.class);
    }

    /**
     * Updates all the commits and blobs in the target repo from the target
     * repo.
     */
    private static void updateTarget(File sourceRepo, File targetRepo,
            Set<Commit> commits) {
        for (Commit commit : commits) {
            File commitFile = join(targetRepo, OBJECTS, commit.hash());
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
            File blob = join(targetRepo, OBJECTS, blobId);
            if (blob.exists()) {
                continue;
            }

            String content = readContentsAsString(
                    join(sourceRepo, OBJECTS, blobId));
            writeContents(blob, content);
        }
    }

    /** Sets the branch head in target repo with the given commit id. */
    private static void setHead(File headInTarget, String commitId) {
        writeContents(headInTarget, commitId);
    }
}
