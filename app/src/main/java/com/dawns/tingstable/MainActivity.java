package com.dawns.tingstable;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dawns.tingstable.data.PantryRepository;
import com.dawns.tingstable.data.RecipeCollectionApiClient;
import com.dawns.tingstable.data.RecipeCollectionRepository;
import com.dawns.tingstable.data.RecipeRepository;
import com.dawns.tingstable.data.RecipeUsageRepository;
import com.dawns.tingstable.data.SpecialReadingRepository;
import com.dawns.tingstable.data.SpecialRecipeCatalog;
import com.dawns.tingstable.model.Ingredient;
import com.dawns.tingstable.model.PantryItem;
import com.dawns.tingstable.model.Recipe;
import com.dawns.tingstable.model.RecipeBrowseState;
import com.dawns.tingstable.model.RecipeCollection;
import com.dawns.tingstable.model.BackNavigationState;
import com.dawns.tingstable.model.SpecialCollection;
import com.dawns.tingstable.model.SpecialReadingState;
import com.dawns.tingstable.model.SpecialRecipe;
import com.dawns.tingstable.model.ThemeMode;
import com.dawns.tingstable.util.AmbientBackdropView;
import com.dawns.tingstable.util.MotionSpec;
import com.dawns.tingstable.util.RecipeCategories;
import com.dawns.tingstable.util.RecipeCuisines;
import com.dawns.tingstable.util.RecipeCuisineGroups;
import com.dawns.tingstable.util.RecipeFilters;
import com.dawns.tingstable.util.RecipeHistorySorter;
import com.dawns.tingstable.util.RecipeMatcher;
import com.dawns.tingstable.util.RecipeStepTimers;
import com.dawns.tingstable.util.RemoteImageLoader;
import com.dawns.tingstable.util.ShoppingCategorizer;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@SuppressLint("GestureBackNavigation")
public class MainActivity extends Activity {
    private static final String UI_PREFS = "ui_preferences";
    private static final String THEME_KEY = "theme_mode";

    private int PAPER;
    private int SURFACE;
    private int INK;
    private int JADE;
    private int ACCENT_TEXT;
    private int JADE_LIGHT;
    private int CINNABAR;
    private int CINNABAR_LIGHT;
    private int GOLD;
    private int GOLD_LIGHT;
    private int MUTED;
    private int LINE;
    private int CONTROL_LINE;
    private int CONTROL_SOFT;
    private int CONTROL_INK;
    private int ON_ACCENT;
    private int HERO_START;
    private int HERO_END;
    private int HERO_INK;
    private int HERO_MUTED;
    private int HERO_CTA_BG;
    private int HERO_CTA_FG;
    private int CARD_STROKE;
    private float CARD_RADIUS_DP = 18f;
    private float HERO_RADIUS_DP = 22f;
    private float DOCK_RADIUS_DP = 20f;
    private ThemeMode themeMode = ThemeMode.LIGHT;
    private boolean darkTheme;

    private RecipeRepository repository;
    private PantryRepository pantryRepository;
    private RecipeCollectionRepository collectionRepository;
    private RecipeCollectionApiClient collectionApiClient;
    private RecipeUsageRepository recipeUsageRepository;
    private SpecialReadingRepository specialReadingRepository;
    private RemoteImageLoader remoteImageLoader;
    private List<SpecialRecipe> yunfengRecipes;
    private FrameLayout root;
    private AmbientBackdropView ambientBackdrop;
    private LinearLayout topBar;
    private FrameLayout bottomNavContainer;
    private LinearLayout bottomNav;
    private FrameLayout content;
    private FrameLayout snackbarHost;
    private TextView titleView;
    private TextView topKickerView;
    private ImageButton backButton;
    private ImageButton themeButton;
    private final Button[] navButtons = new Button[5];
    private Runnable backAction;
    private MotionSpec.MotionHandle pageMotion;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private Runnable snackbarDismissTask;

    private String currentPage = "HOME";
    private String currentRecipeId = "";
    private final RecipeBrowseState recipeState = new RecipeBrowseState();
    private TextView recipeSummary;
    private HorizontalScrollView recipeActiveFilterScroll;
    private LinearLayout recipeActiveFilterRow;
    private ImageButton recipeSearchAction;
    private ImageButton recipeFilterAction;
    private ImageButton recipeViewModeAction;
    private RecyclerView recipeList;
    private FrameLayout recipeResults;
    private View recipeEmpty;
    private RecipeListAdapter recipeListAdapter;
    private int recipeScrollPosition;
    private int recipeScrollOffset;
    private int tonightOffset;
    private boolean keepScreenOn;
    private final Map<String, Set<Integer>> stepDoneByRecipe = new LinkedHashMap<>();
    private final Map<String, Integer> stepTimerRemaining = new LinkedHashMap<>();
    private final Set<String> stepTimerRunning = new LinkedHashSet<>();
    private Runnable stepTimerTicker;
    private final Set<String> shoppingChecked = new LinkedHashSet<>();
    private List<String> lastRestockedSnapshot = new ArrayList<>();
    private RecyclerView specialListView;
    private SpecialRecipeAdapter specialAdapter;
    private String specialSearchQuery = "";
    private boolean specialSearchOpen;
    private boolean specialPulsePending;
    private boolean returningFromExternalSpecial;
    private String pantryFilter = "ALL";
    private String detailReturnPage = "RECIPES";
    private String currentSpecialId = "";
    private String currentCollectionId = "";
    private boolean collectionCreatePromptShown;
    private final BackNavigationState backNavigationState = new BackNavigationState();
    private long lastBackDispatchAt;
    private AlertDialog cloudProgressDialog;

    private int systemTopInset;
    private int systemBottomInset;
    private int systemLeftInset;
    private int systemRightInset;
    private int imeBottomInset;

