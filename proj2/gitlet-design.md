# Gitlet Design Document

**Name**: seeleseelebronya

## Classes and Data Structures

> The `TreeMap`/`TreeSet` instead of `HashMap`/`HashSet` is used for
> persistence in this project because the order of things in a `HashMap`/
> `HashSet` is *not* deterministic. So I just simply choose the `Tree`
> collections to avoid potential problems in serializing and deserializing.

### Main

This is the entry point to our program. It checks whether the repository is
initialized and validates the first argument and the number of arguments.
The main processes of this program are in the `Repository` class.

#### Fields

There is no fields in this class since the main processes of this program are
in the `Repository` class.

### Repository

This is where the main logic of the program will live. This file will handle
all of the command by reading/writing from/to the current file, setting up
persistence, and additional error checking.  
This class will also create the `.gitlet` folder in CWD where we store the
state of repo for persistence.  
This class defers all object specific logic to other classes, such as `Commit`.

#### Fields

1. `static final File CWD = new File(System.getProperty("user.dir"))` The
   current working directory. Other classes in the package may use this filed.
   It's useful for the other `File` objects we need to use.
2. `static final File GITLET_DIR = Utils.join(CWD, ".gitlet")` The hidden
   folder where the state of repository will be stored, including `Blob`s,
   `Tree`s and `Commit`s. It is also package private as other classes will use
   it to store their state.
3. `static final File OBJECTS_DIR = Utils.join(GITLET_DIR, "objects")`
   The `File` object corresponds to the directory containing all the serialized
   `blob`s and `commit`s.
4. `static final File REFS_DIR = Utils.join(GITLET_DIR, "refs")` The
   `File` object corresponds to the directory containing all the references,
   including `head`s.
5. `static final File HEADS_DIR = Utils.join(REFS_DIR, "heads")` The
   `File` object corresponds to the directory containing all the `head`s.
6. `static File HEAD = Utils.join(GITLET_DIR, "HEAD")` The `File` object
   corresponds to the `HEAD` file, which contains the name of current branch.
7. `static final File INDEX = Utils.join(GITLET_FOLDER, "index")` The `File`
   object corresponds to the `index` file, which contains the hashes of files
   in staging area.

### Commit

A commit is a combination of a `message`, the `timestamp` and the references to
objects (files), including the name of file and the hash code of it's content.
It also contains the hash code of it's parent (commit). I use hash code instead
of references because the object that the reference correspond to will be also
written into the file in Java's file manipulation.

#### Fields

1. `private String message` The message of this commit.
2. `private Instant timestamp` The timestamp when commit created.
3. `private TreeMap<String, String> trackedFiles` The mapping of file names
   (key) and file contents (value).
4. `private String[] hashOfParents` The hash code of the parents commit of this
   commit. Because a commit can be a merge of two parents, this instance
   variable is a list.

### StagingArea

This class represent to the repository's staging area, which stores the added
files and files will be untracked in the new commit. The information of staging
area is read/write from/to the `INDEX` file in `Repository` class. A `TreeMap`
is used to store the added files, including its name and hash of its content.
So if user `add`s the same file, the `TreeMap` will deal with it automatically.
A `TreeSet` is used to store the names of untracked files. Each name in this
set is a reference to a file in the current `Commit`.

#### Fields

1. `private TreeMap<String, String> addedFiles` The map contains added files'
   name and the hash of it's content. The files in it will be added to the new
   commit.
2. `private TreeSet<String> stagedForRemoval` The Map contains the name of
   files that tracked by the current commit but will be untracked in the new
   commit.

### MergeHelper

This class is a static class provides methods for the `merge` commit, including
the method to find latest common ancestor of two branches.

### Fields

There is no field in this class.

## Algorithms

### Main

1. `public static void main(String[] args)` This is the enter point of this
   program. It checks if the repository is initialized (if needed) and validate
   the first arg and the number of args then call a method in `Repository` to
   deal with the commands.
2. `private static void validateArgNum(String[] args, int[] validNumbers)`
   This method checks if the number of arguments is in `validNumbers`. If not,
   the method will call `System.exit()` (i.e. **THE PROGRAM WILL EXIT**).
3. `private static void checkArg(String arg, String expect)` This method
   checks if the given arg is equals to the expected value. If not equals,
   an error message "{@code Incorrect operands.}" will be printed and THE
   PROGRAM WILL EXIT.
4. `private static void checkInitialized()` This method checks whether the repo
   is initialized. If not, the method will call `System.exit()`
   (i.e. **THE PROGRAM WILL EXIT**). It is used in commands that need the
   initialization of the repo. For `init` command, `Repository.init` should
   check it itself.

