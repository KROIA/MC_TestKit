package net.kroia.testkit.selftest;

import net.kroia.testkit.TestCategory;
import net.kroia.testkit.TestResult;
import net.kroia.testkit.TestSuite;
import net.kroia.testkit.autotest.AutoTest;
import net.kroia.testkit.compat.ClientCompat;
import net.kroia.testkit.gui.Gui;

/**
 * TestKit's own check that an unattended autotest run drops the OS keyboard and mouse input of the game window.
 * Client only. TK-17: real input that lands in the test window must not reach a test screen.
 */
public class InputTests extends TestSuite {
    @Override
    public TestCategory getCategory() {
        return ScreenshotTests.CATEGORY;
    }

    @Override
    public Side side() {
        return Side.CLIENT;
    }

    @Override
    public void registerTests() {
        addTest("real_input_dropped", this::realInputDropped);
    }

    private TestResult realInputDropped() {
        if (!AutoTest.isEnabled() || AutoTest.isPlay()) return skip("real input is only dropped in an unattended autotest run");
        if (Gui.onClient(ClientCompat::dropRealInput)) return pass("the OS delivers no keyboard or mouse input to the game");
        return fail("keyboard or mouse input from the OS was registered again (dropped once more)");
    }
}
