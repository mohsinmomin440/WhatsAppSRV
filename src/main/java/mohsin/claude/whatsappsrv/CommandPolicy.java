package mohsin.claude.whatsappsrv;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Pure command-parsing and sender-authorization helpers shared by InboundCommandHandler and unit tests. */
final class CommandPolicy {
    static final Pattern MINECRAFT_USERNAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    private CommandPolicy() {
    }

    static boolean isValidMinecraftUsername(String username) {
        return username != null && MINECRAFT_USERNAME.matcher(username).matches();
    }

    static String cleanCommandLine(String strippedSingleLine) {
        if (strippedSingleLine == null) return null;
        String cleaned = strippedSingleLine.replace('\r', ' ').replace('\n', ' ').trim();
        if (!cleaned.startsWith("/")) return null;
        cleaned = cleaned.substring(1).trim().replaceAll("\\s+", " ");
        return cleaned.isEmpty() ? "help" : cleaned;
    }

    static String firstWord(String value) {
        if (value == null) return "";
        int space = value.indexOf(' ');
        return space < 0 ? value : value.substring(0, space);
    }

    static String normalizeCommand(String strippedSingleLine) {
        if (strippedSingleLine == null) return "";
        String cleaned = strippedSingleLine.replace('\r', ' ').replace('\n', ' ').trim();
        while (cleaned.startsWith("/")) cleaned = cleaned.substring(1);
        // Preserve argument case: plugins may treat arguments as case-sensitive.
        return cleaned.trim().replaceAll("\\s+", " ");
    }

    static boolean isExactConsoleAllowlisted(String commandLine, List<String> configuredCommands) {
        if (commandLine == null || configuredCommands == null || configuredCommands.isEmpty()) return false;
        String normalized = normalizeCommand(commandLine);
        if (normalized.isEmpty()) return false;
        for (String configured : configuredCommands) {
            if (normalizeCommand(configured).equals(normalized)) return true;
        }
        return false;
    }

    static boolean senderAllowed(String actualId, List<String> configuredIds, boolean emptyAllowsAll) {
        if (configuredIds == null || configuredIds.isEmpty()) return emptyAllowsAll;
        String actual = actualId == null ? "" : actualId.replace('\r', ' ').replace('\n', ' ').trim().toLowerCase(Locale.ROOT);
        if (actual.isEmpty()) return false;
        String actualUser = actual.contains("@") ? actual.substring(0, actual.indexOf('@')) : actual;
        String actualDigits = digitsOnly(actualUser);
        for (String configuredId : configuredIds) {
            if (configuredId == null) continue;
            String configured = configuredId.replace('\r', ' ').replace('\n', ' ').trim().toLowerCase(Locale.ROOT);
            if (configured.isEmpty()) continue;
            if (configured.equals(actual)) return true;
            if (!configured.contains("@") && !actualDigits.isEmpty() && digitsOnly(configured).equals(actualDigits)) {
                return true;
            }
        }
        return false;
    }

    static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("[^0-9]", "");
    }

    /** Bounded per-sender command cooldown tracker. */
    static final class CooldownTracker {
        private final Map<String, Long> lastCommandMillis;

        CooldownTracker(int maxEntries) {
            this.lastCommandMillis = Collections.synchronizedMap(
                    new LinkedHashMap<String, Long>(64, 0.75f, true) {
                        @Override
                        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                            return size() > maxEntries;
                        }
                    });
        }

        /** Returns 0 when allowed (recording timestamp), or remaining cooldown seconds when rate-limited. */
        long checkAndRecord(String senderId, long cooldownSeconds, long nowMillis) {
            long boundedSeconds = Math.min(300L, Math.max(0L, cooldownSeconds));
            long cooldownMillis = boundedSeconds * 1000L;
            String key = senderId == null
                    ? ""
                    : senderId.replace('\r', ' ').replace('\n', ' ').trim().toLowerCase(Locale.ROOT);
            synchronized (lastCommandMillis) {
                Long previous = lastCommandMillis.get(key);
                if (previous != null && nowMillis - previous < cooldownMillis) {
                    return Math.max(1L, (cooldownMillis - (nowMillis - previous) + 999L) / 1000L);
                }
                lastCommandMillis.put(key, nowMillis);
                return 0L;
            }
        }

        int size() {
            return lastCommandMillis.size();
        }
    }
}
