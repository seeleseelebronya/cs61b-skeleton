package gitlet;

import java.util.HashMap;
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
     * untracked) or staged. The key is the name of the file and the value is
     * the content (not the hash) of the file.
     */
    public static class MergeBuffer implements Iterable<String> {
        HashMap<String, String> written;
        HashMap<String, String> removed;
        HashMap<String, String> staged;

        public MergeBuffer() {
            written = new HashMap<>();
            removed = new HashMap<>();
            staged = new HashMap<>();
        }

        /**
         * Saves all the changes (written, removed and staged) in the buffer.
         *
         * @param stagingArea The staging area.
         */
        public void saveChanges(StagingArea stagingArea) {
            for (Map.Entry<String, String> file : written.entrySet()) {
                writeContents(join(CWD, file.getKey()), file.getValue());
            }

            for (Map.Entry<String, String> file : removed.entrySet()) {
                restrictedDelete(join(CWD, file.getKey()));
                rm(file.getKey());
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
                HashMap<String, String> tmpMap = new HashMap<>();
                tmpMap.putAll(written);
                tmpMap.putAll(removed);
                tmpMap.putAll(staged);
                allFiles = tmpMap.keySet();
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
    public static String latestCommonAncestor(String branch1, String branch2) {
        // Tree set is used here so that we can find the latest commit in the
        // set easily.
        TreeSet<String> commonAncestors = ancestors(branch1);
        TreeSet<String> ancestorsOfB2 = ancestors(branch2);
        commonAncestors.retainAll(ancestorsOfB2);
        return commonAncestors.last();
    }

    /**
     * Returns {@code true} if the file is modified in {@code commit2} since
     * {@code commit1}, otherwise {@code false}. Assume both of the two commit
     * are not null.
     *
     * @param filename The name of the file.
     * @param commit1 The first commit.
     * @param commit2 The second commit.
     */
    public static boolean fileIsModified(String filename, Commit commit1,
            Commit commit2) {
        return !commit2.hashOfTrackedFile(filename).equals(
                commit1.hashOfTrackedFile(filename));
    }

    /**
     * Merges two versions of the conflict file.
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
        return "<<<<<<< HEAD\n" + inCurrent + "=======\n" + inBranch
                + ">>>>>>>\n";
    }

    // ======================== private methods ========================

    /**
     * Returns a set view of the ancestors of the given commit. Assume that the
     * given branch does exist.
     */
    private static TreeSet<String> ancestors(String branchName) {
        String latestCommitIdOfBranch = readContentsAsString(
                join(HEADS_DIR, branchName));
        TreeSet<String> ancestors = new TreeSet<>();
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
