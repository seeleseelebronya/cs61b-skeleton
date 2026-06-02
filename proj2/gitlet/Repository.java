package gitlet;

import java.io.File;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static gitlet.MergeHelper.*;
import static gitlet.Utils.*;

/**
 * Represents a gitlet repository.
 *
 * <p>
 * This is where the main logic of the program will live. This file will handle
 * all of the command by reading/writing from/to the current file, setting up
 * persistence, and additional error checking. This class will also create the
 * {@code .gitlet} folder in CWD where we store the state of repo for
 * persistence. This class defers all object specific logic to other classes,
 * such as {@code Commit}.
 * </p>
 *
 * @author seeleseelebronya
 */
public class Repository {
    /** The default branch name of repo when running {@code init} command. */
    private static final String INITIAL_HEAD_NAME = "master";

    /** The current working directory. */
    static final File CWD = new File(System.getProperty("user.dir"));

    /** The .gitlet directory. */
    static final File GITLET_DIR = join(CWD, ".gitlet");

    /** The objects' directory. */
    static final File OBJECT_DIR = join(GITLET_DIR, "objects");

    /** The references' directory. */
    static final File REFS_DIR = join(GITLET_DIR, "refs");

    /** The heads directory. */
    static final File HEADS_DIR = join(REFS_DIR, "heads");

    /** The file stores the current head of this repository. */
    static final File HEAD = join(GITLET_DIR, "HEAD");

    /** The file stores the information of files in staging area. */
    static final File INDEX = join(Repository.GITLET_DIR, "index");

    /**
     * Returns the current branch name of this repo. Assume the {@code HEAD}
     * does exist.
     */
    public static String currentBranchName() {
        return readContentsAsString(HEAD);
    }

    /**
     * Returns the file that references to the current commit of this repo.
     * Assume that the current commit does exist.
     */
    public static File currentBranchHeadFile() {
        return join(HEADS_DIR, currentBranchName());
    }

    /**
     * Returns the id of the latest commit of the given branch.
     *
     * @param branchName The name of the branch.
     * @throws IllegalArgumentException Throws if the branch does not exist.
     */
    public static String latestCommitIdOf(String branchName) {
        File branchHead = join(HEADS_DIR, branchName);
        return readContentsAsString(branchHead);
    }

    /** Returns the id of the current commit. */
    public static String currentCommitId() {
        return readContentsAsString(currentBranchHeadFile());
    }

    /**
     * Returns {@code false} if the repo is not initialized (the {@code gitlet}
     * file is not exist), else {@code true}.
     */
    public static boolean isInitialized() {
        return GITLET_DIR.exists();
    }

    /**
     * Returns the content of given file in CWD.
     *
     * @param filename The name of file.
     * @throws IllegalArgumentException Throws if the file does not exist.
     */
    public static String contentOfFileInCWD(String filename) {
        return readContentsAsString(join(CWD, filename));
    }

    /**
     * Returns the hash of given file in CWD.
     *
     * @param filename The name of file.
     * @throws IllegalArgumentException Throws if the file does not exist.
     */
    public static String hashOfFileInCWD(String filename) {
        return sha1(contentOfFileInCWD(filename));
    }

    /**
     * Checks if the file is modified since the given commit. There are two
     * scenarios the given file is "modified in CWD":
     * <p>
     * 1. The file is tracked by the given commit. The file is modified but not
     * added to the staging area.
     * </p>
     * <p>
     * 2. The file is added to the staging area but modified.
     * </p>
     *
     * @param filename The name of file.
     * @param stagingArea The staging area.
     * @param givenCommit The given commit.
     * @throws IllegalArgumentException Throws if the file does not exist.
     */
    public static boolean fileIsModifiedInCWD(String filename,
            StagingArea stagingArea, Commit givenCommit) {
        if (givenCommit.fileIsModified(filename)
                && !stagingArea.fileIsStagedToBeTracked(filename)) {
            return true;
        }

        return stagingArea.fileIsStagedAndModified(filename);
    }

