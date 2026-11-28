package dev.aura.punishments.gui;

import dev.aura.punishments.config.Offense;
import dev.aura.punishments.model.PunishType;
import dev.aura.punishments.model.Simple.Severity;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Choose an offense. With a grouped offenses.yml (2.1.0) the screen is one row per group: a coloured label on the left and up to eight offenses
 * after it, each showing its class, the rulebook sections it comes from, what it may lead to and the evidence it needs. An older offenses.yml
 * without groups is drawn as the plain grid it always was.
 */
final class OffenseSelectMenu extends Menu {
    /** Offenses per row after the group label. */
    static final int PER_ROW = 8;
    /** The first slot of each group row (rows 2 to 5). */
    private static final int[] ROW_START = {9, 18, 27, 36};
    /** "Other / Custom" and anything without a group: the right end of the bottom row. */
    private static final int LOOSE_SLOT = 53;

    private final Predicate<Offense> filter;
    private final Consumer<Offense> onPick;
    private final String hint;

    OffenseSelectMenu(Gui gui, Player viewer, Menu parent, Predicate<Offense> filter, String hint, Consumer<Offense> onPick) {
        super(gui, viewer, parent);
        this.filter = filter;
        this.hint = hint;
        this.onPick = onPick;
    }

    @Override
    protected Component title() {
        return Items.t("<dark_purple>Choose the offense");
    }

    /** The class the rulebook gives a severity (Article VII, section 7.03). */
    static String classOf(Severity s) {
        return switch (s) {
            case MINOR -> "<green>Class I - Minor";
            case MODERATE -> "<yellow>Class II - Moderate";
            case MAJOR -> "<gold>Class III - Major";
            case SEVERE -> "<dark_red>Class IV - Critical";
        };
    }

    private boolean visible(Offense o) {
        return !o.hidden() && filter.test(o) && (o.permission().isBlank() || viewer.hasPermission(o.permission()));
    }

    @Override
    protected void render() {
        navigation();
        List<Offense> shown = new ArrayList<>();
        for (Offense o : gui.core().offenses.all()) if (visible(o)) shown.add(o);
        var groups = gui.core().offenses.groups();
        Map<String, List<Offense>> byGroup = new LinkedHashMap<>();
        List<Offense> loose = new ArrayList<>();
        for (Offense o : shown) {
            if (!o.group().isBlank() && gui.core().offenses.group(o.group()).isPresent()) byGroup.computeIfAbsent(o.group(), k -> new ArrayList<>()).add(o);
            else loose.add(o);
        }
        boolean fits = !groups.isEmpty() && groups.size() <= ROW_START.length && byGroup.values().stream().allMatch(l -> l.size() <= PER_ROW) && loose.size() <= 1;
        if (!fits) {
            flatGrid(shown);
            return;
        }
        set(4, Items.item(Material.BOOK, Items.t("<white><b>Choose the offense"), List.of(Items.t("<gray>Pick what the player did."),
                Items.t("<gray>The class and the rulebook sections are on each button."), Items.t("<dark_gray>It decides which punishments are possible."))));
        int row = 0;
        for (var g : groups) {
            List<Offense> list = byGroup.get(g.key());
            if (list == null || list.isEmpty()) continue; // a group nobody may use (or a filter removed everything from) leaves no empty row
            int start = ROW_START[row++];
            List<Component> gl = new ArrayList<>();
            if (!g.description().isBlank()) gl.add(Items.t("<gray><v>", "v", g.description()));
            gl.add(Items.t("<dark_gray><n> offense(s)", "n", String.valueOf(list.size())));
            set(start, Items.item(Items.material(g.icon(), Material.WHITE_STAINED_GLASS_PANE), Items.t("<" + g.color() + "><b><v>", "v", g.display()), gl), null);
            for (int i = 0; i < list.size(); i++) set(start + 1 + i, offenseItem(list.get(i), g.color()), pick(list.get(i)));
        }
        if (!loose.isEmpty()) set(LOOSE_SLOT, offenseItem(loose.get(0), "white"), pick(loose.get(0)));
    }

    private Menu.Click pick(Offense o) {
        return (p, t) -> onPick.accept(o);
    }

    private void flatGrid(List<Offense> shown) {
        int i = 0;
        for (Offense o : shown) {
            if (i >= Views.LIST_SLOTS.length) break;
            String color = gui.core().offenses.group(o.group()).map(dev.aura.punishments.config.Offense.Group::color).orElse("white");
            set(Views.LIST_SLOTS[i++], offenseItem(o, color), pick(o));
        }
    }

    private ItemStack offenseItem(Offense o, String color) {
        boolean court = gui.core().mode.enabled();
        List<Component> lore = new ArrayList<>();
        lore.add(Items.t("<gray><v>", "v", o.description()));
        lore.add(Items.t(classOf(o.severity())));
        if (!o.reference().isBlank()) lore.add(Items.t("<dark_gray>Rulebook: <gray><v>", "v", o.reference().replace("\u00a7", ""))); // a section sign would be read as a colour code by the client
        lore.add(Items.t("<gray>May lead to: <white><v>", "v", o.allowed().stream().map(PunishType::display).reduce((a, b) -> a + ", " + b).orElse("-")));
        Offense.Recommendation first = o.recommend(0);
        if (first != null) lore.add(Items.t("<gray>First offense: <white><v>", "v", first.describe()));
        if (o.minEvidenceCase() > 0) lore.add(Items.t("<gray>Evidence needed: <white><n>", "n", String.valueOf(o.minEvidenceCase())));
        if (court) lore.add(Items.t(o.directEligible() ? "<red>Major offense: direct punishment possible" : "<green>Judicial process"));
        if (!hint.isBlank()) lore.add(Items.t("<dark_gray><v>", "v", hint));
        lore.add(Items.t("<yellow>Click to choose"));
        return Items.item(Items.material(o.icon(), Material.PAPER), Items.t("<" + color + "><b><v>", "v", o.display()), lore);
    }
}
