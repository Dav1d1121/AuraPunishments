package dev.aura.punishments.v14;

import dev.aura.punishments.config.ConfigException;
import dev.aura.punishments.config.Offense;
import dev.aura.punishments.config.OffenseCatalog;
import dev.aura.punishments.model.PunishType;
import dev.aura.punishments.model.Simple.Severity;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** The offense catalog built from the TotemMC rulebook (2.1.0). */
class OffenseCatalogTest {
    private static YamlConfiguration load(String resource) {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(OffenseCatalogTest.class.getResourceAsStream(resource), StandardCharsets.UTF_8));
    }

    private static OffenseCatalog shipped() throws ConfigException {
        return OffenseCatalog.parse(load("/offenses.yml"));
    }

    @Test
    void theShippedCatalogHasFourGroupsOfEightAndEveryOffenseKnowsItsRulebookSections() throws Exception {
        OffenseCatalog c = shipped();
        assertEquals(List.of("conduct", "fairplay", "gameplay", "safety"), c.groups().stream().map(Offense.Group::key).toList());
        for (var g : c.groups()) {
            List<Offense> in = c.all().stream().filter(o -> o.group().equals(g.key()) && !o.hidden()).toList();
            assertEquals(8, in.size(), g.key() + " fills its row exactly");
        }
        for (Offense o : c.all()) {
            if (o.key().equals("other")) {
                assertTrue(o.group().isBlank(), "the fallback is not in a row");
                continue;
            }
            if (o.hidden()) continue;
            assertFalse(o.reference().isBlank(), o.key() + " names the rulebook sections it comes from");
            assertTrue(o.reference().matches("[0-9. ·]+"), o.key() + " reference without a section sign (the client would read it as a colour code): " + o.reference());
            assertFalse(o.description().isBlank());
        }
    }

    @Test
    void everyOffenseThatExistedBeforeStillExistsSoOldCasesKeepTheirNames() throws Exception {
        OffenseCatalog c = shipped();
        for (String k : List.of("chat_misconduct", "harassment", "advertising", "griefing", "theft", "towny_violation", "cheating", "exploiting", "staff_obstruction", "severe_malicious", "other")) {
            assertTrue(c.get(k).isPresent(), k);
        }
        assertTrue(c.get("towny_violation").orElseThrow().hidden(), "retired from the screen, not from the records");
        assertTrue(c.get("severe_malicious").orElseThrow().hidden());
        assertEquals("Harassment & Bullying", c.get("harassment").orElseThrow().display());
        assertEquals(Set.of(PunishType.WARN, PunishType.MUTE, PunishType.BAN, PunishType.JAIL), c.get("harassment").orElseThrow().allowed(), "what harassment may lead to is unchanged");
    }

    @Test
    void theClassesFollowTheRulebook() throws Exception {
        OffenseCatalog c = shipped();
        assertEquals(Severity.MINOR, c.get("chat_misconduct").orElseThrow().severity());
        assertEquals(Severity.MODERATE, c.get("griefing").orElseThrow().severity());
        assertEquals(Severity.MAJOR, c.get("cheating").orElseThrow().severity());
        assertEquals(Severity.MAJOR, c.get("punishment_evasion").orElseThrow().severity());
        for (String k : List.of("privacy_violation", "child_safety", "threats", "server_attack")) assertEquals(Severity.SEVERE, c.get(k).orElseThrow().severity(), k + " is a Class IV offense");
        for (Offense o : c.all()) {
            if (o.severity() == Severity.SEVERE || o.severity() == Severity.MAJOR) assertTrue(o.directEligible() || o.hidden() || o.key().equals("other"), o.key() + " (Class III/IV) can be handled directly");
            if (o.severity() == Severity.MINOR || o.severity() == Severity.MODERATE) assertFalse(o.directEligible(), o.key());
        }
    }

    @Test
    void nothingSuggestedIsHarsherThanTheOffenseAllows() throws Exception {
        for (Offense o : shipped().all()) {
            for (var r : o.recommendations()) {
                assertTrue(o.allows(r.type()), o.key() + " suggests " + r.type() + " which it does not allow");
                if (r.type().canBeTimed() && o.exceedsCap(r.duration())) fail(o.key() + " suggests " + r.describe() + " above its own maximum");
            }
            assertNotNull(o.recommend(0), o.key() + " has a suggestion for a first offense");
        }
    }

    @Test
    void anOlderFileWithoutGroupsStillLoads() throws Exception {
        OffenseCatalog c = OffenseCatalog.parse(load("/upgrade/offenses-1.2.1.yml"));
        assertTrue(c.groups().isEmpty());
        assertTrue(c.all().stream().allMatch(o -> o.group().isBlank() && !o.hidden() && o.reference().isBlank()));
        assertTrue(c.get("harassment").isPresent());
    }

    @Test
    void aMistakeInTheGroupsIsRefusedWithTheReason() {
        YamlConfiguration y = load("/offenses.yml");
        y.set("offenses.harassment.group", "nowhere");
        var e = assertThrows(ConfigException.class, () -> OffenseCatalog.parse(y));
        assertTrue(e.getMessage().contains("offenses.harassment.group"), e.getMessage());
        YamlConfiguration z = load("/offenses.yml");
        z.set("groups.conduct.color", "<script>");
        e = assertThrows(ConfigException.class, () -> OffenseCatalog.parse(z));
        assertTrue(e.getMessage().contains("groups.conduct.color"), e.getMessage());
    }

    @Test
    void thePlayerFacingScreensSayTotemMC() throws Exception {
        String m = new String(OffenseCatalogTest.class.getResourceAsStream("/messages.yml").readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(m.contains("You are banned from TotemMC Network"));
        assertTrue(m.contains("Your connection is banned from TotemMC Network"));
        assertFalse(m.contains("Aurehaven"));
        assertEquals(Set.of(), shipped().all().stream().map(Offense::display).filter(d -> d.contains("§")).collect(Collectors.toSet()));
    }
}
