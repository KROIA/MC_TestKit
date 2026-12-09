package net.kroia.testkit.selftest;

import net.kroia.testkit.TestCategory;
import net.kroia.testkit.TestKitMod;
import net.kroia.testkit.TestResult;
import net.kroia.testkit.TestSuite;

import java.util.List;

/**
 * Fixture for {@link RequiredModTests} (TK-18): a suite that needs a mod that is never loaded. On demand; a run that
 * names it must report its test as skipped and list the suite in {@code missingModSuites}. Client only.
 */
public class MissingModTests extends TestSuite {
    @Override
    public TestCategory getCategory() {
        return ScreenshotTests.CATEGORY;
    }

    @Override
    public Side side() {
        return Side.CLIENT;
    }

    @Override
    public boolean onDemand() {
        return true;
    }

    @Override
    public List<String> requiredMods() {
        return List.of("testkit_absent_mod");
    }

    /** TestKit, so the fake id never shows up as an integration and {@code -Dmodutilities.tests.integration=testkit} selects it. */
    @Override
    public List<String> integrations() {
        return List.of(TestKitMod.MOD_ID);
    }

    @Override
    public void setup() {
        throw new IllegalStateException("setup ran although the required mod is not loaded");
    }

    @Override
    public void registerTests() {
        addTest("must_not_run", () -> fail("ran although its required mod is not loaded"));
    }
}