    /**
     * Returns a set view of files that deleted in CWD since the given commit.
     * There are two scenarios the given file is "deleted in CWD":
     * <p>
     * 1. The file is tracked by the given commit, and it is deleted but not
     * added to the staging area for removal.
     * </p>
     * <p>
     * 2. The file is added to the staging area but deleted.
     * </p>
     *
     * @param stagingArea The staging area.
     * @param givenCommit The given commit.
     */
    public static Set<String> deletedFilesInCWD(StagingArea stagingArea,
            Commit givenCommit) {
        Set<String> returnSet = new HashSet<>();

        for (String filename : givenCommit.getTrackedFiles()) {
            if (!join(CWD, filename).exists()
                    && !stagingArea.fileIsStagedForRemoval(filename)) {
                returnSet.add(filename);
            }
        }

        for (String filename : stagingArea.getAddedFiles().keySet()) {
            if (!join(CWD, filename).exists()) {
                returnSet.add(filename);
            }
        }

        return returnSet;
    }

    // ====================== methods to handle commands ======================

    /**
     * Initialize the repository. If the {@code .gitlet} folder is already
     * exist, an error message will be printed and nothing in {@code .gitlet}
     * will be changed.
     */
    public static void init() {
        if (isInitialized()) {
            System.out.println(
                    "A Gitlet version-control system already exists in the "
                            + "current directory.");
            return;
        }

        makeNecessaryDirs();
        createNewBranch(INITIAL_HEAD_NAME);
        setCurrentBranch(INITIAL_HEAD_NAME);
        StagingArea s = new StagingArea();
        s.writeToFile();
    }

    /**
     * Adds the specified file to the staging area. If the file is not exist,
     * The method will print an error message "{@code File does not exist}" and
     * return. If the file is in the current commit and not changed, the method
     * will do nothing and return. Assume that the {@code INDEX} file is already
     * exist.
     *
     * @param filename The file that will be added.
     */
    public static void add(String filename) {
        StagingArea stagingArea = StagingArea.readStagingArea();
        try {
            stagingArea.add(filename);
        } catch (IllegalArgumentException e) {
            System.out.println("File does not exist.");
            return;
        }
        stagingArea.writeToFile();
    }

    /**
     * Creates a new {@code Commit} base on the current commit. Assume the
     * current commit is already exist. Adds the new tracked files and removes
     * the untracked files in the staging area. The parent of the new commit
     * will be the current commit. After creating the new commit, the current
     * commit will be set to the new commit.
     *
     * @param message The message of the commit.
     */
    public static void commit(String message) {
        if (message.isBlank()) {
            System.out.println("Please enter a commit message.");
            return;
        }

        StagingArea s = StagingArea.readStagingArea();
        if (!s.hasChanges()) {
            System.out.println("No changes added to the commit.");
            return;
        }

        Commit newCommit = new Commit(message, s, currentCommitId());
        newCommit.writeToFileAndUpdateHead();
        s.clear();
        s.writeToFile();
    }

    /**
     * Untracks the file or undo {@code add} command with the added file. If the
     * file is tracked in the current commit, it will be deleted if the user has
     * not already done so. If the file is neither staged nor tracked by the
     * head commit, an error message will be printed.
     *
     * @param filename The name of the file.
     */
    public static void rm(String filename) {
        StagingArea s = StagingArea.readStagingArea();
        if (s.removeFromStaging(filename) != null) {
            s.writeToFile();
            return;
        }

        String currentCommitId = currentCommitId();
        Commit currentCommit = Commit.readCommit(currentCommitId);
        if (currentCommit.tracks(filename)) {
            s.addToRemoval(filename);
            s.writeToFile();
            restrictedDelete(join(CWD, filename));
            return;
        }

        System.out.println("No reason to remove the file.");
    }

    /**
     * Starting at the current head commit, display information about each
     * commit backwards along the commit tree until the initial commit,
     * following the first parent commit links, ignoring any second parents
     * found in merge commits.
     */
    public static void log() {
        printLogs(currentCommitId());
    }

    /** Iterates in {@code OBJECTS_DIR} and prints all the commits. */
    public static void globalLog() {
        for (String hashCode : Objects.requireNonNull(
                plainFilenamesIn(OBJECT_DIR))) {
            Commit commit;
            try {
                commit = Commit.readCommit(hashCode);
            } catch (IllegalArgumentException e) {
                continue;
            }
            System.out.println(commit.toString());
        }
    }

