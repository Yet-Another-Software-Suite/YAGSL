package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import yams.core.mechanisms.config.enums.GyroAxis;

class SwerveParserGyroAxisFallbackTest {

  @Test
  void nullOrBlankGyroAxisDefaultsToZ() {
    assertEquals(GyroAxis.Z, SwerveParser.parseGyroAxis(null));
    assertEquals(GyroAxis.Z, SwerveParser.parseGyroAxis("   "));
  }

  @Test
  void mixedCaseGyroAxisParsesIndependentlyOfLocale() {
    Locale prev = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr-TR"));
      assertEquals(GyroAxis.X, SwerveParser.parseGyroAxis("x"));
      assertEquals(GyroAxis.Y, SwerveParser.parseGyroAxis(" y "));
      assertEquals(GyroAxis.Z, SwerveParser.parseGyroAxis("z"));
    } finally {
      Locale.setDefault(prev);
    }
  }
}
