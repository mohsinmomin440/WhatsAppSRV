package mohsin.claude.whatsappsrv;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class CommandPolicyAndFormatterTest {
    @Test
    void templateFormatterReplacesInSinglePassAndQuotesSpecialChars() {
        String output = TemplateFormatter.format(
                "<%player%> %message% %keep%",
                TemplateFormatter.mapOf(
                        "player", "%message%",
                        "message", "$100 \\path\\file"
                )
        );
        assertEquals("<%message%> $100 \\path\\file %keep%", output);
    }

    @Test
    void usernameValidationEnforcesMinecraftSyntax() {
        assertTrue(CommandPolicy.isValidMinecraftUsername("Mohsinali"));
        assertTrue(CommandPolicy.isValidMinecraftUsername("Ab_1"));
        assertFalse(CommandPolicy.isValidMinecraftUsername("ab"));
        assertFalse(CommandPolicy.isValidMinecraftUsername("UsernameOver16Chrs"));
        assertFalse(CommandPolicy.isValidMinecraftUsername("bad name"));
        assertFalse(CommandPolicy.isValidMinecraftUsername("user;stop"));
        assertFalse(CommandPolicy.isValidMinecraftUsername(null));
    }

    @Test
    void commandParsingAndExactConsoleAllowlistWorkSafely() {
        assertNull(CommandPolicy.cleanCommandLine("hello world"));
        assertEquals("help", CommandPolicy.cleanCommandLine(" / "));
        assertEquals("whitelist add Mohsinali", CommandPolicy.cleanCommandLine("  /whitelist   add   Mohsinali "));
        assertEquals("whitelist", CommandPolicy.firstWord("whitelist add Mohsinali"));

        assertTrue(CommandPolicy.isExactConsoleAllowlisted("tps", Arrays.asList("tps", "whitelist list")));
        assertTrue(CommandPolicy.isExactConsoleAllowlisted("/whitelist   list", Arrays.asList("tps", "whitelist list")));
        assertFalse(CommandPolicy.isExactConsoleAllowlisted("tps extra", Arrays.asList("tps")));
        assertFalse(CommandPolicy.isExactConsoleAllowlisted("whitelist off", Arrays.asList("whitelist list")));
        assertFalse(CommandPolicy.isExactConsoleAllowlisted("say Hello", Arrays.asList("say hello")));
    }

    @Test
    void senderAuthorizationChecksExactAndDigitIds() {
        assertTrue(CommandPolicy.senderAllowed("919999999999@c.us", Collections.<String>emptyList(), true));
        assertFalse(CommandPolicy.senderAllowed("919999999999@c.us", Collections.<String>emptyList(), false));

        assertTrue(CommandPolicy.senderAllowed("919999999999@c.us", Arrays.asList("919999999999@c.us"), false));
        assertTrue(CommandPolicy.senderAllowed("919999999999@c.us", Arrays.asList("+91 99999-99999"), false));
        assertFalse(CommandPolicy.senderAllowed("918888888888@c.us", Arrays.asList("919999999999@c.us"), false));
        assertFalse(CommandPolicy.senderAllowed("", Arrays.asList("+91"), false));
    }

    @Test
    void cooldownTrackerThrottlesExpiresAndCapsEntries() {
        CommandPolicy.CooldownTracker tracker = new CommandPolicy.CooldownTracker(3);
        assertEquals(0L, tracker.checkAndRecord("User1@c.us", 5L, 10_000L));
        assertEquals(5L, tracker.checkAndRecord("user1@c.us", 5L, 10_001L));
        assertEquals(1L, tracker.checkAndRecord("user1@c.us", 5L, 14_500L));
        assertEquals(0L, tracker.checkAndRecord("user1@c.us", 5L, 15_000L));

        assertEquals(0L, tracker.checkAndRecord("user2@c.us", 0L, 20_000L));
        assertEquals(0L, tracker.checkAndRecord("user2@c.us", 0L, 20_000L));
        assertEquals(0L, tracker.checkAndRecord("user3@c.us", 2L, 21_000L));
        assertEquals(0L, tracker.checkAndRecord("user4@c.us", 2L, 22_000L));
        assertEquals(3, tracker.size());
    }
}