    /**
     * Iterates in {@code OBJECTS_DIR} and prints the ids of all commits that
     * matched the message. If no commit is matched, an error message will be
     * printed.
     *
     * @param expectedCommitMessage The message of commit.
     */
    public static void find(String expectedCommitMessage) {
        boolean matched = false;
        for (String hashCode : Objects.requireNonNull(
                plainFilenamesIn(OBJECT_DIR))) {
            Commit commit;
            try {
                commit = Commit.readCommit(hashCode);
            } catch (IllegalArgumentException e) {
                continue;
            }

            if (commit.getMessage().equals(expectedCommitMessage)) {
                matched = true;
                System.out.println(commit.hash());
            }
        }

        if (!matched) {
            System.out.println("Found no commit with that message.");
        }
    }

    /**
     * Create a new branch with the given name, and point it at the current head
     * commit. This command does NOT immediately switch to the newly created
     * branch (just as in real Git). If a branch with the given name already
     * exist, an error message {@code A branch with that name already exists.}
     * will be printed.
     */
    public static void branch(String branchName) {
        try {
            createNewBranch(branchName);
        } catch (GitletException e) {
            System.out.println("A branch with that name already exists.");
        }
    }

    /**
     * Try to remove the specified branch. If the specified branch is the
     * current branch or the specified branch does not exist, nothing will be
     * changed and an error message will be printed.
     */
    public static void rmBranch(String branchName) {
        if (branchName.equals(currentBranchName())) {
            System.out.println("Cannot remove the current branch.");
            return;
        }

        File givenBranchHead = join(HEADS_DIR, branchName);
        if (!givenBranchHead.exists()) {
            System.out.println("A branch with that name does not exist.");
            return;
        }

        givenBranchHead.delete();
    }

    /**
     * Copies the specified file tracked in specified commit to the CWD. If the
     * specified commit is {@code null}, sets it to the current commit. If the
     * specified file or the specified commit do not exist, an error message
     * will be printed and nothing will be changed.
     */
    public static void checkoutFile(String filename, String commitId) {
        if (commitId == null) {
            commitId = currentCommitId();
        } else if (commitId.length() < UID_LENGTH) {
            commitId = extendAbbreviatedId(commitId);
        }

        Commit commit;
        try {
            commit = Commit.readCommit(commitId);
        } catch (IllegalArgumentException e) {
            System.out.println("No commit with that id exists.");
            return;
        }

        String fileContent = commit.readFile(filename);
        if (fileContent == null) {
            System.out.println("File does not exist in that commit.");
            return;
        }

        writeContents(join(CWD, filename), fileContent);
    }

    /**
     * Tries to checkout the latest commit (see {@link #checkoutCommit(String)})
     * in the given branch. An error message will be printed if the given branch
     * does not exist.
     *
     * @param branchName The name of branch.
     */
    public static void checkoutBranch(String branchName) {
        if (branchName.equals(currentBranchName())) {
            System.out.println("No need to checkout the current branch.");
            return;
        }

        File specifiedBranchHead = join(HEADS_DIR, branchName);
        if (!specifiedBranchHead.exists()) {
            System.out.println("No such branch exists.");
            return;
        }

        String commitId = readContentsAsString(specifiedBranchHead);
        if (!checkoutCommit(commitId)) {
            return;
        }

        setCurrentBranch(branchName);
    }

    /**
     * Tries to checkout the given commit (see {@link #checkoutCommit(String)})
     * and removes the tracked files (in current commit) not tracked by the
     * given commit.
     *
     * @param commitId The (abbreviated) id of the commit.
     */
    public static void reset(String commitId) {
        if (commitId.length() < UID_LENGTH) {
            commitId = extendAbbreviatedId(commitId);
        }

        if (!checkoutCommit(commitId)) {
            return;
        }

        Commit currentCommit = Commit.readCommit(currentCommitId());
        Commit specifiedCommit = Commit.readCommit(commitId);
        for (String filename : Objects.requireNonNull(plainFilenamesIn(CWD))) {
            if (currentCommit.tracks(filename) && !specifiedCommit.tracks(
                    filename)) {
                restrictedDelete(join(CWD, filename));
            }
        }

        writeContents(currentBranchHeadFile(), specifiedCommit.hash());
    }

    /** Prints out the current status of this repository. */
    public static void status() {
        StagingArea stagingArea = StagingArea.readStagingArea();
        System.out.println(stagingArea.toString());
    }

