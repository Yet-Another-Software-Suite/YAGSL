package swervelib.core.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.wpilib.hardware.bus.CANPort;

/**
 * Validates YAGSL 2027 JSON configuration invariants before robot startup:
 *
 * <ul>
 *   <li>Every {@code canbus} string resolves cleanly via {@link CANBuses#getCANPort(String)} (with
 *       blank/null normalizing to {@code CAN_S0}).
 *   <li>No two distinct physical devices share the same {@code (CANPort, id)} tuple across IMU,
 *       drive motors, angle motors, and standalone absolute encoders.
 *   <li>Module list has at least 3 modules with distinct finite X/Y mounting coordinates.
 * </ul>
 */
public final class ConfigInvariantsValidator {

  private ConfigInvariantsValidator() {}

  /**
   * Validation outcome for a YAGSL swerve configuration directory.
   *
   * @param valid {@code true} when zero invariant violations were detected.
   * @param violations Human-readable list of invariant violations.
   */
  public record ValidationResult(boolean valid, List<String> violations) {
    /** Compact constructor enforcing immutability. */
    public ValidationResult {
      violations = List.copyOf(Objects.requireNonNull(violations, "violations"));
    }
  }

  private record BusDeviceKey(CANPort port, int id) {}

  /**
   * Validates {@code swervedrive.json} and all referenced module JSON files inside {@code
   * swerveDir}.
   *
   * @param swerveDir Directory containing {@code swervedrive.json} and {@code modules/}.
   * @return {@link ValidationResult} containing any detected CAN bus or geometry violations.
   * @throws IOException if JSON files cannot be read or parsed.
   */
  @SuppressWarnings("unchecked")
  public static ValidationResult validateDirectory(Path swerveDir) throws IOException {
    Objects.requireNonNull(swerveDir, "swerveDir");
    List<String> violations = new ArrayList<>();
    Path rootJsonPath = swerveDir.resolve("swervedrive.json");
    if (!Files.isRegularFile(rootJsonPath)) {
      violations.add("Missing swervedrive.json in " + swerveDir);
      return new ValidationResult(false, violations);
    }

    Map<String, Object> root = asObject(parseJson(Files.readString(rootJsonPath)));
    Map<BusDeviceKey, String> seenDevices = new HashMap<>();

    Map<String, Object> imu = asObject(root.get("imu"));
    if (imu != null) {
      registerDevice("imu", imu, false, seenDevices, violations);
    }

    Object modulesRaw = root.get("modules");
    if (!(modulesRaw instanceof List<?> modules) || modules.size() < 3) {
      violations.add("swervedrive.json must declare at least 3 modules");
      return new ValidationResult(false, violations);
    }

    Set<String> seenLocations = new HashSet<>();
    for (Object modNameObj : modules) {
      String modFileName = modNameObj == null ? "" : modNameObj.toString();
      Path modPath = swerveDir.resolve("modules").resolve(modFileName);
      if (!Files.isRegularFile(modPath)) {
        violations.add("Missing module JSON: modules/" + modFileName);
        continue;
      }
      Map<String, Object> mod = asObject(parseJson(Files.readString(modPath)));
      if (mod == null) {
        violations.add("Invalid module JSON object: " + modFileName);
        continue;
      }
      registerDevice(modFileName + ".drive", asObject(mod.get("drive")), false, seenDevices, violations);
      registerDevice(modFileName + ".angle", asObject(mod.get("angle")), false, seenDevices, violations);
      registerDevice(modFileName + ".encoder", asObject(mod.get("encoder")), true, seenDevices, violations);

      Map<String, Object> loc = asObject(mod.get("location"));
      if (loc != null && loc.get("front") instanceof Number f && loc.get("left") instanceof Number l) {
        double front = f.doubleValue();
        double left = l.doubleValue();
        if (!Double.isFinite(front) || !Double.isFinite(left)) {
          violations.add(modFileName + " has non-finite location coordinates");
        } else {
          String locKey = String.format(Locale.ROOT, "%.4f,%.4f", front, left);
          if (!seenLocations.add(locKey)) {
            violations.add("Duplicate module mounting location (" + locKey + ") in " + modFileName);
          }
        }
      }
    }

    return new ValidationResult(violations.isEmpty(), violations);
  }

