package swervelib.core.parser.json;

import static org.junit.jupiter.api.Assertions.*;

import io.avaje.jsonb.Jsonb;
import org.junit.jupiter.api.Test;

class ADRCPropertiesJsonTest {

  private final Jsonb mapper = Jsonb.builder().build();

  // -- Absent sections and fields stay null ---------------------------------

  @Test
  void testEmptyObjectLeavesBothLoopsNull() throws Exception {
    ADRCPropertiesJson obj = mapper.type(ADRCPropertiesJson.class).fromJson("{}");
    assertNull(obj.drive);
    assertNull(obj.angle);
  }

  @Test
  void testDriveSectionOnlyLeavesAngleNull() throws Exception {
    ADRCPropertiesJson obj =
        mapper.type(ADRCPropertiesJson.class).fromJson("{\"drive\":{\"systemOrder\":\"FIRST\"}}");
    assertNotNull(obj.drive);
    assertEquals("FIRST", obj.drive.systemOrder);
    assertNull(obj.angle);
  }

  @Test
  void testUnsetLoopFieldsStayNull() throws Exception {
    ADRCPropertiesJson obj =
        mapper.type(ADRCPropertiesJson.class).fromJson("{\"drive\":{\"systemOrder\":\"FIRST\"}}");
    // null, not 0 or false: the controller fills an unset value with its own default.
    assertNull(obj.drive.settlingTime);
    assertNull(obj.drive.b0);
    assertNull(obj.drive.momentOfInertia);
    assertNull(obj.drive.bandwidthScale);
    assertNull(obj.drive.inputDelay);
    assertNull(obj.drive.cascaded);
  }

  // -- Full deserialization ---------------------------------------------------

  private static final String FULL_JSON =
      "{"
          + "\"$schema\":\"https://config.yagsl.com/schemas/adrcproperties.json\","
          + "\"drive\":{"
          + "\"systemOrder\":\"FIRST\","
          + "\"settlingTime\":0.25,"
          + "\"b0\":1.5,"
          + "\"momentOfInertia\":0.002,"
          + "\"bandwidthScale\":0.8,"
          + "\"inputDelay\":0.01,"
          + "\"cascaded\":true"
          + "},"
          + "\"angle\":{"
          + "\"systemOrder\":\"POSITION\","
          + "\"settlingTime\":0.15,"
          + "\"momentOfInertia\":0.005"
          + "}"
          + "}";

  @Test
  void testFullJsonDrive() throws Exception {
    ADRCPropertiesJson obj = mapper.type(ADRCPropertiesJson.class).fromJson(FULL_JSON);
    // The $schema key is a property of the type, so the strict reader for this file accepts it.
    assertEquals("https://config.yagsl.com/schemas/adrcproperties.json", obj.schema);
    assertEquals("FIRST", obj.drive.systemOrder);
    assertEquals(0.25, obj.drive.settlingTime, 0.001);
    assertEquals(1.5, obj.drive.b0, 0.001);
    assertEquals(0.002, obj.drive.momentOfInertia, 0.0001);
    assertEquals(0.8, obj.drive.bandwidthScale, 0.001);
    assertEquals(0.01, obj.drive.inputDelay, 0.001);
    assertTrue(obj.drive.cascaded);
  }

  @Test
  void testFullJsonAngle() throws Exception {
    ADRCPropertiesJson obj = mapper.type(ADRCPropertiesJson.class).fromJson(FULL_JSON);
    assertEquals("POSITION", obj.angle.systemOrder);
    assertEquals(0.15, obj.angle.settlingTime, 0.001);
    assertEquals(0.005, obj.angle.momentOfInertia, 0.0001);
    // Fields the angle section leaves out stay null.
    assertNull(obj.angle.b0);
    assertNull(obj.angle.bandwidthScale);
    assertNull(obj.angle.inputDelay);
    assertNull(obj.angle.cascaded);
  }
}
