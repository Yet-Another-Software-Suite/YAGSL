package swervelib.core.parser.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.avaje.jsonb.Jsonb;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.hardware.imu.OnboardIMU;
import org.wpilib.math.system.DCMotor;
import swervelib.core.parser.deserializer.ReflectionsManager.VendorMotorController;
import swervelib.core.parser.json.DeviceJson.VENDOR;

class DeviceJsonTest {

  // ---------------------------------------------------------------------------
  // getDCMotor — valid motor types
  // ---------------------------------------------------------------------------

  @Test
  void getDCMotor_neo_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("neo");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_neo2_sameAsNeo() {
    DCMotor neo = DeviceJson.getDCMotor("neo");
    DCMotor neo2 = DeviceJson.getDCMotor("neo2");
    assertNotNull(neo2);
    // Both resolve to DCMotor.getNEO(1); stall torque must match.
    assertEquals(neo.stallTorque, neo2.stallTorque, 1e-9);
    assertEquals(neo.freeSpeed, neo2.freeSpeed, 1e-9);
  }

  @Test
  void getDCMotor_neo550_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("neo550");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_vortex_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("vortex");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_minion_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("minion");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_krakenx44_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("krakenx44");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_krakenx60_returnsNonNull() {
    DCMotor result = DeviceJson.getDCMotor("krakenx60");
    assertNotNull(result);
    assert result.stallTorque > 0;
  }

  @Test
  void getDCMotor_falcon_returnsFalcon500() {
    DCMotor result = DeviceJson.getDCMotor("falcon");
    DCMotor falcon500 = DCMotor.getFalcon500(1);
    assertEquals(falcon500.freeSpeed, result.freeSpeed, 1e-9);
    assertEquals(falcon500.stallTorque, result.stallTorque, 1e-9);
  }

  @Test
  void getDCMotor_falcon500_matchesFalcon() {
    DCMotor falcon = DeviceJson.getDCMotor("falcon");
    DCMotor falcon500 = DeviceJson.getDCMotor("falcon500");
    assertEquals(falcon.freeSpeed, falcon500.freeSpeed, 1e-9);
    assertEquals(falcon.stallTorque, falcon500.stallTorque, 1e-9);
  }

  @Test
  void getDCMotor_foc_returnsTheFOCMotors() {
    assertEquals(DCMotor.getKrakenX44Foc(1).freeSpeed, DeviceJson.getDCMotor("krakenx44foc").freeSpeed, 1e-9);
    assertEquals(DCMotor.getKrakenX60Foc(1).freeSpeed, DeviceJson.getDCMotor("krakenx60foc").freeSpeed, 1e-9);
    assertEquals(DCMotor.getKrakenX60Foc(1).stallTorque, DeviceJson.getDCMotor("krakenx60foc").stallTorque, 1e-9);
    assertEquals(DCMotor.getFalcon500Foc(1).freeSpeed, DeviceJson.getDCMotor("falconfoc").freeSpeed, 1e-9);
    assertEquals(DCMotor.getFalcon500Foc(1).freeSpeed, DeviceJson.getDCMotor("falcon500foc").freeSpeed, 1e-9);
    // The FOC and non-FOC motors differ, so a TalonFX drives each as named.
    assertNotEquals(DeviceJson.getDCMotor("krakenx60").freeSpeed, DeviceJson.getDCMotor("krakenx60foc").freeSpeed);
  }

  @Test
  void getDCMotor_pulsar_returns7500RpmFreeSpeed() {
    DCMotor result = DeviceJson.getDCMotor("pulsar");
    // DCMotor takes its free speed in radians per second.
    assertEquals(7500 * 2 * Math.PI / 60, result.freeSpeed, 1e-9);
    assertEquals(3.1, result.stallTorque, 1e-9);
    // YAMS recognizes a Talon FXS's Pulsar by comparing against its own model.
    DCMotor pulsar = yams.core.motorcontrollers.YMotors.getThriftyPulsar(1);
    assertEquals(pulsar.freeSpeed, result.freeSpeed, 0);
    assertEquals(pulsar.stallTorque, result.stallTorque, 0);
    assertEquals(pulsar.stallCurrent, result.stallCurrent, 0);
    assertEquals(pulsar.freeCurrent, result.freeCurrent, 0);
  }

  // ---------------------------------------------------------------------------
  // getDCMotor — invalid motor types
  // ---------------------------------------------------------------------------

  @ParameterizedTest
  @ValueSource(strings = {"invalid_type", "brushed", ""})
  void getDCMotor_invalidType_throwsIllegalArgumentException(String motorType) {
    assertThrows(
        IllegalArgumentException.class,
        () -> DeviceJson.getDCMotor(motorType),
        "Expected IllegalArgumentException for motor type: " + motorType);
  }

