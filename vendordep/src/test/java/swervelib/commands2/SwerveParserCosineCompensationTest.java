package swervelib.commands2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.math.geometry.Rotation2d;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.core.mechanisms.swerve.SwerveModule;

/**
 * Builds a drive with {@code cosineCompensation} left out of swervedrive.json and one with it set to {@code false}, and
 * checks every module compensates only in the first. Each drive has its own CAN IDs, as vendor simulations keep every
 * device a JVM creates.
 */
class SwerveParserCosineCompensationTest {

  @TempDir static Path tempDir;

  private static final String[] MODULES = {"fl", "fr", "bl", "br"};

  @BeforeAll
  static void initializeHal() {
    HAL.initialize();
  }

  /**
   * Write a SparkMax and CANcoder drive config.
   *
   * @param name                Folder name.
   * @param firstId             First CAN ID: the drive uses this and the 12 after it.
   * @param cosineCompensation  Text added to swervedrive.json, empty to leave the field out.
   * @return The config folder.
   */
  private static Path writeConfig(String name, int firstId, String cosineCompensation) throws IOException {
    Path dir = Files.createDirectories(tempDir.resolve(name));
    Path modules = Files.createDirectories(dir.resolve("modules"));
    Files.writeString(
        dir.resolve("swervedrive.json"),
        "{\"gyro\":{\"type\":\"pigeon2_can\",\"id\":"
            + (firstId + 12)
            + ",\"canbus\":\"\"},\"gyroAxis\":\"yaw\",\"gyroInvert\":false,"
            + cosineCompensation
            + "\"modules\":[\"fl.json\",\"fr.json\",\"bl.json\",\"br.json\"]}");
    Files.writeString(
        modules.resolve("pidfproperties.json"),
        "{\"drive\":{\"p\":1,\"i\":0,\"d\":0},\"angle\":{\"p\":40,\"i\":0,\"d\":0.3}}");
    Files.writeString(
        modules.resolve("physicalproperties.json"),
        "{\"gearing\":{\"drive\":{\"gearRatio\":6.12,\"diameter\":4.0},\"angle\":{\"gearRatio\":21.43}},"
            + "\"statorCurrentLimit\":{\"drive\":40,\"angle\":20}}");
    for (int i = 0; i < MODULES.length; i++) {
      Files.writeString(
          modules.resolve(MODULES[i] + ".json"),
          "{\"drive\":{\"type\":\"sparkmax_neo\",\"id\":"
              + (firstId + i * 3)
              + ",\"canbus\":\"\"},\"angle\":{\"type\":\"sparkmax_neo\",\"id\":"
              + (firstId + i * 3 + 1)
              + ",\"canbus\":\"\"},\"absoluteEncoder\":{\"type\":\"cancoder_can\",\"id\":"
              + (firstId + i * 3 + 2)
              + ",\"canbus\":\"\"},\"inverted\":{\"drive\":false,\"angle\":false},"
              + "\"absoluteEncoderOffset\":0,\"absoluteEncoderInverted\":false,"
              + "\"location\":{\"front\":"
              + (i < 2 ? 6.75 : -6.75)
              + ",\"left\":"
              + (i % 2 == 0 ? 6.75 : -6.75)
              + "}}");
    }
    return dir;
  }

  /**
   * The cosine compensation factor of a module asked to point 60 degrees from where it points now.
   *
   * @param module Module to check.
   * @return 0.5 while it compensates, 1 while it doesn't.
   */
  private static double factor60DegreesOff(SwerveModule module) {
    Rotation2d current = new Rotation2d(module.getAzimuthMotorController().getMechanismPosition());
    return module.getConfig().getCosineCompensationScalar(current.plus(Rotation2d.fromDegrees(60)));
  }

  @Test
  void cosineCompensationIsOnByDefaultAndOffWhenFalse() throws IOException {
    SwerveDrive on =
        SwerveParser.createSwerveDrive(
            writeConfig("default", 1, "").toFile(),
            new SwerveDriveConfig().withSubsystem(new SubsystemBase() {}));
    SwerveDrive off =
        SwerveParser.createSwerveDrive(
            writeConfig("off", 21, "\"cosineCompensation\":false,").toFile(),
            new SwerveDriveConfig().withSubsystem(new SubsystemBase() {}));

    for (SwerveModule module : on.getModules()) {
      assertEquals(Math.cos(Math.toRadians(60)), factor60DegreesOff(module), 1e-6);
    }
    for (SwerveModule module : off.getModules()) {
      assertEquals(1.0, factor60DegreesOff(module), 1e-9);
    }
  }
}
