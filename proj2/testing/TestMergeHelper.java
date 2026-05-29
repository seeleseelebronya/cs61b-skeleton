package testing;

import gitlet.Commit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.Objects;

import static gitlet.MergeHelper.*;
import static gitlet.Repository.*;
import static gitlet.Utils.*;
import static org.junit.Assert.assertTrue;

public class TestMergeHelper {
    @Before
    @After
    public void deleteRepository() {
        if (GITLET_DIR.exists()) {
            rm_rf(GITLET_DIR);
        }

        for (int i = 1; i <= 3; i += 1) {
            join(CWD, String.format("wug%d.txt", i)).delete();
        }
    }

    @Test
    public void testFindLCA() {
        init();

        writeWug(1);
        add("wug1.txt");
        commit("added wug1");

        branch("new-branch");

        writeWug(2);
        add("wug2.txt");
        commit("added wug2 in master");

        checkoutBranch("new-branch");
        writeWug(3);
        add("wug3.txt");
        commit("added wug3 in new-branch");

        String lcaId = latestCommonAncestor("master", "new-branch");
        Commit lca = Commit.readCommit(lcaId);
        assertTrue("LCA is not expected one" , lca.tracks("wug1.txt"));
    }

    // ==================== helper methods =====================

    private void rm_rf(File root) {
        if (root.isFile()) {
            root.delete();
            return;
        }

        for (File f : Objects.requireNonNull(root.listFiles())) {
            rm_rf(f);
        }
        root.delete();
    }

    private void writeWug(int n) {
        String filename = String.format("wug%d.txt", n);
        writeContents(join(CWD, filename), "This is a wug");
    }
}
