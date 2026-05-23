# Gitlet Design Document

**Name**: seeleseelebronya

## Classes and Data Structures

### Repository

This is where the main logic of the program will live. This file will handle
all of the command by reading/writing from/to the current file, setting up
persistence, and additional error checking.  
This class will also create the `.gitlet` folder in CWD where we store the
state of repo for persistence.  
This class defers all object specific logic to other classes, such as `Blob`,
`Tree` and `Commit`.

#### Fields

1. `static final File CWD = new File(System.getProperty("user.dir"))` The
   current working directory. Other classes in the package may use this filed.
   It's useful for the other `File` objects we need to use.
2. `static final File GITLET_FLODER = Utils.join(CWD, ".gitlet")` The hidden
   folder where the state of repository will be stored, including `Blob`s, 
   `Tree`s and `Commit`s. It is also package private as other classes will use
   it to store their state.
3. `static final File OBJECTS_FOLDER = Utils.join(GITLET_FLODER, "objects")`
   The `File` object corresponds to the directory containing all the serialized
   `Blob` objects.

### Commit

A commit is a combination of a `message`, the `timestamp` and the references to
objects (files), including the name of file and the hash code of it's content.
It also contains the hash code of it's parent (commit). I use hash code instead
of references because the object that the reference correspond to will be also
written into the file in Java's file manipulation.

#### Fields

1. `private static final File COMMITS_FOLDER =
        Utils.join(GITLET_FOLDER, "commits")` The `File` object corresponds to
folder stores the commits of this repository.
2. `private String message` The message of this commit.
3. `private ZonedDateTime date` The timestamp when commit created.
4. `private HashMap<String, String> trackedFiles` The mapping of file names
   (key) and file contents (value). 
5. `private String[] hashOfParent` The hash code of the parent commit of this
   commit. Because a commit can be a merge of two parents, this instance
   variable is a list.

## Algorithms

## Persistence

