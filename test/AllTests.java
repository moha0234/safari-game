import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

import test.model.JeepModelTest;
import test.model.MapModelTest;
import test.model.GameStateModelTest;
import test.view.JeepMenuViewTest;
import test.view.JeepViewTest;
import test.controller.JeepControllerTest;
import test.controller.RoadControllerTest;

/**
 * Test suite that runs all unit tests for the Safari Game
 */
@RunWith(Suite.class)
@SuiteClasses({
    // Model tests
    JeepModelTest.class,
    MapModelTest.class,
    GameStateModelTest.class,
    
    // View tests
    JeepMenuViewTest.class,
    JeepViewTest.class,
    
    // Controller tests
    JeepControllerTest.class,
    RoadControllerTest.class
})
public class AllTests {
    // The class remains empty, it's just a holder for the above annotations
} 