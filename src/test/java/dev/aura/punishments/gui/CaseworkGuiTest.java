package dev.aura.punishments.gui;

import dev.aura.punishments.db.Repo;
import dev.aura.punishments.model.CaseStatus;
import dev.aura.punishments.model.PunishType;
import dev.aura.punishments.model.Records.Case;
import dev.aura.punishments.model.Records.Punishment;
import dev.aura.punishments.model.Simple.EvidenceType;
import dev.aura.punishments.model.Simple.PunishStatus;
import dev.aura.punishments.model.Simple.Severity;
import dev.aura.punishments.service.Actors;
import dev.aura.punishments.service.CaseService;
import dev.aura.punishments.service.EvidenceValidator;
import dev.aura.punishments.service.JudicialMode;
import dev.aura.punishments.service.Perms;
import dev.aura.punishments.service.PlayerResolver.Target;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.permissions.Permission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The case workflow in the GUI (1.3.1): Create Case is the main path, the case screen has a Punish button, and no court buttons exist. */
class CaseworkGuiTest {
    McFx fx;
    PlayerMock owner;
    final UUID victim = UUID.nameUUIDFromBytes("victim".getBytes());
    final Target target = new Target(victim, "Victim", false);

    @BeforeEach
    void start() throws Exception {
        fx = McFx.casework();
        owner = fx.server.addPlayer("TheOwner");
        for (Permission perm : fx.server.getPluginManager().getPermissions()) {
            if (perm.getName().startsWith("aurapunishments.")) owner.addAttachment(fx.plugin, perm.getName(), true);
        }
        owner.addAttachment(fx.plugin, Perms.APPEAL_DECIDE, true);
        owner.addAttachment(fx.plugin, Perms.LEVEL_PREFIX + "100", true);
        fx.plugin.core().mode.refresh().get();
    }

    @AfterEach
    void tearDown() {
        if (fx != null) fx.close();
    }

    private void click(int slot) throws Exception {
        Thread.sleep(fx.gui.settings().gui.clickCooldownMs() + 30L);
        fx.click(owner, slot, ClickType.LEFT);
    }

    private void answerDialog(String text) {
        assertTrue(fx.await(() -> fx.dialogs.containsKey(owner.getUniqueId())), "a text dialog should be open");
        fx.answer(owner, text);
    }

    private Material at(int slot) {
        var it = fx.top(owner).getItem(slot);
        return it == null ? Material.AIR : it.getType();
    }

    private List<Punishment> punishments() throws Exception {
        return fx.plugin.core().db.txSync(c -> Repo.Punishments.forTarget(c, victim, 20, 0));
    }

    private Case newCase() {
        return fx.join(fx.plugin.cases().create(Actors.of(owner), new CaseService.CreateRequest(target, "harassment", Severity.MODERATE,
                "Repeatedly harassed other players in chat.", null, List.of(new EvidenceValidator.Input(EvidenceType.EXTERNAL_LINK, "https://example.com/a.png", ""))))).orThrow();
    }

    @Test
    void aFreshInstallIsInCaseworkMode() {
        assertFalse(fx.plugin.core().mode.enabled());
        assertEquals(JudicialMode.State.CASEWORK, fx.plugin.core().mode.state());
    }

