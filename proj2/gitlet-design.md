# Gitlet Design Document

**Name**: seeleseelebronya

## Classes and Data Structures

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
2. `static final File GITLET_FLODER = Utils.join(CWD, ".gitlet")` The hidden
   folder where the state of repository will be stored, including `Blob`s,
   `Tree`s and `Commit`s. It is also package private as other classes will use
   it to store their state.
3. `static final File OBJECTS_FOLDER = Utils.join(GITLET_FOLDER, "objects")`
   The `File` object corresponds to the directory containing all the serialized
   `blob`s and `commit`s.
4. `static final File REFS_FOLDER = Utils.join(GITLET_FOLDER, "refs")` The
   `File` object corresponds to the directory containing all the references,
   including `head`s.
5. `static final File HEADS_FOLDER = Utils.join(REFS_FOLDER, "heads")` The
   `File` object corresponds to the directory containing all the `head`s.
6. `static final File HEAD = Utils.join(GITLET_FOLDER, "HEAD")` The `File`
   object corresponds to the `HEAD` file, which contains the name of current
   branch.
7. `static final File INDEX = Utils.join(GITLET_FOLDER, "index")` The `File`
   object corresponds to the `index` file, which contains the hashes of files
   in staging area.
8. `String[] hashOfStagedFiles` The references to all the files in the staging
   area. It reads/writes from/to the `index` file.

### Commit

A commit is a combination of a `message`, the `timestamp` and the references to
objects (files), including the name of file and the hash code of it's content.
It also contains the hash code of it's parent (commit). I use hash code instead
of references because the object that the reference correspond to will be also
written into the file in Java's file manipulation.

#### Fields

1. `private String message` The message of this commit.
2. `private ZonedDateTime date` The timestamp when commit created.
3. `private TreeMap<String, String> trackedFiles` The mapping of file names
   (key) and file contents (value).
4. `private String[] hashOfParent` The hash code of the parent commit of this
   commit. Because a commit can be a merge of two parents, this instance
   variable is a list.

## Algorithms

## Persistence

The directory structure looks like this:

```
CWD                             <==== Whatever the current working directory is.
└── .gitlet                     <==== All persistant data is stored within here.
    ├── index                   <==== Stores the references to the blobs in the
    │                                 staging area.
    ├── HEAD                    <==== Stores the directory of the current head.
    ├── refs                    <==== The references in the repository,
    │   │                             including heads.
    │   └── heads               <==== The heads in this repository.
    │       ├── master          <==== The default head (master branch).
    │       └── ...
    └── objects                 <==== All blobs and commits are stored in this
        │                             directory.
        ├── 0f...               <==== A single blob/commit instance stored to a
        │                             file, which's name is the hash code of
        │                             instance.
        ├── 2e...
        ├── cc...
        └── ...
```

The `Repository` will set up all persistence. When the `init` command is used,
it will:

1. If the `.gitlet` folder _does_ exist, the program will print out an error
   message (`A Gitlet version-control system already exists in the current
   directory.`) and exit.
2. If the `.gitlet` folder _doesn't_ exist, the program will follow steps as
   below.
3. Create the `.gitlet` folder.
4. Create the `.gitlet/objects` folder.
5. Create the `.gitlet/refs` folder.
6. Create the `.gitlet/refs/heads` folder.
7. Create a commit contains no files in `.gitlet/object`, which's message will
   be `initial commit` and the timestamp will be 00:00:00 UTC, Thursday, 1,
   January 1970.
8. Create the `master` file stores the reference (hash) of the initial commit.
9. Create the `HEAD` file in `.gitlet`. The content in `Head` will be `master`.

When the `add [file name]` command is used, we will do:

1. If the `.gitlet` _doesn't_ exist, the program will exit.
2. If the file _doesn't_ exist, the program will print out an error message (
   `File does not exist`) and exit.
3. A `blob` contains the content of file will be created in `.gitlet/objects`.
4. The reference of the `blob` in step 3 will be added to the `index` file.
