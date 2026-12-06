package swervelib.core.parser;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import swervelib.core.parser.ConfigInvariantsValidator.ValidationResult;

class ConfigInvariantsTest {

  @Test
  void bundledTestSwerveConfigSatisfiesCanAndGeometryInvariants() throws IOException {
    Path swerveDir = Path.of("src/test/resources/swervedrive");
    ValidationResult result = ConfigInvariantsValidator.validateDirectory(swerveDir);
    assertTrue(result.valid(), "Expected valid config, got: " + result.violations());
  }

  @Test
  void duplicateCanIdAcrossBlankAndExplicitCanS0IsRejected(@TempDir Path tmpDir)
      throws IOException {
    writeSyntheticSwerve(tmpDir, "", "CAN_S0", 10, 10);
    ValidationResult result = ConfigInvariantsValidator.validateDirectory(tmpDir);
    assertFalse(result.valid());
    assertTrue(
        result.violations().stream().anyMatch(v -> v.contains("Duplicate CAN ID 10 on bus CAN_S0")),
        "Violations: " + result.violations());
  }

  @Test
  void identicalCanIdOnDistinctCanBusesIsPermitted(@TempDir Path tmpDir) throws IOException {
    writeSyntheticSwerve(tmpDir, "CAN_S0", "CAN_S1", 10, 10);
    ValidationResult result = ConfigInvariantsValidator.validateDirectory(tmpDir);
    assertTrue(result.valid(), "Expected valid multi-bus config, got: " + result.violations());
  }

  private static void writeSyntheticSwerve(
      Path root, String busA, String busB, int driveIdA, int driveIdB) throws IOException {
    Path mods = root.resolve("modules");
    Files.createDirectories(mods);
    Files.writeString(
        root.resolve("swervedrive.json"),
        """
        {
          "imu": {"type": "pigeon2", "id": 1, "canbus": ""},
          "modules": ["fl.json", "fr.json", "bl.json", "br.json"]
        }
        """);
    Files.writeString(
        mods.resolve("fl.json"),
        String.format(
            """
            {
              "location": {"front": 10.0, "left": 10.0},
              "drive": {"type": "talonfx", "id": %d, "canbus": "%s"},
              "angle": {"type": "talonfx", "id": 20, "canbus": "%s"},
              "encoder": {"type": "cancoder", "id": 30, "canbus": "%s"}
            }
            """,
            driveIdA, busA, busA, busA));
    Files.writeString(
        mods.resolve("fr.json"),
        String.format(
            """
            {
              "location": {"front": 10.0, "left": -10.0},
              "drive": {"type": "talonfx", "id": %d, "canbus": "%s"},
              "angle": {"type": "talonfx", "id": 21, "canbus": "%s"},
              "encoder": {"type": "cancoder", "id": 31, "canbus": "%s"}
            }
            """,
            driveIdB, busB, busB, busB));
    Files.writeString(
        mods.resolve("bl.json"),
        """
        {
          "location": {"front": -10.0, "left": 10.0},
          "drive": {"type": "talonfx", "id": 12, "canbus": "CAN_S0"},
          "angle": {"type": "talonfx", "id": 22, "canbus": "CAN_S0"},
          "encoder": {"type": "cancoder", "id": 32, "canbus": "CAN_S0"}
        }
        """);
    Files.writeString(
        mods.resolve("br.json"),
        """
        {
          "location": {"front": -10.0, "left": -10.0},
          "drive": {"type": "talonfx", "id": 13, "canbus": "CAN_S0"},
          "angle": {"type": "talonfx", "id": 23, "canbus": "CAN_S0"},
          "encoder": {"type": "cancoder", "id": 33, "canbus": "CAN_S0"}
        }
        """);
  }
}
