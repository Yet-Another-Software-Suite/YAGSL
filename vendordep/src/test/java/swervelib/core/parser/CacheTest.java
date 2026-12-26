package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.simulation.SimHooks;

/** The validity period is in milliseconds, while WPILib's clock counts nanoseconds. */
class CacheTest {

  @BeforeEach
  void pauseClock() {
    HAL.initialize();
    SimHooks.pauseTiming();
  }

  @AfterEach
  void resumeClock() {
    SimHooks.resumeTiming();
  }

  @Test
  void valueGoesStaleAfterItsValidityPeriod() {
    var cache = new Cache<>(() -> 1, 20);
    assertFalse(cache.isStale(), "just read");
    SimHooks.stepTiming(0.019);
    assertFalse(cache.isStale(), "19 ms old, valid for 20 ms");
    SimHooks.stepTiming(0.002);
    assertTrue(cache.isStale(), "21 ms old, valid for 20 ms");
    cache.update();
    assertFalse(cache.isStale(), "just updated");
  }

  @Test
  void updatedValidityPeriodIsInMillisecondsToo() {
    var cache = new Cache<>(() -> 1, 20);
    cache.updateValidityPeriod(50);
    SimHooks.stepTiming(0.049);
    assertFalse(cache.isStale(), "49 ms old, valid for 50 ms");
    SimHooks.stepTiming(0.002);
    assertTrue(cache.isStale(), "51 ms old, valid for 50 ms");
  }
}
