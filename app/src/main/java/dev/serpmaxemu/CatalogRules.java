package dev.serpmaxemu;

import java.util.Locale;
import java.util.Set;

final class CatalogRules {
    private CatalogRules() {}

    static String titleFromName(String name) {
        int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        String leaf = name.substring(slash + 1);
        int dot = leaf.lastIndexOf('.');
        return dot > 0 ? leaf.substring(0, dot) : leaf;
    }

    static String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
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
