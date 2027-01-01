package dev.serpmaxemu;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.GameManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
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

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class MainActivity extends Activity {
    private static final int PICK_GAMES = 41;
    private static final int EXPORT_CATALOG = 42;
    private static final int IMPORT_CATALOG = 43;
    private static final String PREFS = "library";
    private static final String KEY_GAMES = "games";
    private static final String KEY_SYSTEMS = "systems";
    private static final String KEY_EMULATORS = "emulators";
    private static final String KEY_SORT = "sort_mode";
    private static final String KEY_PAD_SCHEME = "pad_scheme";
    private static final String SORT_TITLE = "title";
    private static final String SORT_RECENT = "recent";
    private static final String SORT_SYSTEM = "system";

    private static final String[] SCHEME_KEYS = {"nes", "gb", "snes", "ps1", "arcade", "full"};
    private static final String[] SCHEME_LABELS = {"NES", "Game Boy", "SNES", "PS1", "Arcade", "Completo"};
    /** Lado da célula do direcional, em dp. */
    private static final int CELL = 50;

    private static final int BG = Color.rgb(16, 13, 13);
    private static final int PANEL = Color.rgb(31, 25, 25);
    private static final int PANEL_ALT = Color.rgb(45, 36, 35);
    private static final int INK = Color.rgb(245, 239, 225);
    private static final int MUTED = Color.rgb(176, 162, 151);
    private static final int ACCENT = Color.rgb(255, 83, 36);
    private static final int ACCENT_PRESS = Color.rgb(198, 56, 18);
    private static final int BTN = Color.rgb(42, 34, 34);
    private static final int BTN_PRESS = Color.rgb(76, 60, 58);
    private static final int STROKE = Color.rgb(60, 50, 49);
    private static final int INPUT = Color.rgb(26, 21, 21);
    private static final int COL_A = Color.rgb(255, 83, 36);
    private static final int COL_B = Color.rgb(77, 124, 255);
    private static final int COL_X = Color.rgb(160, 92, 255);
    private static final int COL_Y = Color.rgb(61, 220, 132);

    private SharedPreferences prefs;
    private LinearLayout root;
    private String selectedSystem = "Todos";
    private String searchText = "";
    private String screen = "library";
    private String sortMode = SORT_TITLE;
    private boolean favoritesOnly;
    private String padScheme = "snes";
    private String controllerGame = "";
    private TextView padLogView;
    private final List<String> padHistory = new ArrayList<>();
    private final Handler padHandler = new Handler(Looper.getMainLooper());
    private Runnable repeatTask;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (state != null) {
            screen = state.getString("screen", "library");
            selectedSystem = state.getString("system", "Todos");
            searchText = state.getString("search", "");
            favoritesOnly = state.getBoolean("favorites", false);
            controllerGame = state.getString("controller_game", "");
        }
        sortMode = sortModeFrom(prefs.getString(KEY_SORT, SORT_TITLE));
        padScheme = schemeFrom(prefs.getString(KEY_PAD_SCHEME, "snes"));
        migrateCatalog();
        showScreen(screen);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        out.putString("screen", screen);
        out.putString("system", selectedSystem);
        out.putString("search", searchText);
        out.putBoolean("favorites", favoritesOnly);
        out.putString("controller_game", controllerGame);
        super.onSaveInstanceState(out);
    }

    @Override public void onBackPressed() {
        if (!"library".equals(screen)) {
            showLibrary();
            return;
        }
        super.onBackPressed();
    }

    private JSONArray safeItems(String key) {
        String raw = prefs.getString(key, "[]");
        try {
            return new JSONArray(raw);
        } catch (JSONException e) {
            prefs.edit().putString(key, "[]").apply();
            toast("Dados locais corrompidos foram reiniciados: " + key + ".");
            return new JSONArray();
        }
    }

    private void save(String key, JSONArray value) {
        prefs.edit().putString(key, value.toString()).apply();
    }

    /** Remove duplicatas e preenche a data de importação de itens antigos. */
    private void migrateCatalog() {
        JSONArray games = safeItems(KEY_GAMES);
        JSONArray unique = new JSONArray();
        Set<String> seen = new HashSet<>();
        long now = System.currentTimeMillis();
        boolean changed = false;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game == null) { changed = true; continue; }
            String uri = game.optString("uri", "");
            if (!uri.isEmpty() && !seen.add(uri)) { changed = true; continue; }
            if (!game.has("added")) {
                try { game.put("added", now + i); } catch (JSONException ignored) {}
                changed = true;
            }
            String title = CatalogRules.normalizeTitle(game.optString("title", ""));
            if (!title.equals(game.optString("title", ""))) {
                try { game.put("title", title); } catch (JSONException ignored) {}
                changed = true;
            }
            unique.put(game);
        }
        if (changed || unique.length() != games.length()) save(KEY_GAMES, unique);
    }

    private void showScreen(String name) {
        stopRepeat();
        if ("profile".equals(name)) showProfile();
        else if ("platforms".equals(name)) showPlatforms();
        else if ("emulators".equals(name)) showEmulators();
        else if ("controller".equals(name)) showController();
        else if ("settings".equals(name)) showSettings();
        else showLibrary();
    }

    private void base(String eyebrow, String title, String subtitle) {
        resetWindow();
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(16), dp(18), dp(12));
        root.setBackground(background());
        setContentView(root);
        root.addView(headerView(eyebrow, title, subtitle));
        applyOrientation();
    }
    /* Configuração base de tela: fundo em degradê, cabeçalho com barra de
       destaque e botão de configuração, além do ajuste de orientação. */

    /** Volta a janela ao estado normal antes de montar uma tela. */
    private void resetWindow() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
    }

    /** Cabeçalho padrão: barra laranja, títulos e botão redondo de configurações. */
    private LinearLayout headerView(String eyebrow, String title, String subtitle) {
        LinearLayout header = row();
        View bar = new View(this);
        bar.setBackground(shape(ACCENT, 0, dp(2), false));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(4), dp(36));
        barLp.rightMargin = dp(12);
        header.addView(bar, barLp);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView eye = text(eyebrow.toUpperCase(), 11, ACCENT, true);
        eye.setPadding(0, 0, 0, dp(1));
        titles.addView(eye);
        TextView heading = text(title, 28, INK, true);
        heading.setPadding(0, dp(2), 0, dp(1));
        titles.addView(heading);
        titles.addView(text(subtitle, 13, MUTED, false));
        header.addView(titles, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        header.addView(settingsButton());
        return header;
    }

    /** Botão redondo de configuração presente em todas as telas. */
    private Button settingsButton() {
        Button gear = new Button(this);
        gear.setText("⚙");
        gear.setTextSize(18);
        gear.setAllCaps(false);
        gear.setContentDescription("Configurações");
        boolean active = "settings".equals(screen);
        gear.setTextColor(active ? BG : INK);
        gear.setBackground(pressable(active ? ACCENT : BTN,
                active ? ACCENT_PRESS : BTN_PRESS, dp(24), true, active ? 0 : STROKE));
        gear.setMinHeight(dp(46));
        gear.setMinWidth(dp(46));
        gear.setPadding(0, 0, 0, 0);
        gear.setIncludeFontPadding(false);
        gear.setSoundEffectsEnabled(prefs != null && prefs.getBoolean("click_sound", true));
        gear.setOnClickListener(v -> showSettings());
        return gear;
    }

    /** Fundo em degradê sutil do topo para a base. */
    private GradientDrawable background() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(26, 20, 20), BG});
    }

    /** Forma arredondada (ou redonda) usada em botões, cards, chips e setas. */
    private GradientDrawable shape(int fill, int stroke, float radius, boolean oval) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(oval ? GradientDrawable.OVAL : GradientDrawable.RECTANGLE);
        d.setColor(fill);
        if (stroke != 0) d.setStroke(dp(1), stroke);
        if (!oval) d.setCornerRadius(radius);
        return d;
    }

    /** Fundo com estado de toque: fica mais claro ao pressionar. */
    private StateListDrawable pressable(int normal, int pressed, float radius,
                                        boolean oval, int stroke) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},
                shape(pressed, stroke, radius, oval));
        states.addState(new int[]{}, shape(normal, stroke, radius, oval));
        return states;
    }

    /** Cor mais escura para o estado pressionado de botões coloridos. */
    private int darker(int color) {
        return Color.rgb((int) (Color.red(color) * 0.75f),
                (int) (Color.green(color) * 0.75f), (int) (Color.blue(color) * 0.75f));
    }

    /** Trava em paisagem ao abrir o controle quando a opção está ativa. */
    private void applyOrientation() {
        boolean landscape = "controller".equals(screen)
                && prefs != null && prefs.getBoolean("controller_landscape", false);
        setRequestedOrientation(landscape
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    private void showLibrary() {
        screen = "library";
        base("SERPMAXEMU  /  ARQUIVO PESSOAL", "Sua biblioteca",
                "Seus arquivos, sua escolha. Nada é baixado ou incluído.");

        JSONArray games = safeItems(KEY_GAMES);
        int favorites = 0;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game != null && game.optBoolean("favorite")) favorites++;
        }
        root.addView(text(games.length() + " jogos  ·  " + favorites + " favoritos  ·  "
                + systems().size() + " plataformas  ·  " + safeItems(KEY_EMULATORS).length() + " emuladores",
                12, MUTED, false));
        /* Resumo da biblioteca: total de jogos, favoritos, plataformas cadastradas e
           quantos emuladores estão registrados. */

        LinearLayout actions = row();
        Button add = primaryButton("+ Importar jogos");
        add.setOnClickListener(v -> pickGames());
        actions.addView(add, weight());
        Button profile = button("Perfil");
        profile.setOnClickListener(v -> showProfile());
        actions.addView(profile, weight());
        root.addView(actions);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Buscar na biblioteca");
        search.setTextColor(INK);
        search.setHintTextColor(MUTED);
        search.setText(searchText);
        search.setBackground(shape(INPUT, STROKE, dp(12), false));
        search.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.addView(search, new LinearLayout.LayoutParams(-1, dp(48)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int before, int count) {
                searchText = s.toString();
                renderGames();
            }
            @Override public void afterTextChanged(Editable e) {}
        });
        /* Busca em tempo real; o filtro é aplicado ao renderizar a lista de jogos. */

        HorizontalScrollView filters = new HorizontalScrollView(this);
        filters.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = row();
        addChip(chips, "Todos");
        addChip(chips, "Sem plataforma");
        for (String system : systems()) addChip(chips, system);
        Button fav = chip(favoritesOnly ? "★ Favoritos" : "☆ Favoritos", favoritesOnly);
        fav.setOnClickListener(v -> { favoritesOnly = !favoritesOnly; showLibrary(); });
        chips.addView(fav);
        Button sort = chip("Ordem: " + sortLabel(), false);
        sort.setOnClickListener(v -> cycleSort());
        chips.addView(sort);
        if (!"Todos".equals(selectedSystem) || favoritesOnly || !searchText.trim().isEmpty()) {
            Button clearFilters = chip("Limpar filtros", false);
            clearFilters.setOnClickListener(v -> {
                selectedSystem = "Todos";
                favoritesOnly = false;
                searchText = "";
                showLibrary();
            });
            chips.addView(clearFilters);
        }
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

    private void cycleSort() {
        if (SORT_TITLE.equals(sortMode)) sortMode = SORT_RECENT;
        else if (SORT_RECENT.equals(sortMode)) sortMode = SORT_SYSTEM;
        else sortMode = SORT_TITLE;
        prefs.edit().putString(KEY_SORT, sortMode).apply();
        showLibrary();
    }

    private String sortLabel() {
        if (SORT_RECENT.equals(sortMode)) return "Recentes";
        if (SORT_SYSTEM.equals(sortMode)) return "Plataforma";
        return "A–Z";
    }

    private String sortModeFrom(String value) {
        if (SORT_RECENT.equals(value) || SORT_SYSTEM.equals(value)) return value;
        return SORT_TITLE;
    }

    private void renderGames() {
        if (root == null) return;
        View view = root.findViewWithTag("game-list");
        if (!(view instanceof LinearLayout)) return;
        LinearLayout list = (LinearLayout) view;
        list.removeAllViews();
        JSONArray games = safeItems(KEY_GAMES);
        List<JSONObject> visible = new ArrayList<>();
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game == null) continue;
            String title = game.optString("title", "Jogo");
            String system = game.optString("system", "Sem plataforma");
            if (!"Todos".equals(selectedSystem) && !selectedSystem.equals(system)) continue;
            if (favoritesOnly && !game.optBoolean("favorite")) continue;
            if (!CatalogRules.matches(title, searchText)) continue;
            visible.add(game);
        }
        sortGames(visible);
        for (JSONObject game : visible) addGameCard(list, game);
        if (visible.isEmpty()) {
            TextView empty = text(games.length() == 0
                    ? "Sua coleção começa com um arquivo escolhido por você."
                    : "Nenhum jogo corresponde a este filtro.", 15, MUTED, false);
            empty.setPadding(dp(4), dp(22), dp(4), dp(20));
            list.addView(empty);
            if (games.length() > 0) {
                Button reset = button("Limpar filtros");
                reset.setOnClickListener(v -> {
                    selectedSystem = "Todos";
                    favoritesOnly = false;
                    searchText = "";
                    showLibrary();
                });
                list.addView(reset);
            }
        }
    }

    private void sortGames(List<JSONObject> games) {
        if (SORT_RECENT.equals(sortMode)) {
            games.sort((a, b) -> Long.compare(b.optLong("added"), a.optLong("added")));
        } else if (SORT_SYSTEM.equals(sortMode)) {
            games.sort((a, b) -> {
                int bySystem = CatalogRules.compareTitles(
                        a.optString("system", "Sem plataforma"), b.optString("system", "Sem plataforma"));
                return bySystem != 0 ? bySystem
                        : CatalogRules.compareTitles(a.optString("title"), b.optString("title"));
            });
        } else {
            games.sort((a, b) -> CatalogRules.compareTitles(
                    a.optString("title", ""), b.optString("title", "")));
        }
    }

    private void addGameCard(LinearLayout list, JSONObject game) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(11));
        card.setBackground(shape(PANEL, STROKE, dp(16), false));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.setMargins(0, dp(5), 0, dp(5));
        list.addView(card, cardLp);

        LinearLayout top = row();
        TextView title = text(game.optString("title", "Jogo"), 17, INK, true);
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
        more.setOnClickListener(v -> gameMenu(game));
        top.addView(more);
        card.addView(top);

        String ext = CatalogRules.extension(game.optString("title", ""));
        String extLabel = ext.isEmpty() ? "" : "  ·  ." + ext.toUpperCase(Locale.ROOT);
        boolean compatible = hasCompatibleHandler(game);
        String status = compatible
                ? "ACTION_VIEW declarado pelo emulador"
                : "Apenas catalogado · sem integração confirmada";
        card.addView(text(game.optString("system", "Sem plataforma") + extLabel + "  ·  " + status,
                12, compatible ? ACCENT : MUTED, false));

        LinearLayout controls = row();
        Button platform = button("Plataforma");
        platform.setOnClickListener(v -> choosePlatform(game));
        controls.addView(platform, weight());
        Button emulator = button("Emulador");
        emulator.setOnClickListener(v -> chooseEmulator(game));
        controls.addView(emulator, weight());
        Button control = button("Controle");
        control.setOnClickListener(v -> openController(game));
        controls.addView(control, weight());
        Button open = button(compatible ? "Abrir" : "Catalogado", compatible);
        open.setOnClickListener(v -> openGame(game));
        controls.addView(open, weight());
        card.addView(controls);
    }

    private void gameMenu(JSONObject game) {
        String[] options = {"Ver detalhes", "Renomear no catálogo", "Escolher plataforma",
                "Escolher emulador", "Usar controle", "Remover da biblioteca"};
        new AlertDialog.Builder(this)
                .setTitle(game.optString("title", "Jogo"))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showGameDetails(game);
                    else if (which == 1) renameGame(game);
                    else if (which == 2) choosePlatform(game);
                    else if (which == 3) chooseEmulator(game);
                    else if (which == 4) openController(game);
                    else removeGame(game);
                }).show();
    }

    private void showGameDetails(JSONObject game) {
        String title = game.optString("title", "Jogo");
        String mime = game.optString("mime", "");
        String uri = game.optString("uri", "");
        String details = "Título: " + title
                + "\nPlataforma: " + game.optString("system", "Sem plataforma")
                + "\nEmulador: " + (game.optString("emulator", "").isEmpty()
                        ? "não escolhido" : game.optString("emulator"))
                + "\nTipo MIME: " + (mime.isEmpty() ? "não informado" : mime)
                + "\nOrigem: " + (uri.isEmpty() ? "não informada" : uri)
                + "\nStatus: " + (hasCompatibleHandler(game)
                        ? "ACTION_VIEW resolvido para este arquivo e pacote"
                        : "apenas catalogado; nenhuma abertura confirmada")
                + "\nO arquivo original permanece intacto.";
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Detalhes do jogo")
                .setMessage(details)
                .setPositiveButton("Fechar", null);
        if (hasCompatibleHandler(game)) {
            builder.setNeutralButton("Abrir", (d, w) -> openGame(game));
        }
        builder.show();
    }

    private void renameGame(JSONObject game) {
        ask("Renomear no catálogo", "Novo nome (não altera o arquivo)",
                game.optString("title", ""), value -> {
                    String clean = CatalogRules.normalizeTitle(value);
                    if (clean.isEmpty()) { toast("Informe um nome válido."); return; }
                    if (!putField(game, "title", clean)) return;
                    saveGame(game);
                    showLibrary();
                });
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
        JSONArray registered = safeItems(KEY_EMULATORS);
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
        try {
            startActivityForResult(intent, PICK_GAMES);
        } catch (ActivityNotFoundException e) {
            toast("Este aparelho não oferece um seletor de documentos SAF.");
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == PICK_GAMES) importSelectedDocuments(data);
        else if (requestCode == EXPORT_CATALOG) exportCatalog(data.getData());
        else if (requestCode == IMPORT_CATALOG) importCatalog(data.getData());
    }

    private void importSelectedDocuments(Intent data) {
        List<Uri> selected = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++)
                selected.add(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) selected.add(data.getData());

        JSONArray games = safeItems(KEY_GAMES);
        Set<String> knownUris = new HashSet<>();
        Set<String> knownSystems = new HashSet<>(systems());
        for (int i = 0; i < games.length(); i++) {
            JSONObject existing = games.optJSONObject(i);
            if (existing != null) knownUris.add(existing.optString("uri", ""));
        }
        int added = 0;
        long now = System.currentTimeMillis();
        for (Uri uri : selected) {
            try {
                String uriText = uri.toString();
                if (!CatalogRules.isNewDocument(uriText, knownUris)) continue;
                String name = displayName(uri);
                String title = CatalogRules.titleFromName(name);
                if (title.isEmpty()) title = "Jogo importado";
                String mime = getContentResolver().getType(uri);
                String hint = CatalogRules.guessSystem(name);
                String system = knownSystems.contains(hint) ? hint : "Sem plataforma";
                JSONObject game = new JSONObject();
                game.put("title", title);
                game.put("uri", uriText);
                game.put("mime", mime == null ? "" : mime);
                game.put("system", system);
                game.put("favorite", false);
                game.put("emulator", "");
                game.put("added", now + added);
                int flags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                        | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                if ((flags & Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) != 0) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException e) {
                        toast("Um arquivo foi catalogado, mas o acesso persistente não foi concedido.");
                    }
                }
                games.put(game);
                knownUris.add(uriText);
                added++;
            } catch (JSONException | SecurityException | IllegalArgumentException e) {
                toast("Não foi possível guardar o acesso a um dos arquivos escolhidos.");
            }
        }
        if (added > 0) save(KEY_GAMES, games);
        toast(added == 0 ? "Nenhum arquivo novo para adicionar." : added + " jogo(s) adicionado(s).");
        showLibrary();
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) {
                    String value = cursor.getString(column);
                    if (value != null && !value.trim().isEmpty()) return value;
                }
            }
        } catch (SecurityException e) {
            return "Jogo importado";
        }
        String leaf = uri.getLastPathSegment();
        return leaf == null ? "Jogo importado" : Uri.decode(leaf);
    }

    private void removeGame(JSONObject game) {
        new AlertDialog.Builder(this)
                .setTitle("Remover da biblioteca?")
                .setMessage("O arquivo original não será apagado.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Remover", (dialog, which) -> {
                    String uriText = game.optString("uri", "");
                    if (!uriText.isEmpty()) {
                        boolean stillUsed = false;
                        JSONArray currentCheck = safeItems(KEY_GAMES);
                        for (int i = 0; i < currentCheck.length(); i++) {
                            JSONObject other = currentCheck.optJSONObject(i);
                            if (other != null && other != game
                                    && uriText.equals(other.optString("uri", ""))) {
                                stillUsed = true;
                                break;
                            }
                        }
                        if (!stillUsed) {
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
                                toast("A permissão persistente não pôde ser liberada; o registro foi removido.");
                            }
                        }
                    }
                    JSONArray current = safeItems(KEY_GAMES);
                    JSONArray updated = new JSONArray();
                    for (int i = 0; i < current.length(); i++) {
                        JSONObject item = current.optJSONObject(i);
                        if (item != null && !uriText.equals(item.optString("uri"))) updated.put(item);
                    }
                    save(KEY_GAMES, updated);
                    showLibrary();
                }).show();
    }

    private void showPlatforms() {
        screen = "platforms";
        base("ORGANIZAÇÃO", "Plataformas", "Cadastre e organize os sistemas da sua coleção.");
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);

        Button add = primaryButton("+ Cadastrar plataforma");
        add.setOnClickListener(v -> ask("Nova plataforma", "Ex.: Game Boy", "", value -> {
            String clean = CatalogRules.cleanSystemName(value);
            if (clean.isEmpty()) return;
            if (CatalogRules.reservedSystem(clean) || systems().contains(clean)) {
                toast("Nome reservado ou já cadastrado.");
            } else {
                JSONArray all = safeItems(KEY_SYSTEMS);
                all.put(clean);
                save(KEY_SYSTEMS, all);
            }
            showPlatforms();
        }));
        scrollContent.addView(add);

        Button detect = button("Detectar plataformas por extensão");
        detect.setOnClickListener(v -> detectPlatformsByExtension());
        scrollContent.addView(detect);

        List<String> registered = systems();
        if (registered.isEmpty()) {
            scrollContent.addView(text("Nenhuma plataforma cadastrada ainda.", 14, MUTED, false));
        }
        JSONArray games = safeItems(KEY_GAMES);
        for (String system : registered) {
            int count = 0;
            for (int i = 0; i < games.length(); i++) {
                JSONObject game = games.optJSONObject(i);
                if (game != null && system.equals(game.optString("system", ""))) count++;
            }
            LinearLayout line = row();
            line.addView(text("▰  " + system + "  (" + count + ")", 16, INK, false), weight());
            Button remove = button("Remover");
            remove.setOnClickListener(v -> removePlatform(system));
            line.addView(remove);
            scrollContent.addView(line);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(scrollContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        nav();
    }

    private void detectPlatformsByExtension() {
        JSONArray games = safeItems(KEY_GAMES);
        JSONArray registered = safeItems(KEY_SYSTEMS);
        Set<String> knownSystems = new HashSet<>(systems());
        int updated = 0;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game == null || !"Sem plataforma".equals(game.optString("system", "Sem plataforma"))) continue;
            String hint = CatalogRules.guessSystem(game.optString("title", ""));
            if (hint.isEmpty() || CatalogRules.reservedSystem(hint)) continue;
            if (knownSystems.add(hint)) registered.put(hint);
            try {
                game.put("system", hint);
                updated++;
            } catch (JSONException ignored) {}
        }
        save(KEY_SYSTEMS, registered);
        save(KEY_GAMES, games);
        toast(updated == 0
                ? "Nenhum jogo sem plataforma corresponde a uma extensão conhecida."
                : updated + " jogo(s) organizado(s) por extensão.");
        showPlatforms();
    }

    private void removePlatform(String system) {
        new AlertDialog.Builder(this)
                .setTitle("Remover plataforma?")
                .setMessage("Os jogos desta plataforma voltam para \"Sem plataforma\". Nenhum arquivo é apagado.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Remover", (d, w) -> {
                    JSONArray updatedSystems = new JSONArray();
                    for (String name : systems()) {
                        if (!system.equals(name)) updatedSystems.put(name);
                    }
                    save(KEY_SYSTEMS, updatedSystems);
                    JSONArray games = safeItems(KEY_GAMES);
                    for (int i = 0; i < games.length(); i++) {
                        JSONObject game = games.optJSONObject(i);
                        if (game != null && system.equals(game.optString("system", ""))) {
                            try { game.put("system", "Sem plataforma"); } catch (JSONException ignored) {}
                        }
                    }
                    save(KEY_GAMES, games);
                    if (system.equals(selectedSystem)) selectedSystem = "Todos";
                    showPlatforms();
                }).show();
    }

    private void showEmulators() {
        screen = "emulators";
        base("INTEGRAÇÕES", "Emuladores", "Cadastre o pacote do app instalado. Só abrimos com intent Android compatível.");
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);

        Button add = primaryButton("+ Cadastrar pacote");
        add.setOnClickListener(v -> ask("Pacote do emulador", "com.exemplo.emulador", "", value -> {
            String clean = value.trim();
            JSONArray all = safeItems(KEY_EMULATORS);
            if (CatalogRules.validPackageName(clean) && !containsString(all, clean)) {
                all.put(clean);
                save(KEY_EMULATORS, all);
            } else if (!clean.isEmpty()) {
                toast("Informe um nome de pacote Android válido e ainda não cadastrado.");
            }
            showEmulators();
        }));
        scrollContent.addView(add);

        Button discover = button("Descobrir candidatos instalados");
        discover.setOnClickListener(v -> discoverEmulatorCandidates());
        scrollContent.addView(discover);

        JSONArray packages = safeItems(KEY_EMULATORS);
        JSONArray games = safeItems(KEY_GAMES);
        if (packages.length() == 0) {
            scrollContent.addView(text("Nenhum pacote cadastrado ainda.", 14, MUTED, false));
        }
        for (int i = 0; i < packages.length(); i++) {
            String pkg = packages.optString(i);
            int count = 0;
            for (int g = 0; g < games.length(); g++) {
                JSONObject game = games.optJSONObject(g);
                if (game != null && pkg.equals(game.optString("emulator", ""))) count++;
            }
            LinearLayout line = row();
            line.addView(text("▰  " + pkg + "  (" + count + ")", 14, INK, false), weight());
            Button remove = button("Remover");
            remove.setOnClickListener(v -> removeEmulator(pkg));
            line.addView(remove);
            scrollContent.addView(line);
        }
        TextView note = text("O cadastro não prova compatibilidade. O app verifica se o pacote resolve ACTION_VIEW para o arquivo antes de tentar abrir.", 13, MUTED, false);
        note.setPadding(0, dp(12), 0, dp(6));
        scrollContent.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(scrollContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        nav();
    }

    private void discoverEmulatorCandidates() {
        JSONArray games = safeItems(KEY_GAMES);
        Set<String> mimes = new LinkedHashSet<>();
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game == null) continue;
            String mime = game.optString("mime", "");
            if (!mime.isEmpty()) mimes.add(mime);
            if (mimes.size() >= 10) break;
        }
        if (mimes.isEmpty()) {
            toast("Importe ao menos um jogo antes de descobrir candidatos.");
            return;
        }
        PackageManager pm = getPackageManager();
        Set<String> packages = new LinkedHashSet<>();
        for (String mime : mimes) {
            Intent probe = new Intent(Intent.ACTION_VIEW);
            probe.setType(mime);
            for (ResolveInfo info : pm.queryIntentActivities(probe, 0)) {
                String pkg = info.activityInfo.packageName;
                if (!getPackageName().equals(pkg) && CatalogRules.validPackageName(pkg)) packages.add(pkg);
            }
        }
        JSONArray registered = safeItems(KEY_EMULATORS);
        List<String> candidates = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (String pkg : packages) {
            if (containsString(registered, pkg)) continue;
            candidates.add(pkg);
            android.content.pm.ApplicationInfo appInfo = infoLabel(pm, pkg);
            CharSequence label = appInfo == null ? null : pm.getApplicationLabel(appInfo);
            labels.add((label == null ? pkg : label.toString()) + "\n" + pkg);
        }
        if (candidates.isEmpty()) {
            toast("Nenhum pacote novo declara ACTION_VIEW para os tipos da sua biblioteca.");
            return;
        }
        String[] names = labels.toArray(new String[0]);
        boolean[] chosen = new boolean[candidates.size()];
        new AlertDialog.Builder(this)
                .setTitle("Candidatos a emulador")
                .setMessage("Apps que declaram ACTION_VIEW para tipos de arquivo da sua biblioteca. Isso não garante que abram seus jogos.")
                .setMultiChoiceItems(names, chosen, (d, which, checked) -> chosen[which] = checked)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cadastrar selecionados", (d, w) -> {
                    JSONArray all = safeItems(KEY_EMULATORS);
                    int count = 0;
                    for (int i = 0; i < candidates.size(); i++) {
                        if (chosen[i] && !containsString(all, candidates.get(i))) {
                            all.put(candidates.get(i));
                            count++;
                        }
                    }
                    if (count > 0) save(KEY_EMULATORS, all);
                    toast(count == 0 ? "Nenhum pacote selecionado." : count + " pacote(s) cadastrado(s).");
                    showEmulators();
                }).show();
    }

    private android.content.pm.ApplicationInfo infoLabel(PackageManager pm, String pkg) {
        try {
            return pm.getApplicationInfo(pkg, 0);
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    private void removeEmulator(String pkg) {
        new AlertDialog.Builder(this)
                .setTitle("Remover pacote?")
                .setMessage("Os jogos vinculados voltam para \"Nenhum (apenas catalogado)\".")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Remover", (d, w) -> {
                    JSONArray registered = safeItems(KEY_EMULATORS);
                    JSONArray updated = new JSONArray();
                    for (int i = 0; i < registered.length(); i++) {
                        String value = registered.optString(i);
                        if (!pkg.equals(value)) updated.put(value);
                    }
                    save(KEY_EMULATORS, updated);
                    JSONArray games = safeItems(KEY_GAMES);
                    for (int i = 0; i < games.length(); i++) {
                        JSONObject game = games.optJSONObject(i);
                        if (game != null && pkg.equals(game.optString("emulator", ""))) {
                            try { game.put("emulator", ""); } catch (JSONException ignored) {}
                        }
                    }
                    save(KEY_GAMES, games);
                    showEmulators();
                }).show();
    }

    private void showProfile() {
        screen = "profile";
        base("PERFIL DE JOGO", "Sessão focada", "A tela imersiva e a tela ligada se aplicam enquanto este perfil está aberto.");
        applyFocusPreferences();
        root.addView(text("Não fecha outros apps, não altera CPU/GPU e não acelera o aparelho.", 15, INK, false));
        root.addView(text("Android API: " + Build.VERSION.SDK_INT, 15, MUTED, false));
        if (Build.VERSION.SDK_INT >= 31) {
            GameManager gm = getSystemService(GameManager.class);
            String mode = gm == null ? "não informado pelo aparelho" : gameModeName(gm.getGameMode());
            root.addView(text("Game Mode deste app: " + mode + ". O suporte depende do Android/fabricante; isso não altera o emulador.", 14, MUTED, false));
        } else {
            root.addView(text("Game Mode não disponível nesta versão do Android (requer API 31+ e suporte do fabricante).", 14, MUTED, false));
        }
        Button close = primaryButton("Voltar à biblioteca");
        close.setOnClickListener(v -> showLibrary());
        root.addView(close);
        nav();
    }

    /* ------------------------------ Controle ------------------------------ */

    /** Abre o controle usando o jogo como contexto (esquema automático). */
    private void openController(JSONObject game) {
        controllerGame = game.optString("title", "Jogo");
        String auto = schemeForSystem(game.optString("system", ""));
        if (auto != null) {
            padScheme = auto;
            prefs.edit().putString(KEY_PAD_SCHEME, auto).apply();
        }
        showController();
    }

    /**
     * Tela do controle: setinhas (direcional), botões de face, Start/Select e
     * ombros. O esquema muda conforme o console escolhido, e o layout vira
     * coluna dupla quando o aparelho está em paisagem.
     */
    private void showController() {
        screen = "controller";
        stopRepeat();
        resetWindow();
        applyOrientation();
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(10));
        root.setBackground(background());
        setContentView(root);

        padHistory.clear();
        padLogView = text("Últimos: —", 12, MUTED, false);

        if (isLandscape()) {
            LinearLayout split = row();
            LinearLayout padColumn = new LinearLayout(this);
            padColumn.setOrientation(LinearLayout.VERTICAL);
            padColumn.setGravity(Gravity.CENTER);
            LinearLayout infoColumn = new LinearLayout(this);
            infoColumn.setOrientation(LinearLayout.VERTICAL);
            split.addView(padColumn, new LinearLayout.LayoutParams(0, -1, 1.3f));
            split.addView(infoColumn, new LinearLayout.LayoutParams(0, -1, 1));
            root.addView(split, new LinearLayout.LayoutParams(-1, 0, 1));
            infoColumn.addView(headerView("CONTROLE", "Controle", contextLabel()));
            addSchemeChips(infoColumn);
            addToggleChips(infoColumn);
            infoColumn.addView(text(toggleSummary(), 12, MUTED, false));
            infoColumn.addView(padLogView);
            buildPad(padColumn);
        } else {
            root.addView(headerView("CONTROLE", "Controle", contextLabel()));
            addSchemeChips(root);
            addToggleChips(root);
            root.addView(text(toggleSummary(), 12, MUTED, false));
            LinearLayout padArea = new LinearLayout(this);
            padArea.setOrientation(LinearLayout.VERTICAL);
            padArea.setGravity(Gravity.CENTER);
            root.addView(padArea, new LinearLayout.LayoutParams(-1, 0, 1));
            buildPad(padArea);
            root.addView(padLogView);
        }
        applyFocusPreferences();
        nav();
    }

    private boolean isLandscape() {
        return getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
    }

    private String contextLabel() {
        String label = controllerGame.isEmpty() ? "Sem jogo escolhido" : controllerGame;
        return label + "  ·  esquema " + schemeLabel(padScheme);
    }

    private String schemeFrom(String value) {
        for (String key : SCHEME_KEYS) if (key.equals(value)) return value;
        return "snes";
    }

    private String schemeLabel(String key) {
        for (int i = 0; i < SCHEME_KEYS.length; i++) {
            if (SCHEME_KEYS[i].equals(key)) return SCHEME_LABELS[i];
        }
        return "SNES";
    }

    /** Esquema automático a partir da plataforma do jogo (a plataforma vem antes). */
    private String schemeForSystem(String system) {
        String s = system.toLowerCase(Locale.ROOT);
        if (s.isEmpty()) return null;
        if (s.contains("game boy")) return "gb";
        if (s.contains("snes") || s.contains("super nintendo")) return "snes";
        if (s.contains("nes") || s.contains("nintendo entertainment")) return "nes";
        if (s.contains("playstation") || s.contains("psp") || s.contains("psx")) return "ps1";
        if (s.contains("arcade") || s.contains("mame") || s.contains("neo geo")) return "arcade";
        if (s.contains("sega") || s.contains("mega drive") || s.contains("genesis")
                || s.contains("atari") || s.contains("2600")) return "nes";
        return null;
    }

    private void addSchemeChips(LinearLayout target) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = row();
        for (int i = 0; i < SCHEME_KEYS.length; i++) {
            final String key = SCHEME_KEYS[i];
            Button chip = chip(SCHEME_LABELS[i], key.equals(padScheme));
            chip.setOnClickListener(v -> {
                padScheme = key;
                prefs.edit().putString(KEY_PAD_SCHEME, key).apply();
                showController();
            });
            chips.addView(chip);
        }
        scroll.addView(chips);
        target.addView(scroll);
    }

    private void addToggleChips(LinearLayout target) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = row();
        chips.addView(toggleChip("Turbo", "pad_turbo"));
        chips.addView(toggleChip("Vibração", "vibrate_on_press"));
        chips.addView(toggleChip("Repetir", "auto_repeat"));
        chips.addView(toggleChip("Inverter lados", "pad_mirror"));
        scroll.addView(chips);
        target.addView(scroll);
    }

    /** Chip que liga/desliga uma função do controle e redesenha a tela. */
    private Button toggleChip(String label, String key) {
        boolean on = prefs.getBoolean(key, defaultFlag(key));
        Button chip = chip(label, on);
        chip.setOnClickListener(v -> {
            prefs.edit().putBoolean(key, !on).apply();
            showController();
        });
        return chip;
    }

    private boolean defaultFlag(String key) {
        return !"pad_turbo".equals(key) && !"pad_mirror".equals(key)
                && !"controller_landscape".equals(key);
    }

    private String onOff(String key) {
        return prefs.getBoolean(key, defaultFlag(key)) ? "ligado" : "desligado";
    }

    private String toggleSummary() {
        return "Turbo " + onOff("pad_turbo") + "  ·  Vibração " + onOff("vibrate_on_press")
                + "  ·  Repetir " + onOff("auto_repeat") + "  ·  Lados "
                + (prefs.getBoolean("pad_mirror", false) ? "invertidos" : "normais")
                + "  ·  Esquema " + schemeLabel(padScheme);
    }

    /** Monta o controle: ombros, Start/Select, setas e botões de face. */
    private void buildPad(LinearLayout container) {
        container.removeAllViews();
        boolean mirror = prefs.getBoolean("pad_mirror", false);
        if (hasShoulders(padScheme)) {
            if ("ps1".equals(padScheme)) {
                container.addView(shoulderRow("L1", KeyEvent.KEYCODE_BUTTON_L1,
                        "R1", KeyEvent.KEYCODE_BUTTON_R1));
                container.addView(shoulderRow("L2", KeyEvent.KEYCODE_BUTTON_L2,
                        "R2", KeyEvent.KEYCODE_BUTTON_R2));
            } else {
                container.addView(shoulderRow("L", KeyEvent.KEYCODE_BUTTON_L1,
                        "R", KeyEvent.KEYCODE_BUTTON_R1));
            }
        }
        container.addView(startSelectRow());

        LinearLayout main = row();
        main.setGravity(Gravity.CENTER);
        View dpad = buildDpad();
        View face = buildFace();
        main.addView(mirror ? face : dpad,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        main.addView(mirror ? dpad : face,
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        container.addView(main, new LinearLayout.LayoutParams(-1,
                LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private boolean hasShoulders(String scheme) {
        return "snes".equals(scheme) || "ps1".equals(scheme) || "full".equals(scheme);
    }

    private LinearLayout shoulderRow(String leftLabel, int leftCode,
                                     String rightLabel, int rightCode) {
        LinearLayout line = row();
        line.setGravity(Gravity.CENTER);
        Button left = padButton(leftLabel, 14,
                pressable(BTN, BTN_PRESS, dp(12), false, STROKE), INK);
        bindPad(left, leftLabel, leftCode, false);
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, dp(42), 1);
        leftLp.rightMargin = dp(12);
        line.addView(left, leftLp);
        Button right = padButton(rightLabel, 14,
                pressable(BTN, BTN_PRESS, dp(12), false, STROKE), INK);
        bindPad(right, rightLabel, rightCode, false);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, dp(42), 1);
        rightLp.leftMargin = dp(12);
        line.addView(right, rightLp);
        return line;
    }

    private LinearLayout startSelectRow() {
        LinearLayout line = row();
        line.setGravity(Gravity.CENTER);
        Button start = padButton("Start", 12,
                pressable(BTN, BTN_PRESS, dp(19), false, STROKE), INK);
        bindPad(start, "Start", KeyEvent.KEYCODE_BUTTON_START, false);
        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(dp(104), dp(38));
        startLp.rightMargin = dp(10);
        line.addView(start, startLp);
        Button select = padButton("Select", 12,
                pressable(BTN, BTN_PRESS, dp(19), false, STROKE), INK);
        bindPad(select, "Select", KeyEvent.KEYCODE_BUTTON_SELECT, false);
        line.addView(select, new LinearLayout.LayoutParams(dp(104), dp(38)));
        return line;
    }

    /** Direcional em grade 3x3 com as quatro setinhas. */
    private View buildDpad() {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setGravity(Gravity.CENTER_HORIZONTAL);
        block.addView(padLine(cell(), arrow("▲", KeyEvent.KEYCODE_DPAD_UP), cell()));
        block.addView(padLine(arrow("◀", KeyEvent.KEYCODE_DPAD_LEFT), pivot(),
                arrow("▶", KeyEvent.KEYCODE_DPAD_RIGHT)));
        block.addView(padLine(cell(), arrow("▼", KeyEvent.KEYCODE_DPAD_DOWN), cell()));
        return block;
    }

    private LinearLayout padLine(View... cells) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER);
        for (View cell : cells) {
            line.addView(cell, new LinearLayout.LayoutParams(dp(CELL), dp(CELL)));
        }
        return line;
    }

    private View cell() {
        return new View(this);
    }

    private View pivot() {
        View v = new View(this);
        v.setBackground(shape(PANEL_ALT, STROKE, 0, true));
        return v;
    }

    private Button arrow(String label, int code) {
        Button b = padButton(label, 17, pressable(BTN, BTN_PRESS, dp(14), false, STROKE), INK);
        bindPad(b, label, code, true);
        return b;
    }

    /** Botões de face conforme o esquema do console escolhido. */
    private View buildFace() {
        if ("nes".equals(padScheme) || "gb".equals(padScheme)) return twoFaceRow();
        if ("arcade".equals(padScheme)) return arcadeFace();
        if ("ps1".equals(padScheme)) {
            return diamondFace("△", COL_Y, "□", COL_X, "○", COL_A, "×", COL_B);
        }
        return diamondFace("X", COL_X, "Y", COL_Y, "B", COL_B, "A", COL_A);
    }

    private View diamondFace(String top, int topColor, String left, int leftColor,
                             String right, int rightColor, String bottom, int bottomColor) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setGravity(Gravity.CENTER_HORIZONTAL);
        block.addView(padLine(cell(), faceButton(top, topColor), cell()));
        block.addView(padLine(faceButton(left, leftColor), cell(), faceButton(right, rightColor)));
        block.addView(padLine(cell(), faceButton(bottom, bottomColor), cell()));
        return block;
    }

    private View twoFaceRow() {
        LinearLayout line = row();
        line.setGravity(Gravity.CENTER);
        Button b = padButton("B", 18, pressable(COL_B, darker(COL_B), dp(28), true, 0), BG);
        bindPad(b, "B", KeyEvent.KEYCODE_BUTTON_B, false);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(64), dp(56));
        bLp.rightMargin = dp(10);
        line.addView(b, bLp);
        Button a = padButton("A", 18, pressable(COL_A, darker(COL_A), dp(28), true, 0), BG);
        bindPad(a, "A", KeyEvent.KEYCODE_BUTTON_A, false);
        line.addView(a, new LinearLayout.LayoutParams(dp(64), dp(56)));
        return line;
    }

    private View arcadeFace() {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setGravity(Gravity.CENTER_HORIZONTAL);
        block.addView(faceLine("A", "B", "C"));
        block.addView(faceLine("D", "E", "F"));
        return block;
    }

    private LinearLayout faceLine(String... labels) {
        LinearLayout line = row();
        line.setGravity(Gravity.CENTER);
        for (String label : labels) {
            int color = faceColor(label);
            Button b = padButton(label, 15, pressable(color, darker(color), dp(13), true, 0), BG);
            bindPad(b, label, faceCode(label), false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(46));
            lp.rightMargin = dp(5);
            line.addView(b, lp);
        }
        return line;
    }

    private int faceColor(String label) {
        if ("A".equals(label)) return COL_A;
        if ("B".equals(label)) return COL_B;
        if ("C".equals(label)) return COL_X;
        if ("D".equals(label)) return COL_Y;
        if ("E".equals(label)) return COL_A;
        return COL_B;
    }

    private Button faceButton(String label, int color) {
        Button b = padButton(label, 16, pressable(color, darker(color), dp(CELL / 2), true, 0), BG);
        bindPad(b, label, faceCode(label), false);
        return b;
    }

    /** Código de tecla Android de cada botão de face. */
    private int faceCode(String label) {
        switch (label) {
            case "B": return KeyEvent.KEYCODE_BUTTON_B;
            case "X": return KeyEvent.KEYCODE_BUTTON_X;
            case "Y": return KeyEvent.KEYCODE_BUTTON_Y;
            case "C": return KeyEvent.KEYCODE_BUTTON_C;
            case "D": return KeyEvent.KEYCODE_BUTTON_X;
            case "E": return KeyEvent.KEYCODE_BUTTON_Y;
            case "F": return KeyEvent.KEYCODE_BUTTON_Z;
            case "△": return KeyEvent.KEYCODE_BUTTON_Y;
            case "□": return KeyEvent.KEYCODE_BUTTON_X;
            case "○": return KeyEvent.KEYCODE_BUTTON_B;
            case "×": return KeyEvent.KEYCODE_BUTTON_A;
            default: return KeyEvent.KEYCODE_BUTTON_A;
        }
    }

    /** Botão do controle: visual redondo, sem caixa alta e sem som automático. */
    private Button padButton(String label, float size, StateListDrawable background,
                             int textColor) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(size);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(textColor);
        b.setMinHeight(0);
        b.setMinWidth(0);
        b.setPadding(0, 0, 0, 0);
        b.setIncludeFontPadding(false);
        b.setBackground(background);
        b.setSoundEffectsEnabled(prefs.getBoolean("click_sound", true));
        return b;
    }

    /**
     * Liga um botão do controle: emite o mesmo evento de teclado/gamepad de um
     * controle físico, vibra, toca o clique e controla repetição/turbo.
     */
    private void bindPad(final Button button, final String label,
                         final int code, final boolean repeatable) {
        button.setOnTouchListener((v, event) -> {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                v.setPressed(true);
                emitKey(code, true);
                buzz();
                click(v);
                logInput(label);
                long interval = repeatInterval(repeatable, code);
                if (interval > 0) startRepeat(label, code, interval);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.setPressed(false);
                stopRepeat();
                emitKey(code, false);
                return true;
            }
            return false;
        });
    }

    /** Repetição nas setas; turbo nos botões de face quando a função está ativa. */
    private long repeatInterval(boolean repeatable, int code) {
        if (repeatable && prefs.getBoolean("auto_repeat", true)) return 170L;
        if (!repeatable && isFaceKey(code) && prefs.getBoolean("pad_turbo", false)) return 75L;
        return 0L;
    }

    private boolean isFaceKey(int code) {
        return code >= KeyEvent.KEYCODE_BUTTON_A && code <= KeyEvent.KEYCODE_BUTTON_Z;
    }

    /** Envia o evento de teclado que um controle físico usaria no Android. */
    private void emitKey(int code, boolean down) {
        long time = SystemClock.uptimeMillis();
        dispatchKeyEvent(new KeyEvent(time, time,
                down ? KeyEvent.ACTION_DOWN : KeyEvent.ACTION_UP, code, 0));
    }

    private void startRepeat(final String label, final int code, final long interval) {
        stopRepeat();
        repeatTask = new Runnable() {
            @Override public void run() {
                if (!"controller".equals(screen)) return;
                emitKey(code, true);
                logInput(label);
                padHandler.postDelayed(this, interval);
            }
        };
        padHandler.postDelayed(repeatTask, interval);
    }

    private void stopRepeat() {
        if (repeatTask != null) {
            padHandler.removeCallbacks(repeatTask);
            repeatTask = null;
        }
    }

    /** Vibração curta ao apertar, quando a função está ativa. */
    private void buzz() {
        if (!prefs.getBoolean("vibrate_on_press", true)) return;
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator == null) return;
        vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    private void click(View view) {
        if (prefs.getBoolean("click_sound", true)) {
            view.playSoundEffect(SoundEffectConstants.CLICK);
        }
    }

    private void logInput(String label) {
        padHistory.add(label);
        while (padHistory.size() > 8) padHistory.remove(0);
        if (padLogView == null) return;
        StringBuilder line = new StringBuilder("Últimos:");
        for (String item : padHistory) line.append("  ").append(item);
        padLogView.setText(line.toString());
    }

    /** Impede que as setas do controle movam o foco dos botões da própria tela. */
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ("controller".equals(screen) && isPadKey(keyCode)) return true;
        return super.onKeyDown(keyCode, event);
    }

    @Override public boolean onKeyUp(int keyCode, KeyEvent event) {
        if ("controller".equals(screen) && isPadKey(keyCode)) return true;
        return super.onKeyUp(keyCode, event);
    }

    private boolean isPadKey(int code) {
        return (code >= KeyEvent.KEYCODE_DPAD_UP && code <= KeyEvent.KEYCODE_DPAD_RIGHT)
                || (code >= KeyEvent.KEYCODE_BUTTON_A && code <= KeyEvent.KEYCODE_BUTTON_SELECT);
    }

    private void showSettings() {
        screen = "settings";
        base("PREFERÊNCIAS", "Configurações", "Ajuste o comportamento do perfil e do controle.");
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);
        scrollContent.addView(settingSwitch("Manter a tela ligada no perfil e no controle",
                "keep_screen_on"));
        scrollContent.addView(settingSwitch("Ocultar barras no perfil e no controle",
                "immersive_mode"));
        scrollContent.addView(settingSwitch("Vibração ao apertar os botões", "vibrate_on_press"));
        scrollContent.addView(settingSwitch("Som dos botões", "click_sound"));
        scrollContent.addView(settingSwitch("Repetição automática ao segurar as setas",
                "auto_repeat"));
        scrollContent.addView(settingSwitch("Modo paisagem ao abrir o controle",
                "controller_landscape", false));
        scrollContent.addView(settingSwitch("Inverter lados do controle", "pad_mirror", false));
        scrollContent.addView(text("As opções entram em vigor ao abrir o perfil ou o controle. Não mudam as configurações do emulador ou do sistema.", 13, MUTED, false));

        JSONArray games = safeItems(KEY_GAMES);
        Set<String> retainedUris = new HashSet<>();
        int favorites = 0;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.optJSONObject(i);
            if (game != null) {
                retainedUris.add(game.optString("uri", ""));
                if (game.optBoolean("favorite")) favorites++;
            }
        }
        int grants = 0;
        for (android.content.UriPermission permission : getContentResolver().getPersistedUriPermissions()) {
            if (permission.isReadPermission() && retainedUris.contains(permission.getUri().toString())) grants++;
        }
        scrollContent.addView(text("Jogos catalogados: " + games.length() + "  ·  Favoritos: " + favorites, 14, INK, false));
        scrollContent.addView(text("Plataformas: " + systems().size() + "  ·  Emuladores: " + safeItems(KEY_EMULATORS).length(), 14, INK, false));
        scrollContent.addView(text("Acessos SAF persistentes desta biblioteca: " + grants, 14, MUTED, false));
        scrollContent.addView(text("Remover um jogo libera a permissão persistente quando ela existe. O arquivo original nunca é apagado.", 13, MUTED, false));

        LinearLayout backup = row();
        Button export = button("Exportar catálogo", true);
        export.setOnClickListener(v -> exportCatalogPrompt());
        backup.addView(export, weight());
        Button restore = button("Importar catálogo", true);
        restore.setOnClickListener(v -> importCatalogPrompt());
        backup.addView(restore, weight());
        scrollContent.addView(backup);
        scrollContent.addView(text("O backup contém apenas os registros do catálogo (não inclui ROMs nem permissões SAF; ao importar em outro aparelho, os arquivos precisam ser escolhidos novamente).", 12, MUTED, false));

        Button control = primaryButton("Abrir controle");
        control.setOnClickListener(v -> showController());
        scrollContent.addView(control);

        Button profile = primaryButton("Abrir perfil de jogo");
        profile.setOnClickListener(v -> showProfile());
        scrollContent.addView(profile);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(scrollContent);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        nav();
    }

    private void exportCatalogPrompt() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "serpmaxemu-catalogo.json");
        try {
            startActivityForResult(intent, EXPORT_CATALOG);
        } catch (ActivityNotFoundException e) {
            toast("Este aparelho não oferece um seletor de documentos SAF.");
        }
    }

    private void exportCatalog(Uri uri) {
        try {
            JSONObject backup = new JSONObject();
            backup.put("format", "serpmaxemu-catalog");
            backup.put("version", 2);
            backup.put("exportedAt", System.currentTimeMillis());
            backup.put("systems", safeItems(KEY_SYSTEMS));
            backup.put("emulators", safeItems(KEY_EMULATORS));
            backup.put("games", safeItems(KEY_GAMES));
            OutputStream out = getContentResolver().openOutputStream(uri, "wt");
            if (out == null) throw new java.io.IOException("Saída indisponível");
            try (OutputStream stream = out) {
                stream.write(backup.toString(2).getBytes("UTF-8"));
            }
            toast("Catálogo exportado.");
        } catch (Exception e) {
            toast("Não foi possível exportar o catálogo: " + e.getMessage());
        }
    }

    private void importCatalogPrompt() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        try {
            startActivityForResult(intent, IMPORT_CATALOG);
        } catch (ActivityNotFoundException e) {
            toast("Este aparelho não oferece um seletor de documentos SAF.");
        }
    }

    private void importCatalog(Uri uri) {
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) throw new java.io.IOException("Arquivo indisponível");
            String raw;
            try (InputStream stream = in; ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = stream.read(buffer)) != -1) bytes.write(buffer, 0, count);
                raw = bytes.toString("UTF-8");
            }
            JSONObject backup = new JSONObject(raw);
            if (!"serpmaxemu-catalog".equals(backup.optString("format"))) {
                toast("Arquivo não reconhecido como backup do SerpMaxEMU.");
                return;
            }
            JSONArray systems = safeItems(KEY_SYSTEMS);
            Set<String> knownSystems = new HashSet<>(systems());
            JSONArray inSystems = backup.optJSONArray("systems");
            int newSystems = 0;
            if (inSystems != null) {
                for (int i = 0; i < inSystems.length(); i++) {
                    String name = CatalogRules.cleanSystemName(inSystems.optString(i));
                    if (name.isEmpty() || CatalogRules.reservedSystem(name) || !knownSystems.add(name)) continue;
                    systems.put(name);
                    newSystems++;
                }
            }
            JSONArray emulators = safeItems(KEY_EMULATORS);
            int newEmulators = 0;
            JSONArray inEmulators = backup.optJSONArray("emulators");
            if (inEmulators != null) {
                for (int i = 0; i < inEmulators.length(); i++) {
                    String pkg = inEmulators.optString(i).trim();
                    if (!CatalogRules.validPackageName(pkg) || containsString(emulators, pkg)) continue;
                    emulators.put(pkg);
                    newEmulators++;
                }
            }
            JSONArray games = safeItems(KEY_GAMES);
            Set<String> knownUris = new HashSet<>();
            for (int i = 0; i < games.length(); i++) {
                JSONObject game = games.optJSONObject(i);
                if (game != null) knownUris.add(game.optString("uri", ""));
            }
            int newGames = 0;
            long now = System.currentTimeMillis();
            JSONArray inGames = backup.optJSONArray("games");
            if (inGames != null) {
                for (int i = 0; i < inGames.length(); i++) {
                    JSONObject game = inGames.optJSONObject(i);
                    if (game == null) continue;
                    String docUri = game.optString("uri", "");
                    String title = CatalogRules.normalizeTitle(game.optString("title", ""));
                    if (!CatalogRules.isNewDocument(docUri, knownUris) || title.isEmpty()) continue;
                    JSONObject copy = new JSONObject();
                    copy.put("title", title);
                    copy.put("uri", docUri);
                    copy.put("mime", game.optString("mime", ""));
                    String system = CatalogRules.cleanSystemName(game.optString("system", "Sem plataforma"));
                    copy.put("system", knownSystems.contains(system) ? system : "Sem plataforma");
                    copy.put("favorite", game.optBoolean("favorite"));
                    String emulator = game.optString("emulator", "").trim();
                    copy.put("emulator", CatalogRules.validPackageName(emulator) ? emulator : "");
                    copy.put("added", game.optLong("added", now + newGames));
                    games.put(copy);
                    knownUris.add(docUri);
                    newGames++;
                }
            }
            save(KEY_SYSTEMS, systems);
            save(KEY_EMULATORS, emulators);
            save(KEY_GAMES, games);
            toast("Importado: " + newGames + " jogo(s), " + newSystems + " plataforma(s), "
                    + newEmulators + " emulador(es). Os arquivos precisam ser escolhidos novamente para abrir.");
            showLibrary();
        } catch (Exception e) {
            toast("Não foi possível importar o catálogo: " + e.getMessage());
        }
    }

    private Switch settingSwitch(String label, String preference) {
        return settingSwitch(label, preference, true);
    }

    private Switch settingSwitch(String label, String preference, boolean defaultValue) {
        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextColor(INK);
        toggle.setChecked(prefs.getBoolean(preference, defaultValue));
        toggle.setPadding(0, dp(8), 0, dp(8));
        toggle.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(preference, checked).apply());
        return toggle;
    }

    private void applyFocusPreferences() {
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
        if ("profile".equals(screen) || "controller".equals(screen)) applyFocusPreferences();
    }

    @Override protected void onPause() {
        stopRepeat();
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
        String[] labels = {"Biblioteca", "Plataformas", "Emuladores", "Controle", "Config."};
        String[] targets = {"library", "platforms", "emulators", "controller", "settings"};
        for (int i = 0; i < labels.length; i++) {
            final String target = targets[i];
            boolean active = screen.equals(target);
            Button b = new Button(this);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextSize(10);
            b.setSingleLine(true);
            b.setTextColor(active ? BG : MUTED);
            b.setBackground(pressable(active ? ACCENT : PANEL,
                    active ? ACCENT_PRESS : PANEL_ALT, dp(20), false, active ? 0 : STROKE));
            b.setSoundEffectsEnabled(prefs.getBoolean("click_sound", true));
            b.setOnClickListener(v -> showScreen(target));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1);
            lp.rightMargin = dp(3);
            lp.topMargin = dp(6);
            bar.addView(b, lp);
        }
        root.addView(bar);
    }

    private List<String> systems() {
        List<String> result = new ArrayList<>();
        JSONArray array = safeItems(KEY_SYSTEMS);
        for (int i = 0; i < array.length(); i++) {
            String value = array.optString(i);
            if (!value.isEmpty()) result.add(value);
        }
        return result;
    }

    private void addChip(LinearLayout chips, String name) {
        Button chip = chip(name, name.equals(selectedSystem));
        chip.setOnClickListener(v -> { selectedSystem = name; showLibrary(); });
        chips.addView(chip);
    }

    private Button chip(String label, boolean active) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(active ? BG : INK);
        b.setAllCaps(false);
        b.setTextSize(11);
        b.setMinHeight(dp(36));
        b.setPadding(dp(11), dp(4), dp(11), dp(4));
        b.setBackground(pressable(active ? ACCENT : BTN,
                active ? ACCENT_PRESS : BTN_PRESS, dp(18), false, active ? 0 : STROKE));
        b.setSoundEffectsEnabled(prefs != null && prefs.getBoolean("click_sound", true));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.rightMargin = dp(5);
        b.setLayoutParams(lp);
        return b;
    }

    private void saveGame(JSONObject changed) {
        JSONArray all = safeItems(KEY_GAMES);
        String uri = changed.optString("uri");
        for (int i = 0; i < all.length(); i++) {
            JSONObject item = all.optJSONObject(i);
            if (item != null && uri.equals(item.optString("uri"))) {
                try { all.put(i, changed); } catch (JSONException e) {
                    toast("Não foi possível atualizar os metadados deste jogo.");
                }
                break;
            }
        }
        save(KEY_GAMES, all);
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

    private boolean containsString(JSONArray array, String value) {
        for (int i = 0; i < array.length(); i++) {
            if (value.equals(array.optString(i))) return true;
        }
        return false;
    }

    private interface ValueAction { void accept(String value); }

    private void ask(String title, String hint, String initial, ValueAction action) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(initial);
        input.setSingleLine(true);
        input.setTextColor(INK);
        input.setHintTextColor(MUTED);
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
        return new LinearLayout.LayoutParams(0, dp(44), 1);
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
        return button(label, false, false);
    }

    private Button button(String label, boolean accent) {
        return button(label, accent, false);
    }

    private Button primaryButton(String label) {
        return button(label, true, true);
    }

    private Button button(String label, boolean accent, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(accent ? BG : INK);
        b.setAllCaps(false);
        b.setTextSize(primary ? 13 : 12);
        b.setMinHeight(dp(42));
        b.setPadding(dp(10), 0, dp(10), 0);
        b.setBackground(pressable(accent ? ACCENT : BTN,
                accent ? ACCENT_PRESS : BTN_PRESS, dp(14), false, accent ? 0 : STROKE));
        b.setSoundEffectsEnabled(prefs != null && prefs.getBoolean("click_sound", true));
        return b;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
