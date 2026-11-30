package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import yams.core.mechanisms.config.enums.GyroAxis;

class SwerveParserGyroAxisFallbackTest {

  @Test
  void nullOrBlankGyroAxisDefaultsToYaw() {
    assertEquals(GyroAxis.YAW, SwerveParser.parseGyroAxis(null));
    assertEquals(GyroAxis.YAW, SwerveParser.parseGyroAxis("   "));
  }

  @Test
  void mixedCaseGyroAxisParsesIndependentlyOfLocale() {
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertEquals(GyroAxis.ROLL, SwerveParser.parseGyroAxis("roll"));
      assertEquals(GyroAxis.PITCH, SwerveParser.parseGyroAxis(" pitch "));
      assertEquals(GyroAxis.YAW, SwerveParser.parseGyroAxis("yaw"));
    } finally {
      Locale.setDefault(prev);
    }
  }
}
