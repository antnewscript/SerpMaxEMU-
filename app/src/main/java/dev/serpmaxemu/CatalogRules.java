package dev.serpmaxemu;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class CatalogRules {
    private static final Map<String, String> SYSTEM_BY_EXTENSION = new LinkedHashMap<>();

    static {
        SYSTEM_BY_EXTENSION.put("nes", "NES");
        SYSTEM_BY_EXTENSION.put("fds", "Famicom Disk System");
        SYSTEM_BY_EXTENSION.put("sfc", "SNES");
        SYSTEM_BY_EXTENSION.put("smc", "SNES");
        SYSTEM_BY_EXTENSION.put("gb", "Game Boy");
        SYSTEM_BY_EXTENSION.put("gbc", "Game Boy Color");
        SYSTEM_BY_EXTENSION.put("gba", "Game Boy Advance");
        SYSTEM_BY_EXTENSION.put("nds", "Nintendo DS");
        SYSTEM_BY_EXTENSION.put("3ds", "Nintendo 3DS");
        SYSTEM_BY_EXTENSION.put("n64", "Nintendo 64");
        SYSTEM_BY_EXTENSION.put("z64", "Nintendo 64");
        SYSTEM_BY_EXTENSION.put("v64", "Nintendo 64");
        SYSTEM_BY_EXTENSION.put("ngc", "GameCube");
        SYSTEM_BY_EXTENSION.put("gcm", "GameCube");
        SYSTEM_BY_EXTENSION.put("iso", "PlayStation / Disco");
        SYSTEM_BY_EXTENSION.put("bin", "PlayStation / Disco");
        SYSTEM_BY_EXTENSION.put("cue", "PlayStation / Disco");
        SYSTEM_BY_EXTENSION.put("chd", "Disco CHD");
        SYSTEM_BY_EXTENSION.put("pbp", "PlayStation Portable");
        SYSTEM_BY_EXTENSION.put("ps2", "PlayStation 2");
        SYSTEM_BY_EXTENSION.put("md", "Mega Drive / Genesis");
        SYSTEM_BY_EXTENSION.put("gen", "Mega Drive / Genesis");
        SYSTEM_BY_EXTENSION.put("smd", "Mega Drive / Genesis");
        SYSTEM_BY_EXTENSION.put("sms", "Master System");
        SYSTEM_BY_EXTENSION.put("gg", "Game Gear");
        SYSTEM_BY_EXTENSION.put("a26", "Atari 2600");
        SYSTEM_BY_EXTENSION.put("atari", "Atari 2600");
        SYSTEM_BY_EXTENSION.put("lnx", "Lynx");
        SYSTEM_BY_EXTENSION.put("ngp", "Neo Geo Pocket");
        SYSTEM_BY_EXTENSION.put("neb", "Neo Geo Pocket");
        SYSTEM_BY_EXTENSION.put("zip", "Arcade / Compactado");
        SYSTEM_BY_EXTENSION.put("7z", "Arcade / Compactado");
    }

    private CatalogRules() {}

    static String titleFromName(String name) {
        String value = normalizeTitle(name);
        int dot = value.lastIndexOf('.');
        return dot > 0 ? normalizeTitle(value.substring(0, dot)) : value;
    }

    static String normalizeTitle(String value) {
        if (value == null) return "";
        String cleaned = value.replace('\\', '/');
        int slash = cleaned.lastIndexOf('/');
        if (slash >= 0) cleaned = cleaned.substring(slash + 1);
        cleaned = cleaned.trim().replaceAll("\\s+", " ");
        while (cleaned.startsWith(".")) cleaned = cleaned.substring(1);
        while (cleaned.endsWith(".") || cleaned.endsWith(" ")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        }
        return cleaned;
    }

    static String extension(String name) {
        if (name == null) return "";
        String leaf = normalizeTitle(name);
        int dot = leaf.lastIndexOf('.');
        return dot >= 0 && dot < leaf.length() - 1
                ? leaf.substring(dot + 1).toLowerCase(Locale.ROOT)
                : "";
    }

    /** Sugestão de organização por extensão; nunca afirma compatibilidade de emulador. */
    static String guessSystem(String name) {
        return SYSTEM_BY_EXTENSION.getOrDefault(extension(name), "");
    }

    static Map<String, String> systemHints() {
        return new LinkedHashMap<>(SYSTEM_BY_EXTENSION);
    }

    static boolean reservedSystem(String value) {
        if (value == null) return false;
        String trimmed = value.trim();
        return "Todos".equalsIgnoreCase(trimmed) || "Sem plataforma".equalsIgnoreCase(trimmed);
    }

    static String cleanSystemName(String value) {
        String cleaned = normalizeTitle(value);
        return cleaned.length() > 40 ? cleaned.substring(0, 40).trim() : cleaned;
    }

    static String normalizeSearch(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    static boolean matches(String title, String search) {
        String needle = normalizeSearch(search);
        return needle.isEmpty() || normalizeTitle(title).toLowerCase(Locale.ROOT).contains(needle);
    }

    static int compareTitles(String left, String right) {
        return normalizeTitle(left).toLowerCase(Locale.ROOT)
                .compareTo(normalizeTitle(right).toLowerCase(Locale.ROOT));
    }

    static boolean canOpen(String uri, String mime, String emulator, boolean handlerResolves) {
        return !empty(uri) && !empty(mime) && !empty(emulator) && handlerResolves;
    }

    static boolean validPackageName(String value) {
        return value != null && value.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+");
    }

    static boolean isNewDocument(String uri, Set<String> existingUris) {
        return !empty(uri) && !existingUris.contains(uri);
    }

    private static boolean empty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