  private static void registerDevice(
      String label,
      Map<String, Object> deviceNode,
      boolean isEncoder,
      Map<BusDeviceKey, String> seenDevices,
      List<String> violations) {
    if (deviceNode == null) {
      return;
    }
    Object typeObj = deviceNode.get("type");
    String type = typeObj == null ? "" : typeObj.toString().trim().toLowerCase(Locale.ROOT);
    if (type.isEmpty() || type.equals("none")) {
      return;
    }
    if (isEncoder && (type.equals("attached") || type.equals("internal") || type.equals("dio"))) {
      return;
    }
    Object idObj = deviceNode.get("id");
    if (!(idObj instanceof Number num)) {
      return;
    }
    int id = num.intValue();
    if (id < 0) {
      return;
    }
    Object canbusObj = deviceNode.get("canbus");
    String canbusRaw = canbusObj == null ? "" : canbusObj.toString();
    Optional<CANPort> portOpt = CANBuses.getCANPort(canbusRaw);
    if (portOpt.isEmpty()) {
      violations.add(label + " has invalid canbus '" + canbusRaw + "'");
      return;
    }
    BusDeviceKey key = new BusDeviceKey(portOpt.orElseThrow(), id);
    String prior = seenDevices.putIfAbsent(key, label);
    if (prior != null) {
      violations.add(
          "Duplicate CAN ID " + id + " on bus " + key.port() + ": " + prior + " and " + label);
    }
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> asObject(Object obj) {
    return obj instanceof Map<?, ?> ? (Map<String, Object>) obj : null;
  }

  private static Object parseJson(String text) throws IOException {
    return new SimpleJsonParser(text).parseValue();
  }

  private static final class SimpleJsonParser {
    private final String s;
    private int pos = 0;

    SimpleJsonParser(String s) {
      this.s = s;
    }

    Object parseValue() throws IOException {
      skipWs();
      if (pos >= s.length()) {
        throw new IOException("Unexpected end of JSON");
      }
      char c = s.charAt(pos);
      return switch (c) {
        case '{' -> parseObject();
        case '[' -> parseArray();
        case '"' -> parseString();
        case 't' -> consume("true", Boolean.TRUE);
        case 'f' -> consume("false", Boolean.FALSE);
        case 'n' -> consume("null", null);
        default -> parseNumber();
      };
    }

    private Map<String, Object> parseObject() throws IOException {
      pos++; // '{'
      Map<String, Object> map = new LinkedHashMap<>();
      skipWs();
      if (pos < s.length() && s.charAt(pos) == '}') {
        pos++;
        return map;
      }
      while (true) {
        skipWs();
        String key = parseString();
        skipWs();
        expect(':');
        Object val = parseValue();
        map.put(key, val);
        skipWs();
        if (pos < s.length() && s.charAt(pos) == ',') {
          pos++;
        } else {
          expect('}');
          return map;
        }
      }
    }

    private List<Object> parseArray() throws IOException {
      pos++; // '['
      List<Object> list = new ArrayList<>();
      skipWs();
      if (pos < s.length() && s.charAt(pos) == ']') {
        pos++;
        return list;
      }
      while (true) {
        list.add(parseValue());
        skipWs();
        if (pos < s.length() && s.charAt(pos) == ',') {
          pos++;
        } else {
          expect(']');
          return list;
        }
      }
    }

    private String parseString() throws IOException {
      expect('"');
      StringBuilder sb = new StringBuilder();
      while (pos < s.length()) {
        char c = s.charAt(pos++);
        if (c == '"') {
          return sb.toString();
        }
        if (c == '\\' && pos < s.length()) {
          char esc = s.charAt(pos++);
          switch (esc) {
            case '"', '\\', '/' -> sb.append(esc);
            case 'n' -> sb.append('\n');
            case 'r' -> sb.append('\r');
            case 't' -> sb.append('\t');
            default -> sb.append(esc);
          }
        } else {
          sb.append(c);
        }
      }
      throw new IOException("Unterminated JSON string");
    }

    private Number parseNumber() throws IOException {
      int start = pos;
      while (pos < s.length() && "-+0123456789.eE".indexOf(s.charAt(pos)) >= 0) {
        pos++;
      }
      String token = s.substring(start, pos);
      try {
        return Double.parseDouble(token);
      } catch (NumberFormatException e) {
        throw new IOException("Invalid JSON number: " + token, e);
      }
    }

    private Object consume(String lit, Object value) throws IOException {
      if (!s.startsWith(lit, pos)) {
        throw new IOException("Expected '" + lit + "' at position " + pos);
      }
      pos += lit.length();
      return value;
    }

    private void expect(char c) throws IOException {
      if (pos >= s.length() || s.charAt(pos) != c) {
        throw new IOException("Expected '" + c + "' at position " + pos);
      }
      pos++;
    }

    private void skipWs() {
      while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
        pos++;
      }
    }
  }
}
