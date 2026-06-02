package gitlet;

import java.util.Map;
import java.util.TreeSet;

import static gitlet.Repository.*;
import static gitlet.Utils.*;

/**
 * This is a static class contains methods for the {@code merge} command.
 * Including the method to find the latest common ancestor, the method to check
 * if a file is modified in a branch since another branch, and a merge buffer
 * constructor.
 */
public class MergeHelper {
    /**
     * Returns the latest common ancestor of the given two branches. Assume that
     * both of the given two branches do exist.
     */
    public static Commit latestCommonAncestor(String branch1, String branch2) {
        // Tree set is used here so that we can find the latest commit in the
        // set easily.
        TreeSet<Commit> commonAncestors = ancestors(branch1);
        TreeSet<Commit> ancestorsOfB2 = ancestors(branch2);
        commonAncestors.retainAll(ancestorsOfB2);
        return commonAncestors.last();
    }

    /**
     * Returns {@code true} if the file is modified in {@code commit2} since
     * {@code commit1}, otherwise {@code false}.
     *
     * @param filename The name of the file.
     * @param commit1 The first commit.
     * @param commit2 The second commit.
     */
    public static boolean fileIsModified(String filename, Commit commit1,
            Commit commit2) {
        String hash1 = commit1.hashOfTrackedFile(filename);
        String hash2 = commit2.hashOfTrackedFile(filename);
        if (hash2 == null || hash1 == null) {
            return false;
        }
        return !hash2.equals(hash1);
    }

    /**
     * Returns {@code true} if the given file is modified in different ways,
     * otherwise {@code false}.
     * <p>
     * The file "is modified in different ways" iff:
     * </p>
     * <p>
     * 1. The contents of both are changed and different from other; or
     * </p>
     * <p>
     * 2. the contents of one are changed and the other file is deleted; or
     * </p>
     * <p>
     * 3. the file was absent at the split point and has different contents in
     * the given and current branches.
     * </p>
     *
     * @param filename The name of the file.
     * @param splitPoint The split point.
     * @param given The latest commit in the given branch.
     * @param current The latest commit in the current branch.
     */
    public static boolean fileIsModifiedInDifferentWays(String filename,
            Commit splitPoint, Commit given, Commit current) {
        String contentWhenSplit = splitPoint.readFile(filename);
        String contentInGiven = given.readFile(filename);
        String contentInCurrent = current.readFile(filename);

        if (fileIsModified(filename, splitPoint, given) && fileIsModified(
                filename, splitPoint, current) && !contentInGiven.equals(
                contentInCurrent)) {
            return true;
        }

        if (fileIsModified(filename, splitPoint, given)
                && contentInCurrent == null) {
            return true;
        }

        if (fileIsModified(filename, splitPoint, current)
                && contentInGiven == null) {
            return true;
        }

        if (contentWhenSplit == null && contentInGiven != null
                && contentInCurrent != null) {
            return !contentInGiven.equals(contentInCurrent);
        }

        return false;
    }

    /**
     * Merges two versions of the conflict file. If the file is deleted in a
     * branch, treat it as an empty file.
     *
     * @param inCurrent The file in the current commit.
     * @param inBranch The file in the given branch.
     * @return The merged version of two files:
     * <p>{@code <<<<<<< HEAD}</p>
     * <p>{@code content in the current commit}</p>
     * <p>{@code =======}</p>
     * <p>{@code content in the given branch}</p>
     * <p>{@code >>>>>>>}</p>
     */
    public static String mergeConflictFiles(String inCurrent, String inBranch) {
        if (inCurrent == null) {
            inCurrent = "";
        } else if (inBranch == null) {
            inBranch = "";
        }
        return "<<<<<<< HEAD\n" + inCurrent + "=======\n" + inBranch
                + ">>>>>>>\n";
    }

    /**
     * Saves the changes during the merge. Writes the merged files and deletes
     * the absent files and files should be removed.
     */
    public static void saveChangesOfMerge(StagingArea stagingArea) {
        for (Map.Entry<String, String> file : stagingArea.getAddedFiles()
                .entrySet()) {
            String fileContent = readContentsAsString(
                    join(OBJECT_DIR, file.getValue()));
            writeContents(join(CWD, file.getKey()), fileContent);
        }
        for (String filename : stagingArea.getStagedForRemoval()) {
            restrictedDelete(filename);
        }
    }

    // ======================== private methods ========================

    /**
     * Returns a set view of the ancestors of the given commit. Assume that the
     * given branch does exist.
     */
    private static TreeSet<Commit> ancestors(String branchName) {
        String latestCommitIdOfBranch = readContentsAsString(
                join(HEADS_DIR, branchName));
        TreeSet<Commit> ancestors = new TreeSet<>();
        dfs(ancestors, latestCommitIdOfBranch);
        return ancestors;
    }

    /**
     * Search all the ancestors of the given commit with DFS. Assume that the
     * given return set and commit does exist.
     *
     * @param returnSet The set to add ancestors of the given commit.
     * @param commitId The id of the commit.
     */
    private static void dfs(TreeSet<Commit> returnSet, String commitId) {
        Commit commit = Commit.readCommit(commitId);
        returnSet.add(commit);
        if (commit.getParents() == null) {
            return;
        }

        for (String parentId : commit.getParents()) {
            dfs(returnSet, parentId);
        }
    }
}
