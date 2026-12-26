package swervelib.core.parser.json;

import io.avaje.jsonb.Json;

/**
 * The Active Disturbance Rejection Controller settings for the drive motor and the angle motor, from
 * the optional {@code modules/adrcproperties.json}. ADRC estimates and cancels the disturbance that
 * feedforward models, so a loop it controls uses neither the PID gains nor the feedforward of
 * {@code pidfproperties.json}; every other setting in those files and in the module files still
 * applies.
 */
@Json
public class ADRCPropertiesJson
{

  /**
   * The URL of the JSON Schema this file validates against, from the {@code $schema} key. Optional,
   * and unused: YAGSL never fetches it. It is a property of this type so that the strict reader for
   * this file, which refuses properties a type doesn't have so a misspelled field can't tune nothing
   * in silence, accepts the {@code $schema} key the other YAGSL config files conventionally carry.
   */
  @Json.Property("$schema")
  public String schema;
  /**
   * The ADRC settings used for the drive motor's velocity loop, or {@code null} when the drive motor
   * keeps its PID and feedforward gains.
   */
  public ADRCLoopJson drive;
  /**
   * The ADRC settings used for the angle motor's position loop, or {@code null} when the angle motor
   * keeps its PID and feedforward gains.
   */
  public ADRCLoopJson angle;
}
