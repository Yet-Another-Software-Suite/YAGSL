package swervelib.commands2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.ctre.phoenix6.hardware.CANcoder;
import com.thrifty.nova.Nova;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.math.system.DCMotor;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.core.mechanisms.swerve.SwerveModule;

/**
 * Builds a whole swerve drive from a JSON config whose drive motors are NEOs and azimuth motors are Minions on Thrifty
 * Novas, with a different data port absolute encoder attached to each azimuth Nova, through the same reflection path a
 * robot uses.
 */
class SwerveParserNovaTest {

  @TempDir static Path configDir;

  private static final String[] MODULES = {"fl", "fr", "bl", "br"};

  /** Absolute encoders wired to each azimuth Nova's data port, one per data port encoder type. */
  private static final String[] ENCODERS = {
    "revthroughbore_attached", "thrifty_attached", "srxmag_attached", "canandmag_attached"
  };

  @BeforeAll
  static void writeConfig() throws IOException {
    HAL.initialize();
    Path modules = Files.createDirectories(configDir.resolve("modules"));
    Files.writeString(
        configDir.resolve("swervedrive.json"),
        "{\"gyro\":{\"type\":\"pigeon2_can\",\"id\":41,\"canbus\":\"\"},"
            + "\"gyroAxis\":\"yaw\",\"gyroInvert\":false,"
            + "\"modules\":[\"fl.json\",\"fr.json\",\"bl.json\",\"br.json\"]}");
    Files.writeString(
        modules.resolve("pidfproperties.json"),
        "{\"drive\":{\"p\":0.5,\"i\":0.0,\"d\":0.0},\"angle\":{\"p\":20.0,\"i\":0.0,\"d\":0.0}}");
    Files.writeString(
        modules.resolve("physicalproperties.json"),
        "{\"gearing\":{\"drive\":{\"gearRatio\":6.75,\"diameter\":4.0},\"angle\":{\"gearRatio\":21.43}},"
            + "\"statorCurrentLimit\":{\"drive\":40,\"angle\":20}}");
    for (int i = 0; i < MODULES.length; i++) {
      double front = i < 2 ? 12 : -12;
      double left = i % 2 == 0 ? 12 : -12;
      Files.writeString(
          modules.resolve(MODULES[i] + ".json"),
          "{\"drive\":{\"type\":\"nova_neo\",\"id\":"
              + (50 + i * 2)
              + ",\"canbus\":\"\"},"
              + "\"angle\":{\"type\":\"nova_minion\",\"id\":"
              + (51 + i * 2)
              + ",\"canbus\":\"\"},"
              + "\"absoluteEncoder\":{\"type\":\""
              + ENCODERS[i]
              + "\",\"id\":0,\"canbus\":\"\"},"
              + "\"inverted\":{\"drive\":false,\"angle\":false},"
              + "\"absoluteEncoderOffset\":0,\"absoluteEncoderInverted\":false,"
              + "\"location\":{\"front\":"
              + front
              + ",\"left\":"
              + left
              + "}}");
    }
  }

  @Test
  void novaModulesBuildOnNova() {
    File dir = configDir.toFile();
    SubsystemBase subsystem = new SubsystemBase() {};
    SwerveDrive drive =
        SwerveParser.createSwerveDrive(dir, new SwerveDriveConfig().withSubsystem(subsystem));

    assertNotNull(drive);
    DCMotor neo = DCMotor.getNEO(1);
    DCMotor minion = DCMotor.getMinion(1);
    for (String name : MODULES) {
      SwerveModule module = drive.getModule(name).orElseThrow();
      assertInstanceOf(Nova.class, module.getDriveMotorController().getMotorController());
      assertInstanceOf(Nova.class, module.getAzimuthMotorController().getMotorController());
      assertEquals(neo.freeSpeed, module.getDriveMotorController().getDCMotor().freeSpeed, 1e-9);
      assertEquals(
          minion.freeSpeed, module.getAzimuthMotorController().getDCMotor().freeSpeed, 1e-9);
    }
  }

  /**
   * A Nova azimuth can be seeded from a CANcoder, like any other azimuth motor: the Nova wraps its own encoder, sent each
   * target the short way round.
   */
  @Test
  void novaAzimuthWithCANcoderBuilds(@TempDir Path cancoderDir) throws IOException {
    Path modules = Files.createDirectories(cancoderDir.resolve("modules"));
    Files.copy(configDir.resolve("swervedrive.json"), cancoderDir.resolve("swervedrive.json"));
    Files.copy(
        configDir.resolve("modules/pidfproperties.json"), modules.resolve("pidfproperties.json"));
    Files.copy(
        configDir.resolve("modules/physicalproperties.json"),
        modules.resolve("physicalproperties.json"));
    for (int i = 0; i < MODULES.length; i++) {
      double front = i < 2 ? 12 : -12;
      double left = i % 2 == 0 ? 12 : -12;
      Files.writeString(
          modules.resolve(MODULES[i] + ".json"),
          "{\"drive\":{\"type\":\"nova_neo\",\"id\":"
              + (20 + i * 3)
              + ",\"canbus\":\"\"},"
              + "\"angle\":{\"type\":\"nova_minion\",\"id\":"
              + (21 + i * 3)
              + ",\"canbus\":\"\"},"
              + "\"absoluteEncoder\":{\"type\":\"cancoder_can\",\"id\":"
              + (22 + i * 3)
              + ",\"canbus\":\"\"},"
              + "\"inverted\":{\"drive\":false,\"angle\":false},"
              + "\"absoluteEncoderOffset\":0,\"absoluteEncoderInverted\":false,"
              + "\"location\":{\"front\":"
              + front
              + ",\"left\":"
              + left
              + "}}");
    }

    SubsystemBase subsystem = new SubsystemBase() {};
    SwerveDrive drive =
        SwerveParser.createSwerveDrive(
            cancoderDir.toFile(), new SwerveDriveConfig().withSubsystem(subsystem));
    assertNotNull(drive);
    for (String name : MODULES) {
      SwerveModule module = drive.getModule(name).orElseThrow();
      assertInstanceOf(Nova.class, module.getAzimuthMotorController().getMotorController());
      // The CANcoder is another vendor's, so YAGSL hands it to YAMS with its angle supplier.
      assertInstanceOf(CANcoder.class, module.getAbsoluteEncoder().orElseThrow());
    }
  }
}