    private EditText formName;
    private EditText formFlavor;
    private EditText formDifficulty;
    private EditText formMinutes;
    private EditText formServings;
    private EditText formMainIngredients;
    private EditText formStaples;
    private EditText formSteps;
    private EditText formTips;
    private String formCategory = RecipeCategories.STIR_FRY;
    private String formCuisine = RecipeCuisines.HOME_FUSION;
    private Recipe formExisting;
    private String formCollectionId = "";
    private String formInitialSignature = "";
    private boolean formSaved;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadTheme();
        repository = new RecipeRepository(this);
        pantryRepository = new PantryRepository(this);
        collectionRepository = new RecipeCollectionRepository(this);
        collectionApiClient = new RecipeCollectionApiClient(
                BuildConfig.RECIPE_CLOUD_OWNER,
                BuildConfig.RECIPE_CLOUD_REPOSITORY,
                BuildConfig.RECIPE_CLOUD_PROFILE_ID,
                BuildConfig.RECIPE_CLOUD_TOKEN
        );
        recipeUsageRepository = new RecipeUsageRepository(this);
        specialReadingRepository = new SpecialReadingRepository(this);
        remoteImageLoader = new RemoteImageLoader(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        configureSystemBars();
        buildShell();
        showHome();
        if (savedInstanceState != null) restorePage(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, this::dispatchBack);
        }
    }

    private void configureSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(!darkTheme);
            controller.setAppearanceLightNavigationBars(!darkTheme);
        }
    }

    private void loadTheme() {
        SharedPreferences preferences = getSharedPreferences(UI_PREFS, MODE_PRIVATE);
        themeMode = ThemeMode.fromId(preferences.getString(THEME_KEY, ThemeMode.LIGHT.id()));
        darkTheme = themeMode.isDark();
        switch (themeMode) {
            case NIGHT:
                PAPER = Color.rgb(17, 21, 19);
                SURFACE = Color.rgb(27, 33, 30);
                INK = Color.rgb(238, 242, 237);
                JADE = Color.rgb(148, 191, 169);
                ACCENT_TEXT = Color.rgb(209, 226, 215);
                JADE_LIGHT = Color.rgb(38, 55, 46);
                CINNABAR = Color.rgb(223, 149, 132);
                CINNABAR_LIGHT = Color.rgb(59, 40, 37);
                GOLD = Color.rgb(216, 188, 129);
                GOLD_LIGHT = Color.rgb(54, 47, 33);
                MUTED = Color.rgb(154, 168, 158);
                LINE = Color.rgb(44, 54, 48);
                CONTROL_LINE = Color.rgb(58, 72, 63);
                CONTROL_SOFT = Color.rgb(35, 43, 39);
                CONTROL_INK = Color.rgb(209, 226, 215);
                ON_ACCENT = Color.rgb(18, 27, 22);
                HERO_START = Color.rgb(39, 58, 49);
                HERO_END = Color.rgb(27, 42, 35);
                HERO_INK = Color.rgb(242, 246, 242);
                HERO_MUTED = Color.argb(196, 242, 246, 242);
                HERO_CTA_BG = Color.rgb(238, 242, 237);
                HERO_CTA_FG = Color.rgb(24, 38, 31);
                CARD_STROKE = Color.argb(24, 238, 242, 237);
                CARD_RADIUS_DP = 18f;
                HERO_RADIUS_DP = 22f;
                DOCK_RADIUS_DP = 20f;
                break;
            case PLUM:
                PAPER = Color.rgb(238, 245, 240);
                SURFACE = Color.rgb(255, 254, 250);
                INK = Color.rgb(30, 49, 40);
                JADE = Color.rgb(63, 125, 99);
                ACCENT_TEXT = Color.rgb(46, 102, 79);
                JADE_LIGHT = Color.rgb(217, 239, 227);
                CINNABAR = Color.rgb(201, 98, 88);
                CINNABAR_LIGHT = Color.rgb(253, 231, 228);
                GOLD = Color.rgb(176, 130, 44);
                GOLD_LIGHT = Color.rgb(251, 241, 214);
                MUTED = Color.rgb(94, 120, 106);
                LINE = Color.rgb(214, 230, 220);
                CONTROL_LINE = Color.rgb(196, 218, 204);
                CONTROL_SOFT = Color.rgb(226, 239, 230);
                CONTROL_INK = Color.rgb(46, 102, 79);
                ON_ACCENT = Color.rgb(255, 255, 255);
                HERO_START = Color.rgb(61, 122, 98);
                HERO_END = Color.rgb(122, 168, 143);
                HERO_INK = Color.rgb(255, 255, 255);
                HERO_MUTED = Color.argb(218, 255, 255, 255);
                HERO_CTA_BG = Color.rgb(255, 253, 248);
                HERO_CTA_FG = Color.rgb(43, 98, 75);
                CARD_STROKE = Color.argb(28, 65, 112, 88);
                CARD_RADIUS_DP = 22f;
                HERO_RADIUS_DP = 26f;
                DOCK_RADIUS_DP = 26f;
                break;
            case PEACH:
                PAPER = Color.rgb(253, 243, 236);
                SURFACE = Color.rgb(255, 252, 249);
                INK = Color.rgb(52, 35, 29);
                JADE = Color.rgb(201, 95, 77);
                ACCENT_TEXT = Color.rgb(176, 76, 62);
                JADE_LIGHT = Color.rgb(252, 229, 223);
                CINNABAR = Color.rgb(189, 80, 68);
                CINNABAR_LIGHT = Color.rgb(252, 226, 221);
                GOLD = Color.rgb(178, 118, 38);
                GOLD_LIGHT = Color.rgb(253, 240, 213);
                MUTED = Color.rgb(134, 105, 94);
                LINE = Color.rgb(240, 220, 208);
                CONTROL_LINE = Color.rgb(232, 204, 190);
                CONTROL_SOFT = Color.rgb(248, 232, 222);
                CONTROL_INK = Color.rgb(176, 76, 62);
                ON_ACCENT = Color.rgb(255, 253, 251);
                HERO_START = Color.rgb(217, 119, 98);
                HERO_END = Color.rgb(227, 153, 111);
                HERO_INK = Color.rgb(255, 251, 247);
                HERO_MUTED = Color.argb(222, 255, 251, 247);
                HERO_CTA_BG = Color.rgb(255, 253, 249);
                HERO_CTA_FG = Color.rgb(184, 79, 69);
                CARD_STROKE = Color.argb(28, 188, 106, 82);
                CARD_RADIUS_DP = 24f;
                HERO_RADIUS_DP = 28f;
                DOCK_RADIUS_DP = 28f;
                break;
            case SEA:
                PAPER = Color.rgb(238, 244, 248);
                SURFACE = Color.rgb(255, 255, 255);
                INK = Color.rgb(26, 43, 56);
                JADE = Color.rgb(53, 100, 134);
                ACCENT_TEXT = Color.rgb(42, 82, 112);
                JADE_LIGHT = Color.rgb(221, 235, 244);
                CINNABAR = Color.rgb(201, 96, 74);
                CINNABAR_LIGHT = Color.rgb(251, 230, 224);
                GOLD = Color.rgb(176, 128, 40);
                GOLD_LIGHT = Color.rgb(250, 240, 212);
                MUTED = Color.rgb(94, 118, 136);
                LINE = Color.rgb(214, 227, 236);
                CONTROL_LINE = Color.rgb(196, 214, 228);
                CONTROL_SOFT = Color.rgb(226, 236, 243);
                CONTROL_INK = Color.rgb(42, 82, 112);
                ON_ACCENT = Color.rgb(255, 255, 255);
                HERO_START = Color.rgb(61, 112, 148);
                HERO_END = Color.rgb(43, 82, 112);
                HERO_INK = Color.rgb(255, 255, 255);
                HERO_MUTED = Color.argb(218, 255, 255, 255);
                HERO_CTA_BG = Color.rgb(255, 255, 255);
                HERO_CTA_FG = Color.rgb(39, 80, 110);
                CARD_STROKE = Color.argb(28, 44, 88, 120);
                CARD_RADIUS_DP = 14f;
                HERO_RADIUS_DP = 18f;
                DOCK_RADIUS_DP = 18f;
                break;
            case STAR:
                PAPER = Color.rgb(18, 21, 32);
                SURFACE = Color.rgb(28, 33, 48);
                INK = Color.rgb(243, 239, 231);
                JADE = Color.rgb(229, 181, 103);
                ACCENT_TEXT = Color.rgb(236, 198, 130);
                JADE_LIGHT = Color.rgb(54, 48, 42);
                CINNABAR = Color.rgb(227, 139, 130);
                CINNABAR_LIGHT = Color.rgb(60, 42, 46);
                GOLD = Color.rgb(232, 189, 112);
                GOLD_LIGHT = Color.rgb(56, 48, 38);
                MUTED = Color.rgb(156, 162, 182);
                LINE = Color.rgb(48, 54, 72);
                CONTROL_LINE = Color.rgb(72, 76, 94);
                CONTROL_SOFT = Color.rgb(37, 44, 64);
                CONTROL_INK = Color.rgb(236, 198, 130);
                ON_ACCENT = Color.rgb(27, 22, 14);
                HERO_START = Color.rgb(43, 47, 69);
                HERO_END = Color.rgb(58, 46, 43);
                HERO_INK = Color.rgb(253, 247, 236);
                HERO_MUTED = Color.argb(200, 253, 247, 236);
                HERO_CTA_BG = Color.rgb(229, 181, 103);
                HERO_CTA_FG = Color.rgb(28, 22, 12);
                CARD_STROKE = Color.argb(42, 234, 190, 118);
                CARD_RADIUS_DP = 20f;
                HERO_RADIUS_DP = 24f;
                DOCK_RADIUS_DP = 24f;
                break;
            case LIGHT:
            default:
                PAPER = Color.rgb(246, 243, 236);
                SURFACE = Color.rgb(255, 253, 249);
                INK = Color.rgb(31, 41, 36);
                JADE = Color.rgb(71, 104, 89);
                ACCENT_TEXT = Color.rgb(58, 86, 73);
                JADE_LIGHT = Color.rgb(229, 239, 233);
                CINNABAR = Color.rgb(192, 110, 92);
                CINNABAR_LIGHT = Color.rgb(247, 232, 228);
                GOLD = Color.rgb(172, 140, 78);
                GOLD_LIGHT = Color.rgb(244, 236, 217);
                MUTED = Color.rgb(112, 125, 116);
                LINE = Color.rgb(224, 220, 210);
                CONTROL_LINE = Color.rgb(208, 214, 206);
                CONTROL_SOFT = Color.rgb(239, 236, 227);
                CONTROL_INK = Color.rgb(58, 86, 73);
                ON_ACCENT = Color.rgb(255, 253, 249);
                HERO_START = Color.rgb(75, 109, 93);
                HERO_END = Color.rgb(55, 83, 70);
                HERO_INK = Color.rgb(250, 248, 243);
                HERO_MUTED = Color.argb(206, 250, 248, 243);
                HERO_CTA_BG = Color.rgb(255, 253, 249);
                HERO_CTA_FG = Color.rgb(46, 74, 62);
                CARD_STROKE = Color.argb(22, 45, 62, 52);
                CARD_RADIUS_DP = 18f;
                HERO_RADIUS_DP = 22f;
                DOCK_RADIUS_DP = 20f;
                break;
        }
    }

    private void selectTheme(ThemeMode nextMode) {
        if (nextMode == null || nextMode == themeMode) return;
        themeMode = nextMode;
        getSharedPreferences(UI_PREFS, MODE_PRIVATE)
                .edit()
                .putString(THEME_KEY, themeMode.id())
                .apply();
        recreate();
    }

    private void showThemeSheet() {
        LinearLayout body = vertical();
        body.addView(text("保留 2 套基础简约皮肤；其余 4 套拥有专属色彩、首页布局与淡雅微动效。",
                12, MUTED, false), spaced(12));
        ThemeMode[] modes = ThemeMode.values();
        for (int i = 0; i < modes.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(themeOptionCard(modes[i]), weighted());
            addGap(row, 10);
            if (i + 1 < modes.length) {
                row.addView(themeOptionCard(modes[i + 1]), weighted());
            } else {
                addFlexSpacer(row);
            }
            body.addView(row, spaced(10));
        }
        Dialog dialog = showBottomSheet("选择皮肤与布局", scroll(body), true,
                "恢复默认", () -> selectTheme(ThemeMode.LIGHT),
                "完成", () -> {});
        dialog.setCanceledOnTouchOutside(true);
    }

    private View themeOptionCard(ThemeMode mode) {
        boolean selected = mode == themeMode;
        LinearLayout card = vertical();
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(ripple(selected ? JADE_LIGHT : SURFACE, 16,
                selected ? JADE : CARD_STROKE));
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(text(mode.displayName(), 15, INK, true), weighted());
        TextView badge = text(mode.isMinimalist() ? "简约" : "特色", 10,
                selected ? JADE : MUTED, true);
        badge.setPadding(dp(7), dp(2), dp(7), dp(2));
        badge.setBackground(roundRect(selected ? SURFACE : CONTROL_SOFT, 8, Color.TRANSPARENT));
        head.addView(badge);
        card.addView(head);
        TextView sub = text(mode.subtitle(), 11, MUTED, false);
        sub.setPadding(0, dp(4), 0, dp(8));
        card.addView(sub);
        LinearLayout dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        for (int color : previewDotsFor(mode)) {
            View dot = new View(this);
            dot.setBackground(roundRect(color, 8, CARD_STROKE));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(14), dp(14));
            lp.rightMargin = dp(5);
            dots.addView(dot, lp);
        }
        card.addView(dots);
        card.setContentDescription(mode.displayName() + "，" + mode.subtitle() + (selected ? "，当前使用" : ""));
        card.setOnClickListener(v -> selectTheme(mode));
        MotionSpec.attachPress(card);
        return card;
    }

    private int[] previewDotsFor(ThemeMode mode) {
        switch (mode) {
            case NIGHT: return new int[] { Color.rgb(17, 21, 19), Color.rgb(148, 191, 169), Color.rgb(223, 149, 132) };
            case PLUM: return new int[] { Color.rgb(238, 245, 240), Color.rgb(63, 125, 99), Color.rgb(214, 114, 104) };
            case PEACH: return new int[] { Color.rgb(253, 243, 236), Color.rgb(217, 119, 98), Color.rgb(227, 153, 111) };
            case SEA: return new int[] { Color.rgb(238, 244, 248), Color.rgb(56, 104, 138), Color.rgb(212, 108, 85) };
            case STAR: return new int[] { Color.rgb(18, 21, 32), Color.rgb(229, 181, 103), Color.rgb(227, 139, 130) };
            default: return new int[] { Color.rgb(246, 243, 236), Color.rgb(71, 104, 89), Color.rgb(192, 110, 92) };
        }
    }

    private void updateThemeButton() {
        if (themeButton == null) return;
        String desc = "选择皮肤，当前：" + themeMode.displayName();
        themeButton.setContentDescription(desc);
        themeButton.setTooltipText(desc);
        themeButton.setImageTintList(ColorStateList.valueOf(CONTROL_INK));
        themeButton.setBackground(ripple(CONTROL_SOFT, 14, Color.TRANSPARENT));
    }

    private void buildShell() {
        root = new FrameLayout(this);
        root.setBackgroundColor(PAPER);
        root.setFitsSystemWindows(false);

        ambientBackdrop = new AmbientBackdropView(this);
        ambientBackdrop.setThemeMode(themeMode);
        root.addView(ambientBackdrop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(Color.TRANSPARENT);

        topBar = new LinearLayout(this);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.TRANSPARENT);
        topBar.setMinimumHeight(dp(64));

        backButton = iconButton(R.drawable.ic_action_chevron_right, "返回", false);
        backButton.setRotation(180f);
        backButton.setImageTintList(ColorStateList.valueOf(CONTROL_INK));
        backButton.setVisibility(View.GONE);
        topBar.addView(backButton, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout titleWrap = vertical();
        titleWrap.setPadding(dp(4), 0, dp(6), 0);
        topKickerView = text("漂亮嘞女明星～", 10, CINNABAR, true);
        topKickerView.setPadding(dp(7), dp(2), dp(7), dp(2));
        topKickerView.setBackground(roundRect(CINNABAR_LIGHT, 99, Color.TRANSPARENT));
        LinearLayout.LayoutParams kickerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        kickerParams.bottomMargin = dp(2);
        titleWrap.addView(topKickerView, kickerParams);

        titleView = editorialText(getString(R.string.app_name), 21, INK, true);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        titleView.setMaxLines(2);
        ViewCompat.setAccessibilityHeading(titleView, true);
        titleWrap.addView(titleView);
        topBar.addView(titleWrap, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        themeButton = iconButton(R.drawable.ic_action_theme, "选择皮肤", false);
        themeButton.setOnClickListener(v -> showThemeSheet());
        topBar.addView(themeButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        updateThemeButton();
        shell.addView(topBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content = new FrameLayout(this);
        content.setBackgroundColor(Color.TRANSPARENT);
        shell.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        bottomNavContainer = new FrameLayout(this);
        bottomNavContainer.setClipToPadding(false);
        bottomNavContainer.setClipChildren(false);
        bottomNav = new LinearLayout(this);
        bottomNav.setGravity(Gravity.CENTER);
        bottomNav.setPadding(dp(4), dp(4), dp(4), dp(4));
        bottomNav.setBackground(roundRect(SURFACE, DOCK_RADIUS_DP, CARD_STROKE));
        bottomNav.setElevation(dp(10));
        addNav(0, "首页", R.drawable.ic_nav_home, this::showHome);
        addNav(1, "菜谱", R.drawable.ic_nav_recipes, () -> showRecipes(RecipeBrowseState.SCOPE_ALL));
        addNav(2, "菜篮", R.drawable.ic_nav_ingredients, this::showPantry);
        addNav(3, "特典", R.drawable.ic_nav_special, this::showSpecials);
        addNav(4, "清单", R.drawable.ic_nav_shopping, this::showShoppingList);
        FrameLayout.LayoutParams dockParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL);
        bottomNavContainer.addView(bottomNav, dockParams);
        shell.addView(bottomNavContainer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(shell, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        snackbarHost = new FrameLayout(this);
        snackbarHost.setVisibility(View.GONE);
        FrameLayout.LayoutParams snackParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        root.addView(snackbarHost, snackParams);

        setContentView(root);

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets system = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            systemTopInset = system.top;
            systemBottomInset = system.bottom;
            systemLeftInset = system.left;
            systemRightInset = system.right;
            imeBottomInset = ime.bottom;
            applySafeInsets();
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void addNav(int index, String label, int iconRes, Runnable action) {
        Button button = textButton(label, false);
        button.setTextSize(11);
        button.setMinHeight(dp(54));
        button.setCompoundDrawablesWithIntrinsicBounds(0, iconRes, 0, 0);
        button.setCompoundDrawablePadding(dp(1));
        button.setContentDescription(label);
        button.setOnClickListener(view -> action.run());
        navButtons[index] = button;
        bottomNav.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
    }

    private void applySafeInsets() {
        if (topBar == null) return;
        topBar.setPadding(dp(10) + systemLeftInset, dp(6) + systemTopInset, dp(14) + systemRightInset, dp(6));
        int sideDock = dp(12);
        bottomNavContainer.setPadding(sideDock + systemLeftInset, dp(4), sideDock + systemRightInset, dp(10) + systemBottomInset);
        int bottom = bottomNavContainer.getVisibility() == View.VISIBLE ? 0 : Math.max(systemBottomInset, imeBottomInset);
        content.setPadding(systemLeftInset, 0, systemRightInset, bottom);
        if (snackbarHost != null) {
            int snackBottom = bottomNavContainer.getVisibility() == View.VISIBLE
                    ? dp(84) + systemBottomInset : dp(16) + Math.max(systemBottomInset, imeBottomInset);
            snackbarHost.setPadding(dp(14) + systemLeftInset, 0, dp(14) + systemRightInset, snackBottom);
        }
    }

    private void setPage(String page, String title, Runnable onBack, View view, boolean showNavigation) {
        if ("SPECIAL_DETAIL".equals(currentPage) && !"SPECIAL_DETAIL".equals(page)) {
            saveCurrentSpecialScroll(false);
        }
        if (!"DETAIL".equals(page)) {
            setKeepScreenOnEnabled(false);
            stopStepTimers();
        }
        if (pageMotion != null && pageMotion.isRunning()) pageMotion.cancel();
        View outgoing = content.getChildCount() == 0 ? null : content.getChildAt(content.getChildCount() - 1);
        String previousPage = currentPage;
        currentPage = page;
        backNavigationState.reset();
        titleView.setText(title);
        if (topKickerView != null) {
            topKickerView.setVisibility("HOME".equals(page) ? View.VISIBLE : View.GONE);
        }
        backAction = onBack;
        backButton.setVisibility(onBack == null ? View.GONE : View.VISIBLE);
        backButton.setOnClickListener(v -> { if (backAction != null) backAction.run(); });
        bottomNavContainer.setVisibility(showNavigation ? View.VISIBLE : View.GONE);
        setNavSelection(showNavigation ? navIndex(page) : -1);
        int screenWidthDp = getResources().getConfiguration().screenWidthDp;
        int width = screenWidthDp >= 600 ? dp(Math.min(820, Math.max(360, screenWidthDp - 40))) : ViewGroup.LayoutParams.MATCH_PARENT;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER_HORIZONTAL);
        content.addView(view, params);
        if (outgoing == null || outgoing == view) {
            MotionSpec.enter(view, dp(8));
        } else {
            Runnable removeOutgoing = () -> {
                if (outgoing.getParent() == content) content.removeView(outgoing);
            };
            int previousIndex = navIndex(previousPage);
            int nextIndex = navIndex(page);
            if (previousIndex >= 0 && nextIndex >= 0) {
                pageMotion = MotionSpec.siblingTransition(outgoing, view,
                        nextIndex >= previousIndex, dp(14), removeOutgoing);
            } else if (isBackTransition(previousPage, page)) {
                pageMotion = MotionSpec.backTransition(outgoing, view, dp(20), removeOutgoing);
            } else {
                pageMotion = MotionSpec.forwardTransition(outgoing, view, dp(20), removeOutgoing);
            }
        }
        applySafeInsets();
    }

    private boolean isBackTransition(String from, String to) {
        if ("DETAIL".equals(from)) return !"FORM".equals(to);
        if ("FORM".equals(from)) return true;
        if ("PANTRY_MATCHES".equals(from)) return "PANTRY".equals(to);
        return "SPECIAL_DETAIL".equals(from) && "SPECIALS".equals(to);
    }

    private void setNavSelection(int selected) {
        for (int i = 0; i < navButtons.length; i++) {
            Button button = navButtons[i];
            if (button == null) continue;
            boolean active = i == selected;
            boolean changedToActive = active && !button.isSelected();
            button.setTextColor(active ? JADE : MUTED);
            button.setCompoundDrawableTintList(ColorStateList.valueOf(active ? JADE : MUTED));
            button.setBackground(ripple(active ? JADE_LIGHT : Color.TRANSPARENT,
                    Math.max(12f, DOCK_RADIUS_DP - 5f), Color.TRANSPARENT));
            button.setSelected(active);
            ViewCompat.setStateDescription(button, active ? "当前页面" : "未选择");
            if (changedToActive) MotionSpec.selectionFeedback(button);
        }
    }

    private int navIndex(String page) {
        if ("HOME".equals(page)) return 0;
        if ("RECIPES".equals(page)) return 1;
        if ("PANTRY".equals(page)) return 2;
        if ("SPECIALS".equals(page)) return 3;
        if ("SHOPPING".equals(page)) return 4;
        return -1;
    }

    private void showHome() {
        currentCollectionId = "";
        LinearLayout body = pageBody();
        List<PantryItem> pantry = pantryRepository.getItems();
        int available = 0;
        int low = 0;
        for (PantryItem item : pantry) {
            if (item.available()) available++;
            if (PantryItem.STATUS_LOW.equals(item.status)) low++;
        }
        List<Recipe> all = repository.getAllRecipes();
        List<RecipeMatcher.Match> matches = RecipeMatcher.match(all, pantryRepository.getAvailableIngredientNames());
        List<Recipe> canCookRecipes = new ArrayList<>();
        for (RecipeMatcher.Match match : matches) if (match.canCook()) canCookRecipes.add(match.recipe);
        int canCook = canCookRecipes.size();
        List<Recipe> heroPool = !canCookRecipes.isEmpty() ? canCookRecipes
                : (!matches.isEmpty() ? extractRecipes(matches) : all);
        Recipe heroRecipe = heroPool.isEmpty() ? null : heroPool.get(Math.floorMod(tonightOffset, heroPool.size()));
        String heroTag = !canCookRecipes.isEmpty() ? "今晚可直接开做"
                : (!matches.isEmpty() ? "接近可做推荐" : "今日厨房灵感");

        SpecialReadingState fengAnchor = specialReadingRepository.get("feng");
        String style = themeMode.layoutStyle();

        body.addView(buildHomeHero(heroRecipe, heroPool, heroTag, canCook > 0, style), spaced(13));

        if ("watercolor".equals(style)) {
            LinearLayout tiles = new LinearLayout(this);
            tiles.setOrientation(LinearLayout.HORIZONTAL);
            tiles.addView(pastelStatTile("菜篮可用", available + " 种", "去整理 ›",
                    Color.rgb(227, 242, 234), Color.rgb(30, 74, 56),
                    () -> { pantryFilter = "ALL"; showPantry(); }), weighted());
            addGap(tiles, 8);
            tiles.addView(pastelStatTile("今晚可做", canCook + " 道", "看匹配 ›",
                    Color.rgb(251, 241, 217), Color.rgb(120, 84, 19),
                    this::showPantryMatches), weighted());
            addGap(tiles, 8);
            tiles.addView(pastelStatTile("余量不多", low + " 种", "去补货 ›",
                    Color.rgb(253, 234, 231), Color.rgb(153, 58, 50),
                    () -> { pantryFilter = "LOW"; showPantry(); }), weighted());
            body.addView(tiles, spaced(13));
            body.addView(homeResumeSpecialCard(fengAnchor), spaced(11));
            body.addView(homeCollectionsSyncCard(), spaced(10));
        } else if ("bento".equals(style)) {
            LinearLayout bento = new LinearLayout(this);
            bento.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout leftCard = vertical();
            leftCard.setPadding(dp(15), dp(15), dp(15), dp(14));
            leftCard.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
            leftCard.setElevation(dp(2));
            TextView tag = text("食材匹配", 10, Color.rgb(62, 118, 86), true);
            tag.setPadding(dp(8), dp(3), dp(8), dp(3));
            tag.setBackground(roundRect(Color.rgb(226, 240, 231), 99, Color.TRANSPARENT));
            leftCard.addView(tag, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView bigNum = text(canCook + " 道可做", 23, INK, true);
            bigNum.setPadding(0, dp(12), 0, dp(8));
            leftCard.addView(bigNum);
            leftCard.addView(text("菜篮有 " + available + " 种可用\n点击立即搭配 ›", 12, MUTED, false));
            leftCard.setOnClickListener(v -> showPantryMatches());
            MotionSpec.attachPress(leftCard);
            bento.addView(leftCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.12f));

            addGap(bento, 9);

            LinearLayout rightCol = vertical();
            LinearLayout lowBox = vertical();
            lowBox.setPadding(dp(12), dp(11), dp(12), dp(11));
            lowBox.setBackground(ripple(CINNABAR_LIGHT, CARD_RADIUS_DP, CARD_STROKE));
            lowBox.addView(text("余量提醒", 11, CINNABAR, true));
            lowBox.addView(text(low + " 种不多 ›", 17, CINNABAR, true));
            lowBox.setOnClickListener(v -> { pantryFilter = "LOW"; showPantry(); });
            MotionSpec.attachPress(lowBox);
            rightCol.addView(lowBox, spaced(9));

            LinearLayout resumeMini = vertical();
            resumeMini.setPadding(dp(12), dp(11), dp(12), dp(11));
            resumeMini.setBackground(ripple(GOLD_LIGHT, CARD_RADIUS_DP, CARD_STROKE));
            resumeMini.addView(text(fengAnchor.hasAnchor()
                    ? String.format(java.util.Locale.ROOT, "云峰 #%03d", fengAnchor.lastRecipeIndex + 1)
                    : "云峰特典", 11, GOLD, true));
            TextView miniTitle = editorialText(fengAnchor.hasAnchor() ? fengAnchor.lastRecipeTitle : "150 道收藏",
                    14, INK, true);
            miniTitle.setMaxLines(1);
            miniTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            resumeMini.addView(miniTitle);
            resumeMini.setOnClickListener(v -> openYunfengFromHome());
            MotionSpec.attachPress(resumeMini);
            rightCol.addView(resumeMini);

            bento.addView(rightCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(bento, spaced(12));
            body.addView(homeCollectionsSyncCard(), spaced(10));
        } else if ("magazine".equals(style)) {
            body.addView(text("今日灵感书架 · 左右滑动", 12, JADE, true), spaced(8));
            LinearLayout rail = new LinearLayout(this);
            rail.setOrientation(LinearLayout.HORIZONTAL);
            rail.addView(magazineRailCard("可做推荐", canCook + " 道立即可做", "菜篮 " + available + " 种可用 ›",
                    JADE, this::showPantryMatches));
            addGap(rail, 9);
            rail.addView(magazineRailCard(
                    fengAnchor.hasAnchor()
                            ? String.format(java.util.Locale.ROOT, "云峰续看 #%03d", fengAnchor.lastRecipeIndex + 1)
                            : "云峰特典",
                    fengAnchor.hasAnchor() ? fengAnchor.lastRecipeTitle : "150 道下厨房收藏",
                    "回到上次浏览位置 ›", CINNABAR, this::openYunfengFromHome));
            addGap(rail, 9);
            rail.addView(magazineRailCard("临缺提醒", low + " 种余量不多", "打开菜篮及时补货 ›",
                    GOLD, () -> { pantryFilter = "LOW"; showPantry(); }));
            body.addView(horizontalScroll(rail), spaced(13));
            body.addView(homeStatStrip(available, canCook, low), spaced(12));
            body.addView(homeCollectionsSyncCard(), spaced(10));
        } else if ("starlight".equals(style)) {
            LinearLayout pair = new LinearLayout(this);
            pair.setOrientation(LinearLayout.HORIZONTAL);
            pair.addView(starMetricCard("现有食材可做", canCook + " 道", available + " 种可用食材 ›",
                    JADE, this::showPantryMatches), weighted());
            addGap(pair, 10);
            pair.addView(starMetricCard("余量不多提醒", low + " 种", "轻点查看待补 ›",
                    CINNABAR, () -> { pantryFilter = "LOW"; showPantry(); }), weighted());
            body.addView(pair, spaced(12));
            body.addView(homeResumeSpecialCard(fengAnchor), spaced(11));
            body.addView(homeCollectionsSyncCard(), spaced(10));
        } else {
            body.addView(homeStatStrip(available, canCook, low), spaced(13));
            body.addView(homeResumeSpecialCard(fengAnchor), spaced(11));
            body.addView(homeCollectionsSyncCard(), spaced(11));

            LinearLayout pair = new LinearLayout(this);
            pair.setOrientation(LinearLayout.HORIZONTAL);
            pair.addView(compactMiniCard("★", GOLD, GOLD_LIGHT, "我的收藏",
                    repository.getFavorites().size() + " 道常做",
                    () -> showRecipes(RecipeBrowseState.SCOPE_FAVORITES)), weighted());
            addGap(pair, 10);
            pair.addView(compactMiniCard("色", JADE, JADE_LIGHT, "皮肤主题",
                    themeMode.displayName(), this::showThemeSheet), weighted());
            body.addView(pair, spaced(10));
        }

        setPage("HOME", getString(R.string.app_name), null, scroll(body), true);
        if (themeMode.supportsAmbientFx()) MotionSpec.staggeredEnter(body, dp(10));
    }

    private List<Recipe> extractRecipes(List<RecipeMatcher.Match> matches) {
        List<Recipe> result = new ArrayList<>();
        for (RecipeMatcher.Match match : matches) result.add(match.recipe);
        return result;
    }

    private View buildHomeHero(Recipe heroRecipe, List<Recipe> pool, String heroTag,
                               boolean hasCanCook, String style) {
        boolean centered = "bento".equals(style);
        LinearLayout hero = vertical();
        hero.setPadding(dp(18), dp(17), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { HERO_START, HERO_END });
        bg.setCornerRadius(dp(HERO_RADIUS_DP));
        if (themeMode == ThemeMode.STAR) bg.setStroke(dp(1), CARD_STROKE);
        hero.setBackground(bg);
        hero.setElevation(dp(6));
        if (centered) hero.setGravity(Gravity.CENTER_HORIZONTAL);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(centered ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
        TextView badge = text(centered ? "✦ " + heroTag + " ✦" : heroTag, 11, HERO_INK, true);
        badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        badge.setBackground(roundRect(Color.argb(42, 255, 255, 255), 99, Color.TRANSPARENT));
        top.addView(badge);
        if (!centered) {
            addFlexSpacer(top);
            String meta = heroRecipe == null ? "本地优先"
                    : heroRecipe.minutes + " 分钟 · " + (hasCanCook ? "食材齐" : RecipeCuisines.normalize(heroRecipe.cuisine));
            top.addView(text(meta, 11, HERO_MUTED, false));
        }
        hero.addView(top, spaced(10));

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(centered ? Gravity.CENTER : Gravity.TOP);
        LinearLayout copy = vertical();
        if (centered) copy.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView dishName = editorialText(heroRecipe == null ? "今天也慢慢做饭" : heroRecipe.name,
                25, HERO_INK, true);
        if (centered) dishName.setGravity(Gravity.CENTER);
        copy.addView(dishName);
        String sub = heroRecipe == null
                ? "菜篮还是空的，先添几样喜欢的食材"
                : RecipeCuisines.normalize(heroRecipe.cuisine) + " · " + heroRecipe.flavor
                        + " · " + heroRecipe.servings + " 人份";
        TextView dishSub = text(sub, 12, HERO_MUTED, false);
        dishSub.setPadding(0, dp(4), 0, 0);
        if (centered) dishSub.setGravity(Gravity.CENTER);
        copy.addView(dishSub);
        titleRow.addView(copy, weighted());

        if ("watercolor".equals(style)) {
            TextView vtag = editorialText("春\n膳", 11, HERO_INK, true);
            vtag.setGravity(Gravity.CENTER);
            vtag.setPadding(dp(7), dp(6), dp(7), dp(6));
            vtag.setBackground(roundRect(Color.argb(46, 255, 255, 255), 10, Color.argb(66, 255, 255, 255)));
            titleRow.addView(vtag);
        }
        hero.addView(titleRow, spaced(14));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button primary = textButton(heroRecipe == null ? "去整理菜篮 →"
                : ("starlight".equals(style) ? "点亮灶火 →" : "开始做这道 →"), true);
        primary.setTextColor(HERO_CTA_FG);
        primary.setBackground(ripple(HERO_CTA_BG, centered ? 99 : 13, Color.TRANSPARENT));
        primary.setOnClickListener(v -> {
            if (heroRecipe == null) showPantry();
            else openRecipeDetail(heroRecipe, "HOME");
        });
        actions.addView(primary, weighted());

        if (pool.size() > 1) {
            addGap(actions, 8);
            Button shuffle = textButton("↻ 换一道", true);
            shuffle.setTextColor(HERO_INK);
            shuffle.setPadding(dp(14), dp(8), dp(14), dp(8));
            shuffle.setBackground(ripple(Color.argb(38, 255, 255, 255), centered ? 99 : 13,
                    Color.argb(62, 255, 255, 255)));
            shuffle.setOnClickListener(v -> MotionSpec.dishSwap(copy, dp(8), () -> {
                tonightOffset++;
                Recipe next = pool.get(Math.floorMod(tonightOffset, pool.size()));
                dishName.setText(next.name);
                dishSub.setText(RecipeCuisines.normalize(next.cuisine) + " · " + next.flavor
                        + " · " + next.servings + " 人份");
                primary.setOnClickListener(ignored -> openRecipeDetail(next, "HOME"));
            }));
            actions.addView(shuffle);
        }
        hero.addView(actions);
        return hero;
    }

    private View homeStatStrip(int available, int canCook, int low) {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding(dp(4), dp(10), dp(4), dp(10));
        strip.setBackground(roundRect(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        strip.setElevation(dp(2));
        strip.addView(statStripCell(available + " 种", "菜篮可用 ›", INK,
                () -> { pantryFilter = "ALL"; showPantry(); }), weighted());
        strip.addView(verticalDivider());
        strip.addView(statStripCell(canCook + " 道", "今晚可做 ›", JADE,
                this::showPantryMatches), weighted());
        strip.addView(verticalDivider());
        strip.addView(statStripCell(low + " 种", "余量提醒 ›", CINNABAR,
                () -> { pantryFilter = "LOW"; showPantry(); }), weighted());
        return strip;
    }

    private View statStripCell(String value, String label, int color, Runnable action) {
        LinearLayout cell = vertical();
        cell.setGravity(Gravity.CENTER);
        cell.setMinimumHeight(dp(56));
        cell.setPadding(dp(4), dp(4), dp(4), dp(4));
        cell.setBackground(ripple(Color.TRANSPARENT, 12, Color.TRANSPARENT));
        cell.addView(text(value, 18, color, true));
        TextView note = text(label, 11, color == INK ? MUTED : color, color != INK);
        note.setPadding(0, dp(3), 0, 0);
        cell.addView(note);
        cell.setContentDescription(label + "，" + value);
        cell.setOnClickListener(v -> action.run());
        return cell;
    }

    private View verticalDivider() {
        View v = new View(this);
        v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(34));
        lp.gravity = Gravity.CENTER_VERTICAL;
        v.setLayoutParams(lp);
        return v;
    }

    private View pastelStatTile(String title, String value, String note, int fill, int fg, Runnable action) {
        LinearLayout tile = vertical();
        tile.setPadding(dp(11), dp(11), dp(9), dp(11));
        tile.setBackground(ripple(fill, 18, Color.argb(26, Color.red(fg), Color.green(fg), Color.blue(fg))));
        tile.addView(text(title, 11, fg, true));
        TextView val = text(value, 19, fg, true);
        val.setPadding(0, dp(4), 0, dp(3));
        tile.addView(val);
        tile.addView(text(note, 10, fg, false));
        tile.setOnClickListener(v -> action.run());
        MotionSpec.attachPress(tile);
        return tile;
    }

    private View magazineRailCard(String eyebrow, String title, String note, int accent, Runnable action) {
        LinearLayout card = vertical();
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.setElevation(dp(2));
        View bar = new View(this);
        bar.setBackground(roundRect(accent, 4, Color.TRANSPARENT));
        card.addView(bar, new LinearLayout.LayoutParams(dp(26), dp(3)));
        TextView eb = text(eyebrow, 10, accent, true);
        eb.setPadding(0, dp(8), 0, dp(3));
        card.addView(eb);
        TextView t = editorialText(title, 15, INK, true);
        t.setMaxLines(1);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(t);
        TextView n = text(note, 11, MUTED, false);
        n.setPadding(0, dp(4), 0, 0);
        card.addView(n);
        card.setLayoutParams(new LinearLayout.LayoutParams(dp(156), ViewGroup.LayoutParams.WRAP_CONTENT));
        card.setOnClickListener(v -> action.run());
        MotionSpec.attachPress(card);
        return card;
    }

    private View starMetricCard(String title, String value, String note, int accent, Runnable action) {
        LinearLayout card = vertical();
        card.setPadding(dp(14), dp(13), dp(14), dp(13));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.addView(text(title, 11, accent, true));
        TextView v = text(value, 21, INK, true);
        v.setPadding(0, dp(4), 0, dp(3));
        card.addView(v);
        card.addView(text(note, 11, MUTED, false));
        card.setOnClickListener(ignored -> action.run());
        MotionSpec.attachPress(card);
        return card;
    }

    private View homeResumeSpecialCard(SpecialReadingState anchor) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.setElevation(dp(2));
        card.addView(microSeal("云", CINNABAR, CINNABAR_LIGHT, 40));
        LinearLayout copy = vertical();
        copy.setPadding(dp(12), 0, dp(8), 0);
        if (anchor != null && anchor.hasAnchor()) {
            copy.addView(text(String.format(java.util.Locale.ROOT,
                    "继续翻看 · 云峰特典 #%03d", anchor.lastRecipeIndex + 1), 11, CINNABAR, true));
            TextView dish = editorialText(anchor.lastRecipeTitle, 16, INK, true);
            dish.setMaxLines(1);
            dish.setEllipsize(android.text.TextUtils.TruncateAt.END);
            copy.addView(dish);
        } else {
            copy.addView(text("楚天云岫 · 云峰特典", 11, CINNABAR, true));
            copy.addView(editorialText("150 道下厨房收藏", 16, INK, true));
        }
        card.addView(copy, weighted());
        TextView pill = text(anchor != null && anchor.hasAnchor() ? "续看" : "进入", 12, JADE, true);
        pill.setPadding(dp(11), dp(5), dp(11), dp(5));
        pill.setBackground(roundRect(JADE_LIGHT, 99, Color.TRANSPARENT));
        card.addView(pill);
        card.setOnClickListener(v -> openYunfengFromHome());
        MotionSpec.attachPress(card);
        return card;
    }

    private void openYunfengFromHome() {
        SpecialCollection feng = findSpecialCollection("feng");
        if (feng != null) {
            specialPulsePending = true;
            showSpecialDetail(feng);
        } else {
            showSpecials();
        }
    }

    private View homeCollectionsSyncCard() {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(12), dp(10), dp(12));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.setElevation(dp(2));
        card.addView(microSeal("集", JADE, JADE_LIGHT, 40));
        LinearLayout copy = vertical();
        copy.setPadding(dp(12), 0, dp(8), 0);
        copy.addView(text("个人菜谱集", 15, INK, true));
        copy.addView(text(collectionHomeDescription() + " · " + collectionSyncStatus(), 11, MUTED, false));
        card.addView(copy, weighted());
        Button sync = outlineButton("同步");
        sync.setOnClickListener(v -> refreshRecipeCollections(true));
        boolean configured = collectionApiClient != null && collectionApiClient.isConfigured();
        sync.setEnabled(configured);
        if (!configured) sync.setAlpha(0.5f);
        card.addView(sync, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        card.setOnClickListener(v -> showRecipeCollections());
        MotionSpec.attachPress(card);
        return card;
    }

    private View compactMiniCard(String seal, int fg, int bg, String title, String subtitle, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.setElevation(dp(2));
        card.addView(microSeal(seal, fg, bg, 34));
        LinearLayout copy = vertical();
        copy.setPadding(dp(10), 0, 0, 0);
        copy.addView(text(title, 14, INK, true));
        copy.addView(text(subtitle, 11, MUTED, false));
        card.addView(copy, weighted());
        card.setOnClickListener(v -> action.run());
        MotionSpec.attachPress(card);
        return card;
    }

    private TextView microSeal(String label, int fg, int bg, int sizeDp) {
        TextView view = editorialText(label, sizeDp >= 38 ? 16 : 13, fg, true);
        view.setGravity(Gravity.CENTER);
        view.setBackground(roundRect(bg, sizeDp >= 38 ? 13 : 10, Color.TRANSPARENT));
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return view;
    }

    private TextView editorialText(String value, int sp, int color, boolean bold) {
        TextView view = text(value, sp, color, bold);
        view.setTypeface(Typeface.create(Typeface.SERIF, bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private void showActionSnackbar(String message, String actionLabel, Runnable action) {
        if (snackbarHost == null) {
            toast(message);
            return;
        }
        if (snackbarDismissTask != null) uiHandler.removeCallbacks(snackbarDismissTask);
        snackbarHost.removeAllViews();
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(15), dp(11), dp(10), dp(11));
        bar.setBackground(roundRect(INK, 16, Color.TRANSPARENT));
        bar.setElevation(dp(12));
        bar.addView(text(message, 13, PAPER, false), weighted());
        if (actionLabel != null && action != null) {
            Button btn = textButton(actionLabel, true);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(12);
            btn.setMinHeight(dp(38));
            btn.setPadding(dp(12), dp(6), dp(12), dp(6));
            btn.setBackground(ripple(CINNABAR, 10, Color.TRANSPARENT));
            btn.setOnClickListener(v -> {
                dismissSnackbar();
                action.run();
            });
            bar.addView(btn);
        }
        snackbarHost.addView(bar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        snackbarHost.setVisibility(View.VISIBLE);
        MotionSpec.enter(bar, dp(10));
        snackbarDismissTask = this::dismissSnackbar;
        uiHandler.postDelayed(snackbarDismissTask, 3600L);
    }

    private void dismissSnackbar() {
        if (snackbarDismissTask != null) {
            uiHandler.removeCallbacks(snackbarDismissTask);
            snackbarDismissTask = null;
        }
        if (snackbarHost != null) {
            snackbarHost.removeAllViews();
            snackbarHost.setVisibility(View.GONE);
        }
    }

    private String collectionHomeDescription() {
        int count = collectionRepository == null ? 0 : collectionRepository.getCollections().size();
        return count == 0 ? "创建或获取云端菜谱集" : "云端已有 " + count + " 个菜谱集";
    }

    private String collectionSyncStatus() {
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) return "菜谱集云端尚未配置";
        long synced = collectionRepository.lastSyncAt();
        return synced <= 0L ? "尚未同步云端菜谱" : "最近同步 " + formatBackupTime(synced);
    }

    private void showCloudProgress(String title, String message) {
        dismissCloudProgress();
        cloudProgressDialog = dialogBuilder()
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .create();
        cloudProgressDialog.show();
    }

    private void dismissCloudProgress() {
        if (cloudProgressDialog != null && cloudProgressDialog.isShowing()) cloudProgressDialog.dismiss();
        cloudProgressDialog = null;
    }

    private void showCloudError(String message) {
        String detail = message == null || message.trim().isEmpty() ? "操作失败，请稍后重试" : message;
        dialogBuilder()
                .setTitle("云端操作未完成")
                .setMessage(detail)
                .setPositiveButton("知道了", null)
                .show();
    }

    private String formatBackupTime(long time) {
        return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(time));
    }

    private void showRecipeCollections() {
        collectionCreatePromptShown = false;
        renderRecipeCollections(true);
    }

    private void renderRecipeCollections(boolean refresh) {
        currentCollectionId = "";
        LinearLayout body = pageBody();
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout words = vertical();
        words.addView(text("个人菜谱集", 25, INK, true));
        words.addView(text("选择编号菜谱集后翻看其中的菜谱。", 13, MUTED, false));
        heading.addView(words, weighted());
        ImageButton sync = iconButton(R.drawable.ic_action_cloud, "刷新云端菜谱集", false);
        sync.setOnClickListener(v -> refreshRecipeCollections(true));
        heading.addView(sync, new LinearLayout.LayoutParams(dp(48), dp(48)));
        body.addView(heading, spaced(14));

        List<RecipeCollection> collections = collectionRepository.getCollections();
        if (collections.isEmpty()) {
            View empty = emptyState("还没有菜谱集", "创建普通菜谱集，或输入密钥解锁定制特典。");
            empty.setOnClickListener(v -> showCreateCollectionDialog());
            MotionSpec.attachPress(empty);
            body.addView(empty, spaced(18));
        } else {
            for (RecipeCollection collection : collections) {
                body.addView(recipeCollectionCard(collection), spaced(10));
            }
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        Button unlock = outlineButton("输入特典密钥");
        unlock.setOnClickListener(v -> showSpecialKeyDialog());
        actions.addView(unlock, weighted());
        addGap(actions, 10);
        Button create = primaryButton("新建菜谱集");
        create.setOnClickListener(v -> showCreateCollectionDialog());
        actions.addView(create, weighted());
        body.addView(actions, spaced(18));
        body.addView(text("所有菜谱集数据都可从云端拉取；定制特典仅在本机输入正确密钥后显示。个人设置与使用记录只保存在本机。",
                12, MUTED, false), spaced(8));

        setPage("COLLECTIONS", "菜谱集", this::showHome, scroll(body), false);
        if (refresh) refreshRecipeCollections(false);
    }

    private View recipeCollectionCard(RecipeCollection collection) {
        LinearLayout card = vertical();
        card.setPadding(dp(17), dp(15), dp(12), dp(13));
        card.setBackground(ripple(SURFACE, 17, CONTROL_LINE));
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView number = text(collection.id, 12, CONTROL_INK, true);
        number.setPadding(dp(9), dp(5), dp(9), dp(5));
        number.setBackground(roundRect(CONTROL_SOFT, 10, Color.TRANSPARENT));
        top.addView(number);
        addGap(top, 10);
        top.addView(text(collection.name, 17, INK, true), weighted());
        if (collectionRepository.canEdit(collection)) {
            Button rename = textButton("改名", false);
            rename.setContentDescription("修改菜谱集名称：" + collection.name);
            rename.setOnClickListener(v -> showRenameCollectionDialog(collection));
            top.addView(rename, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        }
        card.addView(top);
        String type = RecipeCollection.TYPE_SPECIAL.equals(collection.type) ? "定制特典" : "普通菜谱集";
        String access = collectionRepository.canEdit(collection) ? "可编辑" : "只读";
        String syncState = collectionRepository.isDirty(collection.id) ? " · 待同步" : "";
        TextView detail = text(type + " · " + collection.recipes.size() + " 道 · " + access + syncState,
                12, MUTED, false);
        detail.setPadding(0, dp(9), 0, 0);
        card.addView(detail);
        card.setContentDescription(collection.id + "，" + collection.name + "，"
                + collection.recipes.size() + " 道菜谱，" + access);
        card.setOnClickListener(v -> openRecipeCollection(collection));
        MotionSpec.attachPress(card);
        return card;
    }

    private void refreshRecipeCollections(boolean userInitiated) {
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) {
            if (userInitiated) showCloudError("菜谱集云端尚未配置");
            return;
        }
        List<RecipeCollection> pending = new ArrayList<>();
        for (RecipeCollection collection : collectionRepository.getCollections()) {
            if (collectionRepository.isDirty(collection.id)) pending.add(collection);
        }
        if (!pending.isEmpty()) {
            if (userInitiated) showCloudProgress("正在同步", "正在上传本机菜谱修改…");
            pushPendingCollections(pending, 0, userInitiated);
            return;
        }
        fetchCollectionCatalog(userInitiated);
    }

    private void pushPendingCollections(List<RecipeCollection> pending, int index,
                                        boolean userInitiated) {
        if (index >= pending.size()) {
            fetchCollectionCatalog(userInitiated);
            return;
        }
        RecipeCollection collection = pending.get(index);
        collectionApiClient.save(collection, new RecipeCollectionApiClient.Callback<RecipeCollection>() {
            @Override
            public void onSuccess(RecipeCollection value) {
                collectionRepository.saveCollection(value);
                collectionRepository.markClean(value.id);
                pushPendingCollections(pending, index + 1, userInitiated);
            }

            @Override public void onError(String message) {
                dismissCloudProgress();
                if ("VERSION_CONFLICT".equals(message)) {
                    showCollectionConflict(collection, null);
                } else {
                    showCloudError("本机修改仍已保留，云端同步失败：" + message);
                }
            }
        });
    }

    private void fetchCollectionCatalog(boolean userInitiated) {
        if (userInitiated) showCloudProgress("正在同步", "正在获取云端菜谱集…");
        collectionApiClient.list(new RecipeCollectionApiClient.Callback<List<RecipeCollection>>() {
            @Override
            public void onSuccess(List<RecipeCollection> value) {
                dismissCloudProgress();
                collectionRepository.mergeCatalog(value);
                collectionRepository.markSynced(System.currentTimeMillis());
                if ("HOME".equals(currentPage)) showHome();
                else if ("COLLECTIONS".equals(currentPage)) {
                    renderRecipeCollections(false);
                    if (!collectionCreatePromptShown && !hasEditableCollection()) {
                        collectionCreatePromptShown = true;
                        showCreateCollectionDialog();
                    }
                }
                if (userInitiated) toast("菜谱集已同步");
            }

            @Override
            public void onError(String message) {
                dismissCloudProgress();
                if (userInitiated || collectionRepository.getCollections().isEmpty()) showCloudError(message);
                else toast("暂时无法刷新，已显示本机缓存");
            }
        });
    }

    private boolean hasEditableCollection() {
        for (RecipeCollection collection : collectionRepository.getCollections()) {
            if (collectionRepository.canEdit(collection)) return true;
        }
        return false;
    }

    private List<RecipeCollection> editableCollections() {
        List<RecipeCollection> result = new ArrayList<>();
        for (RecipeCollection collection : collectionRepository.getCollections()) {
            if (collectionRepository.canEdit(collection)) result.add(collection);
        }
        return result;
    }

    private void startNewRecipe() {
        RecipeCollection active = activeCollection();
        if (active != null) {
            if (collectionRepository.canEdit(active)) showRecipeForm(null);
            else showCloudError("这个菜谱集当前为只读");
            return;
        }
        List<RecipeCollection> editable = editableCollections();
        if (editable.isEmpty()) {
            dialogBuilder()
                    .setTitle("先创建菜谱集")
                    .setMessage("新建的个人菜谱需要放入一个编号菜谱集。")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("去创建", (dialog, which) -> {
                        renderRecipeCollections(true);
                        collectionCreatePromptShown = true;
                        showCreateCollectionDialog();
                    }).show();
            return;
        }
        if (editable.size() == 1) {
            currentCollectionId = editable.get(0).id;
            showRecipeForm(null);
            return;
        }
        String[] labels = new String[editable.size()];
        for (int i = 0; i < editable.size(); i++) {
            labels[i] = editable.get(i).id + " · " + editable.get(i).name;
        }
        dialogBuilder()
                .setTitle("选择菜谱集")
                .setItems(labels, (dialog, which) -> {
                    currentCollectionId = editable.get(which).id;
                    showRecipeForm(null);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCreateCollectionDialog() {
        EditText name = input("例如：我的家常小馆");
        LinearLayout form = dialogBody();
        form.addView(labeled("菜谱集名称", name));
        AlertDialog dialog = dialogBuilder()
                .setTitle("创建普通菜谱集")
                .setView(form)
                .setNegativeButton("取消", null)
                .setPositiveButton("创建", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            if (value.isEmpty()) { name.setError("请输入菜谱集名称"); return; }
            dialog.dismiss();
            createRecipeCollection(value);
        }));
        dialog.show();
    }

    private void createRecipeCollection(String name) {
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) {
            showCloudError("菜谱集云端尚未配置");
            return;
        }
        showCloudProgress("正在创建", "正在从云端分配连续编号…");
        List<Recipe> initialRecipes = hasEditableCollection()
                ? Collections.emptyList() : repository.getCustomRecipes();
        collectionApiClient.create(name, initialRecipes,
                new RecipeCollectionApiClient.Callback<RecipeCollection>() {
            @Override
            public void onSuccess(RecipeCollection value) {
                dismissCloudProgress();
                collectionRepository.saveCollection(value);
                collectionRepository.markClean(value.id);
                collectionRepository.markSynced(System.currentTimeMillis());
                toast("菜谱集 " + value.id + " 已创建");
                showCollectionRecipes(value);
            }

            @Override public void onError(String message) {
                dismissCloudProgress();
                showCloudError(message);
            }
                });
    }

    private void showSpecialKeyDialog() {
        EditText key = input("输入特典密钥");
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout form = dialogBody();
        form.addView(labeled("特典密钥", key));
        AlertDialog dialog = dialogBuilder()
                .setTitle("解锁定制特典")
                .setView(form)
                .setNegativeButton("取消", null)
                .setPositiveButton("验证", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = key.getText().toString();
            if (value.trim().isEmpty()) { key.setError("请输入特典密钥"); return; }
            dialog.dismiss();
            unlockSpecialCollection(value);
        }));
        dialog.show();
    }

    private void unlockSpecialCollection(String key) {
        if (!BuildConfig.RECIPE_SPECIAL_ACCESS_KEY.equals(key == null ? "" : key.trim())) {
            showCloudError("特典密钥不正确");
            return;
        }
        String specialId = BuildConfig.RECIPE_SPECIAL_COLLECTION_ID;
        RecipeCollection cached = collectionRepository.findStoredById(specialId);
        collectionRepository.unlockSpecial(specialId);
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) {
            if (cached != null) {
                toast("已解锁 " + cached.name + "，当前显示本机缓存");
                showCollectionRecipes(cached);
            } else {
                showCloudError("特典已在本机解锁，但菜谱集云端尚未配置");
            }
            return;
        }
        showCloudProgress("正在同步", "正在获取定制特典…");
        collectionApiClient.ensureSpecial(
                specialId,
                BuildConfig.RECIPE_SPECIAL_COLLECTION_NAME,
                new RecipeCollectionApiClient.Callback<RecipeCollection>() {
                    @Override
                    public void onSuccess(RecipeCollection value) {
                        dismissCloudProgress();
                        collectionRepository.saveCollection(value);
                        collectionRepository.markClean(value.id);
                        collectionRepository.markSynced(System.currentTimeMillis());
                        toast("已解锁 " + value.name);
                        showCollectionRecipes(value);
                    }

                    @Override public void onError(String message) {
                        dismissCloudProgress();
                        if (cached != null) {
                            toast("已解锁，暂时显示本机缓存");
                            showCollectionRecipes(cached);
                        } else {
                            showCloudError("特典已在本机解锁，但云端同步失败：" + message);
                        }
                    }
                });
    }

    private void showRenameCollectionDialog(RecipeCollection collection) {
        EditText name = input("菜谱集名称");
        name.setText(collection.name);
        LinearLayout form = dialogBody();
        form.addView(labeled("新名称", name));
        AlertDialog dialog = dialogBuilder()
                .setTitle("修改菜谱集名称")
                .setView(form)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            if (value.isEmpty()) { name.setError("请输入菜谱集名称"); return; }
            dialog.dismiss();
            saveCollectionRemote(collection.withName(value, collection.revision, System.currentTimeMillis()),
                    "菜谱集名称已更新");
        }));
        dialog.show();
    }

    private void openRecipeCollection(RecipeCollection collection) {
        showCollectionRecipes(collection);
        if (collectionRepository.isDirty(collection.id)) {
            toast("正在显示本机待同步内容");
            return;
        }
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) return;
        collectionApiClient.get(collection.id,
                new RecipeCollectionApiClient.Callback<RecipeCollection>() {
                    @Override
                    public void onSuccess(RecipeCollection value) {
                        collectionRepository.saveCollection(value);
                        collectionRepository.markClean(value.id);
                        collectionRepository.markSynced(System.currentTimeMillis());
                        if ("COLLECTION_RECIPES".equals(currentPage)
                                && value.id.equals(currentCollectionId)) showCollectionRecipes(value);
                    }

                    @Override public void onError(String message) {
                        if (collection.recipes.isEmpty()) showCloudError(message);
                        else toast("暂时无法刷新，已显示本机缓存");
                    }
                });
    }

    private void saveCollectionRemote(RecipeCollection collection, String successMessage) {
        collectionRepository.saveCollection(collection);
        collectionRepository.markDirty(collection.id);
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) {
            showCloudError("修改已保存在本机，但当前无法同步到云端");
            return;
        }
        showCloudProgress("正在同步", "正在更新 " + collection.id + "…");
        collectionApiClient.save(collection, new RecipeCollectionApiClient.Callback<RecipeCollection>() {
            @Override
            public void onSuccess(RecipeCollection value) {
                dismissCloudProgress();
                collectionRepository.saveCollection(value);
                collectionRepository.markClean(value.id);
                collectionRepository.markSynced(System.currentTimeMillis());
                toast(successMessage);
                if ("COLLECTIONS".equals(currentPage)) renderRecipeCollections(false);
                else showCollectionRecipes(value);
            }

            @Override public void onError(String message) {
                dismissCloudProgress();
                if ("VERSION_CONFLICT".equals(message)) showCollectionConflict(collection, null);
                else showCloudError("修改已保存在本机，但云端同步失败：" + message);
            }
        });
    }

    private void syncRecipeCollectionChange(RecipeCollection changed, Recipe savedRecipe,
                                            String successMessage) {
        collectionRepository.markDirty(changed.id);
        if (collectionApiClient == null || !collectionApiClient.isConfigured()) {
            showCloudError("菜谱已保存在本机，但当前无法同步到云端");
            showCollectionRecipes(changed);
            return;
        }
        showCloudProgress("正在同步", "正在更新 " + changed.id + "…");
        collectionApiClient.save(changed, new RecipeCollectionApiClient.Callback<RecipeCollection>() {
            @Override
            public void onSuccess(RecipeCollection value) {
                dismissCloudProgress();
                collectionRepository.saveCollection(value);
                collectionRepository.markClean(value.id);
                collectionRepository.markSynced(System.currentTimeMillis());
                toast(successMessage);
                currentCollectionId = value.id;
                if (savedRecipe == null) {
                    showCollectionRecipes(value);
                    return;
                }
                Recipe result = null;
                for (Recipe recipe : value.recipes) {
                    if (recipe.id.equals(savedRecipe.id)) { result = recipe; break; }
                }
                openRecipeDetail(result == null ? savedRecipe : result, "COLLECTION_RECIPES");
            }

            @Override
            public void onError(String message) {
                dismissCloudProgress();
                if ("VERSION_CONFLICT".equals(message)) {
                    showCollectionConflict(changed, savedRecipe);
                } else {
                    showCloudError("菜谱已保存在本机，但云端同步失败：" + message);
                    showCollectionRecipes(changed);
                }
            }
        });
    }

    private void showCollectionConflict(RecipeCollection local, Recipe savedRecipe) {
        dialogBuilder()
                .setTitle("菜谱集存在新版本")
                .setMessage("云端已被其他设备更新。本机修改仍然保留，请选择要使用的版本。")
                .setNegativeButton("使用云端", (dialog, which) -> {
                    collectionApiClient.get(local.id,
                            new RecipeCollectionApiClient.Callback<RecipeCollection>() {
                                @Override public void onSuccess(RecipeCollection value) {
                                    collectionRepository.saveCollection(value);
                                    collectionRepository.markClean(value.id);
                                    collectionRepository.markSynced(System.currentTimeMillis());
                                    showCollectionRecipes(value);
                                }

                                @Override public void onError(String message) { showCloudError(message); }
                            });
                })
                .setPositiveButton("保留本机", (dialog, which) -> forceSaveCollection(local, savedRecipe))
                .show();
    }

    private void forceSaveCollection(RecipeCollection local, Recipe savedRecipe) {
        showCloudProgress("正在同步", "正在使用本机版本更新云端…");
        collectionApiClient.forceSave(local,
                new RecipeCollectionApiClient.Callback<RecipeCollection>() {
                    @Override public void onSuccess(RecipeCollection value) {
                        dismissCloudProgress();
                        collectionRepository.saveCollection(value);
                        collectionRepository.markClean(value.id);
                        collectionRepository.markSynced(System.currentTimeMillis());
                        toast("已使用本机版本更新云端");
                        if (savedRecipe == null) showCollectionRecipes(value);
                        else openRecipeDetail(savedRecipe, "COLLECTION_RECIPES");
                    }

                    @Override public void onError(String message) {
                        dismissCloudProgress();
                        showCloudError("本机修改仍已保留：" + message);
                    }
                });
    }

    private RecipeCollection activeCollection() {
        return currentCollectionId.isEmpty() ? null : collectionRepository.findById(currentCollectionId);
    }

    private List<Recipe> recipeSource() {
        RecipeCollection collection = activeCollection();
        return collection == null ? repository.getAllRecipes() : new ArrayList<>(collection.recipes);
    }

    private Recipe findRecipeById(String id) {
        Recipe local = repository.findById(id);
        if (local != null) return local;
        for (RecipeCollection collection : collectionRepository.getCollections()) {
            for (Recipe recipe : collection.recipes) if (recipe.id.equals(id)) return recipe;
        }
        return null;
    }

    private void showRecipes(String scope) {
        currentCollectionId = "";
        showRecipeBrowser(scope);
    }

    private void showCollectionRecipes(RecipeCollection collection) {
        if (collection == null) return;
        currentCollectionId = collection.id;
        recipeState.setScope(RecipeBrowseState.SCOPE_ALL);
        showRecipeBrowser(RecipeBrowseState.SCOPE_ALL);
    }

    private void showRecipeBrowser(String scope) {
        boolean scopeChanged = !Objects.equals(scope, recipeState.getScope());
        if (scopeChanged) {
            recipeScrollPosition = 0;
            recipeScrollOffset = 0;
        }
        recipeState.setScope(scope);
        LinearLayout page = vertical();
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(10), dp(10), dp(8));

        recipeSummary = text("", 13, MUTED, true);
        recipeSummary.setMaxLines(2);
        recipeSummary.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        header.addView(recipeSummary, weighted());

        recipeSearchAction = iconButton(R.drawable.ic_action_search, "搜索菜谱", false);
        recipeSearchAction.setOnClickListener(v -> {
            MotionSpec.iconNudge(v, dp(3));
            showRecipeSearchSheet();
        });
        header.addView(recipeSearchAction, new LinearLayout.LayoutParams(dp(48), dp(48)));

        recipeFilterAction = iconButton(R.drawable.ic_action_filter, "筛选菜谱", false);
        recipeFilterAction.setOnClickListener(v -> {
            MotionSpec.selectionFeedback(v);
            showRecipeFilterSheet();
        });
        header.addView(recipeFilterAction, new LinearLayout.LayoutParams(dp(48), dp(48)));

        recipeViewModeAction = iconButton(R.drawable.ic_action_category, "切换到菜系分类模式", false);
        recipeViewModeAction.setOnClickListener(v -> {
            recipeState.toggleViewMode();
            resetRecipeScrollToTop();
            renderRecipeResults(true);
        });
        header.addView(recipeViewModeAction, new LinearLayout.LayoutParams(dp(48), dp(48)));

        ImageButton add = iconButton(R.drawable.ic_action_add, "新增自定义菜谱", false);
        add.setOnClickListener(v -> startNewRecipe());
        RecipeCollection active = activeCollection();
        boolean canAdd = active == null || collectionRepository.canEdit(active);
        add.setEnabled(canAdd);
        if (!canAdd) add.setAlpha(0.45f);
        header.addView(add, new LinearLayout.LayoutParams(dp(48), dp(48)));
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        recipeActiveFilterRow = horizontalChipRow();
        recipeActiveFilterScroll = horizontalScroll(recipeActiveFilterRow);
        recipeActiveFilterScroll.setPadding(dp(16), 0, dp(16), dp(6));
        recipeActiveFilterScroll.setClipToPadding(false);
        recipeActiveFilterScroll.setVisibility(View.GONE);
        page.addView(recipeActiveFilterScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        recipeResults = new FrameLayout(this);
        recipeList = new RecyclerView(this);
        recipeList.setLayoutManager(new LinearLayoutManager(this));
        recipeList.setClipToPadding(false);
        recipeList.setPadding(dp(16), dp(6), dp(16), dp(20));
        recipeListAdapter = new RecipeListAdapter();
        recipeList.setAdapter(recipeListAdapter);
        if (MotionSpec.enabled()) {
            DefaultItemAnimator animator = new DefaultItemAnimator();
            animator.setAddDuration(MotionSpec.FILTER);
            animator.setRemoveDuration(MotionSpec.FILTER);
            animator.setMoveDuration(MotionSpec.FILTER);
            animator.setChangeDuration(MotionSpec.FILTER);
            recipeList.setItemAnimator(animator);
        } else {
            recipeList.setItemAnimator(null);
        }
        recipeResults.addView(recipeList, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        recipeEmpty = emptyState("没有找到合适的菜谱", "点击这里修改搜索或筛选条件。");
        recipeEmpty.setContentDescription("没有找到合适的菜谱，修改搜索或筛选条件");
        recipeEmpty.setOnClickListener(v -> {
            if (recipeState.hasActiveQuery()) showRecipeSearchSheet(); else showRecipeFilterSheet();
        });
        MotionSpec.attachPress(recipeEmpty);
        recipeEmpty.setVisibility(View.GONE);
        FrameLayout.LayoutParams emptyParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        emptyParams.setMargins(dp(16), dp(12), dp(16), 0);
        recipeResults.addView(recipeEmpty, emptyParams);
        page.addView(recipeResults, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
        ));
        RecipeCollection collection = activeCollection();
        setPage(collection == null ? "RECIPES" : "COLLECTION_RECIPES",
                collection == null ? "菜谱" : collection.name,
                collection == null ? null : this::showRecipeCollections,
                page, collection == null);
        renderRecipeResults(false);
        restoreRecipeScrollPosition();
    }

    private void renderRecipeResults(boolean animate) {
        if (recipeResults == null || recipeListAdapter == null) return;
        Runnable update = () -> {
            Set<String> favorites = repository.getFavorites();
            List<Recipe> filtered = RecipeFilters.filter(recipeSource(), favorites, recipeState);
            if (RecipeBrowseState.SORT_HABIT.equals(recipeState.getSortMode())) {
                filtered = RecipeHistorySorter.sort(filtered, recipeUsageRepository.getAll());
            }
            recipeSummary.setText(filtered.size() + " 道 · " + recipeState.compactSummary());
            boolean queryActive = recipeState.hasActiveQuery();
            int filterCount = recipeState.activeFilterCount()
                    + (RecipeBrowseState.SORT_HABIT.equals(recipeState.getSortMode()) ? 1 : 0);
            boolean facetsActive = filterCount > 0;
            styleIconButton(recipeSearchAction, queryActive);
            styleIconButton(recipeFilterAction, facetsActive);
            boolean grouped = RecipeBrowseState.VIEW_CUISINE.equals(recipeState.getViewMode());
            styleIconButton(recipeViewModeAction, grouped);
            recipeSearchAction.setContentDescription(queryActive
                    ? "搜索菜谱，当前关键词：" + recipeState.getQuery()
                    : "搜索菜谱");
            recipeSearchAction.setTooltipText(recipeSearchAction.getContentDescription());
            ViewCompat.setStateDescription(recipeSearchAction,
                    queryActive ? "已输入搜索词" : "无搜索词");
            recipeFilterAction.setContentDescription(facetsActive
                    ? "筛选和排序菜谱，已选择 " + filterCount + " 项条件"
                    : "筛选菜谱");
            recipeFilterAction.setTooltipText(recipeFilterAction.getContentDescription());
            ViewCompat.setStateDescription(recipeFilterAction,
                    facetsActive ? "有筛选条件" : "无筛选条件");
            recipeViewModeAction.setContentDescription(grouped ? "切换到列表模式" : "切换到菜系分类模式");
            recipeViewModeAction.setTooltipText(recipeViewModeAction.getContentDescription());
            ViewCompat.setStateDescription(recipeViewModeAction, grouped ? "当前为菜系分类模式" : "当前为列表模式");
            renderActiveRecipeFilterPills();
            recipeListAdapter.submitRecipes(filtered, favorites, grouped);
            recipeList.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
            recipeEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        };
        if (animate) MotionSpec.crossfade(recipeResults, update); else update.run();
    }

    private void renderActiveRecipeFilterPills() {
        if (recipeActiveFilterRow == null || recipeActiveFilterScroll == null) return;
        recipeActiveFilterRow.removeAllViews();
        if (recipeState.hasActiveQuery()) {
            recipeActiveFilterRow.addView(dismissibleFilterPill("“" + recipeState.getQuery() + "” ×", () -> {
                recipeState.setQuery("");
                resetRecipeScrollToTop();
                renderRecipeResults(true);
            }));
        }
        if (!RecipeBrowseState.SCOPE_ALL.equals(recipeState.getScope())) {
            recipeActiveFilterRow.addView(dismissibleFilterPill(recipeState.scopeLabel() + " ×", () -> {
                recipeState.setScope(RecipeBrowseState.SCOPE_ALL);
                resetRecipeScrollToTop();
                renderRecipeResults(true);
            }));
        }
        if (!RecipeCuisines.ALL.equals(recipeState.getCuisine())) {
            recipeActiveFilterRow.addView(dismissibleFilterPill(recipeState.getCuisine() + " ×", () -> {
                recipeState.setCuisine(RecipeCuisines.ALL);
                resetRecipeScrollToTop();
                renderRecipeResults(true);
            }));
        }
        if (!RecipeCategories.ALL.equals(recipeState.getCookingMethod())) {
            recipeActiveFilterRow.addView(dismissibleFilterPill(recipeState.getCookingMethod() + " ×", () -> {
                recipeState.setCookingMethod(RecipeCategories.ALL);
                resetRecipeScrollToTop();
                renderRecipeResults(true);
            }));
        }
        if (RecipeBrowseState.SORT_HABIT.equals(recipeState.getSortMode())) {
            recipeActiveFilterRow.addView(dismissibleFilterPill("习惯排序 ×", () -> {
                recipeState.setSortMode(RecipeBrowseState.SORT_DEFAULT);
                resetRecipeScrollToTop();
                renderRecipeResults(true);
            }));
        }
        recipeActiveFilterScroll.setVisibility(recipeActiveFilterRow.getChildCount() > 0 ? View.VISIBLE : View.GONE);
    }

    private Button dismissibleFilterPill(String label, Runnable onDismiss) {
        Button button = textButton(label, true);
        button.setTextSize(11);
        button.setTextColor(ON_ACCENT);
        button.setMinHeight(dp(40));
        button.setPadding(dp(12), dp(5), dp(12), dp(5));
        button.setBackground(ripple(JADE, 99, Color.TRANSPARENT));
        button.setContentDescription("清除筛选条件：" + label.replace(" ×", ""));
        button.setOnClickListener(v -> onDismiss.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        lp.rightMargin = dp(7);
        button.setLayoutParams(lp);
        return button;
    }

    private void showRecipeSearchSheet() {
        LinearLayout body = vertical();
        EditText search = input("搜索菜名、食材、菜系或口味");
        search.setSingleLine(true);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        search.setText(recipeState.getQuery());
        search.setSelection(search.length());
        body.addView(search, spaced(10));
        body.addView(text("搜索会匹配菜名、口味、菜系、做法和食材。", 12, MUTED, false));

        Dialog dialog = showBottomSheet("搜索菜谱", body, false,
                "清除", () -> {
                    recipeState.setQuery("");
                    resetRecipeScrollToTop();
                    renderRecipeResults(true);
                },
                "查看结果", () -> {
                    recipeState.setQuery(search.getText().toString());
                    resetRecipeScrollToTop();
                    renderRecipeResults(true);
                });
        search.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
            recipeState.setQuery(search.getText().toString());
            resetRecipeScrollToTop();
            renderRecipeResults(true);
            dialog.dismiss();
            return true;
        });
        search.requestFocus();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
    }

    private void showRecipeFilterSheet() {
        String[] scope = { recipeState.scopeLabel() };
        String[] cuisine = { recipeState.getCuisine() };
        String[] method = { RecipeCategories.ALL.equals(recipeState.getCookingMethod())
                ? "全部做法" : recipeState.getCookingMethod() };
        String[] sort = { recipeState.sortLabel() };

        LinearLayout body = vertical();
        body.addView(sheetLabel("菜谱范围"));
        body.addView(choiceRow(new String[] { "全部菜谱", "我的收藏", "自定义" }, scope), spaced(14));
        body.addView(sheetLabel("菜系"));
        body.addView(choiceRow(RecipeCuisines.all().toArray(new String[0]), cuisine), spaced(14));
        body.addView(sheetLabel("烹饪方式"));
        List<String> methodLabels = new ArrayList<>();
        for (String value : RecipeCategories.all()) {
            methodLabels.add(RecipeCategories.ALL.equals(value) ? "全部做法" : value);
        }
        body.addView(choiceRow(methodLabels.toArray(new String[0]), method));
        body.addView(sheetLabel("排序"), spaced(14));
        body.addView(choiceRow(new String[] { "默认顺序", "习惯排序" }, sort));

        ScrollView scroll = scroll(body);
        showBottomSheet("筛选菜谱", scroll, true,
                "重置", () -> {
                    recipeState.setScope(RecipeBrowseState.SCOPE_ALL);
                    recipeState.setCuisine(RecipeCuisines.ALL);
                    recipeState.setCookingMethod(RecipeCategories.ALL);
                    recipeState.setSortMode(RecipeBrowseState.SORT_DEFAULT);
                    resetRecipeScrollToTop();
                    renderRecipeResults(true);
                },
                "应用", () -> {
                    if ("我的收藏".equals(scope[0])) recipeState.setScope(RecipeBrowseState.SCOPE_FAVORITES);
                    else if ("自定义".equals(scope[0])) recipeState.setScope(RecipeBrowseState.SCOPE_CUSTOM);
                    else recipeState.setScope(RecipeBrowseState.SCOPE_ALL);
                    recipeState.setCuisine(cuisine[0]);
                    recipeState.setCookingMethod("全部做法".equals(method[0])
                            ? RecipeCategories.ALL : method[0]);
                    recipeState.setSortMode("习惯排序".equals(sort[0])
                            ? RecipeBrowseState.SORT_HABIT : RecipeBrowseState.SORT_DEFAULT);
                    resetRecipeScrollToTop();
                    renderRecipeResults(true);
                });
    }

    private TextView sheetLabel(String value) {
        TextView label = text(value, 13, INK, true);
        label.setPadding(0, dp(4), 0, dp(7));
        return label;
    }

    private Dialog showBottomSheet(String title, View sheetContent, boolean tall,
                                   String secondaryLabel, Runnable secondaryAction,
                                   String primaryLabel, Runnable primaryAction) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet = vertical();
        sheet.setPadding(dp(18), dp(10), dp(18), dp(16));
        sheet.setBackground(roundRect(SURFACE, 22, Color.TRANSPARENT));
        sheet.setElevation(dp(18));

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleView = text(title, 20, INK, true);
        ViewCompat.setAccessibilityHeading(titleView, true);
        heading.addView(titleView, weighted());
        ImageButton close = iconButton(R.drawable.ic_action_close, "关闭" + title, false);
        close.setOnClickListener(v -> dialog.dismiss());
        heading.addView(close, new LinearLayout.LayoutParams(dp(48), dp(48)));
        sheet.addView(heading, spaced(8));

        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                tall ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
                tall ? 1f : 0f);
        sheet.addView(sheetContent, contentParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(0, dp(12), 0, 0);
        Button secondary = outlineButton(secondaryLabel);
        secondary.setOnClickListener(v -> {
            secondaryAction.run();
            dialog.dismiss();
        });
        actions.addView(secondary, weighted());
        addGap(actions, 10);
        Button primary = primaryButton(primaryLabel);
        primary.setOnClickListener(v -> {
            primaryAction.run();
            dialog.dismiss();
        });
        actions.addView(primary, weighted());
        sheet.addView(actions);

        dialog.setContentView(sheet);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.dimAmount = 0.32f;
            window.setAttributes(attributes);
            int screenWidthDp = getResources().getConfiguration().screenWidthDp;
            int screenHeightDp = getResources().getConfiguration().screenHeightDp;
            int width = screenWidthDp >= 600 ? dp(Math.min(620, screenWidthDp - 32))
                    : ViewGroup.LayoutParams.MATCH_PARENT;
            int height = tall ? dp(Math.min(620, Math.max(280, Math.round(screenHeightDp * 0.82f))))
                    : ViewGroup.LayoutParams.WRAP_CONTENT;
            window.setLayout(width, height);
            int side = screenWidthDp >= 600 ? 0 : dp(8);
            window.getDecorView().setPadding(side + systemLeftInset, 0,
                    side + systemRightInset, Math.max(dp(8), systemBottomInset));
        }
        MotionSpec.bottomSheetEnter(sheet, dp(24));
        return dialog;
    }

    private View recipeCard(Recipe recipe, boolean isFavorite) {
        String cuisine = RecipeCuisines.normalize(recipe.cuisine);
        int sealFg = cuisineSealFg(cuisine);
        int sealBg = cuisineSealBg(cuisine);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.HORIZONTAL);
        outer.setGravity(Gravity.CENTER_VERTICAL);
        outer.setPadding(dp(13), dp(13), dp(8), dp(13));
        outer.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        outer.setElevation(dp(2));
        outer.setMinimumHeight(dp(86));
        outer.setContentDescription("查看菜谱：" + recipe.name);
        outer.setOnClickListener(v -> openRecipeDetail(recipe,
                currentCollectionId.isEmpty() ? "RECIPES" : "COLLECTION_RECIPES"));
        MotionSpec.attachPress(outer);

        outer.addView(microSeal(cuisineSealChar(cuisine), sealFg, sealBg, 40));

        LinearLayout box = vertical();
        box.setPadding(dp(12), 0, dp(4), 0);
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView dishTitle = editorialText(recipe.name, 17, INK, true);
        titleRow.addView(dishTitle);
        String readiness = pantryReadinessHint(recipe);
        if (!readiness.isEmpty()) {
            boolean ready = "食材齐".equals(readiness);
            TextView tag = text(readiness, 10, ready ? JADE : CINNABAR, true);
            tag.setPadding(dp(6), dp(2), dp(6), dp(2));
            if (ready) tag.setBackground(roundRect(JADE_LIGHT, 99, Color.TRANSPARENT));
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tp.leftMargin = dp(6);
            titleRow.addView(tag, tp);
        }
        box.addView(titleRow);

        String meta = cuisine + " · "
                + RecipeCategories.categoryFor(recipe) + " · "
                + recipe.minutes + " 分钟 · " + recipe.difficulty;
        TextView metaView = text(meta, 11, MUTED, false);
        metaView.setPadding(0, dp(3), 0, 0);
        box.addView(metaView);
        TextView ingredients = text(ingredientSummary(recipe), 12, MUTED, false);
        ingredients.setPadding(0, dp(4), 0, 0);
        ingredients.setMaxLines(1);
        ingredients.setEllipsize(android.text.TextUtils.TruncateAt.END);
        box.addView(ingredients);
        outer.addView(box, weighted());

        Button favorite = textButton(isFavorite ? "★" : "☆", false);
        favorite.setTextSize(21);
        favorite.setTextColor(isFavorite ? GOLD : MUTED);
        favorite.setContentDescription(isFavorite ? "取消收藏" : "收藏");
        favorite.setOnClickListener(v -> {
            v.setEnabled(false);
            repository.toggleFavorite(recipe.id);
            boolean nowFavorite = repository.isFavorite(recipe.id);
            favorite.setText(nowFavorite ? "★" : "☆");
            favorite.setTextColor(nowFavorite ? GOLD : MUTED);
            favorite.setContentDescription(nowFavorite ? "取消收藏" : "收藏");
            MotionSpec.favorite(v);
            long delay = MotionSpec.enabled() ? MotionSpec.FAVORITE : 0L;
            v.postDelayed(() -> {
                if ("RECIPES".equals(currentPage) || "COLLECTION_RECIPES".equals(currentPage)) {
                    boolean removeCard = RecipeBrowseState.SCOPE_FAVORITES.equals(recipeState.getScope());
                    renderRecipeResults(removeCard);
                } else {
                    v.setEnabled(true);
                }
            }, delay);
        });
        outer.addView(favorite, new LinearLayout.LayoutParams(dp(48), dp(48)));
        return outer;
    }

    private String cuisineSealChar(String cuisine) {
        if (RecipeCuisines.SICHUAN.equals(cuisine)) return "川";
        if (RecipeCuisines.HUNAN.equals(cuisine)) return "湘";
        if (RecipeCuisines.CANTONESE.equals(cuisine)) return "粤";
        if (RecipeCuisines.JIANGZHE.equals(cuisine)) return "浙";
        if (RecipeCuisines.NORTHERN.equals(cuisine)) return "北";
        if (RecipeCuisines.WESTERN.equals(cuisine)) return "西";
        if (RecipeCuisines.HOME_FUSION.equals(cuisine)) return "家";
        return "味";
    }

    private int cuisineSealFg(String cuisine) {
        if (RecipeCuisines.SICHUAN.equals(cuisine) || RecipeCuisines.HUNAN.equals(cuisine)) return CINNABAR;
        if (RecipeCuisines.CANTONESE.equals(cuisine) || RecipeCuisines.JIANGZHE.equals(cuisine)) return JADE;
        return GOLD;
    }

    private int cuisineSealBg(String cuisine) {
        if (RecipeCuisines.SICHUAN.equals(cuisine) || RecipeCuisines.HUNAN.equals(cuisine)) return CINNABAR_LIGHT;
        if (RecipeCuisines.CANTONESE.equals(cuisine) || RecipeCuisines.JIANGZHE.equals(cuisine)) return JADE_LIGHT;
        return GOLD_LIGHT;
    }

    private String pantryReadinessHint(Recipe recipe) {
        Set<String> availableNames = pantryRepository.getAvailableIngredientNames();
        if (availableNames.isEmpty() || recipe.ingredients == null) return "";
        Set<String> canonicalAvailable = new LinkedHashSet<>();
        for (String name : availableNames) canonicalAvailable.add(RecipeMatcher.canonicalize(name));
        int required = 0;
        int missing = 0;
        Set<String> seen = new LinkedHashSet<>();
        for (Ingredient ing : recipe.ingredients) {
            if (ing == null || ing.staple) continue;
            String key = RecipeMatcher.canonicalize(ing.name);
            if (!seen.add(key)) continue;
            required++;
            if (!canonicalAvailable.contains(key)) missing++;
        }
        if (required == 0) return "";
        if (missing == 0) return "食材齐";
        return missing <= 2 ? "缺 " + missing + " 样" : "";
    }

    private String ingredientSummary(Recipe recipe) {
        List<String> names = new ArrayList<>();
        if (recipe.ingredients == null) return "食材待补充";
        for (Ingredient ingredient : recipe.ingredients) {
            if (!ingredient.staple) names.add(ingredient.name);
            if (names.size() == 4) break;
        }
        return names.isEmpty() ? "食材待补充" : String.join("、", names);
    }

    private void openRecipeDetail(Recipe recipe, String returnPage) {
        if (recipe == null) return;
        if (!"COLLECTION_RECIPES".equals(returnPage)) currentCollectionId = "";
        if ("RECIPES".equals(returnPage) || "COLLECTION_RECIPES".equals(returnPage)) {
            saveRecipeScrollPosition();
        }
        recipeUsageRepository.recordOpen(recipe.id, System.currentTimeMillis());
        currentRecipeId = recipe.id;
        detailReturnPage = returnPage;
        showRecipeDetail(recipe);
    }

    private void saveRecipeScrollPosition() {
        if (recipeList == null || !(recipeList.getLayoutManager() instanceof LinearLayoutManager)) return;
        LinearLayoutManager layout = (LinearLayoutManager) recipeList.getLayoutManager();
        int position = layout.findFirstVisibleItemPosition();
        if (position < 0) return;
        View first = layout.findViewByPosition(position);
        recipeScrollPosition = position;
        recipeScrollOffset = first == null ? 0 : first.getTop() - recipeList.getPaddingTop();
    }

    private void restoreRecipeScrollPosition() {
        if (recipeList == null || recipeListAdapter == null || recipeListAdapter.getItemCount() == 0) return;
        int position = Math.min(recipeScrollPosition, recipeListAdapter.getItemCount() - 1);
        recipeList.post(() -> {
            if (recipeList == null || !(recipeList.getLayoutManager() instanceof LinearLayoutManager)) return;
            ((LinearLayoutManager) recipeList.getLayoutManager())
                    .scrollToPositionWithOffset(position, recipeScrollOffset);
        });
    }

    private void resetRecipeScrollToTop() {
        recipeScrollPosition = 0;
        recipeScrollOffset = 0;
        if (recipeList != null) recipeList.scrollToPosition(0);
    }

    private void setKeepScreenOnEnabled(boolean enabled) {
        keepScreenOn = enabled;
        Window window = getWindow();
        if (window == null) return;
        if (enabled) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    private void stopStepTimers() {
        if (stepTimerTicker != null) {
            uiHandler.removeCallbacks(stepTimerTicker);
            stepTimerTicker = null;
        }
        stepTimerRunning.clear();
    }

    private void showRecipeDetail(Recipe recipe) {
        LinearLayout body = pageBody();
        String cuisine = RecipeCuisines.normalize(recipe.cuisine);

        // Editorial Warm Title Card (clean typography + 3-column metrics)
        LinearLayout hero = vertical();
        hero.setPadding(dp(18), dp(16), dp(18), dp(15));
        hero.setBackground(roundRect(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        hero.setElevation(dp(2));

        LinearLayout heroTop = new LinearLayout(this);
        heroTop.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = text(cuisine + " · " + RecipeCategories.categoryFor(recipe), 11, CINNABAR, true);
        badge.setPadding(dp(9), dp(3), dp(9), dp(3));
        badge.setBackground(roundRect(CINNABAR_LIGHT, 99, Color.TRANSPARENT));
        heroTop.addView(badge);
        addFlexSpacer(heroTop);
        Button wakeBtn = textButton(keepScreenOn ? "☀ 常亮中" : "☀ 屏幕常亮", true);
        wakeBtn.setTextSize(11);
        wakeBtn.setMinHeight(dp(40));
        wakeBtn.setPadding(dp(10), dp(5), dp(10), dp(5));
        wakeBtn.setTextColor(keepScreenOn ? ON_ACCENT : JADE);
        wakeBtn.setBackground(ripple(keepScreenOn ? JADE : JADE_LIGHT, 99, Color.TRANSPARENT));
        wakeBtn.setContentDescription(keepScreenOn ? "关闭做菜屏幕常亮" : "开启做菜屏幕常亮");
        wakeBtn.setOnClickListener(v -> {
            setKeepScreenOnEnabled(!keepScreenOn);
            toast(keepScreenOn ? "已开启做菜屏幕常亮" : "已关闭屏幕常亮");
            showRecipeDetail(recipe);
        });
        heroTop.addView(wakeBtn);
        hero.addView(heroTop, spaced(8));

        hero.addView(editorialText(recipe.name, 26, INK, true));
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        metrics.setPadding(0, dp(13), 0, 0);
        View divider = new View(this);
        divider.setBackgroundColor(LINE);
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divParams.topMargin = dp(12);
        hero.addView(divider, divParams);
        metrics.addView(detailMetric(recipe.minutes + " 分钟", "预计用时"), weighted());
        metrics.addView(verticalDivider());
        metrics.addView(detailMetric(recipe.servings + " 人份", "参考份量"), weighted());
        metrics.addView(verticalDivider());
        metrics.addView(detailMetric(recipe.difficulty, recipe.flavor), weighted());
        hero.addView(metrics);
        body.addView(hero, spaced(13));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button favorite = outlineButton(repository.isFavorite(recipe.id) ? "★ 已收藏" : "☆ 收藏");
        favorite.setContentDescription(repository.isFavorite(recipe.id) ? "取消收藏" : "收藏");
        favorite.setOnClickListener(v -> {
            repository.toggleFavorite(recipe.id);
            boolean nowFavorite = repository.isFavorite(recipe.id);
            favorite.setText(nowFavorite ? "★ 已收藏" : "☆ 收藏");
            favorite.setContentDescription(nowFavorite ? "取消收藏" : "收藏");
            MotionSpec.favorite(favorite);
        });
        actions.addView(favorite, weighted());
        if (canEditRecipe(recipe)) {
            addGap(actions, 10);
            Button edit = outlineButton("编辑菜谱");
            edit.setOnClickListener(v -> showRecipeForm(recipe));
            actions.addView(edit, weighted());
        }
        body.addView(actions, spaced(15));

        // Pantry Comparison Map
        Map<String, String> pantryStatusByCanonical = new LinkedHashMap<>();
        for (PantryItem item : pantryRepository.getItems()) {
            if (item.available()) {
                pantryStatusByCanonical.put(RecipeMatcher.canonicalize(item.name), item.status);
            }
        }
        List<String> missingIngredients = new ArrayList<>();
        int mainCount = 0;
        for (Ingredient ing : recipe.ingredients) {
            if (ing == null || ing.staple) continue;
            mainCount++;
            if (!pantryStatusByCanonical.containsKey(RecipeMatcher.canonicalize(ing.name))) {
                missingIngredients.add(ing.name);
            }
        }

        LinearLayout ingHead = new LinearLayout(this);
        ingHead.setGravity(Gravity.CENTER_VERTICAL);
        String ingTitle = mainCount > 0
                ? "食材对照 · 已有 " + (mainCount - missingIngredients.size()) + "/" + mainCount
                : "食材";
        ingHead.addView(sectionTitle(ingTitle), weighted());
        if (!missingIngredients.isEmpty()) {
            Button addMissing = textButton("＋ 一键加缺料 (" + missingIngredients.size() + ")", true);
            addMissing.setTextSize(12);
            addMissing.setTextColor(CINNABAR);
            addMissing.setMinHeight(dp(40));
            addMissing.setPadding(dp(10), dp(4), dp(10), dp(4));
            addMissing.setBackground(ripple(CINNABAR_LIGHT, 99, Color.TRANSPARENT));
            addMissing.setOnClickListener(v -> {
                repository.addShoppingItems(missingIngredients);
                showActionSnackbar("已将 " + missingIngredients.size() + " 样缺少食材加入采购清单",
                        "查看清单", this::showShoppingList);
            });
            ingHead.addView(addMissing);
        }
        body.addView(ingHead, spaced(6));

        LinearLayout ingCard = vertical();
        ingCard.setPadding(dp(14), dp(4), dp(10), dp(4));
        ingCard.setBackground(roundRect(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        ingCard.setElevation(dp(2));
        for (int i = 0; i < recipe.ingredients.size(); i++) {
            Ingredient ing = recipe.ingredients.get(i);
            ingCard.addView(ingredientRow(ing, pantryStatusByCanonical.get(RecipeMatcher.canonicalize(ing.name))));
            if (i < recipe.ingredients.size() - 1) {
                View sep = new View(this);
                sep.setBackgroundColor(LINE);
                ingCard.addView(sep, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
        body.addView(ingCard, spaced(16));

        Set<Integer> doneSteps = stepDoneByRecipe.computeIfAbsent(recipe.id, k -> new LinkedHashSet<>());
        LinearLayout stepHead = new LinearLayout(this);
        stepHead.setGravity(Gravity.CENTER_VERTICAL);
        stepHead.addView(sectionTitle("做法（轻点勾选进度）"), weighted());
        stepHead.addView(text(doneSteps.size() + " / " + recipe.steps.size(), 12, JADE, true));
        body.addView(stepHead, spaced(6));

        int currentStep = -1;
        for (int i = 0; i < recipe.steps.size(); i++) {
            if (!doneSteps.contains(i)) { currentStep = i; break; }
        }
        for (int i = 0; i < recipe.steps.size(); i++) {
            body.addView(interactiveStepCard(recipe, i, recipe.steps.get(i),
                    doneSteps.contains(i), i == currentStep), spaced(8));
        }

        if (!safe(recipe.tips).trim().isEmpty()) {
            body.addView(sectionTitle("小提示"), spaced(12));
            TextView tips = text(recipe.tips, 14, INK, false);
            tips.setPadding(dp(15), dp(14), dp(15), dp(14));
            tips.setBackground(roundRect(GOLD_LIGHT, CARD_RADIUS_DP, Color.TRANSPARENT));
            body.addView(tips, spaced(10));
        }

        if (canEditRecipe(recipe)) {
            Button delete = textButton("删除这道自定义菜谱", false);
            delete.setTextColor(CINNABAR);
            delete.setOnClickListener(v -> confirmDelete(recipe));
            body.addView(delete, spaced(18));
        }

        setPage("DETAIL", recipe.name, this::returnFromRecipeDetail, scroll(body), false);
    }

    private View detailMetric(String value, String label) {
        LinearLayout col = vertical();
        col.setGravity(Gravity.CENTER);
        col.addView(text(value, 15, INK, true));
        TextView note = text(label, 11, MUTED, false);
        note.setPadding(0, dp(2), 0, 0);
        col.addView(note);
        return col;
    }

    private View ingredientRow(Ingredient ingredient, String pantryStatus) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(9), 0, dp(9));
        row.setOnClickListener(v -> showRecipesForIngredient(ingredient.name));
        View dot = new View(this);
        int dotColor = ingredient.staple ? MUTED : (pantryStatus != null ? JADE : CINNABAR);
        dot.setBackground(roundRect(dotColor, 99, Color.TRANSPARENT));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dotLp.rightMargin = dp(9);
        row.addView(dot, dotLp);

        LinearLayout words = vertical();
        words.addView(text(ingredient.name, 15, INK, true));
        String statusText = ingredient.staple ? "常备调料"
                : (pantryStatus != null ? "菜篮" + pantryStatus : "缺料 · 点击查相关菜");
        words.addView(text(statusText, 11, ingredient.staple ? MUTED : (pantryStatus != null ? JADE : CINNABAR), false));
        row.addView(words, weighted());
        row.addView(text(ingredient.amount, 13, MUTED, true));
        if (!ingredient.staple && pantryStatus == null) {
            Button add = textButton("＋清单", false);
            add.setTextColor(CINNABAR);
            add.setOnClickListener(v -> {
                repository.addShoppingItems(Collections.singletonList(ingredient.name));
                toast("已加入采购清单");
            });
            row.addView(add);
        }
        return row;
    }

    private View interactiveStepCard(Recipe recipe, int index, String step, boolean done, boolean isCurrent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.TOP);
        card.setPadding(dp(13), dp(12), dp(13), dp(12));
        card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, isCurrent ? JADE : CARD_STROKE));
        if (!done) card.setElevation(dp(isCurrent ? 3 : 1));
        card.setAlpha(done ? 0.54f : 1f);

        TextView number = text(done ? "✓" : String.valueOf(index + 1), 12,
                (done || isCurrent) ? ON_ACCENT : MUTED, true);
        number.setGravity(Gravity.CENTER);
        number.setBackground(roundRect((done || isCurrent) ? JADE : CONTROL_SOFT, 99, Color.TRANSPARENT));
        card.addView(number, new LinearLayout.LayoutParams(dp(26), dp(26)));

        LinearLayout copy = vertical();
        copy.setPadding(dp(11), 0, 0, 0);
        if (isCurrent) {
            TextView cur = text("当前步骤", 10, JADE, true);
            cur.setPadding(0, 0, 0, dp(2));
            copy.addView(cur);
        }
        TextView words = text(step, 14, INK, false);
        if (done) words.setPaintFlags(words.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        copy.addView(words);

        int defaultSec = RecipeStepTimers.extractSeconds(step);
        if (defaultSec > 0) {
            String key = recipe.id + ":" + index;
            int remaining = stepTimerRemaining.containsKey(key) ? stepTimerRemaining.get(key) : defaultSec;
            boolean running = stepTimerRunning.contains(key);
            Button timerBtn = textButton((running ? "⏱ 计时中 " : "⏱ 定时 ")
                    + RecipeStepTimers.formatCountdown(remaining), true);
            timerBtn.setTextSize(11);
            timerBtn.setMinHeight(dp(38));
            timerBtn.setPadding(dp(11), dp(4), dp(11), dp(4));
            timerBtn.setTextColor(running ? Color.WHITE : JADE);
            timerBtn.setBackground(ripple(running ? CINNABAR : JADE_LIGHT, 99, Color.TRANSPARENT));
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = dp(7);
            timerBtn.setOnClickListener(v -> toggleStepTimer(recipe, key, defaultSec));
            copy.addView(timerBtn, tlp);
        }

        card.addView(copy, weighted());
        card.setContentDescription("第" + (index + 1) + "步，" + (done ? "已完成" : "未完成") + "，" + step);
        card.setOnClickListener(v -> {
            Set<Integer> set = stepDoneByRecipe.computeIfAbsent(recipe.id, k -> new LinkedHashSet<>());
            if (!set.add(index)) set.remove(index);
            showRecipeDetail(recipe);
        });
        return card;
    }

    private void toggleStepTimer(Recipe recipe, String key, int defaultSec) {
        if (stepTimerRunning.contains(key)) {
            stepTimerRunning.remove(key);
        } else {
            Integer current = stepTimerRemaining.get(key);
            if (current == null || current <= 0) stepTimerRemaining.put(key, defaultSec);
            stepTimerRunning.add(key);
            ensureStepTimerTicker(recipe);
        }
        showRecipeDetail(recipe);
    }

    private void ensureStepTimerTicker(Recipe recipe) {
        if (stepTimerTicker != null) return;
        stepTimerTicker = new Runnable() {
            @Override
            public void run() {
                if (stepTimerRunning.isEmpty() || !"DETAIL".equals(currentPage)) {
                    stepTimerTicker = null;
                    return;
                }
                List<String> finished = new ArrayList<>();
                for (String key : new ArrayList<>(stepTimerRunning)) {
                    int rem = stepTimerRemaining.containsKey(key) ? stepTimerRemaining.get(key) : 0;
                    if (rem > 1) {
                        stepTimerRemaining.put(key, rem - 1);
                    } else {
                        stepTimerRemaining.put(key, 0);
                        finished.add(key);
                    }
                }
                for (String doneKey : finished) {
                    stepTimerRunning.remove(doneKey);
                    toast("步骤计时时间到！");
                }
                if ("DETAIL".equals(currentPage) && recipe.id.equals(currentRecipeId)) {
                    showRecipeDetail(recipe);
                }
                if (!stepTimerRunning.isEmpty()) uiHandler.postDelayed(this, 1000L);
                else stepTimerTicker = null;
            }
        };
        uiHandler.postDelayed(stepTimerTicker, 1000L);
    }

    private void returnFromRecipeDetail() {
        if ("HOME".equals(detailReturnPage)) showHome();
        else if ("PANTRY_MATCHES".equals(detailReturnPage)) showPantryMatches();
        else if ("SPECIALS".equals(detailReturnPage)) showSpecials();
        else if ("COLLECTION_RECIPES".equals(detailReturnPage)) {
            RecipeCollection collection = activeCollection();
            if (collection == null) showRecipeCollections(); else showCollectionRecipes(collection);
        }
        else showRecipes(recipeState.getScope());
    }

    private void confirmDelete(Recipe recipe) {
        dialogBuilder()
                .setTitle("删除菜谱")
                .setMessage("确定删除“" + recipe.name + "”吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    repository.deleteCustomRecipe(recipe.id);
                    RecipeCollection collection = activeCollection();
                    if (collection == null) {
                        toast("已从本机删除");
                        showRecipes(RecipeBrowseState.SCOPE_CUSTOM);
                        return;
                    }
                    List<Recipe> recipes = new ArrayList<>(collection.recipes);
                    recipes.removeIf(item -> item.id.equals(recipe.id));
                    RecipeCollection changed = collection.withRecipes(
                            recipes, collection.revision, System.currentTimeMillis());
                    collectionRepository.saveCollection(changed);
                    syncRecipeCollectionChange(changed, null, "菜谱已删除并同步");
                }).show();
    }

    private boolean canEditRecipe(Recipe recipe) {
        if (recipe == null || !recipe.custom) return false;
        RecipeCollection collection = activeCollection();
        return collection == null || collectionRepository.canEdit(collection);
    }

    private void showRecipesForIngredient(String ingredient) {
        recipeState.setQuery(ingredient);
        recipeState.setScope(RecipeBrowseState.SCOPE_ALL);
        recipeState.setCuisine(RecipeCuisines.ALL);
        recipeState.setCookingMethod(RecipeCategories.ALL);
        showRecipes(RecipeBrowseState.SCOPE_ALL);
    }

    private void showPantry() {
        LinearLayout body = pageBody();
        List<PantryItem> items = pantryRepository.getItems();
        int available = 0;
        int low = 0;
        int week = 0;
        for (PantryItem item : items) {
            if (item.available()) available++;
            if (PantryItem.STATUS_LOW.equals(item.status)) low++;
            if (isThisWeek(item.purchasedAt)) week++;
        }

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleBox = vertical();
        titleBox.addView(editorialText("我的菜篮", 24, INK, true));
        titleBox.addView(text("轻点右侧余量徽章可 1 步切换状态。", 12, MUTED, false));
        heading.addView(titleBox, weighted());
        Button add = primaryButton("＋ 添食材");
        add.setOnClickListener(v -> showPantryItemDialog(null));
        heading.addView(add);
        body.addView(heading, spaced(12));

        int canCookNow = 0;
        for (RecipeMatcher.Match m : RecipeMatcher.match(repository.getAllRecipes(),
                pantryRepository.getAvailableIngredientNames())) {
            if (m.canCook()) canCookNow++;
        }
        LinearLayout matchBanner = new LinearLayout(this);
        matchBanner.setGravity(Gravity.CENTER_VERTICAL);
        matchBanner.setPadding(dp(16), dp(14), dp(14), dp(14));
        GradientDrawable mbBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] { HERO_START, HERO_END });
        mbBg.setCornerRadius(dp(CARD_RADIUS_DP));
        matchBanner.setBackground(mbBg);
        LinearLayout mbWords = vertical();
        mbWords.addView(text("看看现在能做什么", 15, HERO_INK, true));
        mbWords.addView(text("可用 " + available + " 种 · 本周 " + week + " 种 · 不多 " + low + " 种", 11, HERO_MUTED, false));
        matchBanner.addView(mbWords, weighted());
        TextView mbPill = text(canCookNow + " 道可做 ›", 12, HERO_INK, true);
        mbPill.setPadding(dp(10), dp(5), dp(10), dp(5));
        mbPill.setBackground(roundRect(Color.argb(46, 255, 255, 255), 99, Color.TRANSPARENT));
        matchBanner.addView(mbPill);
        matchBanner.setOnClickListener(v -> showPantryMatches());
        MotionSpec.attachPress(matchBanner);
        body.addView(matchBanner, spaced(12));

        LinearLayout filters = horizontalChipRow();
        filters.addView(filterChip("全部", "ALL".equals(pantryFilter), () -> { pantryFilter = "ALL"; showPantry(); }));
        filters.addView(filterChip("本周新购", "WEEK".equals(pantryFilter), () -> { pantryFilter = "WEEK"; showPantry(); }));
        filters.addView(filterChip("余量不多", "LOW".equals(pantryFilter), () -> { pantryFilter = "LOW"; showPantry(); }));
        filters.addView(filterChip("已经用完", "EMPTY".equals(pantryFilter), () -> { pantryFilter = "EMPTY"; showPantry(); }));
        body.addView(horizontalScroll(filters), spaced(14));

        Map<String, List<PantryItem>> groups = new LinkedHashMap<>();
        for (String category : pantryCategories()) groups.put(category, new ArrayList<>());
        for (PantryItem item : items) {
            if (!pantryVisible(item)) continue;
            groups.computeIfAbsent(item.category, key -> new ArrayList<>()).add(item);
        }

        boolean any = false;
        for (Map.Entry<String, List<PantryItem>> entry : groups.entrySet()) {
            if (entry.getValue().isEmpty()) continue;
            any = true;
            entry.getValue().sort(Comparator.comparing(item -> item.name));
            body.addView(pantryShelf(entry.getKey(), entry.getValue()), spaced(12));
        }
        if (!any) body.addView(emptyState("菜篮还是空的", "添入本周买到的食材，或切换筛选。"), spaced(12));
        setPage("PANTRY", "菜篮", null, scroll(body), true);
    }

    private View pantryShelf(String category, List<PantryItem> items) {
        LinearLayout shelf = vertical();
        shelf.setPadding(dp(15), dp(15), dp(15), dp(9));
        shelf.setBackground(roundRect(SURFACE, 19, Color.TRANSPARENT));
        LinearLayout title = new LinearLayout(this);
        title.setGravity(Gravity.CENTER_VERTICAL);
        TextView symbol = text(pantrySymbol(category), 17, categoryTone(category), true);
        symbol.setGravity(Gravity.CENTER);
        symbol.setBackground(roundRect(softTone(categoryTone(category)), 12, Color.TRANSPARENT));
        title.addView(symbol, new LinearLayout.LayoutParams(dp(38), dp(38)));
        TextView name = text(category, 17, INK, true);
        name.setPadding(dp(10), 0, 0, 0);
        title.addView(name, weighted());
        title.addView(text(items.size() + " 种", 12, MUTED, false));
        shelf.addView(title, spaced(8));
        View line = new View(this);
        line.setBackgroundColor(LINE);
        shelf.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        for (PantryItem item : items) shelf.addView(pantryItemRow(item));
        return shelf;
    }

    private View pantryItemRow(PantryItem item) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(8));
        LinearLayout words = vertical();
        words.setOnClickListener(v -> showRecipesForIngredient(item.name));
        words.addView(text(item.name, 15, INK, true));
        String note = item.amountLabel();
        if (isThisWeek(item.purchasedAt)) note += " · 本周购入";
        if (!safe(item.note).isEmpty()) note += " · " + item.note;
        words.addView(text(note, 11, MUTED, false));
        row.addView(words, weighted());

        Button status = textButton(item.status + " ↻", true);
        status.setTextSize(11);
        status.setTextColor(statusTone(item.status));
        status.setMinHeight(dp(40));
        status.setPadding(dp(11), dp(5), dp(11), dp(5));
        status.setBackground(ripple(statusSoft(item.status), 99, Color.TRANSPARENT));
        status.setContentDescription("切换" + item.name + "余量状态，当前：" + item.status);
        status.setOnClickListener(v -> {
            PantryItem updated = item.copy();
            if (PantryItem.STATUS_FULL.equals(updated.status)) updated.status = PantryItem.STATUS_LOW;
            else if (PantryItem.STATUS_LOW.equals(updated.status)) updated.status = PantryItem.STATUS_EMPTY;
            else updated.status = PantryItem.STATUS_FULL;
            pantryRepository.saveItem(updated);
            MotionSpec.jellyTap(v);
            v.postDelayed(() -> {
                showPantry();
                if (PantryItem.STATUS_EMPTY.equals(updated.status)) {
                    showActionSnackbar("「" + updated.name + "」已标记用完", "加入清单", () -> {
                        repository.addShoppingItems(Collections.singletonList(updated.name));
                        toast("已将「" + updated.name + "」加入采购清单");
                    });
                }
            }, MotionSpec.enabled() ? 160L : 0L);
        });
        row.addView(status);

        Button edit = textButton("调整", false);
        edit.setTextColor(JADE);
        edit.setOnClickListener(v -> showPantryItemDialog(item));
        row.addView(edit);
        return row;
    }

    private boolean pantryVisible(PantryItem item) {
        if ("WEEK".equals(pantryFilter)) return isThisWeek(item.purchasedAt);
        if ("LOW".equals(pantryFilter)) return PantryItem.STATUS_LOW.equals(item.status);
        if ("EMPTY".equals(pantryFilter)) return PantryItem.STATUS_EMPTY.equals(item.status);
        return true;
    }

    private void showPantryItemDialog(PantryItem existing) {
        boolean editing = existing != null;
        PantryItem source = editing ? existing.copy() : new PantryItem("", "", "时蔬", "", "",
                PantryItem.STATUS_FULL, System.currentTimeMillis(), "");
        LinearLayout form = dialogBody();
        EditText name = input("食材名称");
        name.setText(source.name);
        form.addView(labeled("食材", name));

        LinearLayout amountRow = new LinearLayout(this);
        amountRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText quantity = input("数量");
        quantity.setText(source.quantity);
        amountRow.addView(quantity, weighted());
        addGap(amountRow, 8);
        EditText unit = input("单位，如 个 / g");
        unit.setText(source.unit);
        amountRow.addView(unit, weighted());
        form.addView(labeled("数量与单位", amountRow));

        String[] categoryValue = {source.category};
        form.addView(text("分类", 12, MUTED, true));
        form.addView(choiceRow(pantryCategories().toArray(new String[0]), categoryValue), spaced(10));

        String[] statusValue = {source.status};
        form.addView(text("余量状态", 12, MUTED, true));
        form.addView(choiceRow(new String[]{PantryItem.STATUS_FULL, PantryItem.STATUS_LOW, PantryItem.STATUS_EMPTY}, statusValue), spaced(10));

        EditText note = input("备注，可留空");
        note.setText(source.note);
        form.addView(labeled("备注", note));
        CheckBox purchased = new CheckBox(this);
        purchased.setText("记为本周购入");
        purchased.setTextColor(INK);
        purchased.setChecked(!editing || isThisWeek(source.purchasedAt));
        form.addView(purchased, spaced(4));

        AlertDialog dialog = dialogBuilder()
                .setTitle(editing ? "调整食材" : "添入菜篮")
                .setView(scroll(form))
                .setNegativeButton("取消", null)
                .setNeutralButton(editing ? "删除" : null, null)
                .setPositiveButton("保存", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String ingredientName = name.getText().toString().trim();
                if (ingredientName.isEmpty()) {
                    name.setError("请填写食材名称");
                    return;
                }
                PantryItem item = source.copy();
                if (!editing) {
                    PantryItem duplicate = pantryRepository.findByName(ingredientName);
                    if (duplicate != null) item.id = duplicate.id;
                }
                item.name = ingredientName;
                item.quantity = quantity.getText().toString().trim();
                item.unit = unit.getText().toString().trim();
                item.category = categoryValue[0];
                item.status = statusValue[0];
                item.note = note.getText().toString().trim();
                if (purchased.isChecked()) {
                    if (!isThisWeek(item.purchasedAt)) item.purchasedAt = System.currentTimeMillis();
                } else item.purchasedAt = 0L;
                pantryRepository.saveItem(item);
                dialog.dismiss();
                showPantry();
            });
            if (editing) dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                dialogBuilder()
                        .setTitle("移出菜篮")
                        .setMessage("确定移除“" + source.name + "”吗？")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("移除", (d, w) -> {
                            pantryRepository.deleteItem(source.id);
                            dialog.dismiss();
                            showPantry();
                        }).show();
            });
        });
        dialog.show();
    }

    private View choiceRow(String[] choices, String[] selected) {
        LinearLayout row = horizontalChipRow();
        List<Button> buttons = new ArrayList<>();
        for (String choice : choices) {
            Button button = filterChip(choice, choice.equals(selected[0]), () -> {});
            buttons.add(button);
            button.setOnClickListener(v -> {
                selected[0] = choice;
                for (Button item : buttons) styleFilterChip(item, item.getText().toString().equals(selected[0]));
            });
            row.addView(button);
        }
        return horizontalScroll(row);
    }

    private void showPantryMatches() {
        Set<String> available = pantryRepository.getAvailableIngredientNames();
        List<RecipeMatcher.Match> matches = RecipeMatcher.match(repository.getAllRecipes(), available);
        LinearLayout body = pageBody();
        body.addView(text("现有食材能做什么", 25, INK, true));
        body.addView(text("“充足”和“不多”会参与匹配，“用完”不会参与。", 13, MUTED, false), spaced(8));

        if (available.isEmpty()) {
            body.addView(emptyState("菜篮里还没有可用食材", "先添入食材，再来看看能做什么。"), spaced(18));
        } else if (matches.isEmpty()) {
            body.addView(emptyState("暂时没有合适的组合", "继续添几样主料，匹配结果会更丰富。"), spaced(18));
        } else {
            int canCook = 0;
            for (RecipeMatcher.Match match : matches) if (match.canCook()) canCook++;
            body.addView(text("可直接做 " + canCook + " 道 · 接近可做 " + (matches.size() - canCook) + " 道", 12, MUTED, false), spaced(12));
            for (RecipeMatcher.Match match : matches) body.addView(matchCard(match), spaced(10));
        }
        setPage("PANTRY_MATCHES", "食材匹配", this::showPantry, scroll(body), false);
    }

    private View matchCard(RecipeMatcher.Match match) {
        LinearLayout box = vertical();
        box.setPadding(dp(15), dp(14), dp(15), dp(13));
        box.setBackground(ripple(SURFACE, 18, Color.TRANSPARENT));
        box.setOnClickListener(v -> openRecipeDetail(match.recipe, "PANTRY_MATCHES"));
        LinearLayout title = new LinearLayout(this);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.addView(text(match.recipe.name, 18, INK, true), weighted());
        TextView state = text(match.canCook() ? "可以开做" : match.percent + "%", 11,
                match.canCook() ? JADE : CINNABAR, true);
        state.setPadding(dp(9), dp(5), dp(9), dp(5));
        state.setBackground(roundRect(match.canCook() ? JADE_LIGHT : CINNABAR_LIGHT, 12, Color.TRANSPARENT));
        title.addView(state);
        box.addView(title);
        box.addView(text(RecipeCategories.categoryFor(match.recipe) + " · " + match.recipe.minutes + " 分钟", 12, MUTED, false));
        if (!match.missing.isEmpty()) {
            LinearLayout missing = new LinearLayout(this);
            missing.setGravity(Gravity.CENTER_VERTICAL);
            missing.setPadding(0, dp(9), 0, 0);
            missing.addView(text("还缺：" + String.join("、", match.missing), 12, CINNABAR, false), weighted());
            Button add = textButton("加入清单", false);
            add.setTextColor(CINNABAR);
            add.setOnClickListener(v -> {
                repository.addShoppingItems(match.missing);
                toast("缺少食材已加入清单");
            });
            missing.addView(add);
            box.addView(missing);
        }
        return box;
    }

    private void showSpecials() {
        currentSpecialId = "";
        specialListView = null;
        specialAdapter = null;
        LinearLayout body = pageBody();
        body.addView(editorialText("特典菜谱", 25, INK, true));
        body.addView(text("云峰收录 150 道并持久记住位置，返回不再置顶。", 13, MUTED, false), spaced(14));
        SpecialReadingState fengProgress = specialReadingRepository.get("feng");
        for (SpecialCollection collection : specialCollections()) {
            LinearLayout card = vertical();
            card.setPadding(dp(20), dp(18), dp(20), dp(18));
            int tone = "ting".equals(collection.id) ? JADE : CINNABAR;
            card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
            card.setElevation(dp(2));
            TextView mark = text(collection.subtitle, 11, tone, true);
            mark.setLetterSpacing(0.1f);
            card.addView(mark);
            TextView title = editorialText(collection.title, 23, INK, true);
            title.setPadding(0, dp(8), 0, dp(6));
            card.addView(title);
            card.addView(text(collection.quote, 13, MUTED, false));
            if (!collection.recipes.isEmpty()) {
                String info = "feng".equals(collection.id) && fengProgress.hasAnchor()
                        ? String.format(java.util.Locale.ROOT, "上次看到 #%03d · %s",
                                fengProgress.lastRecipeIndex + 1, fengProgress.lastRecipeTitle)
                        : collection.recipes.size() + " 道收藏 · 按收藏顺序排列";
                TextView count = text(info, 12, tone, true);
                count.setPadding(0, dp(9), 0, 0);
                card.addView(count);
            }
            TextView enter = text("入席  ›", 13, tone, true);
            enter.setPadding(0, dp(12), 0, 0);
            card.addView(enter);
            card.setOnClickListener(v -> {
                if ("feng".equals(collection.id)) specialPulsePending = true;
                showSpecialDetail(collection);
            });
            MotionSpec.attachPress(card);
            body.addView(card, spaced(12));
        }
        setPage("SPECIALS", "特典", null, scroll(body), true);
    }

    private void showSpecialDetail(SpecialCollection collection) {
        currentSpecialId = collection.id;
        if (collection.recipes.isEmpty()) {
            LinearLayout page = pageBody();
            LinearLayout hero = vertical();
            hero.setPadding(dp(20), dp(20), dp(20), dp(18));
            hero.setBackground(roundRect(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
            hero.addView(text(collection.subtitle, 12, JADE, true));
            TextView title = editorialText(collection.title, 25, INK, true);
            title.setPadding(0, dp(8), 0, dp(6));
            hero.addView(title);
            hero.addView(text(collection.quote, 14, MUTED, false));
            page.addView(hero, spaced(16));
            page.addView(emptyState("尚待入席", "这一席静候后续成篇。"), spaced(22));
            setPage("SPECIAL_DETAIL", collection.title, this::showSpecials, scroll(page), false);
            return;
        }

        SpecialReadingState savedState = specialReadingRepository.get(collection.id);
        boolean wide = getResources().getConfiguration().screenWidthDp >= 600;
        boolean gridMode = savedState.gridMode;
        int columns = gridMode ? (wide ? 3 : 2) : (wide ? 2 : 1);

        FrameLayout host = new FrameLayout(this);
        LinearLayout page = vertical();
        page.setPadding(dp(16), dp(8), dp(16), 0);

        // Compact Top Toolbar (Count + Search + List/Grid Toggle)
        LinearLayout tools = new LinearLayout(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout headCopy = vertical();
        headCopy.addView(text(collection.recipes.size() + " 道收藏 · 外链返回不置顶", 12, MUTED, true));
        tools.addView(headCopy, weighted());

        ImageButton searchBtn = iconButton(R.drawable.ic_action_search, "搜索云峰菜谱", specialSearchOpen);
        searchBtn.setOnClickListener(v -> {
            saveCurrentSpecialScroll(false);
            specialSearchOpen = !specialSearchOpen;
            if (!specialSearchOpen) specialSearchQuery = "";
            showSpecialDetail(collection);
        });
        tools.addView(searchBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));

        ImageButton gridBtn = iconButton(R.drawable.ic_action_category,
                gridMode ? "切换到紧凑列表" : "切换到双列画廊", gridMode);
        gridBtn.setOnClickListener(v -> {
            saveCurrentSpecialScroll(false);
            SpecialReadingState cur = specialReadingRepository.get(collection.id);
            specialReadingRepository.save(cur.withGridMode(!gridMode, System.currentTimeMillis()), false);
            showSpecialDetail(collection);
        });
        tools.addView(gridBtn, new LinearLayout.LayoutParams(dp(48), dp(48)));
        page.addView(tools, spaced(6));

        // Optional Inline Search Box
        if (specialSearchOpen) {
            EditText searchBox = input("搜索菜名或 3 位序号，如 虾 / 048");
            searchBox.setSingleLine(true);
            searchBox.setText(specialSearchQuery);
            searchBox.setSelection(searchBox.length());
            searchBox.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    specialSearchQuery = s == null ? "" : s.toString();
                    if (specialAdapter != null) specialAdapter.applyFilter(specialSearchQuery);
                }
            });
            page.addView(searchBox, spaced(8));
        }

        // Resume Orientation Ribbon
        if (savedState.hasAnchor()) {
            LinearLayout ribbon = new LinearLayout(this);
            ribbon.setGravity(Gravity.CENTER_VERTICAL);
            ribbon.setPadding(dp(12), dp(7), dp(8), dp(7));
            ribbon.setBackground(roundRect(CINNABAR_LIGHT, 14, Color.TRANSPARENT));
            TextView rLabel = text(String.format(java.util.Locale.ROOT,
                    "上次看到 #%03d · %s", savedState.lastRecipeIndex + 1, savedState.lastRecipeTitle),
                    12, CINNABAR, true);
            rLabel.setMaxLines(1);
            rLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
            ribbon.addView(rLabel, weighted());
            Button jump = textButton("回到此处", true);
            jump.setTextSize(11);
            jump.setMinHeight(dp(36));
            jump.setTextColor(CINNABAR);
            jump.setPadding(dp(10), dp(4), dp(10), dp(4));
            jump.setBackground(ripple(SURFACE, 99, Color.TRANSPARENT));
            jump.setOnClickListener(v -> jumpToSpecialAnchor(collection.id));
            ribbon.addView(jump);
            page.addView(ribbon, spaced(8));
        }

        specialListView = new RecyclerView(this);
        GridLayoutManager layoutManager = new GridLayoutManager(this, columns);
        specialListView.setLayoutManager(layoutManager);
        specialListView.setClipToPadding(false);
        specialListView.setPadding(0, dp(2), 0, dp(76));
        specialAdapter = new SpecialRecipeAdapter(collection.id, collection.recipes,
                savedState.lastRecipeId, gridMode);
        if (!specialSearchQuery.isEmpty()) specialAdapter.applyFilter(specialSearchQuery);
        specialListView.setAdapter(specialAdapter);
        specialListView.setItemAnimator(null);
        specialListView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE && specialSearchQuery.isEmpty()) {
                    saveCurrentSpecialScroll(false);
                }
            }
        });
        page.addView(specialListView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        host.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Floating Quick Anchor + Back-To-Top Capsule
        LinearLayout capsule = new LinearLayout(this);
        capsule.setOrientation(LinearLayout.HORIZONTAL);
        if (savedState.hasAnchor()) {
            Button toAnchor = textButton(String.format(java.util.Locale.ROOT,
                    "定位 #%03d", savedState.lastRecipeIndex + 1), true);
            toAnchor.setTextSize(11);
            toAnchor.setTextColor(CINNABAR);
            toAnchor.setMinHeight(dp(40));
            toAnchor.setPadding(dp(12), dp(6), dp(12), dp(6));
            toAnchor.setBackground(ripple(SURFACE, 99, CARD_STROKE));
            toAnchor.setElevation(dp(8));
            toAnchor.setOnClickListener(v -> jumpToSpecialAnchor(collection.id));
            capsule.addView(toAnchor);
            addGap(capsule, 7);
        }
        Button toTop = textButton("↑ 顶部", true);
        toTop.setTextSize(11);
        toTop.setTextColor(INK);
        toTop.setMinHeight(dp(40));
        toTop.setPadding(dp(12), dp(6), dp(12), dp(6));
        toTop.setBackground(ripple(SURFACE, 99, CARD_STROKE));
        toTop.setElevation(dp(8));
        toTop.setOnClickListener(v -> {
            if (specialListView != null) specialListView.smoothScrollToPosition(0);
        });
        capsule.addView(toTop);
        FrameLayout.LayoutParams capLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        capLp.setMargins(0, 0, dp(16), dp(16));
        host.addView(capsule, capLp);

        setPage("SPECIAL_DETAIL", collection.title, this::showSpecials, host, false);

        if (specialSearchQuery.isEmpty()) {
            restoreSpecialScrollPosition(collection.id, specialPulsePending);
            specialPulsePending = false;
        }
    }

    private void saveCurrentSpecialScroll(boolean synchronous) {
        if (currentSpecialId.isEmpty() || specialListView == null
                || !(specialListView.getLayoutManager() instanceof LinearLayoutManager)) return;
        LinearLayoutManager layout = (LinearLayoutManager) specialListView.getLayoutManager();
        int position = layout.findFirstVisibleItemPosition();
        if (position < 0) return;
        View first = layout.findViewByPosition(position);
        int offset = first == null ? 0 : first.getTop() - specialListView.getPaddingTop();
        SpecialReadingState cur = specialReadingRepository.get(currentSpecialId);
        specialReadingRepository.save(cur.withScroll(position, offset, System.currentTimeMillis()), synchronous);
    }

    private void restoreSpecialScrollPosition(String specialId, boolean pulseAnchor) {
        if (specialListView == null || specialAdapter == null || specialAdapter.getItemCount() == 0) return;
        SpecialReadingState state = specialReadingRepository.get(specialId);
        specialListView.post(() -> {
            if (specialListView == null || !(specialListView.getLayoutManager() instanceof LinearLayoutManager)) return;
            LinearLayoutManager lm = (LinearLayoutManager) specialListView.getLayoutManager();
            if (state.hasScrollPosition()) {
                int pos = Math.min(state.position, specialAdapter.getItemCount() - 1);
                lm.scrollToPositionWithOffset(pos, state.offsetPx);
            } else if (state.hasAnchor()) {
                int pos = Math.min(state.lastRecipeIndex, specialAdapter.getItemCount() - 1);
                lm.scrollToPositionWithOffset(pos, dp(48));
            }
            if (pulseAnchor && state.hasAnchor()) {
                specialListView.postDelayed(() -> pulseAnchorCard(state.lastRecipeId), 120L);
            }
        });
    }

    private void jumpToSpecialAnchor(String specialId) {
        SpecialReadingState state = specialReadingRepository.get(specialId);
        if (!state.hasAnchor() || specialListView == null || specialAdapter == null) return;
        if (!specialSearchQuery.isEmpty()) {
            specialSearchQuery = "";
            specialSearchOpen = false;
            SpecialCollection col = findSpecialCollection(specialId);
            if (col != null) {
                specialPulsePending = true;
                showSpecialDetail(col);
                return;
            }
        }
        int targetPos = Math.min(state.lastRecipeIndex, Math.max(0, specialAdapter.getItemCount() - 1));
        if (specialListView.getLayoutManager() instanceof LinearLayoutManager) {
            ((LinearLayoutManager) specialListView.getLayoutManager())
                    .scrollToPositionWithOffset(targetPos, dp(56));
        }
        specialListView.postDelayed(() -> pulseAnchorCard(state.lastRecipeId), 120L);
    }

    private void pulseAnchorCard(String recipeId) {
        if (specialListView == null || specialAdapter == null || recipeId == null || recipeId.isEmpty()) return;
        int pos = specialAdapter.findVisiblePosition(recipeId);
        if (pos < 0) return;
        RecyclerView.ViewHolder vh = specialListView.findViewHolderForAdapterPosition(pos);
        if (vh instanceof SpecialRecipeViewHolder) {
            MotionSpec.anchorPulse(((SpecialRecipeViewHolder) vh).card);
        }
    }

    private List<SpecialCollection> specialCollections() {
        return Arrays.asList(
                new SpecialCollection("ting", "婷馔清欢", "四时特典", "人间有味，四时清欢。", Collections.emptyList()),
                new SpecialCollection("feng", "楚天云岫 · 云峰特典", "云峰特典", "楚水有味，云峰藏香。", yunfengRecipes())
        );
    }

    private List<SpecialRecipe> yunfengRecipes() {
        if (yunfengRecipes == null) {
            yunfengRecipes = SpecialRecipeCatalog.load(this, R.raw.yunfeng_special);
        }
        return yunfengRecipes;
    }

    private SpecialCollection findSpecialCollection(String id) {
        for (SpecialCollection collection : specialCollections()) {
            if (collection.id.equals(id)) return collection;
        }
        return null;
    }

    private void openSpecialRecipe(String specialId, SpecialRecipe recipe, int originalIndex) {
        if (!SpecialRecipe.isAllowedRecipeUrl(recipe.sourceUrl)) {
            toast("原菜谱链接不可用");
            return;
        }
        int pos = Math.max(0, originalIndex);
        int offset = 0;
        if (specialListView != null && specialListView.getLayoutManager() instanceof LinearLayoutManager) {
            LinearLayoutManager lm = (LinearLayoutManager) specialListView.getLayoutManager();
            int firstPos = lm.findFirstVisibleItemPosition();
            if (firstPos >= 0) {
                pos = firstPos;
                View firstView = lm.findViewByPosition(firstPos);
                offset = firstView == null ? 0 : firstView.getTop() - specialListView.getPaddingTop();
            }
        }
        SpecialReadingState cur = specialReadingRepository.get(specialId);
        specialReadingRepository.save(cur.withAnchor(pos, offset, recipe.id, originalIndex,
                recipe.title, System.currentTimeMillis()), true);
        returningFromExternalSpecial = true;
        if (specialAdapter != null) specialAdapter.updateAnchor(recipe.id);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(recipe.sourceUrl)));
        } catch (ActivityNotFoundException ignored) {
            returningFromExternalSpecial = false;
            toast("没有可打开网页的应用");
        }
    }

    private void showShoppingList() {
        List<String> allItems = repository.getShoppingItems();
        shoppingChecked.retainAll(allItems);
        List<String> todo = new ArrayList<>();
        List<String> bought = new ArrayList<>();
        for (String item : allItems) {
            if (shoppingChecked.contains(item)) bought.add(item);
            else todo.add(item);
        }

        FrameLayout host = new FrameLayout(this);
        LinearLayout body = pageBody();
        if (!bought.isEmpty()) body.setPadding(dp(16), dp(18), dp(16), dp(96));

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout words = vertical();
        words.addView(editorialText("采购清单", 24, INK, true));
        words.addView(text("按超市货架自动归类 · 轻点划掉零弹窗", 12, MUTED, false));
        heading.addView(words, weighted());
        Button add = primaryButton("＋ 记一样");
        add.setOnClickListener(v -> showAddShoppingDialog());
        heading.addView(add);
        body.addView(heading, spaced(14));

        if (allItems.isEmpty()) {
            body.addView(emptyState("清单空空的", "从菜谱一键加入缺料，或手动记下一样。"), spaced(16));
        } else {
            if (todo.isEmpty()) {
                body.addView(emptyState("待买项已全部划掉", "点下方按钮一键补货放入菜篮。"), spaced(12));
            } else {
                Map<String, List<String>> grouped = ShoppingCategorizer.group(todo);
                for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
                    body.addView(shoppingShelfCard(entry.getKey(), entry.getValue(), false), spaced(10));
                }
            }

            if (!bought.isEmpty()) {
                body.addView(text("已买到 · " + bought.size() + " 项（点击可撤销勾选）", 12, MUTED, true), spaced(8));
                body.addView(shoppingShelfCard("", bought, true), spaced(12));
            }

            Button clear = textButton("清空采购清单", false);
            clear.setTextColor(CINNABAR);
            clear.setOnClickListener(v -> dialogBuilder()
                    .setTitle("清空清单")
                    .setMessage("确定移除全部采购项目吗？")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("清空", (d, w) -> {
                        repository.clearShoppingList();
                        shoppingChecked.clear();
                        showShoppingList();
                    }).show());
            body.addView(clear, spaced(14));
        }
        host.addView(scroll(body), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        if (!bought.isEmpty()) {
            LinearLayout batchBar = new LinearLayout(this);
            batchBar.setGravity(Gravity.CENTER_VERTICAL);
            batchBar.setPadding(dp(16), dp(11), dp(12), dp(11));
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[] { HERO_START, HERO_END });
            bg.setCornerRadius(dp(18));
            batchBar.setBackground(bg);
            batchBar.setElevation(dp(10));
            batchBar.addView(text("已买到 " + bought.size() + " 项", 13, HERO_INK, true), weighted());
            Button restock = textButton("一键放入菜篮 →", true);
            restock.setTextSize(12);
            restock.setTextColor(HERO_CTA_FG);
            restock.setMinHeight(dp(40));
            restock.setPadding(dp(13), dp(6), dp(13), dp(6));
            restock.setBackground(ripple(HERO_CTA_BG, 12, Color.TRANSPARENT));
            restock.setOnClickListener(v -> batchRestockCheckedItems(new ArrayList<>(bought)));
            batchBar.addView(restock);

            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
            blp.setMargins(dp(14), 0, dp(14), dp(12));
            host.addView(batchBar, blp);
        }

        setPage("SHOPPING", "清单", null, host, true);
    }

    private View shoppingShelfCard(String shelfTitle, List<String> items, boolean bought) {
        LinearLayout card = vertical();
        card.setPadding(dp(14), dp(10), dp(10), dp(4));
        card.setBackground(roundRect(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
        card.setElevation(dp(bought ? 0 : 2));
        if (bought) card.setAlpha(0.75f);
        if (!shelfTitle.isEmpty()) {
            TextView head = text(shelfTitle, 12, JADE, true);
            head.setPadding(0, 0, 0, dp(4));
            card.addView(head);
        }
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(9), 0, dp(9));
            TextView box = text(bought ? "✓" : "", 12, ON_ACCENT, true);
            box.setGravity(Gravity.CENTER);
            box.setBackground(roundRect(bought ? JADE : Color.TRANSPARENT, 7, JADE));
            LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(dp(22), dp(22));
            boxLp.rightMargin = dp(11);
            row.addView(box, boxLp);

            TextView name = text(item, 15, bought ? MUTED : INK, !bought);
            if (bought) name.setPaintFlags(name.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            row.addView(name, weighted());

            Button remove = textButton("移除", false);
            remove.setTextSize(12);
            remove.setTextColor(MUTED);
            remove.setOnClickListener(v -> {
                shoppingChecked.remove(item);
                repository.removeShoppingItem(item);
                showShoppingList();
            });
            row.addView(remove);

            row.setContentDescription((bought ? "已买到：" : "待买：") + item + "，点击切换勾选");
            row.setOnClickListener(v -> {
                if (!shoppingChecked.add(item)) shoppingChecked.remove(item);
                showShoppingList();
            });
            card.addView(row);
            if (i < items.size() - 1) {
                View sep = new View(this);
                sep.setBackgroundColor(LINE);
                card.addView(sep, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
        return card;
    }

    private void batchRestockCheckedItems(List<String> bought) {
        if (bought.isEmpty()) return;
        lastRestockedSnapshot = new ArrayList<>(bought);
        for (String item : bought) {
            pantryRepository.addOrRestock(item, "", "");
            repository.removeShoppingItem(item);
            shoppingChecked.remove(item);
        }
        showShoppingList();
        showActionSnackbar("已将 " + bought.size() + " 项补货放入菜篮", "撤销", () -> {
            if (lastRestockedSnapshot.isEmpty()) return;
            repository.addShoppingItems(lastRestockedSnapshot);
            shoppingChecked.addAll(lastRestockedSnapshot);
            lastRestockedSnapshot.clear();
            showShoppingList();
        });
    }

    private void showAddShoppingDialog() {
        EditText input = input("食材名称");
        LinearLayout wrap = dialogBody();
        wrap.addView(input);
        AlertDialog dialog = dialogBuilder()
                .setTitle("添加采购项目")
                .setView(wrap)
                .setNegativeButton("取消", null)
                .setPositiveButton("添加", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty()) { input.setError("请输入食材"); return; }
            repository.addShoppingItems(Collections.singletonList(value));
            dialog.dismiss();
            showShoppingList();
        }));
        dialog.show();
    }

    private void showRecipeForm(Recipe existing) {
        formCollectionId = currentCollectionId;
        currentRecipeId = existing == null ? "" : existing.id;
        formExisting = existing;
        formSaved = false;
        formCategory = existing == null ? RecipeCategories.STIR_FRY : RecipeCategories.categoryFor(existing);
        formCuisine = existing == null ? RecipeCuisines.HOME_FUSION : RecipeCuisines.normalize(existing.cuisine);
        LinearLayout body = pageBody();
        body.addView(text(existing == null ? "新建菜谱" : "编辑菜谱", 25, INK, true));
        body.addView(text("每行一项，名称与用量用“|”分开。", 13, MUTED, false), spaced(12));

        formName = input("例如：番茄炒鸡蛋");
        formName.setText(existing == null ? "" : existing.name);
        body.addView(labeled("菜名", formName), spaced(8));

        body.addView(text("菜系", 12, MUTED, true));
        String[] cuisineHolder = {formCuisine};
        View cuisineChoices = choiceRow(RecipeCuisines.editable().toArray(new String[0]), cuisineHolder);
        body.addView(cuisineChoices, spaced(10));

        body.addView(text("烹饪方式", 12, MUTED, true));
        String[] categoryHolder = {formCategory};
        View categoryChoices = choiceRow(RecipeCategories.editable().toArray(new String[0]), categoryHolder);
        body.addView(categoryChoices, spaced(10));

        LinearLayout meta = new LinearLayout(this);
        meta.setOrientation(LinearLayout.HORIZONTAL);
        formFlavor = input("口味");
        formFlavor.setText(existing == null ? "家常" : existing.flavor);
        meta.addView(formFlavor, weighted());
        addGap(meta, 8);
        formDifficulty = input("难度");
        formDifficulty.setText(existing == null ? "简单" : existing.difficulty);
        meta.addView(formDifficulty, weighted());
        body.addView(labeled("口味与难度", meta), spaced(8));

        LinearLayout numbers = new LinearLayout(this);
        numbers.setOrientation(LinearLayout.HORIZONTAL);
        formMinutes = input("分钟");
        formMinutes.setInputType(InputType.TYPE_CLASS_NUMBER);
        formMinutes.setText(existing == null ? "20" : String.valueOf(existing.minutes));
        numbers.addView(formMinutes, weighted());
        addGap(numbers, 8);
        formServings = input("人份");
        formServings.setInputType(InputType.TYPE_CLASS_NUMBER);
        formServings.setText(existing == null ? "2" : String.valueOf(existing.servings));
        numbers.addView(formServings, weighted());
        body.addView(labeled("时间与份量", numbers), spaced(8));

        LinearLayout quickIngRow = new LinearLayout(this);
        quickIngRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText quickIngName = input("食材名");
        EditText quickIngAmt = input("用量");
        Button quickIngAdd = outlineButton("＋ 添一行");
        quickIngRow.addView(quickIngName, weighted());
        addGap(quickIngRow, 6);
        quickIngRow.addView(quickIngAmt, weighted());
        addGap(quickIngRow, 6);
        quickIngRow.addView(quickIngAdd);
        body.addView(labeled("快捷添主料（免手打竖线）", quickIngRow), spaced(8));

        formMainIngredients = area("番茄 | 2个\n鸡蛋 | 3个", 5);
        formMainIngredients.setText(existing == null ? "" : ingredientsForEdit(existing, false));
        quickIngAdd.setOnClickListener(v -> {
            String n = quickIngName.getText().toString().trim();
            if (n.isEmpty()) { quickIngName.setError("填写食材"); return; }
            String amt = quickIngAmt.getText().toString().trim();
            String line = n + " | " + (amt.isEmpty() ? "适量" : amt);
            String cur = formMainIngredients.getText().toString().trim();
            formMainIngredients.setText(cur.isEmpty() ? line : cur + "\n" + line);
            quickIngName.setText("");
            quickIngAmt.setText("");
            quickIngName.requestFocus();
        });
        body.addView(labeled("主要食材", formMainIngredients), spaced(8));

        formStaples = area("盐 | 适量\n食用油 | 适量", 4);
        formStaples.setText(existing == null ? "" : ingredientsForEdit(existing, true));
        body.addView(labeled("常备调料", formStaples), spaced(8));

        formSteps = area("切配食材\n热锅下油\n翻炒并调味", 6);
        formSteps.setText(existing == null ? "" : String.join("\n", existing.steps));
        body.addView(labeled("制作步骤", formSteps), spaced(8));

        formTips = area("可选的小提示", 3);
        formTips.setText(existing == null ? "" : existing.tips);
        body.addView(labeled("小提示", formTips), spaced(10));

        Button save = primaryButton("保存菜谱");
        save.setOnClickListener(v -> {
            formCuisine = cuisineHolder[0];
            formCategory = categoryHolder[0];
            saveForm();
        });
        body.addView(save, spaced(18));
        formInitialSignature = formSignature(cuisineHolder[0], categoryHolder[0]);
        setPage("FORM", existing == null ? "新建菜谱" : "编辑菜谱",
                () -> leaveForm(cuisineHolder[0], categoryHolder[0]), scroll(body), false);
    }

    private void saveForm() {
        String name = formName.getText().toString().trim();
        if (name.isEmpty()) { formName.setError("请填写菜名"); return; }
        int minutes = positiveInt(formMinutes, "请填写有效时间");
        int servings = positiveInt(formServings, "请填写有效份量");
        if (minutes <= 0 || servings <= 0) return;
        List<Ingredient> ingredients = new ArrayList<>();
        ingredients.addAll(parseIngredients(formMainIngredients.getText().toString(), false));
        ingredients.addAll(parseIngredients(formStaples.getText().toString(), true));
        if (ingredients.isEmpty()) { formMainIngredients.setError("至少填写一种食材"); return; }
        List<String> steps = parseLines(formSteps.getText().toString());
        if (steps.isEmpty()) { formSteps.setError("至少填写一个步骤"); return; }

        Recipe recipe = new Recipe(
                formExisting == null ? "" : formExisting.id,
                name,
                formCategory,
                formCuisine,
                valueOr(formFlavor, "家常"),
                valueOr(formDifficulty, "简单"),
                minutes,
                servings,
                ingredients,
                steps,
                formTips.getText().toString().trim(),
                true
        );
        repository.saveCustomRecipe(recipe);
        formSaved = true;
        if (!formCollectionId.isEmpty()) {
            RecipeCollection collection = collectionRepository.findById(formCollectionId);
            if (collection != null) {
                List<Recipe> recipes = new ArrayList<>(collection.recipes);
                boolean replaced = false;
                for (int i = 0; i < recipes.size(); i++) {
                    if (recipes.get(i).id.equals(recipe.id)) {
                        recipes.set(i, recipe);
                        replaced = true;
                        break;
                    }
                }
                if (!replaced) recipes.add(recipe);
                RecipeCollection changed = collection.withRecipes(
                        recipes, collection.revision, System.currentTimeMillis());
                collectionRepository.saveCollection(changed);
                syncRecipeCollectionChange(changed, recipe, "菜谱已保存并同步");
                return;
            }
        }
        toast("菜谱已保存在本机");
        openRecipeDetail(repository.findById(recipe.id), "RECIPES");
    }

    private void leaveForm(String cuisine, String category) {
        if (formSaved || formInitialSignature.equals(formSignature(cuisine, category))) {
            if (formExisting != null) showRecipeDetail(repository.findById(formExisting.id));
            else returnFromRecipeForm();
            return;
        }
        dialogBuilder()
                .setTitle("放弃未保存内容？")
                .setMessage("返回后，本次修改不会保留。")
                .setNegativeButton("继续编辑", null)
                .setPositiveButton("放弃", (d, w) -> {
                    if (formExisting != null) showRecipeDetail(repository.findById(formExisting.id));
                    else returnFromRecipeForm();
                }).show();
    }

    private void returnFromRecipeForm() {
        RecipeCollection collection = formCollectionId.isEmpty()
                ? null : collectionRepository.findById(formCollectionId);
        if (collection == null) showRecipes(RecipeBrowseState.SCOPE_ALL);
        else showCollectionRecipes(collection);
    }

    private String formSignature(String cuisine, String category) {
        if (formName == null) return "";
        return cuisine + "|" + category + "|" + formName.getText() + "|" + formFlavor.getText() + "|" + formDifficulty.getText()
                + "|" + formMinutes.getText() + "|" + formServings.getText() + "|" + formMainIngredients.getText()
                + "|" + formStaples.getText() + "|" + formSteps.getText() + "|" + formTips.getText();
    }

    private String ingredientsForEdit(Recipe recipe, boolean staple) {
        List<String> lines = new ArrayList<>();
        for (Ingredient ingredient : recipe.ingredients) {
            if (ingredient.staple == staple) lines.add(ingredient.name + " | " + ingredient.amount);
        }
        return String.join("\n", lines);
    }

    private List<Ingredient> parseIngredients(String raw, boolean staple) {
        List<Ingredient> result = new ArrayList<>();
        for (String line : parseLines(raw)) {
            String[] parts = line.split("[|｜]", 2);
            String name = parts[0].trim();
            String amount = parts.length > 1 ? parts[1].trim() : "适量";
            if (!name.isEmpty()) result.add(new Ingredient(name, amount.isEmpty() ? "适量" : amount, staple));
        }
        return result;
    }

    private List<String> parseLines(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) return result;
        for (String line : raw.split("\\r?\\n")) {
            String value = line.trim();
            if (!value.isEmpty()) result.add(value);
        }
        return result;
    }

    private int positiveInt(EditText field, String error) {
        try {
            int value = Integer.parseInt(field.getText().toString().trim());
            if (value > 0) return value;
        } catch (Exception ignored) { }
        field.setError(error);
        return -1;
    }

    private String valueOr(EditText field, String fallback) {
        String value = field.getText().toString().trim();
        return value.isEmpty() ? fallback : value;
    }

    private boolean isThisWeek(long time) {
        if (time <= 0) return false;
        Calendar start = Calendar.getInstance();
        int day = start.get(Calendar.DAY_OF_WEEK);
        int offset = day == Calendar.SUNDAY ? 6 : day - Calendar.MONDAY;
        start.add(Calendar.DAY_OF_MONTH, -offset);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return time >= start.getTimeInMillis();
    }

    private List<String> pantryCategories() {
        return Arrays.asList("肉禽", "水鲜", "蛋豆", "时蔬", "谷物", "水果", "调料", "其他");
    }

    private String pantrySymbol(String category) {
        if ("肉禽".equals(category)) return "肉";
        if ("水鲜".equals(category)) return "鲜";
        if ("蛋豆".equals(category)) return "豆";
        if ("时蔬".equals(category)) return "蔬";
        if ("谷物".equals(category)) return "谷";
        if ("水果".equals(category)) return "果";
        if ("调料".equals(category)) return "味";
        return "余";
    }

    private int categoryTone(String category) {
        if (RecipeCategories.SOUP.equals(category) || RecipeCategories.STEAM.equals(category)
                || "水鲜".equals(category) || "时蔬".equals(category)) return JADE;
        if (RecipeCategories.STIR_FRY.equals(category) || RecipeCategories.STEW.equals(category)
                || RecipeCategories.GRILL.equals(category) || "肉禽".equals(category)
                || "蛋豆".equals(category)) return CINNABAR;
        if (RecipeCategories.COLD.equals(category) || RecipeCategories.AIR_FRYER.equals(category)
                || RecipeCategories.STAPLE.equals(category) || RecipeCategories.BAKING.equals(category)
                || "水果".equals(category) || "谷物".equals(category) || "调料".equals(category)) return GOLD;
        return MUTED;
    }

    private int softTone(int tone) { return mixColor(tone, SURFACE, 0.82f); }

    private int statusTone(String status) {
        if (PantryItem.STATUS_EMPTY.equals(status)) return MUTED;
        if (PantryItem.STATUS_LOW.equals(status)) return CINNABAR;
        return JADE;
    }

    private int statusSoft(String status) {
        if (PantryItem.STATUS_EMPTY.equals(status)) return mixColor(SURFACE, MUTED, 0.12f);
        if (PantryItem.STATUS_LOW.equals(status)) return CINNABAR_LIGHT;
        return JADE_LIGHT;
    }

    private LinearLayout pageBody() {
        LinearLayout body = vertical();
        body.setPadding(dp(16), dp(18), dp(16), dp(28));
        return body;
    }

    private LinearLayout dialogBody() {
        LinearLayout body = vertical();
        body.setPadding(dp(22), dp(8), dp(22), dp(8));
        return body;
    }

    private AlertDialog.Builder dialogBuilder() {
        int style = darkTheme
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert;
        return new AlertDialog.Builder(this, style);
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setLineSpacing(0f, 1.16f);
        view.setTypeface(Typeface.create("sans", bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private TextView sectionTitle(String value) {
        TextView view = text(value, 17, INK, true);
        view.setPadding(0, dp(4), 0, dp(8));
        return view;
    }

    private EditText input(String hint) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setTextSize(15);
        field.setTextColor(INK);
        field.setHintTextColor(MUTED);
        field.setSingleLine(false);
        field.setMinHeight(dp(48));
        field.setPadding(dp(13), dp(11), dp(13), dp(11));
        field.setBackground(roundRect(SURFACE, 14, LINE));
        return field;
    }

    private EditText area(String hint, int lines) {
        EditText field = input(hint);
        field.setGravity(Gravity.TOP);
        field.setMinLines(lines);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        return field;
    }

    private View labeled(String label, View field) {
        LinearLayout box = vertical();
        TextView title = text(label, 12, MUTED, true);
        title.setPadding(0, 0, 0, dp(6));
        box.addView(title);
        box.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    private Button primaryButton(String label) {
        Button button = textButton(label, true);
        button.setTextColor(ON_ACCENT);
        button.setTextSize(14);
        button.setPadding(dp(14), dp(9), dp(14), dp(9));
        button.setBackground(ripple(JADE, 14, Color.TRANSPARENT));
        return button;
    }

    private Button outlineButton(String label) {
        Button button = textButton(label, true);
        button.setTextColor(CONTROL_INK);
        button.setTextSize(13);
        button.setPadding(dp(12), dp(9), dp(12), dp(9));
        button.setBackground(ripple(SURFACE, 14, CONTROL_LINE));
        return button;
    }

    private Button textButton(String label, boolean bold) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setTextColor(INK);
        button.setTypeface(Typeface.create("sans", bold ? Typeface.BOLD : Typeface.NORMAL));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(48));
        button.setMinWidth(0);
        button.setPadding(dp(10), dp(7), dp(10), dp(7));
        button.setBackgroundColor(Color.TRANSPARENT);
        MotionSpec.attachPress(button);
        return button;
    }

    private ImageButton iconButton(int iconRes, String description, boolean selected) {
        ImageButton button = new ImageButton(this);
        button.setImageResource(iconRes);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setMinimumWidth(dp(48));
        button.setMinimumHeight(dp(48));
        button.setContentDescription(description);
        button.setTooltipText(description);
        styleIconButton(button, selected);
        MotionSpec.attachPress(button);
        return button;
    }

    private void styleIconButton(ImageButton button, boolean selected) {
        if (button == null) return;
        button.setImageTintList(ColorStateList.valueOf(selected ? CONTROL_INK : MUTED));
        button.setBackground(ripple(selected ? CONTROL_SOFT : SURFACE, 14, CONTROL_LINE));
        button.setSelected(selected);
    }

    private Button filterChip(String label, boolean selected, Runnable action) {
        Button button = textButton(label, selected);
        button.setTextSize(12);
        button.setOnClickListener(v -> action.run());
        styleFilterChip(button, selected);
        button.setContentDescription((selected ? "已选择：" : "选择：") + label);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48));
        params.rightMargin = dp(7);
        button.setLayoutParams(params);
        return button;
    }

    private void styleFilterChip(Button button, boolean selected) {
        button.setTypeface(Typeface.create("sans", selected ? Typeface.BOLD : Typeface.NORMAL));
        button.setTextColor(selected ? CONTROL_INK : MUTED);
        button.setBackground(ripple(selected ? CONTROL_SOFT : SURFACE, 14, selected ? JADE : CONTROL_LINE));
        button.setContentDescription((selected ? "已选择：" : "选择：") + button.getText());
    }

    private LinearLayout horizontalChipRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private HorizontalScrollView horizontalScroll(View child) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(false);
        scroll.addView(child);
        return scroll;
    }

    private ScrollView scroll(View child) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        scroll.addView(child, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private View emptyState(String title, String note) {
        LinearLayout box = vertical();
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(20), dp(30), dp(20), dp(30));
        box.setBackground(roundRect(SURFACE, 19, Color.TRANSPARENT));
        box.addView(text("·", 30, GOLD, true));
        TextView heading = text(title, 17, INK, true);
        heading.setGravity(Gravity.CENTER);
        box.addView(heading);
        if (note != null && !note.isEmpty()) {
            TextView desc = text(note, 13, MUTED, false);
            desc.setGravity(Gravity.CENTER);
            desc.setPadding(0, dp(7), 0, 0);
            box.addView(desc);
        }
        return box;
    }

    private Drawable roundRect(int fill, float radiusDp, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (stroke != Color.TRANSPARENT) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private Drawable ripple(int fill, float radiusDp, int stroke) {
        Drawable content = roundRect(fill, radiusDp, stroke);
        return new RippleDrawable(ColorStateList.valueOf(Color.argb(35, 23, 58, 53)), content, null);
    }

    private int mixColor(int first, int second, float secondAmount) {
        float firstAmount = 1f - secondAmount;
        return Color.rgb(
                Math.round(Color.red(first) * firstAmount + Color.red(second) * secondAmount),
                Math.round(Color.green(first) * firstAmount + Color.green(second) * secondAmount),
                Math.round(Color.blue(first) * firstAmount + Color.blue(second) * secondAmount)
        );
    }

    private LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private LinearLayout.LayoutParams spaced(int bottomDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(bottomDp);
        return params;
    }

    private void addGap(LinearLayout parent, int widthDp) {
        View gap = new View(this);
        parent.addView(gap, new LinearLayout.LayoutParams(dp(widthDp), 1));
    }

    private void addFlexSpacer(LinearLayout parent) {
        android.widget.Space spacer = new android.widget.Space(this);
        parent.addView(spacer, new LinearLayout.LayoutParams(0, 0, 1f));
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private static String safe(String value) { return value == null ? "" : value; }

    private final class SpecialRecipeAdapter extends RecyclerView.Adapter<SpecialRecipeViewHolder> {
        private final String specialId;
        private final List<SpecialRecipe> allItems;
        private final List<Integer> visibleOriginalIndices = new ArrayList<>();
        private String anchorRecipeId;
        private final boolean gridMode;

        SpecialRecipeAdapter(String specialId, List<SpecialRecipe> items, String anchorRecipeId, boolean gridMode) {
            this.specialId = specialId;
            this.allItems = new ArrayList<>(items);
            this.anchorRecipeId = anchorRecipeId == null ? "" : anchorRecipeId;
            this.gridMode = gridMode;
            for (int i = 0; i < allItems.size(); i++) visibleOriginalIndices.add(i);
            setHasStableIds(true);
        }

        void applyFilter(String query) {
            visibleOriginalIndices.clear();
            String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
            for (int i = 0; i < allItems.size(); i++) {
                SpecialRecipe r = allItems.get(i);
                String padded = String.format(java.util.Locale.ROOT, "%03d", i + 1);
                if (q.isEmpty() || r.title.toLowerCase(java.util.Locale.ROOT).contains(q) || padded.contains(q)) {
                    visibleOriginalIndices.add(i);
                }
            }
            notifyDataSetChanged();
        }

        void updateAnchor(String recipeId) {
            String next = recipeId == null ? "" : recipeId;
            if (Objects.equals(anchorRecipeId, next)) return;
            anchorRecipeId = next;
            notifyDataSetChanged();
        }

        int findVisiblePosition(String recipeId) {
            for (int i = 0; i < visibleOriginalIndices.size(); i++) {
                if (Objects.equals(allItems.get(visibleOriginalIndices.get(i)).id, recipeId)) return i;
            }
            return -1;
        }

        @Override
        public long getItemId(int position) {
            int orig = visibleOriginalIndices.get(position);
            return stableRecipeId("special-" + allItems.get(orig).id);
        }

        @Override
        public SpecialRecipeViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            FrameLayout container = new FrameLayout(MainActivity.this);
            int side = gridMode ? dp(4) : 0;
            container.setPadding(side, 0, side, dp(10));
            container.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setOrientation(gridMode ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            card.setGravity(gridMode ? Gravity.TOP : Gravity.CENTER_VERTICAL);
            card.setPadding(dp(10), dp(10), dp(12), dp(10));
            card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, CARD_STROKE));
            card.setElevation(dp(2));
            card.setClipToOutline(true);
            MotionSpec.attachPress(card);

            ImageView cover = new ImageView(MainActivity.this);
            cover.setBackground(roundRect(CONTROL_SOFT, 13, Color.TRANSPARENT));
            cover.setClipToOutline(true);
            cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (gridMode) {
                card.addView(cover, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(116)));
            } else {
                card.addView(cover, new LinearLayout.LayoutParams(dp(72), dp(72)));
            }

            LinearLayout copy = vertical();
            copy.setPadding(gridMode ? dp(2) : dp(12), gridMode ? dp(8) : 0, 0, 0);
            LinearLayout topRow = new LinearLayout(MainActivity.this);
            topRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView order = text("", 11, CINNABAR, true);
            topRow.addView(order, weighted());
            TextView anchorBadge = text("上次查看", 10, CINNABAR, true);
            anchorBadge.setPadding(dp(7), dp(2), dp(7), dp(2));
            anchorBadge.setBackground(roundRect(CINNABAR_LIGHT, 99, Color.TRANSPARENT));
            anchorBadge.setVisibility(View.GONE);
            topRow.addView(anchorBadge);
            copy.addView(topRow);

            TextView title = editorialText("", gridMode ? 14 : 16, INK, true);
            title.setMaxLines(2);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            title.setPadding(0, dp(3), 0, dp(4));
            copy.addView(title);
            TextView source = text("下厨房原菜谱 ›", 11, JADE, true);
            copy.addView(source);

            if (gridMode) card.addView(copy);
            else card.addView(copy, weighted());

            container.addView(card, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            return new SpecialRecipeViewHolder(container, card, cover, order, title, anchorBadge);
        }

        @Override
        public void onBindViewHolder(SpecialRecipeViewHolder holder, int position) {
            int orig = visibleOriginalIndices.get(position);
            SpecialRecipe recipe = allItems.get(orig);
            boolean isAnchor = recipe.id.equals(anchorRecipeId);
            remoteImageLoader.clear(holder.cover);
            holder.cover.setImageResource(R.drawable.ic_nav_special);
            holder.cover.setImageTintList(ColorStateList.valueOf(CONTROL_INK));
            holder.cover.setScaleType(ImageView.ScaleType.CENTER);
            int padding = dp(gridMode ? 32 : 20);
            holder.cover.setPadding(padding, padding, padding, padding);
            holder.order.setText(String.format(java.util.Locale.ROOT, "第 %03d 道", orig + 1));
            holder.title.setText(recipe.title);
            holder.anchorBadge.setVisibility(isAnchor ? View.VISIBLE : View.GONE);
            holder.card.setBackground(ripple(SURFACE, CARD_RADIUS_DP, isAnchor ? CINNABAR : CARD_STROKE));
            holder.card.setContentDescription("第" + (orig + 1) + "道，" + recipe.title
                    + (isAnchor ? "，上次查看" : "") + "，打开下厨房原菜谱");
            holder.card.setOnClickListener(v -> openSpecialRecipe(specialId, recipe, orig));
            remoteImageLoader.load(holder.cover, recipe.coverUrl);
        }

        @Override
        public void onViewRecycled(SpecialRecipeViewHolder holder) {
            remoteImageLoader.clear(holder.cover);
            holder.cover.setImageDrawable(null);
            holder.card.setOnClickListener(null);
        }

        @Override
        public int getItemCount() {
            return visibleOriginalIndices.size();
        }
    }

    private static final class SpecialRecipeViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout card;
        final ImageView cover;
        final TextView order;
        final TextView title;
        final TextView anchorBadge;

        SpecialRecipeViewHolder(FrameLayout container, LinearLayout card, ImageView cover,
                                TextView order, TextView title, TextView anchorBadge) {
            super(container);
            this.card = card;
            this.cover = cover;
            this.order = order;
            this.title = title;
            this.anchorBadge = anchorBadge;
        }
    }

    private final class RecipeListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        private static final int TYPE_HEADER = 1;
        private static final int TYPE_RECIPE = 2;
        private List<RecipeListItem> items = Collections.emptyList();

        RecipeListAdapter() {
            setHasStableIds(true);
        }

        void submitRecipes(List<Recipe> recipes, Set<String> favorites, boolean groupByCuisine) {
            List<RecipeListItem> next = new ArrayList<>();
            if (groupByCuisine) {
                Map<String, List<Recipe>> groups = RecipeCuisineGroups.group(recipes);
                for (Map.Entry<String, List<Recipe>> group : groups.entrySet()) {
                    if (group.getValue().isEmpty()) continue;
                    next.add(RecipeListItem.header(group.getKey(), group.getValue().size()));
                    for (Recipe recipe : group.getValue()) {
                        next.add(RecipeListItem.recipe(recipe, favorites.contains(recipe.id)));
                    }
                }
            } else {
                for (Recipe recipe : recipes) {
                    next.add(RecipeListItem.recipe(recipe, favorites.contains(recipe.id)));
                }
            }
            List<RecipeListItem> previous = items;
            DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
                @Override public int getOldListSize() { return previous.size(); }
                @Override public int getNewListSize() { return next.size(); }

                @Override
                public boolean areItemsTheSame(int oldPosition, int newPosition) {
                    return Objects.equals(previous.get(oldPosition).stableKey(), next.get(newPosition).stableKey());
                }

                @Override
                public boolean areContentsTheSame(int oldPosition, int newPosition) {
                    RecipeListItem oldItem = previous.get(oldPosition);
                    RecipeListItem newItem = next.get(newPosition);
                    if (oldItem.isHeader() || newItem.isHeader()) {
                        return oldItem.isHeader() == newItem.isHeader()
                                && Objects.equals(oldItem.sectionTitle, newItem.sectionTitle)
                                && oldItem.sectionCount == newItem.sectionCount;
                    }
                    return sameRecipeContent(oldItem, newItem);
                }
            });
            items = next;
            diff.dispatchUpdatesTo(this);
        }

        @Override
        public long getItemId(int position) {
            return stableRecipeId(items.get(position).stableKey());
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position).isHeader() ? TYPE_HEADER : TYPE_RECIPE;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == TYPE_HEADER) {
                TextView header = text("", 16, INK, true);
                header.setPadding(dp(4), dp(14), dp(4), dp(10));
                ViewCompat.setAccessibilityHeading(header, true);
                header.setLayoutParams(new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return new CuisineHeaderViewHolder(header);
            }
            FrameLayout container = new FrameLayout(MainActivity.this);
            container.setPadding(0, 0, 0, dp(10));
            container.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            return new RecipeViewHolder(container);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            RecipeListItem item = items.get(position);
            if (holder instanceof CuisineHeaderViewHolder) {
                ((CuisineHeaderViewHolder) holder).label.setText(item.sectionTitle + " · " + item.sectionCount + " 道");
                return;
            }
            RecipeViewHolder recipeHolder = (RecipeViewHolder) holder;
            recipeHolder.container.removeAllViews();
            recipeHolder.container.addView(recipeCard(item.recipe, item.favorite), new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
        }

        @Override
        public void onViewRecycled(RecyclerView.ViewHolder holder) {
            if (holder instanceof RecipeViewHolder) ((RecipeViewHolder) holder).container.removeAllViews();
        }

        @Override public int getItemCount() { return items.size(); }
    }

    private boolean sameRecipeContent(RecipeListItem left, RecipeListItem right) {
        Recipe first = left.recipe;
        Recipe second = right.recipe;
        return left.favorite == right.favorite
                && Objects.equals(first.name, second.name)
                && Objects.equals(RecipeCuisines.normalize(first.cuisine), RecipeCuisines.normalize(second.cuisine))
                && Objects.equals(RecipeCategories.categoryFor(first), RecipeCategories.categoryFor(second))
                && Objects.equals(first.difficulty, second.difficulty)
                && first.minutes == second.minutes
                && Objects.equals(ingredientSummary(first), ingredientSummary(second));
    }

    private long stableRecipeId(String id) {
        long hash = 1469598103934665603L;
        String value = safe(id);
        for (int i = 0; i < value.length(); i++) {
            hash ^= value.charAt(i);
            hash *= 1099511628211L;
        }
        return hash;
    }

    private static final class RecipeListItem {
        final Recipe recipe;
        final boolean favorite;
        final String sectionTitle;
        final int sectionCount;

        private RecipeListItem(Recipe recipe, boolean favorite, String sectionTitle, int sectionCount) {
            this.recipe = recipe;
            this.favorite = favorite;
            this.sectionTitle = sectionTitle;
            this.sectionCount = sectionCount;
        }

        static RecipeListItem recipe(Recipe recipe, boolean favorite) {
            return new RecipeListItem(recipe, favorite, null, 0);
        }

        static RecipeListItem header(String title, int count) {
            return new RecipeListItem(null, false, title, count);
        }

        boolean isHeader() {
            return recipe == null;
        }

        String stableKey() {
            return isHeader() ? "cuisine-" + sectionTitle : "recipe-" + recipe.id;
        }
    }

    private static final class RecipeViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout container;

        RecipeViewHolder(FrameLayout container) {
            super(container);
            this.container = container;
        }
    }

    private void restorePage(Bundle state) {
        recipeState.setQuery(state.getString("recipeQuery", ""));
        recipeState.setScope(state.getString("recipeScope", RecipeBrowseState.SCOPE_ALL));
        recipeState.setCookingMethod(state.getString("recipeCategory", RecipeCategories.ALL));
        recipeState.setCuisine(state.getString("recipeCuisine", RecipeCuisines.ALL));
        recipeState.setDimension(state.getString("recipeDimension", RecipeBrowseState.DIMENSION_CUISINE));
        recipeState.setViewMode(state.getString("recipeViewMode", RecipeBrowseState.VIEW_LIST));
        recipeState.setSortMode(state.getString("recipeSortMode", RecipeBrowseState.SORT_DEFAULT));
        pantryFilter = state.getString("pantryFilter", "ALL");
        currentRecipeId = state.getString("recipeId", "");
        detailReturnPage = state.getString("detailReturnPage", "RECIPES");
        currentSpecialId = state.getString("specialId", "");
        currentCollectionId = state.getString("collectionId", "");
        recipeScrollPosition = state.getInt("recipeScrollPosition", 0);
        recipeScrollOffset = state.getInt("recipeScrollOffset", 0);
        String page = state.getString("page", "HOME");
        if ("RECIPES".equals(page)) showRecipes(recipeState.getScope());
        else if ("COLLECTIONS".equals(page)) renderRecipeCollections(false);
        else if ("COLLECTION_RECIPES".equals(page)) {
            RecipeCollection collection = activeCollection();
            if (collection == null) renderRecipeCollections(false); else showCollectionRecipes(collection);
        }
        else if ("PANTRY".equals(page)) showPantry();
        else if ("PANTRY_MATCHES".equals(page)) showPantryMatches();
        else if ("SPECIALS".equals(page)) showSpecials();
        else if ("SPECIAL_DETAIL".equals(page)) {
            SpecialCollection collection = findSpecialCollection(currentSpecialId);
            if (collection == null) showSpecials(); else showSpecialDetail(collection);
        }
        else if ("SHOPPING".equals(page)) showShoppingList();
        else if ("DETAIL".equals(page)) {
            Recipe recipe = findRecipeById(currentRecipeId);
            if (recipe != null) showRecipeDetail(recipe); else showRecipes(RecipeBrowseState.SCOPE_ALL);
        } else if ("FORM".equals(page)) {
            Recipe recipe = findRecipeById(currentRecipeId);
            showRecipeForm(recipe);
        } else showHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if ("SPECIAL_DETAIL".equals(currentPage) && !currentSpecialId.isEmpty() && returningFromExternalSpecial) {
            returningFromExternalSpecial = false;
            if (specialSearchQuery.isEmpty()) {
                restoreSpecialScrollPosition(currentSpecialId, true);
            }
        }
    }

    @Override
    protected void onPause() {
        if ("SPECIAL_DETAIL".equals(currentPage) && specialSearchQuery.isEmpty()) {
            saveCurrentSpecialScroll(false);
        }
        super.onPause();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if ("RECIPES".equals(currentPage)) saveRecipeScrollPosition();
        if ("SPECIAL_DETAIL".equals(currentPage) && specialSearchQuery.isEmpty()) {
            saveCurrentSpecialScroll(true);
        }
        outState.putString("page", currentPage);
        outState.putString("recipeId", currentRecipeId);
        outState.putString("recipeQuery", recipeState.getQuery());
        outState.putString("recipeScope", recipeState.getScope());
        outState.putString("recipeCategory", recipeState.getCookingMethod());
        outState.putString("recipeCuisine", recipeState.getCuisine());
        outState.putString("recipeDimension", recipeState.getDimension());
        outState.putString("recipeViewMode", recipeState.getViewMode());
        outState.putString("recipeSortMode", recipeState.getSortMode());
        outState.putString("pantryFilter", pantryFilter);
        outState.putString("detailReturnPage", detailReturnPage);
        outState.putString("specialId", currentSpecialId);
        outState.putString("collectionId", currentCollectionId);
        outState.putInt("recipeScrollPosition", recipeScrollPosition);
        outState.putInt("recipeScrollOffset", recipeScrollOffset);
    }

    private void handleBack() {
        if (backAction != null) {
            backNavigationState.reset();
            backAction.run();
            return;
        }
        if (!"HOME".equals(currentPage)) {
            backNavigationState.reset();
            showHome();
            return;
        }
        if (backNavigationState.shouldConfirmExit(SystemClock.uptimeMillis())) {
            dialogBuilder()
                    .setTitle("退出应用？")
                    .setMessage("当前内容已保存在设备中。")
                    .setNegativeButton("继续使用", null)
                    .setPositiveButton("退出", (dialog, which) -> finish())
                    .show();
        } else {
            toast("再按一次返回键，确认退出");
        }
    }

    private static final class CuisineHeaderViewHolder extends RecyclerView.ViewHolder {
        final TextView label;

        CuisineHeaderViewHolder(TextView label) {
            super(label);
            this.label = label;
        }
    }

    private void dispatchBack() {
        long now = SystemClock.uptimeMillis();
        if (now - lastBackDispatchAt < 150L) return;
        lastBackDispatchAt = now;
        handleBack();
    }

    @Override
    public void onBackPressed() {
        dispatchBack();
    }

    @Override
    protected void onDestroy() {
        stopStepTimers();
        dismissSnackbar();
        dismissCloudProgress();
        if (collectionApiClient != null) collectionApiClient.shutdown();
        if (remoteImageLoader != null) remoteImageLoader.close();
        super.onDestroy();
    }
}
