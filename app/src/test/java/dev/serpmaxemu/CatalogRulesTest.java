package dev.serpmaxemu;

import java.util.HashSet;
import java.util.Set;

public final class CatalogRulesTest {
    public static void main(String[] args) {
        Set<String> imported = new HashSet<>();
        imported.add("content://already-imported");
        equal(false, CatalogRules.isNewDocument("content://already-imported", imported));
        equal(true, CatalogRules.isNewDocument("content://new-game", imported));
        equal(false, CatalogRules.isNewDocument("", imported));
        equal(false, CatalogRules.isNewDocument(null, imported));
        equal("Super Game", CatalogRules.titleFromName("Super Game.ROM"));
        equal("disc", CatalogRules.titleFromName("disc.CHD"));
        equal("chd", CatalogRules.extension("disc.CHD"));
        equal("cartridge", CatalogRules.titleFromName("cartridge"));
        equal("", CatalogRules.extension("cartridge"));
        equal("", CatalogRules.titleFromName(null));
        equal("Super Mario", CatalogRules.normalizeTitle("  Super   Mario  "));
        equal("Pokemon Emerald", CatalogRules.titleFromName("C:\\Jogos\\Pokemon Emerald.gba"));
        equal("gba", CatalogRules.extension("C:\\Jogos\\Pokemon Emerald.gba"));
        equal("Game Boy Advance", CatalogRules.guessSystem("Pokemon Emerald.gba"));
        equal("SNES", CatalogRules.guessSystem("super_mario.smc"));
        equal("Disco CHD", CatalogRules.guessSystem("disc.chd"));
        equal("", CatalogRules.guessSystem("arquivo-sem-extensao"));
        equal("", CatalogRules.guessSystem(null));
        equal(true, CatalogRules.systemHints().size() >= 20);
        equal(true, CatalogRules.reservedSystem("TODOS"));
        equal(true, CatalogRules.reservedSystem(" sem plataforma "));
        equal(false, CatalogRules.reservedSystem("NES"));
        equal("Game Boy Color", CatalogRules.cleanSystemName("  Game   Boy Color "));
        equal(true, CatalogRules.matches("Super Mario World.sfc", "mario"));
        equal(true, CatalogRules.matches("Super Mario", "  "));
        equal(false, CatalogRules.matches("Sonic", "mario"));
        equal(true, CatalogRules.compareTitles("A", "b") < 0);
        equal(false, CatalogRules.canOpen("content://game", "application/octet-stream", "emu", false));
        equal(false, CatalogRules.canOpen("", "application/octet-stream", "emu", true));
        equal(false, CatalogRules.canOpen("content://game", "", "emu", true));
        equal(false, CatalogRules.canOpen("content://game", "application/octet-stream", "", true));
        equal(true, CatalogRules.canOpen("content://game", "application/octet-stream", "emu", true));
        equal(true, CatalogRules.validPackageName("org.example.emulator"));
        equal(false, CatalogRules.validPackageName("org"));
        equal(false, CatalogRules.validPackageName("not a package"));
        equal(false, CatalogRules.validPackageName(null));
    }

    private static void equal(String expected, String actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("Esperado <" + expected + ">, obtido <" + actual + ">");
        }
    }

    private static void equal(boolean expected, boolean actual) {
        if (expected != actual) {
            throw new AssertionError("Esperado <" + expected + ">, obtido <" + actual + ">");
        }
    }
}
