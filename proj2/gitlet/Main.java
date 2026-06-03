package gitlet;

/**
 * Driver class for Gitlet, a subset of the Git version-control system.
 *
 * @author seeleseelebronya
 */
public class Main {

    /**
     * Usage: java gitlet.Main ARGS, where ARGS contains
     * {@code <COMMAND> <OPERAND1> <OPERAND2> ...}
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please enter a command.");
            System.exit(0);
        }
        switch (args[0]) {
            case "init":
                validateArgNum(args, new int[]{1});
                Repository.init();
                break;
            case "add":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.add(args[1]);
                break;
            case "commit":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.commit(args[1]);
                break;
            case "rm":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.rm(args[1]);
                break;
            case "log":
                validateArgNum(args, new int[]{1});
                checkInitialized();
                Repository.log();
                break;
            case "global-log":
                validateArgNum(args, new int[]{1});
                checkInitialized();
                Repository.globalLog();
                break;
            case "find":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.find(args[1]);
                break;
            case "branch":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.branch(args[1]);
                break;
            case "rm-branch":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.rmBranch(args[1]);
                break;
            case "checkout":
                validateArgNum(args, new int[]{2, 3, 4});
                checkInitialized();
                if (args.length == 2) {
                    Repository.checkoutBranch(args[1]);
                } else if (args.length == 3) {
                    checkArg(args[1], "--");
                    Repository.checkoutFile(args[2], null);
                } else {
                    checkArg(args[2], "--");
                    Repository.checkoutFile(args[3], args[1]);
                }
                break;
            case "reset":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.reset(args[1]);
                break;
            case "status":
                validateArgNum(args, new int[]{1});
                checkInitialized();
                Repository.status();
                break;
            case "merge":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                Repository.merge(args[1]);
                break;
            case "add-remote":
                validateArgNum(args, new int[]{3});
                checkInitialized();
                RemoteHelper.addRemote(args[1], args[2]);
                break;
            case "rm-remote":
                validateArgNum(args, new int[]{2});
                checkInitialized();
                RemoteHelper.rmRemote(args[1]);
                break;
            case "push":
                validateArgNum(args, new int[]{3});
                checkInitialized();
                RemoteHelper.push(args[1], args[2]);
                break;
            case "fetch":
                validateArgNum(args, new int[]{3});
                checkInitialized();
                RemoteHelper.fetch(args[1], args[2]);
                break;
            case "pull":
                validateArgNum(args, new int[]{3});
                checkInitialized();
                RemoteHelper.pull(args[1], args[2]);
                break;
            default:
                System.out.println("No command with that name exists.");
                System.exit(0);
                break;
        }
    }

    /**
     * Checks if the number of args is valid. If not valid, an error message
     * "{@code Incorrect operands.}" will be printed and THE PROGRAM WILL EXIT.
     *
     * @param args The arguments of this program.
     * @param validNumbers The expected numbers of args.
     */
    private static void validateArgNum(String[] args, int[] validNumbers) {
        for (int number : validNumbers) {
            if (number == args.length) {
                return;
            }
        }
        System.out.println("Incorrect operands.");
        System.exit(0);
    }

    /**
     * Checks if the given arg is equals to the expected value. If not equals,
     * an error message "{@code Incorrect operands.}" will be printed and THE
     * PROGRAM WILL EXIT.
     *
     * @param arg The arg to be checked.
     * @param expect The expected content of arg.
     */
    private static void checkArg(String arg, String expect) {
        if (!arg.equals(expect)) {
            System.out.println("Incorrect operands.");
            System.exit(0);
        }
    }

    /**
     * Checks if the repository is initialized. If the repo is not initialized,
     * an error message "{@code Not in an initialized Gitlet directory.}" will
     * be printed and THE PROGRAM WILL EXIT.
     */
    private static void checkInitialized() {
        if (!Repository.isInitialized()) {
            System.out.println("Not in an initialized Gitlet directory.");
            System.exit(0);
        }
    }
}
