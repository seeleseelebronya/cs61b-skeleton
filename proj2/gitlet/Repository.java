package gitlet;

import java.io.File;
import static gitlet.Utils.*;

/**
 * Represents a gitlet repository.
 *
 * <p>
 * This is where the main logic of the program will live. This file will handle
 * all of the command by reading/writing from/to the current file, setting up
 * persistence, and additional error checking.
 * This class will also create the {@code .gitlet} folder in CWD where we store
 * the state of repo for persistence.
 * This class defers all object specific logic to other classes, such as
 * {@code Commit}.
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

    /** The current head of this repository. */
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
    public static File currentHead() {
        return join(HEADS_DIR, currentBranchName());
    }

    /**
     * Returns {@code false} if the repo is not initialized (the {@code gitlet}
     * file is not exist), else {@code true}.
     */
    public static boolean isInitialized() {
        return GITLET_DIR.exists();
    }

    /**
     * Initialize the repository. If the {@code .gitlet} folder is already
     * exist, an error message will be printed and nothing in {@code .gitlet}
     * will be changed.
     */
    public static void init() {
        if (isInitialized()) {
            System.out.println("A Gitlet version-control system already exists in the current directory.");
            return;
        }

        makeNecessaryDirs();
        createNewBranch(INITIAL_HEAD_NAME);
        setCurrentBranch(INITIAL_HEAD_NAME);
        writeObject(INDEX, new StagingArea());
    }

    /**
     * Adds the specified file to the staging area. If the file is not exist,
     * The method will print an error message "{@code File does not exist}"
     * and return. If the file is in the current commit and not changed, the
     * method will do nothing and return. Assume that the {@code INDEX} file
     * is already exist.
     *
     * @param filename The file that will be added.
     */
    public static void add(String filename) {
        StagingArea stagingArea = readObject(INDEX, StagingArea.class);
        try {
            stagingArea.add(filename);
        } catch (GitletException e) {
            System.out.println("File does not exist.");
            return;
        }
        writeObject(INDEX, stagingArea);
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

        StagingArea s = readObject(INDEX, StagingArea.class);
        if (!s.hasChanges()) {
            System.out.println("No changes added to the commit.");
            return;
        }

        Commit newCommit = new Commit(message, s.getAddedFiles(),
                s.getStagedForRemoval(),
                readContentsAsString(currentHead()));
        String hashOfNewCommit = sha1((Object) serialize(newCommit));
        writeObject(join(OBJECT_DIR, hashOfNewCommit), newCommit);

        writeContents(join(HEADS_DIR, currentBranchName()), hashOfNewCommit);

        s.clear();
        writeObject(INDEX, s);
    }

    /**
     * Untracks the file or undo {@code add} command with the added file.
     * If the file is neither staged nor tracked by the head commit, an error
     * message will be printed.
     *
     * @param filename The name of the file.
     */
    public static void rm(String filename) {
        StagingArea s = readObject(INDEX, StagingArea.class);
        if (s.removeFromStaging(filename) != null) {
            writeObject(INDEX, s);
            return;
       }

        String currentCommitId = readContentsAsString(currentHead());
        Commit currentCommit = readObject(join(OBJECT_DIR, currentCommitId),
                Commit.class);
        if (currentCommit.tracks(filename)) {
            s.addToRemoval(filename);
            writeObject(INDEX, s);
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
        String hashOfCurrentCommit = readContentsAsString(currentHead());
        printLogs(hashOfCurrentCommit);
    }

    /**
     * Create a new branch with the given name, and point it at the current
     * head commit. This command does NOT immediately switch to the newly
     * created branch (just as in real Git). If a branch with the given name
     * already exist, an error message {@code A branch with that name already
     * exists.} will be printed.
     */
    public static void branch(String branchName) {
        try {
            createNewBranch(branchName);
        } catch (GitletException e) {
            System.out.println("A branch with that name already exists.");
        }
    }

    /**
     * Copies the specified file tracked in specified commit to the CWD.
     * If the specified commit is {@code null}, sets it to the current
     * commit. If the specified file or the specified commit do not exist,
     * an error message will be printed and nothing will be changed.
     */
    public static void checkoutFile(String filename, String commitId) {
        if (commitId == null) {
            commitId = readContentsAsString(currentHead());
        }

        Commit c;
        try {
            c = readObject(join(OBJECT_DIR, commitId), Commit.class);
        } catch (IllegalArgumentException e) {
            System.out.println("No commit with that id exists.");
            return;
        }

        String fileId = c.getHashOfFile(filename);
        if (fileId == null) {
            System.out.println("File does not exist in that commit.");
            return;
        }

        String fileContent = readContentsAsString(join(OBJECT_DIR, fileId));
        writeContents(join(CWD, filename), fileContent);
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
     * the branch {@code branchName} does already exist, a new {@code
     * GitletException} will be thrown. If the {@code HEAD} file does not exist,
     * an initial commit will be created, and it will serve as the current
     * commit.
     *
     * @param branchName The name of the new branch.
     */
    private static void createNewBranch(String branchName) {
        File newHead = join(HEADS_DIR, branchName);
        if (newHead.exists()) {
            throw new GitletException("The branch does already exist.");
        }

        String hashOfCurrentCommit;
        if (!HEAD.exists()) {
            Commit initialCommit = new Commit();
            hashOfCurrentCommit = sha1((Object) serialize(initialCommit));
            writeObject(join(OBJECT_DIR, hashOfCurrentCommit), initialCommit);
        } else {
            hashOfCurrentCommit = readContentsAsString(
                    join(HEADS_DIR, currentBranchName()));
        }

        writeContents(newHead, hashOfCurrentCommit);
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
}
