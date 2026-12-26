package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.wpilib.units.Units.Inches;
import static org.wpilib.units.Units.Millisecond;
import static org.wpilib.units.Units.Seconds;

import java.io.File;
import java.nio.file.Files;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.math.system.DCMotor;
import swervelib.core.parser.json.ADRCLoopJson;
import swervelib.core.parser.json.ADRCPropertiesJson;
import yams.commands2.config.SmartMotorControllerConfig;
import yams.core.exceptions.SmartMotorControllerConfigurationException;
import yams.core.math.ADRCConfig;
import yams.core.math.ADRCController;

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

  @Test
  void nonPositiveB0IsRefusedNamingTheValue() {
    // YAMS only refuses a zero b0, and a negative one would drive the loop the wrong way, so the
    // parser refuses both before the config is built.
    var negative = new ADRCLoopJson();
    negative.systemOrder = "FIRST";
    negative.b0 = -50.0;
    IllegalArgumentException e =
        assertThrows(
            IllegalArgumentException.class, () -> SwerveParser.buildADRCController(negative));
    assertTrue(e.getMessage().contains("b0"), e.getMessage());
    assertTrue(e.getMessage().contains("-50"), e.getMessage());

    var zero = new ADRCLoopJson();
    zero.systemOrder = "FIRST";
    zero.b0 = 0.0;
    assertThrows(IllegalArgumentException.class, () -> SwerveParser.buildADRCController(zero));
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

  @Test
  void nonPositiveMomentOfInertiaIsRefusedNamingTheValue() {
    // YAMS accepts any inertia, and a POSITION loop would read a zero or negative one as a
    // first-order plant without a word, so the parser refuses it instead.
    var negative = new ADRCLoopJson();
    negative.systemOrder = "FIRST";
    negative.momentOfInertia = -0.001;
    IllegalArgumentException e =
        assertThrows(
            IllegalArgumentException.class,
            () -> SwerveParser.applyADRC(new SmartMotorControllerConfig(), negative));
    assertTrue(e.getMessage().contains("momentOfInertia"), e.getMessage());
    assertTrue(e.getMessage().contains("-0.001"), e.getMessage());

    var zero = new ADRCLoopJson();
    zero.systemOrder = "POSITION";
    zero.momentOfInertia = 0.0;
    assertThrows(
        IllegalArgumentException.class,
        () -> SwerveParser.applyADRC(new SmartMotorControllerConfig(), zero));
  }

  // -- readAdrcProperties -------------------------------------------------------

  @Test
  void readAdrcPropertiesRefusesAMisspelledField() throws Exception {
    // A field the loops don't have is a misspelling YAGSL can't guess at: it would leave the loop
    // at the default settling time with no error, so the file fails to parse instead.
    File file = Files.createTempFile("adrcproperties", ".json").toFile();
    Files.writeString(file.toPath(), "{\"drive\":{\"systemOrder\":\"FIRST\",\"settlngTime\":0.1}}");

    IllegalArgumentException e =
        assertThrows(IllegalArgumentException.class, () -> SwerveParser.readAdrcProperties(file));
    assertTrue(e.getMessage().contains("adrcproperties.json"), e.getMessage());
    assertTrue(e.getMessage().contains("settlngTime"), e.getMessage());
  }

  @Test
  void readAdrcPropertiesAcceptsTheSchemaKey() throws Exception {
    // The $schema key every YAGSL config file conventionally carries is a property of the type, so
    // the strict reader accepts it.
    File file = Files.createTempFile("adrcproperties", ".json").toFile();
    Files.writeString(
        file.toPath(),
        "{\"$schema\":\"https://config.yagsl.com/schemas/adrcproperties.json\","
            + "\"drive\":{\"systemOrder\":\"FIRST\"}}");

    ADRCPropertiesJson properties = SwerveParser.readAdrcProperties(file);
    assertEquals("https://config.yagsl.com/schemas/adrcproperties.json", properties.schema);
    assertEquals("FIRST", properties.drive.systemOrder);
    assertNull(properties.angle);
  }

  // -- end to end: a parsed loop becomes a controller with the right gain -----

  @Test
  void driveLoopDerivesB0FromTheWheelInertia() {
    var json = new ADRCLoopJson();
    json.systemOrder = "FIRST";
    json.momentOfInertia = 0.0003;

    // A YAGSL drive config: a gear ratio, and the wheel diameter for the circumference.
    SmartMotorControllerConfig motorConfig =
        new SmartMotorControllerConfig().withGearing(6.75).withWheelDiameter(Inches.of(4));
    SwerveParser.applyADRC(motorConfig, json);

    ADRCController controller =
        motorConfig
            .getADRCController()
            .orElseThrow()
            .buildController(DCMotor.getNEO(1), motorConfig, Millisecond.of(20));

    assertEquals(1, controller.getSystemOrder());
    // b0 = G * Kt / (R * J) / (2 * pi): the mechanism's rotations per second squared per volt.
    DCMotor motor = DCMotor.getNEO(1);
    double expected = 6.75 * motor.Kt / (motor.R * 0.0003) / (2 * Math.PI);
    assertEquals(expected, controller.getB0(), expected * 1e-9);
  }

  @Test
  void angleLoopChoosesFirstOrderForAGearedAzimuth() {
    var json = new ADRCLoopJson();
    json.systemOrder = "POSITION";
    json.momentOfInertia = 0.005;

    // A heavily geared swerve azimuth: the motor's back-EMF, not the inertia, sets how fast it
    // moves, so its position loop is first order, with a speed per volt as b0.
    SmartMotorControllerConfig motorConfig = new SmartMotorControllerConfig().withGearing(12.0);
    SwerveParser.applyADRC(motorConfig, json);

    ADRCController controller =
        motorConfig
            .getADRCController()
            .orElseThrow()
            .buildController(DCMotor.getNEO(1), motorConfig, Millisecond.of(20));

    assertEquals(1, controller.getSystemOrder());
    // The mechanism's rotations per second per volt, through the gearing.
    DCMotor motor = DCMotor.getNEO(1);
    double expected = motor.Kv / (2 * Math.PI * 12.0);
    assertEquals(expected, controller.getB0(), expected * 1e-9);
  }

  @Test
  void positionLoopWithoutInertiaThrowsNamingWhatIsMissing() {
    var json = new ADRCLoopJson();
    json.systemOrder = "POSITION";
    // A b0 alone cannot choose a POSITION loop's order; the inertia is needed for that.
    json.b0 = 2.5;

    SmartMotorControllerConfig motorConfig = new SmartMotorControllerConfig().withGearing(12.0);
    SwerveParser.applyADRC(motorConfig, json);

    SmartMotorControllerConfigurationException e =
        assertThrows(
            SmartMotorControllerConfigurationException.class,
            () ->
                motorConfig
                    .getADRCController()
                    .orElseThrow()
                    .buildController(DCMotor.getNEO(1), motorConfig, Millisecond.of(20)));
    assertTrue(e.getMessage().contains("moment of inertia"), e.getMessage());
  }
}
