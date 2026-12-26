package swervelib.core.parser.json;

import io.avaje.jsonb.Json;

/**
 * The Active Disturbance Rejection Controller settings for one swerve motor loop, from the optional
 * {@code modules/adrcproperties.json}. A loop with no section in that file keeps the PID and
 * feedforward gains from {@code pidfproperties.json} instead.
 *
 * <p>Every field except {@link #systemOrder} is optional: {@code null} means "not set", and the
 * controller fills an unset value with the default documented on YAMS's
 * {@code yams.core.math.ADRCConfig}. The one exception is {@link #b0}: when it is unset, the input
 * gain is derived from the motor, the gearing and {@link #momentOfInertia}, which the derivation
 * needs, so a loop with no {@code b0} must set a {@code momentOfInertia}.
 */
@Json
public class ADRCLoopJson
{

  /**
   * The plant the loop commands and measures, as a name in {@code yams.core.math.ADRCConfig.SystemOrder},
   * matched case-insensitively. The drive motor's velocity loop is usually {@code FIRST}; the angle
   * motor's position loop is usually {@code POSITION}, which chooses first or second order from the
   * motor's back-EMF time constant. Required: the controller has no safe default order.
   */
  public String systemOrder;
  /**
   * The approximate input gain, how strongly one volt moves the measured quantity, in the loop's own
   * units: a velocity change per second per volt for a velocity loop, and for a position loop the
   * quantity the chosen plant form uses. Optional: derived from the motor, gearing and
   * {@link #momentOfInertia} when unset. Must be a positive number: YAGSL refuses a zero or negative
   * gain, which would drive the loop the wrong way or not at all.
   */
  public Double b0;
  /**
   * How quickly the closed loop settles after a setpoint change, in seconds. Optional: 0.2 seconds
   * when unset. Lower is faster and more aggressive, higher is gentler.
   */
  public Double settlingTime;
  /**
   * The mechanism's moment of inertia in kg*m^2, about the axis the loop controls: the wheel for the
   * drive motor's loop, the module for the angle motor's loop. Optional, but a loop with no
   * {@link #b0} needs it, because the input gain derivation refuses a placeholder inertia. Must be a
   * positive number: YAGSL refuses a zero or negative inertia, which would derive the wrong gain and
   * make a {@code POSITION} loop choose its order from a time constant it can't use.
   */
  public Double momentOfInertia;
  /**
   * Scales the closed-loop bandwidth and the observer bandwidth together. Optional: 1.0 when unset.
   * Above 1.0 is more aggressive, below 1.0 is more conservative.
   */
  public Double bandwidthScale;
  /**
   * A known delay between commanding the output and seeing its effect, in seconds. Optional: 0 when
   * unset, which disables the compensation.
   */
  public Double inputDelay;
  /**
   * Runs the observer in cascaded form, which some higher-order plants track more accurately.
   * Optional: {@code false} when unset.
   */
  public Boolean cascaded;
}
