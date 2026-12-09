package net.kroia.testkit.selftest;

import net.kroia.testkit.TestCategory;
import net.kroia.testkit.TestKitMod;
import net.kroia.testkit.TestRegistry;
import net.kroia.testkit.TestResult;
import net.kroia.testkit.TestSuite;

import java.util.List;

/**
 * TestKit's own check of {@link TestSuite#requiredMods()} and {@link TestSuite#requiresMod}. Client only.
 * TK-18: this suite needs TestKit itself (always loaded, so it runs); {@link MissingModTests} needs an absent mod.
 */
public class RequiredModTests extends TestSuite {
    private static final String ABSENT_MOD = "testkit_absent_mod";

    @Override
    public TestCategory getCategory() {
        return ScreenshotTests.CATEGORY;
    }

    @Override
    public Side side() {
        return Side.CLIENT;
    }

    @Override
    public List<String> requiredMods() {
        return List.of(TestKitMod.MOD_ID);
    }

    @Override
    public void registerTests() {
        addTest("suite_runs_with_its_mod_loaded", () -> pass("the suite ran with its required mod loaded"));
        addTest("test_skips_without_its_mod", this::testSkipsWithoutItsMod);
        addTest("test_runs_with_its_mod", this::testRunsWithItsMod);
        addTest("missing_suite_is_detected", this::missingSuiteIsDetected);
    }

    private TestResult testSkipsWithoutItsMod() {
        TestResult r = requiresMod(ABSENT_MOD, () -> fail("ran")).get();
        String reason = TestRegistry.missingModReason(ABSENT_MOD);
        if (r.getStatus() == TestResult.Status.SKIP && reason.equals(r.getMessage())) return pass("skipped: " + reason);
        return fail("expected SKIP '" + reason + "' but got " + r.getStatus() + " '" + r.getMessage() + "'");
    }

    private TestResult testRunsWithItsMod() {
        TestResult r = requiresMod(TestKitMod.MOD_ID, () -> pass("ran")).get();
        if (r.getStatus() == TestResult.Status.PASS) return pass("ran with its mod loaded");
        return fail("expected PASS but got " + r.getStatus() + " '" + r.getMessage() + "'");
    }

    private TestResult missingSuiteIsDetected() {
        String missing = TestRegistry.missingMod(new MissingModTests());
        if (ABSENT_MOD.equals(missing)) return pass("detected " + missing);
        return fail("expected " + ABSENT_MOD + " but got " + missing);
    }
}
