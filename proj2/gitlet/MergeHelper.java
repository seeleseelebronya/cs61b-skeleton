package gitlet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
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
     * A buffer to temperately stores the files to be written, removed (and
     * untracked), staged or absent (untracked). The key is the name of the file
     * and the value is the content (not the hash) of the file.
     */
    public static class MergeBuffer implements Iterable<String> {
        HashMap<String, String> written;
        HashSet<String> removed;
        HashMap<String, String> staged;
        HashSet<String> absent;

        public MergeBuffer() {
            written = new HashMap<>();
            removed = new HashSet<>();
            staged = new HashMap<>();
            absent = new HashSet<>();
        }

        /**
         * Gets all the files to be untracked (removed and absent in the merge
         * commit).
         */
        public Set<String> filesShouldBeUntracked() {
            Set<String> returnSet = new HashSet<>();
            returnSet.addAll(removed);
            returnSet.addAll(absent);
            return returnSet;
        }

        /**
         * Saves all the changes (written, removed and staged) except absent in
         * the buffer to the CWD.
         * <p>
         * Written: writing the files to the CWD.
         * </p>
         * <p>
         * Removed: removing the files in the CWD. (Untracking is not
         * implemented in this method.)
         * </p>
         * <p>
         * Staged: writing the files to the CWD and staging them. (The staging
         * area will NOT be written to the file in this method).
         * </p>
         *
         * @param stagingArea The staging area.
         */
        public void saveChanges(StagingArea stagingArea) {
            for (Map.Entry<String, String> file : written.entrySet()) {
                writeContents(join(CWD, file.getKey()), file.getValue());
            }

            for (String filename : removed) {
                restrictedDelete(join(CWD, filename));
            }

            for (Map.Entry<String, String> file : staged.entrySet()) {
                writeContents(join(CWD, file.getKey()), file.getValue());
                stagingArea.add(file.getKey());
            }
        }

        /** Iterate filenames in the buffer. */
        @Override
        public Iterator<String> iterator() {
            return new mergeBufferIterator();
        }

        public class mergeBufferIterator implements Iterator<String> {
            Set<String> allFiles;
            Iterator<String> filesIterator;

            public mergeBufferIterator() {
                allFiles = new HashSet<>();
                allFiles.addAll(written.keySet());
                allFiles.addAll(staged.keySet());
                allFiles.addAll(removed);
                allFiles.addAll(absent);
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
    }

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
     * {@code commit1}, otherwise {@code false}. If the file is not tracked in
     * {@code commit2} but is tracked in {@code commit1}, it is modified.
     *
     * @param filename The name of the file.
     * @param commit1 The first commit.
     * @param commit2 The second commit.
     */
    public static boolean fileIsModified(String filename, Commit commit1,
            Commit commit2) {
        String hash1 = commit1.hashOfTrackedFile(filename);
        String hash2 = commit2.hashOfTrackedFile(filename);
        if (hash2 == null) {
            return hash1 != null;
        }
        return !hash2.equals(hash1);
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