    @Test
    void theTargetScreenIsTheCaseWorkflowWithNoPunishmentButtonsExceptEmergency() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        assertEquals(Material.WRITABLE_BOOK, at(11), "Create Case");
        assertEquals(Material.BOOK, at(13), "View Cases");
        assertEquals(Material.SPYGLASS, at(15), "Submit Evidence to an open case");
        assertEquals(Material.CHEST, at(20), "Punishment History");
        assertEquals(Material.YELLOW_BANNER, at(21), "Warnings (the history list)");
        assertEquals(Material.OAK_SIGN, at(22), "Staff Notes");
        assertEquals(Material.CLOCK, at(23), "Jail Status");
        assertEquals(Material.LECTERN, at(24), "Appeals");
        assertEquals(Material.ENDER_EYE, at(30), "Release / Revoke Punishment");
        assertEquals(Material.REDSTONE_TORCH, at(32), "the emergency action stays");
        assertNotEquals(Material.IRON_BARS, at(29), "no pretrial detention");
        assertNotEquals(Material.NETHERITE_SWORD, at(24), "no direct punishment");
        assertNotEquals(Material.ANVIL, at(28), "no judicial review");
        // nothing on the screen deals a punishment any more
        var inv = fx.top(owner);
        for (int slot = 0; slot < inv.getSize(); slot++) {
            var it = inv.getItem(slot);
            if (it == null || !it.hasItemMeta() || it.getItemMeta().displayName() == null) continue;
            String name = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(it.getItemMeta().displayName());
            assertFalse(name.startsWith("Issue "), "slot " + slot + " is still a quick punishment: " + name);
            assertFalse(name.contains("Quick punishments"), "the quick-punishment hint is gone too");
        }
    }

    @Test
    void aCaseIsOpenedThroughTheWizardAndThenPunishedFromWithoutLeavingTheCase() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);                                         // Create Case
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(11);                                         // offense
        assertTrue(fx.awaitMenu(owner, OffenseSelectMenu.class));
        click(12);                                         // harassment
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(13);                                         // description
        answerDialog("Repeatedly harassed other players in the global chat.");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(15);                                         // evidence
        assertTrue(fx.awaitMenu(owner, EvidenceTypeMenu.class));
        click(16);
        answerDialog("https://example.com/proof.png");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(31);                                         // submit
        assertTrue(fx.awaitMenu(owner, CaseMenu.class), "the new case opens");
        Case cs = fx.plugin.core().db.<List<Case>>txSync(c -> Repo.Cases.all(c, 5, 0)).get(0);
        assertEquals(CaseStatus.OPEN, cs.status());

        assertEquals(Material.NETHERITE_SWORD, at(13), "the Punish button");
        click(13);
        assertTrue(fx.awaitMenu(owner, ChoiceMenu.class));
        click(12);                                         // Mute
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        click(10);
        answerDialog("1h");
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        // there is no reason to type: it is the case's incident description, written once
        click(40);
        assertTrue(fx.awaitMenu(owner, ConfirmMenu.class));
        click(11);
        assertTrue(fx.await(() -> { try { return !punishments().isEmpty(); } catch (Exception e) { return false; } }));
        Punishment mute = punishments().get(0);
        assertEquals(PunishType.MUTE, mute.type());
        assertEquals(PunishStatus.ACTIVE, mute.status());
        assertEquals("Repeatedly harassed other players in the global chat.", mute.reason(), "the reason is the incident description");
        assertEquals(cs.id(), mute.caseId(), "linked to the case it was issued from");
        assertTrue(fx.plugin.punishments().muteFor(victim).isPresent(), "enforceable at once");
        assertEquals(CaseStatus.OPEN, fx.plugin.core().db.<Case>txSync(c -> Repo.Cases.get(c, cs.id())).status(), "the case stays open");
        assertTrue(fx.awaitMenu(owner, CaseMenu.class), "back on the case, which now lists the punishment");
    }

    private void fillTheCaseDraft() throws Exception {
        click(11);                                         // offense
        assertTrue(fx.awaitMenu(owner, OffenseSelectMenu.class));
        click(12);                                         // harassment
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(13);                                         // description
        answerDialog("Repeatedly harassed other players in the global chat.");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(15);                                         // evidence
        assertTrue(fx.awaitMenu(owner, EvidenceTypeMenu.class));
        click(16);
        answerDialog("https://example.com/proof.png");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
    }

    @Test
    void thePunishmentIsChosenInsideTheCreateCaseMenuWithTheUsualScreensAndIssuedOnSubmit() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);                                         // Create Case
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        assertEquals(Material.GOLDEN_SWORD, at(22), "the Punishment button sits under the steps");
        click(22);                                         // no offense yet: nothing opens
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class), "choose the offense first");
        fillTheCaseDraft();
        click(22);                                         // Punishment
        assertTrue(fx.awaitMenu(owner, ChoiceMenu.class), "the usual list of punishments");
        assertNotEquals(Material.GRAY_DYE, at(10), "a warning is possible for harassment");
        assertEquals(Material.GRAY_DYE, at(14), "an IP ban is not (offenses.yml: harassment allows warn, mute, ban, jail)");
        click(12);                                         // Mute
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class), "the usual punishment screen");
        assertTrue(fx.title(owner).contains("for the new case"), fx.title(owner));
        click(10);                                         // custom duration
        answerDialog("1h");
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        assertTrue(fx.title(owner).contains("for the new case"));
        // the Reason slot only shows the incident description typed on the previous screen; nothing is asked a second time
        click(12);
        Thread.sleep(300);
        assertFalse(fx.dialogs.containsKey(owner.getUniqueId()), "no second text entry");
        assertEquals(0L, (long) fx.plugin.core().db.<Long>txSync(c -> dev.aura.punishments.db.Sql.count(c, "SELECT COUNT(*) FROM cases")), "nothing is saved yet");
        click(40);                                         // use this punishment
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class), "back on the case draft");
        assertEquals(Views.punishIcon(PunishType.MUTE), at(22), "the chosen punishment is shown");
        assertEquals(0L, (long) fx.plugin.core().db.<Long>txSync(c -> dev.aura.punishments.db.Sql.count(c, "SELECT COUNT(*) FROM punishments")), "still nothing issued");
        click(31);                                         // submit
        assertTrue(fx.awaitMenu(owner, ConfirmMenu.class), "one confirmation for case + punishment");
        click(11);
        assertTrue(fx.awaitMenu(owner, CaseMenu.class), "the new case opens");
        Case cs = fx.plugin.core().db.<List<Case>>txSync(c -> Repo.Cases.all(c, 5, 0)).get(0);
        assertEquals(CaseStatus.OPEN, cs.status(), "the case stays open");
        Punishment mute = punishments().get(0);
        assertEquals(PunishType.MUTE, mute.type());
        assertEquals(PunishStatus.ACTIVE, mute.status());
        assertEquals("Repeatedly harassed other players in the global chat.", mute.reason(), "typed once, used as the reason");
        assertEquals("Repeatedly harassed other players in the global chat.", cs.description(), "and still the case's description");
        assertEquals(cs.id(), mute.caseId(), "linked to the case it was created with");
        assertTrue(fx.plugin.punishments().muteFor(victim).isPresent(), "enforceable at once");
        assertNull(fx.plugin.core().db.txSync(c -> Repo.Reviews.byPunishment(c, mute.id())), "no owner review");
    }

    private void openDraftWithOffense() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);                                         // Create Case
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(11);                                         // offense
        assertTrue(fx.awaitMenu(owner, OffenseSelectMenu.class));
        click(12);                                         // harassment
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
    }

    private void addEvidenceToDraft() throws Exception {
        click(15);
        assertTrue(fx.awaitMenu(owner, EvidenceTypeMenu.class));
        click(16);
        answerDialog("https://example.com/proof.png");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
    }

    private void chooseOneHourMute() throws Exception {
        click(22);                                         // Punishment
        assertTrue(fx.awaitMenu(owner, ChoiceMenu.class));
        click(12);                                         // Mute
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        click(10);
        answerDialog("1h");
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        click(40);                                         // use this punishment
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
    }

    @Test
    void theOffenseScreenIsOneLabelledRowPerGroupWithClassAndRulebookOnEveryButton() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);                                         // Create Case
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(11);                                         // offense
        assertTrue(fx.awaitMenu(owner, OffenseSelectMenu.class));
        var inv = fx.top(owner);
        String[] labels = {"Conduct & Communication", "Fair Play & Economy", "Property, Territory & PvP", "Accounts & Safety"};
        for (int row = 0; row < 4; row++) {
            int start = 9 + row * 9;
            assertTrue(inv.getItem(start).getType().name().endsWith("_STAINED_GLASS_PANE"), "row " + row + " starts with its coloured label");
            assertEquals(labels[row], plain(inv.getItem(start)));
            for (int i = 1; i <= 8; i++) assertNotNull(inv.getItem(start + i), labels[row] + " offense " + i);
        }
        assertEquals("Harassment & Bullying", plain(inv.getItem(12)));
        assertEquals("Other / Custom", plain(inv.getItem(53)), "the fallback sits at the bottom right");
        assertEquals(Material.ARROW, at(45), "back");
        // a button tells staff the class, the rulebook sections, what it may lead to and the evidence it needs - and nothing about a court
        String lore = lore(inv.getItem(12));
        assertTrue(lore.contains("Class II - Moderate"), lore);
        assertTrue(lore.contains("Rulebook: 2.01 \u00b7 6.01 \u00b7 6.07"), lore);
        assertTrue(lore.contains("May lead to: Warning, Mute, Ban, Jail"), lore);
        assertTrue(lore.contains("Evidence needed: 1"), lore);
        assertFalse(lore.contains("Judicial process") || lore.contains("direct punishment"), "the court is off: no court wording");
        // retired offenses are not offered
        for (int s = 9; s < 54; s++) {
            var it = inv.getItem(s);
            if (it != null) assertFalse(plain(it).contains("(old)"), plain(it));
        }
    }

    private static String plain(org.bukkit.inventory.ItemStack it) {
        return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(it.getItemMeta().displayName());
    }

    private static String lore(org.bukkit.inventory.ItemStack it) {
        var l = it.getItemMeta().lore();
        return l == null ? "" : l.stream().map(c -> net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(c)).collect(java.util.stream.Collectors.joining("\n"));
    }

    @Test
    void anOlderOffensesFileIsStillDrawnAsAPlainGrid() throws Exception {
        fx.plugin.core().offenses = dev.aura.punishments.config.OffenseCatalog.parse(org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(
                new java.io.InputStreamReader(CaseworkGuiTest.class.getResourceAsStream("/upgrade/offenses-1.2.1.yml"), java.nio.charset.StandardCharsets.UTF_8)));
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(11);
        assertTrue(fx.awaitMenu(owner, OffenseSelectMenu.class));
        var inv = fx.top(owner);
        int n = 0;
        for (int s : Views.LIST_SLOTS) if (inv.getItem(s) != null) n++;
        assertEquals(11, n, "every offense of the old file, in the old grid");
        assertEquals("Chat Misconduct", plain(inv.getItem(Views.LIST_SLOTS[0])));
    }

    @Test
    void thePunishmentButtonWaitsForTheDescriptionBecauseThatIsTheReason() throws Exception {
        openDraftWithOffense();
        click(22);                                         // offense chosen, nothing written yet
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class), "write the incident description first");
        assertFalse(fx.dialogs.containsKey(owner.getUniqueId()));
        assertEquals(Material.GOLDEN_SWORD, at(22));
    }

    @Test
    void editingTheDescriptionAfterChoosingThePunishmentChangesTheReasonToo() throws Exception {
        openDraftWithOffense();
        click(13);
        answerDialog("Spammed the global chat with advertising.");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        addEvidenceToDraft();
        chooseOneHourMute();
        click(13);                                         // rewrite the description
        answerDialog("Spammed advertising for another server in global chat.");
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        click(31);
        assertTrue(fx.awaitMenu(owner, ConfirmMenu.class));
        click(11);
        assertTrue(fx.awaitMenu(owner, CaseMenu.class));
        Punishment mute = punishments().get(0);
        Case cs = fx.plugin.core().db.<List<Case>>txSync(c -> Repo.Cases.all(c, 5, 0)).get(0);
        assertEquals("Spammed advertising for another server in global chat.", cs.description());
        assertEquals(cs.description(), mute.reason(), "the player sees what the case says now, typed once");
    }

    @Test
    void aDescriptionLongerThanAReasonMayBeIsShortenedForThePlayerAndKeptInFullOnTheCase() throws Exception {
        int max = fx.gui.settings().cases.maxReason();
        StringBuilder sb = new StringBuilder();
        while (sb.length() < max + 60) sb.append("griefed ");
        String full = sb.toString().strip();
        assertTrue(full.length() <= fx.gui.settings().cases.maxDescription());
        openDraftWithOffense();
        click(13);
        answerDialog(full);
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        addEvidenceToDraft();
        chooseOneHourMute();
        click(31);
        assertTrue(fx.awaitMenu(owner, ConfirmMenu.class));
        click(11);
        assertTrue(fx.awaitMenu(owner, CaseMenu.class));
        Punishment mute = punishments().get(0);
        Case cs = fx.plugin.core().db.<List<Case>>txSync(c -> Repo.Cases.all(c, 5, 0)).get(0);
        assertEquals(full, cs.description(), "the case keeps everything that was written");
        assertTrue(mute.reason().length() <= max, mute.reason().length() + " <= " + max);
        assertTrue(mute.reason().endsWith("griefed\u2026") || mute.reason().endsWith("\u2026"), mute.reason());
        assertTrue(full.startsWith(mute.reason().substring(0, mute.reason().length() - 1)), "it is the beginning of what was written");
    }

    @Test
    void theChosenPunishmentCanBeRemovedAgainAndTheCaseIsThenOpenedAlone() throws Exception {
        Menus.openTarget(fx.gui, owner, target);
        assertTrue(fx.awaitMenu(owner, TargetMenu.class));
        click(11);
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        fillTheCaseDraft();
        click(22);
        assertTrue(fx.awaitMenu(owner, ChoiceMenu.class));
        click(10);                                         // Warning
        assertTrue(fx.awaitMenu(owner, QuickPunishMenu.class));
        click(40);
        assertTrue(fx.awaitMenu(owner, CaseCreateMenu.class));
        Thread.sleep(fx.gui.settings().gui.clickCooldownMs() + 30L);
        fx.click(owner, 22, ClickType.SHIFT_LEFT);         // remove
        Thread.sleep(150);
        assertEquals(Material.GOLDEN_SWORD, at(22), "no punishment chosen any more");
        click(31);
        assertTrue(fx.awaitMenu(owner, CaseMenu.class), "the case alone, no confirmation needed");
        assertEquals(0L, (long) fx.plugin.core().db.<Long>txSync(c -> dev.aura.punishments.db.Sql.count(c, "SELECT COUNT(*) FROM punishments")));
    }

    @Test
    void theCaseScreenHasNoCourtButtons() throws Exception {
        Case cs = newCase();
        Menus.openCase(fx.gui, owner, cs.id());
        assertTrue(fx.awaitMenu(owner, CaseMenu.class));
        assertEquals(Material.NETHERITE_SWORD, at(13));
        assertEquals(Material.COMPARATOR, at(19), "change status");
        assertNotEquals(Material.LECTERN, at(20), "no judge assignment");
        assertNotEquals(Material.CLOCK, at(21), "no trial scheduling");
        assertNotEquals(Material.NAME_TAG, at(22), "no hearing reference");
        assertNotEquals(Material.BELL, at(28), "no verdict");
        assertNotEquals(Material.NETHERITE_AXE, at(29), "no sentencing");
        for (int s : new int[]{28, 29, 31, 32, 33}) assertNotEquals(Material.GRAY_DYE, at(s), "no locked court button either (slot " + s + ")");
        assertNotEquals(Material.NAME_TAG, at(37), "no case-level appeal ticket");
    }

    @Test
    void theStatusMenuOffersOnlyTheCaseworkStatuses() throws Exception {
        Case cs = newCase();
        Menus.openCase(fx.gui, owner, cs.id());
        assertTrue(fx.awaitMenu(owner, CaseMenu.class));
        click(19);
        assertTrue(fx.awaitMenu(owner, ChoiceMenu.class));
        assertEquals(Material.GRAY_DYE, at(10), "Open is the current status, so it cannot be chosen");
        assertEquals(Views.statusIcon(CaseStatus.UNDER_INVESTIGATION), at(11));
        assertEquals(Views.statusIcon(CaseStatus.UNDER_REVIEW), at(12));
        assertEquals(Views.statusIcon(CaseStatus.CLOSED), at(13));
        assertNotEquals(Views.statusIcon(CaseStatus.AWAITING_TRIAL), at(14), "no trial states");
        assertNotEquals(Views.statusIcon(CaseStatus.IN_TRIAL), at(15), "no trial states");
    }

    @Test
    void theDashboardOffersCasesButNoJudicialDashboard() throws Exception {
        Menus.openDashboard(fx.gui, owner);
        assertTrue(fx.awaitMenu(owner, StaffDashboard.class));
        assertEquals(Material.BOOK, at(11));
        assertEquals(Material.WRITABLE_BOOK, at(12));
        assertEquals(Material.ENCHANTED_BOOK, at(13));
        assertNotEquals(Material.ANVIL, at(14), "the judicial dashboard appears only to finish left-over court work");
        assertNotEquals(Material.ORANGE_BANNER, at(22), "nothing is left over");
    }
}