  // ---------------------------------------------------------------------------
  // getMotorController
  // ---------------------------------------------------------------------------

  private static DeviceJson deviceWithType(String type) {
    DeviceJson d = new DeviceJson();
    d.type = type;
    d.id = 1;
    return d;
  }

  @Test
  void getMotorController_sparkmaxNeo_returnsSparkMax() {
    assertEquals(
        VendorMotorController.SPARKMAX, deviceWithType("sparkmax_neo").getMotorController());
  }

  @Test
  void getMotorController_sparkflexVortex_returnsSparkFlex() {
    assertEquals(
        VendorMotorController.SPARKFLEX, deviceWithType("sparkflex_vortex").getMotorController());
  }

  @Test
  void getMotorController_talonfxKrakenx60_returnsTalonFX() {
    assertEquals(
        VendorMotorController.TALONFX, deviceWithType("talonfx_krakenx60").getMotorController());
  }

  @Test
  void getMotorController_talonfxFalcon_returnsTalonFX() {
    assertEquals(
        VendorMotorController.TALONFX, deviceWithType("talonfx_falcon").getMotorController());
  }

  @Test
  void getMotorController_talonfxsNeo_returnsTalonFXS() {
    assertEquals(
        VendorMotorController.TALONFXS, deviceWithType("talonfxs_neo").getMotorController());
  }

  @Test
  void getMotorController_novaNeo_returnsNova() {
    assertEquals(VendorMotorController.NOVA, deviceWithType("nova_neo").getMotorController());
  }

  @Test
  void getMotorController_unknownMotor_returnsNone() {
    assertEquals(VendorMotorController.NONE, deviceWithType("unknown_motor").getMotorController());
  }

  @Test
  void getMotorController_noUnderscore_returnsNone() {
    assertEquals(VendorMotorController.NONE, deviceWithType("nounderscore").getMotorController());
  }

  // ---------------------------------------------------------------------------
  // getGyro
  // ---------------------------------------------------------------------------

  @Test
  void getGyro_customType_returnsNull() {
    DeviceJson d = deviceWithType("custom");
    assertEquals(null, d.getGyro());
  }

  @Test
  void getGyro_customTypeCaseInsensitive_returnsNull() {
    DeviceJson d = deviceWithType("CUSTOM");
    assertEquals(null, d.getGyro());
  }

  @Test
  void getGyro_systemcoreInternal_returnsOnboardIMU() {
    HAL.initialize();
    var gyro = deviceWithType("systemcore_internal").getGyro();
    assertNotNull(gyro);
    assertInstanceOf(OnboardIMU.class, gyro.getSecond());
    assertNotNull(gyro.getFirst().get());
  }

  @ParameterizedTest
  @ValueSource(strings = {"unknown_can", "unknown_internal", "systemcore", "pigeon2_dio"})
  void getGyro_invalidType_throwsInvalidGyroType(String type) {
    var e = assertThrows(IllegalArgumentException.class, () -> deviceWithType(type).getGyro());
    assertEquals("Invalid gyro type: " + type, e.getMessage());
  }

  // ---------------------------------------------------------------------------
  // getVendor
  // ---------------------------------------------------------------------------