### Repository

#### Methods handle commands

1. `static void init()` The method to handle the `init` command. It will do:
    * Check if the repository is initialized.
    * Make directories like `.gitlet`.
    * Create the initial branch `master` and the initial commit.
    * Create the staging area.
2. `public static void add(String filename)` The method to handle `add`
   command. It will do:
    * Read the staging area (Assume it does exist).
    * Try to add the given file to the staging area. If the file does not exist,
      the method will print `File does not exist` and **RETURN**.
    * Write back the staging area.
3. `public static void commit(String message)` The method to handle `commit`
   command. It will do:
    * Check if the message is blank.
    * Read the staging area (Assume it does exist).
    * Check if there is any change in staging area.
    * Create and set a new commit.
    * Clean and write back the staging area.
4. `public static void rm(String filename)` The method to handle `rm` command.
   It will do:
    * Read the staging area (Assume it does exist).
    * Check if the file is in `addedFiles` in staging area. If is, remove the
      file from `addedFiles`, writing back staging area and **RETURN**.
    * Read the current commit.
    * Check if the file is in current commit. If is, add the file to
      `stagedForRemoval` in staging area, writing back staging area and
      **RETURN**.
    * Print the error message `No reason to remove the file`.
5. `public static void log()` The method to handle `log` command. It will do:
    * Read the current head.
    * Call the helper method `printLogs(headCurrent)` to print the commits
      recursively.
6. `public static void globolLog()` The method to handle `global-log` command.
   It will do:
    * Iterates in `OBJECTS_DIR`, catches the exceptions to avoid reading blobs
      in `OBJECTS_DIR`.
    * For each commit in commits, print it out immediately.
7. `public staitc void find(String commitMessage)` The command to handle `find`
   commit. It will do:
    * Iterates commits like `globalLog`, bug if matches the message, the commit
      id will be printed.
    * If no commit is matched, print `Found no commit with that message.`
8. `public static void branch(String branchName)` The method to handle `branch`
   command. It will do:
    * Call the `createNewBrach` method in `Repository` class to try to create
      the new branch and catch the `GitletException`.
      > Note: The head will *not* set to the new branch like Git.
    * If the `GitletException` is caught, the method will print `A branch with
      that name already exists.`
9. `public static void rmBranch` The method to handle `rm-branch` command. It
   will do:
    * Check if the specified branch is the current branch or does not exist.
      The current branch can't be removed.
    * Remove the header of the specified branch. Commits in the branch won't
      be modified.
10. `public static void checkoutFile(String commitId, String filename)` The
    method to handle `checkout -- [file name]` command and `checkout [commit id]
    -- [file name]` command. It will do:
    * If the `commitId` is `null`, set `commitId` to the id of the current
      commit.
    * If no commit with the given id exists, print `No commit with that id
      exists.` and **RETURN**.
    * Read the specified commit.
    * Query the specified file in the commit. If the file *does not* exist,
      print `File does not exist in that commit.` and **RETURN**.
    * The specified file will be copied to the CWD. If a file with the name
      `filename` does already exist in CWD, it will be overwritten.
11. `public static void checkoutBranch(String branchName)` The method to handle
    `checkout [branch name]` command. It will do:
    * If no branch with that name exists, print `No such branch exists` and
      **RETURN**.
    * If the branch is the current branch, print `No need to checkout the
      current branch.` and **RETURN**.
    * Read the latest commit of the given branch.
    * Call `checkoutCommit` to checkout the files in the given branch.
    * If checkout commit success, switch the current branch to the given
      branch.
12. `public static void reset(String commitId)` The method to handle `reset
    [commit id]`. It will do:
    * Check if the given id is abbreviated. If is, extend it to the full id.
    * Call `checkoutCommit`.
    * If checkout commit success, remove the files tracked by the current
      commit but not tracked by the given commit. Then point the head of
      the current branch to the given commit.
13. `public static void status()` The method to handle `status` command. It
    will do:
    * Read the staging area.
    * Print `stagingArea.toString()`. The `StagingArea` class will handle the
      reading and formatting of status of the repository.