    /**
     * Tries to merge the given commit and the current commit.
     *
     * <p> File modifying in CWD: </p>
     * <p>
     * 1. Any files that have been modified in the given branch since the split
     * point, but not modified in the current branch since the split point will
     * be changed to their versions in the given branch.
     * </p>
     * <p>
     * 2. Any files that were not present at the split point and are present
     * only in the given branch will be checked out and staged.
     * </p>
     * <p>
     * 3. Any files present at the split point, unmodified in the current
     * branch, and absent in the given branch will be removed (and untracked).
     * </p>
     * <p>
     * 4. Any files modified in different ways in the current and given branches
     * are in conflict. The file will be replaced by the contents of two
     * versions of the file.
     * </p>
     *
     * <p> Failure Cases: </p>
     * <p> 1. The given branch is the current branch. </p>
     * <p> 2. The given branch does not exist. </p>
     * <p> 3. There are any files in the staging area. </p>
     * <p>
     * 4. The given branch is an ancestor of the current branch or vise versa.
     * </p>
     * <p> 5. A file untracked by CWD would be written or deleted. </p>
     *
     * @param branchName The name of the branch.
     */
    public static void merge(String branchName) {
        if (branchName.equals(currentBranchName())) {
            System.out.println("Cannot merge a branch with itself.");
            return;
        }

        if (!join(HEADS_DIR, branchName).exists()) {
            System.out.println("A branch with that name does not exist.");
            return;
        }

        StagingArea stagingArea = StagingArea.readStagingArea();
        if (stagingArea.hasChanges()) {
            System.out.println("You have uncommitted changes.");
            return;
        }

        Commit splitPoint = latestCommonAncestor(branchName,
                currentBranchName());
        String splitPointId = splitPoint.hash();
        if (splitPointId.equals(latestCommitIdOf(branchName))) {
            System.out.println(
                    "Given branch is an ancestor of the current branch.");
            return;
        }
        if (splitPointId.equals(currentCommitId())) {
            reset(latestCommitIdOf(branchName));
            System.out.println("Current branch fast-forwarded.");
            return;
        }

        Commit current = Commit.readCommit(currentCommitId());
        Commit given = Commit.readCommit(latestCommitIdOf(branchName));
        MergeBuffer buffer = new MergeBuffer();
        boolean hasConflict = false;
        for (String filename : allFiles(current, given, splitPoint)) {
            if (fileIsModified(filename, splitPoint, given) && current.tracks(
                    filename) && !fileIsModified(filename, splitPoint,
                    current)) {
                buffer.written.put(filename, given.readFile(filename));
            } else if (!splitPoint.tracks(filename) && !current.tracks(filename)
                    && given.tracks(filename)) {
                buffer.staged.put(filename, given.readFile(filename));
            } else if (splitPoint.tracks(filename) && !fileIsModified(filename,
                    splitPoint, current) && !given.tracks(filename)) {
                buffer.removed.add(filename);
            } else if (splitPoint.tracks(filename) && !fileIsModified(filename,
                    given, splitPoint) && !current.tracks(filename)) {
                buffer.absent.add(filename);
            } else if (fileIsModified(filename, splitPoint, given)
                    && fileIsModified(filename, splitPoint, current)
                    && !given.readFile(filename).equals(
                    current.readFile(filename))) {
                String newContent = mergeConflictFiles(
                        current.readFile(filename), given.readFile(filename));
                buffer.staged.put(filename, newContent);
                hasConflict = true;
            }
        }

        for (String filename : buffer) {
            if (!current.tracks(filename) && join(CWD, filename).exists()) {
                System.out.println(
                        "There is an untracked file in the way; delete it, or"
                                + " add and commit it first.");
                return;
            }
        }

        buffer.saveChanges(stagingArea);
        stagingArea.writeToFile();
        Commit mergeCommit = new Commit(branchName, currentBranchName(),
                buffer.filesShouldBeUntracked()); mergeCommit.writeToFileAndUpdateHead();
        if (hasConflict) {
            System.out.println("Encountered a merge conflict.");
        }
    }

    // ======================== private methods ========================

    /** Makes new directories that needed to initialize the repo. */
    private static void makeNecessaryDirs() {
        GITLET_DIR.mkdir();
        OBJECT_DIR.mkdir();
        HEADS_DIR.mkdirs();
    }

