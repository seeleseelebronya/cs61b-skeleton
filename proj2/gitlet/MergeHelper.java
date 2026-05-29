package gitlet;

import static gitlet.Repository.*;
import static gitlet.Utils.*;

import java.util.TreeSet;

/**
 * This is a static class contains methods for the {@code merge} command.
 * Including the method to find the latest common ancestor.
 * TODO: add more demonstrations.
 */
public class MergeHelper {
    /**
     * Returns the latest common ancestor of the given two branches.
     * Assume that the given two branches do both exist.
     */
    public static String latestCommonAncestor(String branch1, String branch2) {
        // Tree set is used here so that we can find the latest commit in the
        // set easily.
        TreeSet<String> commonAncestors = ancestors(branch1);
        TreeSet<String> ancestorsOfB2 = ancestors(branch2);
        commonAncestors.retainAll(ancestorsOfB2);
        return commonAncestors.last();
    }

    /**
     * Returns {@code true} if the file is modified in {@code branch2} since
     * {@code branch1}, otherwise {@code false}. Assume the two branches do
     * both exist.
     *
     * @param filename The name of the file.
     * @param branch1 The name of branch1.
     * @param branch2 The name of branch2.
     */
    public static boolean fileIsModified(String filename, String branch1,
            String branch2) {
        // TODO
        return false;
    }

    // ======================== private methods ========================

    /**
     * Returns a set view of the ancestors of the given commit.
     * Assume that the given branch does exist.
     */
    private static TreeSet<String> ancestors(String branchName) {
        String latestCommitIdOfBranch = readContentsAsString(
                join(HEADS_DIR, branchName));
        TreeSet<String> ancestors = new TreeSet<>();
        dfs(ancestors, latestCommitIdOfBranch);
        return ancestors;
    }

    /**
     * Search all the ancestors of the given commit with DFS.
     * Assume that the given return set and commit does exist.
     *
     * @param returnSet The set to add ancestors of the given commit.
     * @param commitId The id of the commit.
     */
    private static void dfs(TreeSet<String> returnSet, String commitId) {
        returnSet.add(commitId);
        Commit commit = Commit.readCommit(commitId);
        if (commit.getParents() == null) {
            return;
        }

        for (String parentId : commit.getParents()) {
            dfs(returnSet, parentId);
        }
    }
}