  @Test
  void getVendor_talonfx_returnsCTRE() {
    assertEquals(VENDOR.CTRE, deviceWithType("talonfx_krakenx60").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_talonfxFalcon_returnsCTRE() {
    assertEquals(VENDOR.CTRE, deviceWithType("talonfx_falcon").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_talonfxs_returnsCTRE() {
    assertEquals(VENDOR.CTRE, deviceWithType("talonfxs_neo").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_sparkmax_returnsREV() {
    assertEquals(VENDOR.REV, deviceWithType("sparkmax_neo").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_sparkflex_returnsREV() {
    assertEquals(VENDOR.REV, deviceWithType("sparkflex_vortex").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_navx3Can_returnsStudica() {
    assertEquals(VENDOR.STUDICA, deviceWithType("navx3_can").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_navx3Usb_returnsStudica() {
    assertEquals(VENDOR.STUDICA, deviceWithType("navx3_usb").getVendor(VENDOR.UNKNOWN));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 4})
  void getGyro_navx3UsbOnAPortThatDoesNotExist_throws(int port) {
    DeviceJson gyro = deviceWithType("navx3_usb");
    gyro.channel = port;
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, gyro::getGyro);
    assertTrue(e.getMessage().contains("USB port " + port), e.getMessage());
  }

  @Test
  void getVendor_novaNeo_returnsThriftybot() {
    assertEquals(VENDOR.THRIFTYBOT, deviceWithType("nova_neo").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_canandgyroCan_returnsRedux() {
    assertEquals(VENDOR.REDUX, deviceWithType("canandgyro_can").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_systemcoreInternal_returnsLimelight() {
    assertEquals(VENDOR.LIMELIGHT, deviceWithType("systemcore_internal").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_revthroughboreAttached_passesThroughAttachedType() {
    // "attached" connection type should return the supplied attachedType directly.
    assertEquals(VENDOR.REV, deviceWithType("revthroughbore_attached").getVendor(VENDOR.REV));
  }

  @Test
  void getVendor_revthroughboreDio_returnsSmartIO() {
    assertEquals(VENDOR.SMARTIO, deviceWithType("revthroughbore_dio").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_andymarkhexboreCan_returnsAndymark() {
    assertEquals(VENDOR.ANDYMARK, deviceWithType("andymarkhexbore_can").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_dutycycleAttached_passesThroughAttachedType() {
    // A duty cycle encoder on the data port becomes the motor controller's feedback sensor, like a
    // Through Bore.
    assertEquals(VENDOR.REV, deviceWithType("dutycycle_attached").getVendor(VENDOR.REV));
    assertEquals(
        VENDOR.THRIFTYBOT, deviceWithType("dutycycle_attached").getVendor(VENDOR.THRIFTYBOT));
  }

  @Test
  void getVendor_analogAttachedOnSpark_returnsUnknown() {
    // YAMS can't use a SPARK's analog input as its feedback sensor, so the module reads it.
    assertEquals(VENDOR.UNKNOWN, deviceWithType("analog_attached").getVendor(VENDOR.REV));
    assertEquals(VENDOR.UNKNOWN, deviceWithType("analog5v_attached").getVendor(VENDOR.REV));
  }

  @Test
  void getVendor_analogAttachedOnNova_passesThroughAttachedType() {
    assertEquals(VENDOR.THRIFTYBOT, deviceWithType("analog_attached").getVendor(VENDOR.THRIFTYBOT));
  }

  @Test
  void getVendor_splineencoderCan_returnsUnknown() {
    // A Spline Encoder is its own CAN device, so the module reads it rather than a SPARK.
    assertEquals(VENDOR.UNKNOWN, deviceWithType("splineencoder_can").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_doesNotFallThroughToTheNextVendor() {
    // These used to fall through the switch into the next vendor's case.
    assertEquals(VENDOR.UNKNOWN, deviceWithType("revthroughbore_can").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.UNKNOWN, deviceWithType("andymarkhexbore_usb").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.UNKNOWN, deviceWithType("canandmag_analog").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_smartIoAndCanEncoders() {
    assertEquals(
        VENDOR.SMARTIO, deviceWithType("andymarkhexbore_analog").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.SMARTIO, deviceWithType("canandmag_dio").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.REDUX, deviceWithType("canandmag_can").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.SMARTIO, deviceWithType("srxmag_analog").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.SMARTIO, deviceWithType("thrifty_analog").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.CTRE, deviceWithType("cancoder_can").getVendor(VENDOR.UNKNOWN));
    assertEquals(VENDOR.STUDICA, deviceWithType("navx3_usb").getVendor(VENDOR.UNKNOWN));
  }

  @Test
  void getVendor_noUnderscore_returnsUnknown() {
    assertEquals(VENDOR.UNKNOWN, deviceWithType("nounderscore").getVendor(VENDOR.UNKNOWN));
  }

  // ---------------------------------------------------------------------------
  // JSON deserialization
  // ---------------------------------------------------------------------------

  private static Jsonb mapper() {
    return Jsonb.builder().build();
  }

  @Test
  void jsonDeserialization_fullObject_allFieldsCorrect() throws Exception {
    String json = "{\"type\":\"sparkmax_neo\",\"id\":5,\"channel\":3,\"canbus\":\"canivore\"}";
    DeviceJson d = mapper().type(DeviceJson.class).fromJson(json);
    assertEquals("sparkmax_neo", d.type);
    assertEquals(5, d.id);
    assertEquals(3, d.channel);
    assertEquals("canivore", d.canbus);
  }

  @Test
  void jsonDeserialization_minimalObject_defaultsApplied() throws Exception {
    String json = "{\"type\":\"sparkmax_neo\",\"id\":1}";
    DeviceJson d = mapper().type(DeviceJson.class).fromJson(json);
    assertEquals("sparkmax_neo", d.type);
    assertEquals(1, d.id);
    assertEquals(0, d.channel);
    assertEquals("", d.canbus);
  }

  @Test
  void jsonDeserialization_unknownFieldIgnored_parsesOk() throws Exception {
    String json = "{\"type\":\"sparkmax_neo\",\"id\":1,\"unknownField\":\"value\"}";
    DeviceJson d = mapper().type(DeviceJson.class).fromJson(json);
    assertNotNull(d);
    assertEquals("sparkmax_neo", d.type);
    assertEquals(1, d.id);
  }
}