    /**
     * Switch current branch to the given branch. If the branch name is not
     * exist, a {@code GitletException} will be thrown.
     *
     * @param branchName The name of branch.
     */
    private static void setCurrentBranch(String branchName) {
        File branch = join(HEADS_DIR, branchName);
        if (!branch.exists()) {
            throw new GitletException("The branch doesn't exist.");
        }
        writeContents(HEAD, branchName);
    }

    /**
     * Create a new branch, which's head references to the current commit. If
     * the branch {@code branchName} does already exist, a new
     * {@code GitletException} will be thrown. If the {@code HEAD} file does not
     * exist, an initial commit will be created, and it will serve as the
     * current commit.
     *
     * @param branchName The name of the new branch.
     */
    private static void createNewBranch(String branchName) {
        File newHead = join(HEADS_DIR, branchName);
        if (newHead.exists()) {
            throw new GitletException("The branch does already exist.");
        }

        if (!HEAD.exists()) {
            writeContents(HEAD, branchName);
            Commit initialCommit = new Commit();
            initialCommit.writeToFileAndUpdateHead();
        }

        writeContents(newHead, currentCommitId());
    }

    /**
     * Prints out the specified commit. If the parents of the specified commit
     * is not {@code null}, call itself to print the parent commit of this
     * commit recursively. If the specified commit has more than 1 parent
     * commits, the first parent commit will be printed. Assume that the
     * specified commit does exist.
     *
     * @param hashOfCommit The hash of the specified commit.
     */
    private static void printLogs(String hashOfCommit) {
        Commit c = readObject(join(OBJECT_DIR, hashOfCommit), Commit.class);
        System.out.println(c.toString());

        String[] parents = c.getParents();
        if (parents == null) {
            return;
        }

        printLogs(parents[0]);
    }

    /**
     * Returns the full id of the given abbreviated id, or {@code null} if id
     * not matched.
     */
    private static String extendAbbreviatedId(String abbreviatedId) {
        for (String id : Objects.requireNonNull(plainFilenamesIn(OBJECT_DIR))) {
            if (id.startsWith(abbreviatedId)) {
                return id;
            }
        }
        return null;
    }

    /**
     * Tries to checkout the commit with the given commit id (not abbreviate).
     * If the commit does not exist, an error message will be printed. If there
     * is a file tracked by the specified commit but not tracked by the current
     * commit, an error message will be printed and nothing will be changed. If
     * checkout success, the staging area will be cleared.
     * <p>
     * Note: To {@code checkout} is to copy all tracked files in the given
     * branch to the CWD.
     * </p>
     * <p>
     * Note: The head will NOT be set to the given commit at all!
     * </p>
     *
     * @param commitId The id of the commit.
     * @return {@code true} if checkout success, otherwise {@code false}.
     */
    private static boolean checkoutCommit(String commitId) {
        StagingArea s = StagingArea.readStagingArea();
        Commit currentCommit = Commit.readCommit(currentCommitId());
        Commit specifiedCommit;
        try {
            specifiedCommit = Commit.readCommit(commitId);
        } catch (IllegalArgumentException e) {
            System.out.println("No commit with that id exists.");
            return false;
        }

        for (String filename : Objects.requireNonNull(plainFilenamesIn(CWD))) {
            if (!currentCommit.tracks(filename) && specifiedCommit.tracks(
                    filename) && !s.fileIsStagedToBeTracked(filename)) {
                System.out.println(
                        "There is an untracked file in the way; delete it, or"
                                + " add and commit it first.");
                return false;
            }
        }

        for (String filename : currentCommit.getTrackedFiles()) {
            restrictedDelete(filename);
        }
        specifiedCommit.writeTrackedFilesToCWD();
        s.clear();
        s.writeToFile();
        return true;
    }

    /**
     * A helper method of {@link #merge(String)}. Get all filenames in the
     * current branch, the given branch and the split point.
     *
     * @param current The current commit.
     * @param given The latest commit of the given branch.
     * @param splitPoint The split point of the current branch and the given
     * branch.
     */
    private static Set<String> allFiles(Commit current, Commit given,
            Commit splitPoint) {
        HashSet<String> allFiles = new HashSet<>();
        allFiles.addAll(current.getTrackedFiles());
        allFiles.addAll(given.getTrackedFiles());
        allFiles.addAll(splitPoint.getTrackedFiles());
        return allFiles;
    }
}
