package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.wpilib.units.Units.Seconds;

import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.wpilib.hardware.hal.HAL;
import swervelib.core.parser.json.ADRCLoopJson;
import yams.commands2.config.SmartMotorControllerConfig;
import yams.core.math.ADRCConfig;

class SwerveParserADRCTest {

  // YAMS's motor config constructor reports usage and shows a hint through the DriverStation
  // display, so a test that builds one needs HAL running, as SwerveParserTelemetryTest starts it.
  @BeforeAll
  static void initializeHal() {
    HAL.initialize();
  }

  // -- parseSystemOrder ------------------------------------------------------

  @Test
  void systemOrderMatchesCaseInsensitivelyAndIgnoresWhitespace() {
    assertEquals(ADRCConfig.SystemOrder.FIRST, SwerveParser.parseSystemOrder(" first "));
    assertEquals(ADRCConfig.SystemOrder.POSITION, SwerveParser.parseSystemOrder("Position"));
  }

  @Test
  void missingSystemOrderThrowsNamingTheFile() {
    IllegalArgumentException nullOrder =
        assertThrows(IllegalArgumentException.class, () -> SwerveParser.parseSystemOrder(null));
    assertTrue(nullOrder.getMessage().contains("systemOrder"), nullOrder.getMessage());
    assertTrue(nullOrder.getMessage().contains("adrcproperties.json"), nullOrder.getMessage());

    IllegalArgumentException blankOrder =
        assertThrows(IllegalArgumentException.class, () -> SwerveParser.parseSystemOrder("  "));
    assertTrue(blankOrder.getMessage().contains("systemOrder"), blankOrder.getMessage());
  }

  @Test
  void unknownSystemOrderThrowsListingTheValidOnes() {
    IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class, () -> SwerveParser.parseSystemOrder("FIFTH"));
    assertTrue(e.getMessage().contains("FIFTH"), e.getMessage());
    assertTrue(e.getMessage().contains("POSITION"), e.getMessage());
  }

  // -- buildADRCController ---------------------------------------------------

  @Test
  void fullSectionMapsEveryValue() {
    var json = new ADRCLoopJson();
    json.systemOrder = "POSITION";
    json.settlingTime = 0.15;
    json.b0 = 2.5;
    json.bandwidthScale = 0.8;
    json.inputDelay = 0.01;
    json.cascaded = true;

    ADRCConfig config = SwerveParser.buildADRCController(json);

    assertEquals(Optional.of(ADRCConfig.SystemOrder.POSITION), config.getSystemOrder());
    assertEquals(0.15, config.getSettlingTime().orElseThrow().in(Seconds), 1e-12);
    assertEquals(2.5, config.getB0().getAsDouble(), 1e-12);
    assertEquals(0.8, config.getBandwidthScale().getAsDouble(), 1e-12);
    assertEquals(0.01, config.getInputDelay().orElseThrow().in(Seconds), 1e-12);
    assertTrue(config.isCascaded());
  }

  @Test
  void unsetValuesStayUnsetForTheControllerDefaults() {
    var json = new ADRCLoopJson();
    json.systemOrder = "FIRST";

    ADRCConfig config = SwerveParser.buildADRCController(json);

    assertEquals(Optional.of(ADRCConfig.SystemOrder.FIRST), config.getSystemOrder());
    // ADRCConfig fills each of these with its own default when the controller is built.
    assertTrue(config.getSettlingTime().isEmpty());
    assertTrue(config.getB0().isEmpty());
    assertTrue(config.getBandwidthScale().isEmpty());
    assertTrue(config.getInputDelay().isEmpty());
    assertFalse(config.isCascaded());
  }

  // -- applyADRC ---------------------------------------------------------------

  @Test
  void applyADRCConfiguresTheControllerAndTheInertia() {
    var json = new ADRCLoopJson();
    json.systemOrder = "FIRST";
    json.momentOfInertia = 0.002;

    SmartMotorControllerConfig config =
        SwerveParser.applyADRC(new SmartMotorControllerConfig(), json);

    assertTrue(config.getADRCController().isPresent());
    assertEquals(
        ADRCConfig.SystemOrder.FIRST,
        config.getADRCController().orElseThrow().getSystemOrder().orElseThrow());
    assertTrue(config.isMomentOfInertiaConfigured());
    assertEquals(0.002, config.getMOI(), 1e-12);
  }

  @Test
  void applyADRCWithoutInertiaLeavesThePlaceholderAlone() {
    var json = new ADRCLoopJson();
    json.systemOrder = "FIRST";
    json.b0 = 1.5;

    SmartMotorControllerConfig config =
        SwerveParser.applyADRC(new SmartMotorControllerConfig(), json);

    assertTrue(config.getADRCController().isPresent());
    // The controller uses the explicit b0, so the placeholder inertia is never used.
    assertFalse(config.isMomentOfInertiaConfigured());
  }
}
