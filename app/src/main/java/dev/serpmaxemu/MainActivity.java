package dev.serpmaxemu;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.GameManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class MainActivity extends Activity {
    private static final int PICK_GAMES = 41;
    private static final int BG = Color.rgb(16, 13, 13);
    private static final int PANEL = Color.rgb(31, 25, 25);
    private static final int INK = Color.rgb(245, 239, 225);
    private static final int MUTED = Color.rgb(176, 162, 151);
    private static final int ACCENT = Color.rgb(255, 83, 36);
    private SharedPreferences prefs;
    private LinearLayout root;
    private String selectedSystem = "Todos";
    private String searchText = "";
    private String screen = "library";
    private boolean favoritesOnly;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("library", MODE_PRIVATE);
        showLibrary();
    }

    private JSONArray items(String key) {
        try { return new JSONArray(prefs.getString(key, "[]")); }
        catch (JSONException e) {
            throw new IllegalStateException("Dados locais inválidos para " + key, e);
        }
    }

    private void save(String key, JSONArray value) {
        prefs.edit().putString(key, value.toString()).apply();
    }

    private void base(String eyebrow, String title, String subtitle) {
        if (!"profile".equals(screen)) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(12));
        root.setBackgroundColor(BG);
        setContentView(root);
        TextView label = text(eyebrow.toUpperCase(), 11, ACCENT, true);
        root.addView(label);
        TextView heading = text(title, 29, INK, true);
        heading.setPadding(0, dp(5), 0, dp(2));
        root.addView(heading);
        root.addView(text(subtitle, 13, MUTED, false));
    }

    private void showLibrary() {
        screen = "library";
        base("SERPMAXEMU  /  ARQUIVO PESSOAL", "Sua biblioteca", "Seus arquivos, sua escolha. Nada é baixado ou incluído.");

        LinearLayout actions = row();
        Button add = button("+ Importar jogos");
        add.setOnClickListener(v -> pickGames());
        actions.addView(add, weight());
        Button profile = button("Perfil");
        profile.setOnClickListener(v -> showProfile());
        actions.addView(profile);
        root.addView(actions);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Buscar na biblioteca");
        search.setTextColor(INK);
        search.setHintTextColor(MUTED);
        search.setText(searchText);
        search.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        search.setPadding(dp(12), 0, dp(12), 0);
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        search.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int before, int count) {
                searchText = s.toString();
                renderGames();
            }
            @Override public void afterTextChanged(android.text.Editable e) {}
        });

        HorizontalScrollView filters = new HorizontalScrollView(this);
        filters.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = row();
        List<String> systems = systems();
        addChip(chips, "Todos");
        addChip(chips, "Sem plataforma");
        for (String system : systems) addChip(chips, system);
        Button fav = button(favoritesOnly ? "★ Favoritos" : "☆ Favoritos");
        fav.setOnClickListener(v -> { favoritesOnly = !favoritesOnly; showLibrary(); });
        chips.addView(fav);
        filters.addView(chips);
        root.addView(filters);

        ScrollView listScroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setTag("game-list");
        listScroll.addView(list);
        root.addView(listScroll, new LinearLayout.LayoutParams(-1, 0, 1));
        renderGames();
        nav();
    }

    private void renderGames() {
        if (root == null) return;
        View view = root.findViewWithTag("game-list");
        if (!(view instanceof LinearLayout)) return;
        LinearLayout list = (LinearLayout) view;
        list.removeAllViews();
        JSONArray games = items("games");
        int shown = 0;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game == null) continue;
            String title = game.optString("title", "Jogo");
            String system = game.optString("system", "Sem plataforma");
            if (!"Todos".equals(selectedSystem) && !selectedSystem.equals(system)) continue;
            if (favoritesOnly && !game.optBoolean("favorite")) continue;
            if (!title.toLowerCase(Locale.ROOT).contains(searchText.toLowerCase(Locale.ROOT))) continue;
            addGameCard(list, game);
            shown++;
        }
        if (shown == 0) {
            TextView empty = text(games.length() == 0
                    ? "Sua coleção começa com um arquivo escolhido por você."
                    : "Nenhum jogo corresponde a este filtro.", 15, MUTED, false);
            empty.setPadding(dp(4), dp(22), dp(4), dp(20));
            list.addView(empty);
        }
    }

    private void addGameCard(LinearLayout list, JSONObject game) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(13), dp(15), dp(12));
        card.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.setMargins(0, dp(5), 0, dp(5));
        list.addView(card, cardLp);
        LinearLayout top = row();
        TextView title = text(game.optString("title", "Jogo"), 18, INK, true);
        top.addView(title, weight());
        Button star = button(game.optBoolean("favorite") ? "★" : "☆");
        star.setContentDescription(game.optBoolean("favorite")
                ? "Remover dos favoritos" : "Adicionar aos favoritos");
        star.setOnClickListener(v -> {
            if (!putField(game, "favorite", !game.optBoolean("favorite"))) return;
            saveGame(game);
            showLibrary();
        });
        top.addView(star);
        Button more = button("⋮");
        more.setContentDescription("Mais ações do jogo");
        more.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(game.optString("title", "Jogo"))
                .setItems(new String[]{"Escolher plataforma", "Escolher emulador", "Remover da biblioteca"},
                        (dialog, which) -> {
                            if (which == 0) choosePlatform(game);
                            else if (which == 1) chooseEmulator(game);
                            else removeGame(game);
                        }).show());
        top.addView(more);
        card.addView(top);
        boolean compatible = hasCompatibleHandler(game);
        String status = compatible
                ? "ACTION_VIEW declarado pelo emulador"
                : "Apenas catalogado · sem integração confirmada";
        card.addView(text(game.optString("system", "Sem plataforma") + "  ·  " + status,
                12, compatible ? ACCENT : MUTED, false));
        LinearLayout controls = row();
        Button platform = button("Plataforma");
        platform.setOnClickListener(v -> choosePlatform(game));
        controls.addView(platform, weight());
        Button emulator = button("Emulador");
        emulator.setOnClickListener(v -> chooseEmulator(game));
        controls.addView(emulator, weight());
        Button open = button("Abrir");
        if (!compatible) open.setText("Catalogado");
        open.setOnClickListener(v -> openGame(game));
        controls.addView(open, weight());
        card.addView(controls);
    }

    private void choosePlatform(JSONObject game) {
        List<String> options = systems();
        options.add(0, "Sem plataforma");
        new AlertDialog.Builder(this).setTitle("Organizar jogo")
                .setItems(options.toArray(new String[0]), (dialog, which) -> {
                    if (!putField(game, "system", options.get(which))) return;
                    saveGame(game);
                    showLibrary();
                }).show();
    }

    private void chooseEmulator(JSONObject game) {
        JSONArray registered = items("emulators");
        List<String> options = new ArrayList<>();
        options.add("Nenhum (apenas catalogado)");
        for (int i = 0; i < registered.length(); i++) options.add(registered.optString(i));
        new AlertDialog.Builder(this).setTitle("Emulador para este jogo")
                .setItems(options.toArray(new String[0]), (dialog, which) -> {
                    if (!putField(game, "emulator", which == 0 ? "" : options.get(which))) return;
                    saveGame(game);
                    showLibrary();
                }).show();
    }

    private void openGame(JSONObject game) {
        String uriText = game.optString("uri", "");
        String mime = game.optString("mime", "");
        String emulator = game.optString("emulator", "");
        boolean handlerResolves = hasCompatibleHandler(game);
        if (!CatalogRules.canOpen(uriText, mime, emulator, handlerResolves)) {
            toast("Apenas catalogado: cadastre um emulador e confirme compatibilidade Android.");
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(uriText), mime);
        intent.setPackage(emulator);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            toast("O Android não permitiu abrir este arquivo com o emulador cadastrado.");
        }
    }

    private boolean hasCompatibleHandler(JSONObject game) {
        String uri = game.optString("uri", "");
        String mime = game.optString("mime", "");
        String emulator = game.optString("emulator", "");
        if (uri.isEmpty() || mime.isEmpty() || emulator.isEmpty()) return false;
        Intent probe = new Intent(Intent.ACTION_VIEW);
        probe.setDataAndType(Uri.parse(uri), mime);
        probe.setPackage(emulator);
        return CatalogRules.canOpen(uri, mime, emulator,
                probe.resolveActivity(getPackageManager()) != null);
    }

    private void pickGames() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, PICK_GAMES);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_GAMES || resultCode != RESULT_OK || data == null) return;
        List<Uri> selected = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++)
                selected.add(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) selected.add(data.getData());
        JSONArray games = items("games");
        Set<String> knownUris = new HashSet<>();
        for (int i = 0; i < games.length(); i++) {
            JSONObject existing = games.optJSONObject(i);
            if (existing != null) knownUris.add(existing.optString("uri", ""));
        }
        for (Uri uri : selected) {
            try {
                String uriText = uri.toString();
                if (!CatalogRules.isNewDocument(uriText, knownUris)) continue;
                String name = displayName(uri);
                String mime = getContentResolver().getType(uri);
                JSONObject game = new JSONObject();
                game.put("title", CatalogRules.titleFromName(name));
                game.put("uri", uriText);
                game.put("mime", mime);
                game.put("system", "Sem plataforma");
                game.put("favorite", false);
                game.put("emulator", "");
                int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                if ((flags & Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0) {
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
                games.put(game);
                knownUris.add(uriText);
            } catch (JSONException | SecurityException | IllegalArgumentException e) {
                toast("Não foi possível guardar o acesso a um dos arquivos escolhidos.");
            }
        }
        save("games", games);
        showLibrary();
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) return cursor.getString(column);
            }
        }
        return uri.getLastPathSegment() == null ? "Jogo importado" : uri.getLastPathSegment();
    }

    private void removeGame(JSONObject game) {
        new AlertDialog.Builder(this)
                .setTitle("Remover da biblioteca?")
                .setMessage("O arquivo original não será apagado.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Remover", (dialog, which) -> {
                    String uriText = game.optString("uri", "");
                    if (!uriText.isEmpty()) {
                        Uri uri = Uri.parse(uriText);
                        try {
                            for (android.content.UriPermission permission
                                    : getContentResolver().getPersistedUriPermissions()) {
                                if (permission.getUri().equals(uri) && permission.isReadPermission()) {
                                    getContentResolver().releasePersistableUriPermission(
                                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    break;
                                }
                            }
                        } catch (SecurityException e) {
                            toast("Não foi possível liberar o acesso persistente. O item foi mantido.");
                            return;
                        }
                    }
                    JSONArray current = items("games");
                    JSONArray updated = new JSONArray();
                    for (int i = 0; i < current.length(); i++) {
                        JSONObject item = current.optJSONObject(i);
                        if (item != null && !uriText.equals(item.optString("uri"))) updated.put(item);
                    }
                    save("games", updated);
                    showLibrary();
                }).show();
    }

    private void showPlatforms() {
        screen = "platforms";
        base("ORGANIZAÇÃO", "Plataformas", "Cadastre os sistemas da sua coleção.");
        Button add = button("+ Cadastrar plataforma");
        add.setOnClickListener(v -> ask("Nova plataforma", "Ex.: Game Boy", value -> {
            if (!value.isEmpty() && !"Todos".equalsIgnoreCase(value)
                    && !"Sem plataforma".equalsIgnoreCase(value) && !systems().contains(value)) {
                JSONArray all = items("systems"); all.put(value); save("systems", all);
            } else if (!value.isEmpty()) {
                toast("Nome reservado ou já cadastrado.");
            }
            showPlatforms();
        }));
        root.addView(add);
        for (String system : systems()) root.addView(text("▰  " + system, 17, INK, false));
        nav();
    }

    private void showEmulators() {
        screen = "emulators";
        base("INTEGRAÇÕES", "Emuladores", "Cadastre o pacote do app instalado. Só abrimos com intent Android compatível.");
        Button add = button("+ Cadastrar pacote");
        add.setOnClickListener(v -> ask("Pacote do emulador", "com.exemplo.emulador", value -> {
            if (CatalogRules.validPackageName(value)
                    && !items("emulators").toString().contains("\"" + value + "\"")) {
                JSONArray all = items("emulators"); all.put(value); save("emulators", all);
            } else if (!value.isEmpty()) {
                toast("Informe um nome de pacote Android válido e ainda não cadastrado.");
            }
            showEmulators();
        }));
        root.addView(add);
        JSONArray packages = items("emulators");
        for (int i = 0; i < packages.length(); i++)
            root.addView(text("▰  " + packages.optString(i), 14, INK, false));
        TextView note = text("O cadastro não prova compatibilidade. O app verifica se o pacote resolve ACTION_VIEW para o arquivo antes de tentar abrir.", 13, MUTED, false);
        note.setPadding(0, dp(14), 0, 0);
        root.addView(note);
        nav();
    }

    private void showProfile() {
        screen = "profile";
        base("PERFIL DE JOGO", "Sessão focada", "A tela imersiva e a tela ligada se aplicam enquanto este perfil está aberto.");
        applyProfilePreferences();
        root.addView(text("Não fecha outros apps, não altera CPU/GPU e não acelera o aparelho.", 15, INK, false));
        root.addView(text("Android API: " + Build.VERSION.SDK_INT, 15, MUTED, false));
        if (Build.VERSION.SDK_INT >= 31) {
            GameManager gm = getSystemService(GameManager.class);
            String mode = gm == null ? "não informado pelo aparelho" : gameModeName(gm.getGameMode());
            root.addView(text("Game Mode deste app: " + mode + ". O suporte depende do Android/fabricante; isso não altera o emulador.", 14, MUTED, false));
        } else {
            root.addView(text("Game Mode não disponível nesta versão do Android (requer API 31+ e suporte do fabricante).", 14, MUTED, false));
        }
        Button close = button("Voltar à biblioteca");
        close.setOnClickListener(v -> showLibrary());
        root.addView(close);
        nav();
    }

    private void showSettings() {
        screen = "settings";
        base("PREFERÊNCIAS", "Configurações", "Ajuste apenas o comportamento do perfil do SerpMaxEMU.");
        root.addView(settingSwitch("Manter a tela ligada no perfil", "keep_screen_on"));
        root.addView(settingSwitch("Ocultar barras no perfil", "immersive_mode"));
        root.addView(text("As opções entram em vigor ao abrir o perfil. Não mudam as configurações do emulador ou do sistema.", 13, MUTED, false));

        JSONArray games = items("games");
        Set<String> retainedUris = new HashSet<>();
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game != null) retainedUris.add(game.optString("uri", ""));
        }
        int grants = 0;
        for (android.content.UriPermission permission : getContentResolver().getPersistedUriPermissions()) {
            if (permission.isReadPermission() && retainedUris.contains(permission.getUri().toString())) grants++;
        }
        root.addView(text("Jogos catalogados: " + games.length(), 14, INK, false));
        root.addView(text("Acessos SAF persistentes desta biblioteca: " + grants, 14, MUTED, false));
        root.addView(text("Remover um jogo libera a permissão persistente quando ela existe. O arquivo original nunca é apagado.", 13, MUTED, false));
        Button profile = button("Abrir perfil de jogo");
        profile.setOnClickListener(v -> showProfile());
        root.addView(profile);
        nav();
    }

    private Switch settingSwitch(String label, String preference) {
        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextColor(INK);
        toggle.setChecked(prefs.getBoolean(preference, true));
        toggle.setPadding(0, dp(8), 0, dp(8));
        toggle.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(preference, checked).apply());
        return toggle;
    }

    private void applyProfilePreferences() {
        if (prefs.getBoolean("keep_screen_on", true)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        int flags = prefs.getBoolean("immersive_mode", true)
                ? View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                : View.SYSTEM_UI_FLAG_VISIBLE;
        getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    @Override protected void onResume() {
        super.onResume();
        if ("profile".equals(screen)) applyProfilePreferences();
    }

    @Override protected void onPause() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onPause();
    }

    private String gameModeName(int mode) {
        if (mode == GameManager.GAME_MODE_UNSUPPORTED) return "indisponível/não reportado";
        if (mode == GameManager.GAME_MODE_STANDARD) return "padrão";
        if (mode == GameManager.GAME_MODE_PERFORMANCE) return "desempenho";
        if (mode == GameManager.GAME_MODE_BATTERY) return "economia de bateria";
        if (mode == GameManager.GAME_MODE_CUSTOM) return "personalizado";
        return "desconhecido (" + mode + ")";
    }

    private void nav() {
        LinearLayout bar = row();
        String[] labels = {"Biblioteca", "Plataformas", "Emuladores", "Config."};
        Runnable[] screens = {this::showLibrary, this::showPlatforms, this::showEmulators, this::showSettings};
        for (int i = 0; i < labels.length; i++) {
            final Runnable action = screens[i];
            Button b = button(labels[i]);
            b.setTextSize(10);
            b.setOnClickListener(v -> action.run());
            bar.addView(b, new LinearLayout.LayoutParams(0, dp(44), 1));
        }
        root.addView(bar);
    }

    private List<String> systems() {
        List<String> result = new ArrayList<>();
        JSONArray array = items("systems");
        for (int i = 0; i < array.length(); i++) result.add(array.optString(i));
        return result;
    }

    private void addChip(LinearLayout chips, String name) {
        Button chip = button(name);
        if (name.equals(selectedSystem)) chip.setTextColor(ACCENT);
        chip.setOnClickListener(v -> { selectedSystem = name; showLibrary(); });
        chips.addView(chip);
    }

    private void saveGame(JSONObject changed) {
        JSONArray all = items("games");
        String uri = changed.optString("uri");
        for (int i = 0; i < all.length(); i++) {
            JSONObject item = all.optJSONObject(i);
            if (item != null && uri.equals(item.optString("uri"))) { all.put(i, changed); break; }
        }
        save("games", all);
    }

    private boolean putField(JSONObject item, String name, Object value) {
        try {
            item.put(name, value);
            return true;
        } catch (JSONException e) {
            toast("Não foi possível atualizar os metadados deste jogo.");
            return false;
        }
    }

    private interface ValueAction { void accept(String value); }
    private void ask(String title, String hint, ValueAction action) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle(title).setView(input)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (d, w) -> action.accept(input.getText().toString().trim()))
                .show();
    }

    private LinearLayout row() {
        LinearLayout result = new LinearLayout(this);
        result.setOrientation(LinearLayout.HORIZONTAL);
        result.setGravity(Gravity.CENTER_VERTICAL);
        return result;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, dp(46), 1);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, dp(4), dp(7), dp(4));
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(INK);
        b.setAllCaps(false);
        b.setTextSize(12);
        b.setMinHeight(dp(42));
        b.setPadding(dp(8), 0, dp(8), 0);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL));
        return b;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