14. `public static void merge(String branchName)` The method to handle `merge`
    command. It will do:
    * Check if the given branch is the current branch.
    * Check if the given branch does exist.
    * Read the staging area and check if the repository has changed (i.e. the
      stating area is not empty, both in added files and removal.
    * Find the latest common ancestor (a.k.a. the split point).
    * Check if the given branch is an ancestor of the current branch or vise
      versa.
    * Create two buffers for files. For each file in the union of CWD, current
      branch, given branch and the split point, continue with these steps below:
      1. If the file have been modified in the given branch since the split
         point, but not modified in the current branch since the split point,
         checked out it from the commit at the front of the given branch to
         the *written buffer*.
      2. If the file was not present at the split point and is present only in
         the given branch, it will be checked out from the commit at the front
         of the given branch to staged buffer.
      3. If the file presents at the split point, unmodified in the current
         branch, and absent in the given branch, it will be added to *removed
         (and untracked) buffer*.
      4. If the file is modified in different ways in the current and given
         branches, it will be merged and added to *staged buffer*.
    * For each file in all buffers, if the file is untracked in the current
      commit. An error message will be printed and nothing will be changed.
    * Write the files in the *written buffer* to CWD. Remove the files in the
      *removed buffer*.
    * Print a message. if there was any conflict file, print an extra message.

#### Important helper methods

1. `private static void setCurrentBranch(String branchName)` This method switch
   current branch to the given branch. If the branch name is not exist, a
   `GitletException` will be thrown.
2. `private static void createNewBranch(String branchName)` This method is used
   to create a new branch, which's head reference to the current head. If the
   branch `branchName` does already exist, a new `GitletException` will be
   thrown. The head of new branch will be the reference to the current commit.
   *If the `HEAD` file does not exist, an initial commit will be created, and
   it will serve as the current commit.*
3. `private static void printLogs(String hashOfCommit)` This method is used to
   print the current commit and it's first parent recursively. Assume that
   the given commit does exist.
4. `public static boolean fileIsModifiedInCWD(String filename,
            StagingArea stagingArea, Commit currentCommit)` The method to check
   if the given file is modified. A file in CWD is "modified" if and only if
   it matches one of these two scenarios below:
   1. The file is tracked by the current commit, and it is modified but not
      added to the staging area.
   2. The file is added to the staging area but modified.
5. `public static Set<String> DeletedFilesInCWD(StagingArea stagingArea,
            Commit currentCommit)` The method to detect the deleted files. A
   file in CWD is "deleted" if and only if it matches one of these two
   scenarios below:
   1. The file is tracked by the current commit. The file is deleted but not
      added to the staging area for removal.   
   2. The file is added to the staging area but deleted.
6. `private static boolean checkoutCommit(String commitId)` The helper method
   for `checkout [branch name]` command and `reset [commit id]` command.
   * To `checkout commit` is to copy all the files tracked by the specified
     commit to the CWD. If there is a file in CWD share the same name to a file
     tracked by the specified commit, it will be overwritten except the failure
     case (see below).
   * Failure case: An untracked (i.e. not staged or tracked by the current
     commit) file in CWD would be overwritten.
7. `private static String extendAbbreviatedId(String abbreviatedId)` The helper
   method for `checkout [commit id] -- [file name]` command and `reset`
   command. It will extend the abbreviated id to the full id.

### Commit

#### Constructors

1. `public Commit()` The initial commit constructor, which create a commit with
   no files and the timestamp is `00:00:00 UTC, Thursday, 1 January 1970`.
2. `public Commit(String message, StagingArea s, String hashOfParent)` Create a
   new commit based on the current commit with the given `message` and staging
   area.
3. `public Commit(String givenBranchName, String currentBranchName)` Create 
   a new commit based on two branches (i.e. merge the given commits).

#### Non-static methods

1. `public int compareTo(Commit commit)` Overrides the `compareTo` method.
   Compares the timestamp of this commit to the timestamp of the given commit.
2. `public String toString()` Overrides the `toString` method, the return String
   is formatted as below:
   ```
   ===
   commit a0da1ea5a15ab613bf9961fd86f010cf74c7ee48
   Date: Thu Nov 9 20:00:05 2017 -0800
   A commit message.
   
   ```
3. `public String hashOfTrackedFile(String filename)` Returns the hash of the
   specified file that tracked in this commit. If the file is not tracked in
   this commit, returns `null`.
4. `public String readFile(String filename)` Returns the file content, or `null`
   if the file is not tracked by this commit.
5. `public void writeToFileAndUpdateHead()` Write this commit to `OBJECT_DIR`
   with the file name that is the hash of this commit and update the current
   head. Assume that the branch head file does exist.

#### Static methods

1. `public static Commit readCommit(String commitId)` Reads commit from file
   with the given commit id.

### StagingArea

#### Non-static methods

1. `public String toString()` Overrides the `toString` method. Reads and
   formats the status of the repository, including `Branches`, `Staged Files`
   (i.e. files in `addedFiles`), `Removed Files` (i.e. files in
   `stagedForRemoval`), `Modifications Not Staged For Commit` (including deleted
   files and modified files) and `Untracked Files`.
2. `public void add(String filename)` Adds the given files to the `addedFiles`
   in staging area. If the file does not exist, a `GitletException` will be
   thrown.
3. `public String removeFromStanging(String filename)` Removes the given file
   from staging area (i.e. undo the `add` command). If the return value is not
   `null`, that means the specified file was added to the staging area before.
   If the return value is `null`, that means the specified file does not exist
   in `addedFiles` in staging area.
4. `public void addToRemoval(String filename)` Add the given file to
   `stagedForRemoval` in staging area (i.e. this file won't be tracked in the
   new commit). **ASSUME THAT THE SPECIFIED FILE IS TRACKED IN THE CURRENT
   COMMIT.**
5. `public void clear()` Clears the staging area.
6. `public void writeToFile()` Writes the staging area to the `INDEX` file.

#### Static methods

1. `public static StagingArea readStagingArea()` Reads the staging area from
   the `INDEX` file.

### MergeHelper

#### Static methods

1. `public static String latestCommonAncestor(String branch1, String branch2)`
   Finds the *latest common ancestor* of the given branches. This method find
   the ancestors of each branch respectively, then takes the intersection of
   two ancestors sets. Finally returns the latest common ancestor of two
   branches. `TreeSet` is used here to find the max item in the set easily.
2. `public static boolean fileIsModified(String filename, String branch1,
            String branch2)` Checks if the file is modified in branch2 since
   branch1.

### MergeBuffer

TODO: A subclass in `MergeHelper` to temperately store the changes.

## Persistence

The directory structure looks like this:

```
CWD                             <==== Whatever the current working directory is.
└── .gitlet                     <==== All persistant data is stored within here.
    ├── index                   <==== Stores the references to the blobs in the
    │                                 staging area.
    ├── HEAD                    <==== Stores the name of the current head.
    ├── refs                    <==== The references in the repository,
    │   │                             including heads.
    │   ├── heads               <==== The heads in this repository.
    │   │   ├── master          <==== The default head (master branch).
    │   │   ├── origin          <==== The remote branches directory.
    │   │   │   └── master      <==== A branch fetched from the remote 
    │   │   │                         repository.
    │   │   └── ...
    │   │
    │   └── remotes             <==== The remotes in this repository.
    │       ├── origin          <==== A remote named `origin`.
    │       │   └── SOURCE      <==== The source (path) of the remote.
    │       │
    │       └── ...
    │
    └── objects                 <==== All blobs and commits are stored in this
        │                             directory.
        ├── 0f...               <==== A single blob/commit instance stored to a
        │                             file, which's name is the hash code of
        │                             instance.
        ├── 2e...
        ├── cc...
        └── ...
```

### Initialize

When initializing the repository, all the directories in the directory
structure will be created. An initial commit will be stored in the `objects`
folder. The default head (branch) `master` will be created in `heads` folder.
The `master` head reference to the initial commit. The `HEAD` file stores
the current branch (which is `master`) will be created. The staging area will be
created and stored in `index` file.

### Tracking Files in Staging Area

When a file that will be added to the new commit added to the staging area. The
staging area will store the file's name and hash of it's content, then write the
content of file to a new file in `objects/` with the hash as name.

### Unracking Files in Staging Area

When a tracked file will be untracked in the new commit, it will be added to the
`stagedForRemoval` set. When the new commit created, the files in the set will
be removed in `trackedFiles` in the new `Commit`.

### Saving State

Whenever a new Commit or Blob is created, it is serialized and written to the
`objects/` directory with its SHA-1 hash as the filename. The current state of
the staging area is serialized to the `index` file.

### Updating Pointers

When a commit is successfully made, we write the new commit's SHA-1 string into
the current branch's file inside `refs/heads/`.

### State Recovery

When the program restarts (e.g., executing a log command), it first reads the
`HEAD` file to know which branch we are on. Then it reads the corresponding file
in `refs/heads/` to get the SHA-1 of the current commit. Finally, it uses this
SHA-1 to deserialize the Commit object from the `objects/` directory, completely
restoring the runtime state.

### Checkout Branch

When the `checkout [branch name]` command is used, all the edge cases will be
checked before writing file to the CWD so that the CWD will not be changed if
encounters the failure cases.
