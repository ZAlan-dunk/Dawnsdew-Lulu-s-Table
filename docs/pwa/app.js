(function startApp() {
  "use strict";

  const core = window.LazyChefCore;
  const CONFIG = {
    profile: "lulu",
    repo: "Dawnsdew-Lulu-s-Table",
    pageUrl: "https://zalan-dunk.github.io/Dawnsdew-Lulu-s-Table/",
    cloudOwner: "ZAlan-dunk",
    cloudRepository: "Dawnsdew-Recipe-Cloud",
    cloudStatePath: "collections/state.json",
    storageKey: "lazy-sheep-chef:pwa:lulu:v1",
    themeKey: "lazy-sheep-chef:pwa:lulu:theme",
    tokenKey: "lazy-sheep-chef:pwa:lulu:github-token",
    resumeRouteKey: "lazy-sheep-chef:pwa:lulu:resume-route"
  };

  const icons = {
    back: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M15 18l-6-6 6-6"/></svg>',
    home: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 10.5 12 4l8 6.5V20H4z"/><path d="M9 20v-6h6v6"/></svg>',
    recipes: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 4h12v16H6z"/><path d="M9 8h6M9 12h6M9 16h4"/></svg>',
    pantry: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 7h14l-1 13H6z"/><path d="M8 7a4 4 0 0 1 8 0M9 11h6M9 15h4"/></svg>',
    special: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="m12 3 2.5 5 5.5.8-4 3.9.9 5.5L12 15.6 7.1 18.2l.9-5.5-4-3.9L9.5 8z"/><path d="M6 21h12"/></svg>',
    shopping: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16v13H4z"/><path d="M8 7a4 4 0 0 1 8 0M8 11h8M8 15h5"/></svg>',
    collections: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 4h5v16H4zM10.5 4h5v16h-5zM17 5l3.5-1 3.5 14-3.5 1z"/><path d="M3 21h18"/></svg>',
    search: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="6"/><path d="m16 16 4 4"/></svg>',
    filter: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 6h16M7 12h10M10 18h4"/></svg>',
    category: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 5h6v6H4zM14 5h6v6h-6zM4 15h6v5H4zM14 15h6v5h-6z"/></svg>',
    add: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 5v14M5 12h14"/></svg>',
    cloud: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 18h10a4 4 0 0 0 .4-8A6 6 0 0 0 6 9a4.5 4.5 0 0 0 1 9z"/><path d="M12 10v6M9.5 13l2.5-3 2.5 3"/></svg>',
    palette: '<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8"/><circle cx="9.5" cy="9.5" r="1"/><circle cx="14.5" cy="9.5" r="1"/><circle cx="9.5" cy="14.5" r="1"/></svg>',
    install: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3v12M8 11l4 4 4-4M5 20h14"/></svg>',
    close: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="m6 6 12 12M18 6 6 18"/></svg>',
    favorite: '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="m12 4 2.5 5 5.5.8-4 3.9.9 5.5L12 16.6 7.1 19.2l.9-5.5-4-3.9L9.5 9z"/></svg>'
  };

  const builtInFallback = [
    core.normalizeRecipe({ id: "builtin-tomato-egg", name: "西红柿炒鸡蛋", category: "炒菜", cuisine: "家常融合", flavor: "咸鲜微甜", difficulty: "简单", minutes: 15, servings: 2, ingredients: [{ name: "西红柿", amount: "2个" }, { name: "鸡蛋", amount: "3个" }], steps: ["西红柿切块，鸡蛋打散。", "分别炒熟后合炒调味。"], custom: false }, false),
    core.normalizeRecipe({ id: "builtin-potato", name: "酸辣土豆丝", category: "炒菜", cuisine: "川菜", flavor: "酸辣", difficulty: "简单", minutes: 20, servings: 2, ingredients: [{ name: "土豆", amount: "2个" }, { name: "青椒", amount: "1个" }], steps: ["土豆切丝洗去淀粉。", "大火快炒并调入醋。"], custom: false }, false)
  ];

  let data = core.normalizeData(loadJson(CONFIG.storageKey), CONFIG.profile);
  let builtIns = builtInFallback;
  let yunfeng = [];
  let route = { name: "home" };
  let currentTheme = core.normalizeTheme(localStorage.getItem(CONFIG.themeKey) || (matchMedia("(prefers-color-scheme: dark)").matches ? "night" : "light"));
  let deferredInstallPrompt = null;
  let toastTimer = null;
  let exitBackAt = 0;
  let allowRootExit = false;
  let tonightOffset = 0;
  let pantryFilter = "ALL";
  let specialSearchOpen = false;
  let specialQuery = "";
  let specialPulseAnchor = false;
  let specialScrollTimer = null;
  let wakeLockSentinel = null;
  let wakeLockRequested = false;
  let stepDoneMap = {};
  let stepTimers = {};
  let stepTickInterval = null;
  let lastRestockedBackup = null;
  let lastToggledPantryId = "";
  let lastFavPopId = "";

  const standalone = matchMedia("(display-mode: standalone)").matches || Boolean(window.navigator.standalone);
  let filters = { query: "", scope: "all", cuisine: "all", category: "all", categoryMode: false, habit: true };

  const ambientLayer = document.getElementById("ambient-layer");
  const main = document.getElementById("app-main");
  const title = document.getElementById("page-title");
  const kicker = document.getElementById("page-kicker");
  const backButton = document.getElementById("back-button");
  const themeButton = document.getElementById("theme-button");
  const installButton = document.getElementById("install-button");
  const bottomNav = document.getElementById("bottom-nav");
  const modalRoot = document.getElementById("modal-root");
  const toastNode = document.getElementById("toast");
  const toastMsgNode = document.getElementById("toast-message");
  const toastActionNode = document.getElementById("toast-action");
  const importFile = document.getElementById("import-file");

  init().catch((error) => {
    main.innerHTML = `<section class="empty-state"><h2>页面暂时无法启动</h2><p>${escapeHtml(error.message || "请刷新后重试")}</p></section>`;
  });

  async function init() {
    applyTheme(currentTheme, false);
    backButton.innerHTML = icons.back;
    installButton.innerHTML = icons.install;
    themeButton.innerHTML = icons.palette;
    themeButton.addEventListener("click", showThemeSheet);
    installButton.addEventListener("click", installApp);
    installButton.hidden = standalone;
    backButton.addEventListener("click", () => history.back());
    importFile.addEventListener("change", importBackupFile);

    window.addEventListener("scroll", () => {
      if (route.name === "specialDetail" && route.id === "feng" && !specialQuery) {
        clearTimeout(specialScrollTimer);
        specialScrollTimer = setTimeout(() => persistSpecialScroll("feng"), 140);
      }
    }, { passive: true });

    document.addEventListener("visibilitychange", () => {
      if (document.visibilityState === "hidden") {
        if (route.name === "specialDetail" && route.id === "feng") {
          persistSpecialScroll("feng");
          saveResumeRoute();
        }
      } else if (document.visibilityState === "visible") {
        if (wakeLockRequested && route.name === "recipe") acquireWakeLock();
        if (route.name === "specialDetail" && route.id === "feng") {
          const progress = getSpecialProgress("feng");
          if (progress.scrollY > 0 && Math.abs(window.scrollY - progress.scrollY) > 60) {
            restoreSpecialScroll("feng", true);
          }
        }
      }
    });

    window.addEventListener("pagehide", () => {
      if (route.name === "specialDetail" && route.id === "feng") {
        persistSpecialScroll("feng");
        saveResumeRoute();
      }
    });

    window.addEventListener("popstate", (event) => {
      if (allowRootExit) return;
      if (standalone && event.state && event.state.root && route.name === "home") {
        history.pushState({ route: { name: "home" }, guard: true }, "", location.href);
        const current = Date.now();
        if (current - exitBackAt < 1800) {
          confirmAction("退出懒羊羊当大厨~？", "确认后将返回 iOS 的上一浏览位置。", () => {
            allowRootExit = true;
            history.go(-2);
          });
        } else {
          exitBackAt = current;
          showToast("再返回一次可退出");
        }
        return;
      }
      route = event.state && event.state.route ? event.state.route : { name: "home" };
      if (route.name !== "recipe") releaseWakeLock();
      render();
    });

    window.addEventListener("online", render);
    window.addEventListener("offline", render);
    window.addEventListener("beforeinstallprompt", (event) => {
      event.preventDefault();
      deferredInstallPrompt = event;
      installButton.hidden = false;
    });
    window.addEventListener("appinstalled", () => { installButton.hidden = true; showToast("已添加到桌面"); });

    const [recipeResult, specialResult] = await Promise.allSettled([
      fetch("./data/built-in-recipes.json").then(requireJson),
      fetch("./data/yunfeng-special.json").then(requireJson)
    ]);
    if (recipeResult.status === "fulfilled") {
      builtIns = (recipeResult.value.recipes || []).map((item) => core.normalizeRecipe(item, false));
    }
    if (specialResult.status === "fulfilled") yunfeng = specialResult.value.recipes || [];

    const resumed = consumeRecentSpecialResume();
    if (history.state && history.state.route) {
      route = history.state.route;
    } else if (resumed) {
      history.replaceState({ route: { name: "home" }, root: standalone }, "", location.href);
      if (standalone) history.pushState({ route: { name: "home" }, guard: true }, "", location.href);
      history.pushState({ route: { name: "specials" } }, "", location.href);
      history.pushState({ route: resumed }, "", location.href);
      route = resumed;
      specialPulseAnchor = true;
    } else {
      history.replaceState({ route: { name: "home" }, root: standalone }, "", location.href);
      if (standalone) {
        history.pushState({ route: { name: "home" }, guard: true }, "", location.href);
        route = { name: "home" };
      }
    }
    render();
    registerServiceWorker();
  }

  function saveResumeRoute() {
    try {
      localStorage.setItem(CONFIG.resumeRouteKey, JSON.stringify({ route, at: Date.now() }));
    } catch (_) { /* storage full */ }
  }

  function consumeRecentSpecialResume() {
    try {
      const raw = JSON.parse(localStorage.getItem(CONFIG.resumeRouteKey) || "null");
      localStorage.removeItem(CONFIG.resumeRouteKey);
      if (raw && raw.route && raw.route.name === "specialDetail" && Date.now() - Number(raw.at || 0) < 30 * 60 * 1000) {
        return raw.route;
      }
    } catch (_) { /* ignore */ }
    return null;
  }

  function loadJson(key) {
    try { return JSON.parse(localStorage.getItem(key) || "null"); } catch (_) { return null; }
  }

  function saveData() {
    try { localStorage.setItem(CONFIG.storageKey, JSON.stringify(data)); } catch (_) { /* ignore */ }
  }

  function requireJson(response) {
    if (!response.ok) throw new Error(`资源加载失败：${response.status}`);
    return response.json();
  }

  function escapeHtml(value) {
    return String(value == null ? "" : value).replace(/[&<>'"]/g, (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "'": "&#39;", '"': "&quot;" }[char]));
  }

  function attr(value) { return escapeHtml(value); }

  function applyTheme(themeId, shouldRender) {
    currentTheme = core.normalizeTheme(themeId);
    const meta = core.getThemeMeta(currentTheme);
    document.documentElement.dataset.theme = currentTheme;
    try { localStorage.setItem(CONFIG.themeKey, currentTheme); } catch (_) { /* ignore */ }
    themeButton.setAttribute("aria-label", `皮肤：${meta.name}，点击切换`);
    themeButton.title = `当前皮肤：${meta.name}`;
    renderAmbientOrbs(currentTheme);
    if (shouldRender) render();
  }

  function renderAmbientOrbs(themeId) {
    if (!ambientLayer) return;
    if (themeId === "plum") {
      ambientLayer.innerHTML = '<div class="ambient-orb" style="width:240px;height:240px;top:-40px;right:-60px;background:rgba(226,152,138,0.34)"></div><div class="ambient-orb" style="width:260px;height:260px;bottom:14%;left:-70px;background:rgba(110,180,148,0.28);animation-delay:-4s"></div>';
    } else if (themeId === "peach") {
      ambientLayer.innerHTML = '<div class="ambient-orb" style="width:260px;height:260px;top:-50px;left:-50px;background:rgba(244,166,130,0.34)"></div><div class="ambient-orb" style="width:220px;height:220px;bottom:14%;right:-50px;background:rgba(245,204,132,0.32);animation-delay:-5s"></div>';
    } else if (themeId === "sea") {
      ambientLayer.innerHTML = '<div class="ambient-orb" style="width:280px;height:200px;top:-40px;right:-60px;background:rgba(104,174,218,0.28)"></div>';
    } else if (themeId === "star") {
      ambientLayer.innerHTML = '<div class="ambient-orb" style="width:320px;height:180px;top:-50px;left:50%;transform:translateX(-50%);background:rgba(236,184,102,0.24)"></div><span class="star-dot" style="top:10%;right:14%"></span><span class="star-dot" style="top:22%;left:12%;animation-delay:1.3s"></span><span class="star-dot" style="top:54%;right:9%;animation-delay:2.5s"></span><span class="star-dot" style="bottom:20%;left:16%;animation-delay:.8s"></span>';
    } else {
      ambientLayer.innerHTML = "";
    }
  }

  function showThemeSheet() {
    const cards = core.THEME_LIST.map((item) => `
      <button class="skin-card ${item.id === currentTheme ? "is-selected" : ""}" type="button" data-pick-theme="${item.id}">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:6px">
          <strong>${escapeHtml(item.name)}</strong>
          <span class="pill-tag" style="padding:2px 8px;font-size:10px">${item.minimalist ? "基础简约" : "特色主题"}</span>
        </div>
        <span style="font-size:12px;color:var(--muted)">${escapeHtml(item.group)}</span>
        <div class="skin-dots">${item.dots.map((color) => `<span class="skin-dot" style="background:${color}"></span>`).join("")}</div>
      </button>`).join("");
    showModal("选择皮肤与布局", `<p style="margin:0 0 12px;font-size:12px;color:var(--muted)">保留 2 套基础简约皮肤；其余 4 套拥有专属色彩、首页布局与淡雅微动效。</p><div class="skin-grid">${cards}</div>`, (sheet) => {
      sheet.querySelectorAll("[data-pick-theme]").forEach((btn) => {
        btn.addEventListener("click", () => {
          applyTheme(btn.dataset.pickTheme, true);
          closeModal();
          showToast(`已切换到「${core.getThemeMeta(currentTheme).name}」`);
        });
      });
    });
  }

  function navigate(name, params, replace) {
    if (route.name === "specialDetail" && route.id === "feng") persistSpecialScroll("feng");
    if (name !== "recipe") {
      releaseWakeLock();
      clearStepTimerInterval();
    }
    if (name === "recipe" && params && params.id) {
      data.usage = core.recordOpen(data.usage, params.id);
      saveData();
    }
    route = { name, ...(params || {}) };
    const state = { route };
    if (replace) history.replaceState(state, "", location.href); else history.pushState(state, "", location.href);
    render();
    if (name !== "specialDetail") {
      window.scrollTo({ top: 0, behavior: matchMedia("(prefers-reduced-motion: reduce)").matches ? "auto" : "smooth" });
    }
  }

  function render() {
    const topLevel = ["home", "recipes", "pantry", "specials", "shopping"].includes(route.name);
    backButton.hidden = topLevel;
    bottomNav.hidden = !topLevel;
    if (route.name === "home") renderHome();
    else if (route.name === "recipes") renderRecipes();
    else if (route.name === "recipe") renderRecipeDetail(route.id, route.collectionId);
    else if (route.name === "recipeForm") renderRecipeForm(route.id, route.collectionId);
    else if (route.name === "pantry") renderPantry();
    else if (route.name === "matches") renderMatches();
    else if (route.name === "specials") renderSpecials();
    else if (route.name === "specialDetail") renderSpecialDetail(route.id);
    else if (route.name === "shopping") renderShopping();
    else if (route.name === "collections") renderCollections();
    else if (route.name === "collection") renderCollection(route.id);
    else renderHome();
    renderNav(topLevel ? route.name : "");
    document.title = `${title.textContent} · 懒羊羊当大厨~`;
  }

  function setHeader(value, subtitle) {
    title.textContent = value;
    kicker.textContent = subtitle || "漂亮嘞女明星～";
  }

  function shell(content) {
    main.innerHTML = `${navigator.onLine ? "" : '<div class="offline-banner">当前离线，已缓存内容和本地数据仍可使用。</div>'}<div class="screen">${content}</div>`;
  }

  function renderNav(active) {
    const items = [
      ["home", "首页", icons.home], ["recipes", "菜谱", icons.recipes], ["pantry", "菜篮", icons.pantry],
      ["specials", "特典", icons.special], ["shopping", "清单", icons.shopping]
    ];
    bottomNav.innerHTML = items.map(([name, label, icon]) => `<button class="nav-item" data-nav="${name}" type="button" ${active === name ? 'aria-current="page"' : ""}>${icon}<span>${label}</span></button>`).join("");
    bottomNav.querySelectorAll("[data-nav]").forEach((button) => button.addEventListener("click", () => navigate(button.dataset.nav)));
  }

  function visibleCollectionList() { return core.visibleCollections(data.cloudState, data.unlockedSpecials); }
  function collectionRecipes() { return visibleCollectionList().flatMap((item) => item.recipes); }
  function allRecipes(includeCollections) { return [...builtIns, ...data.customRecipes, ...(includeCollections === false ? [] : collectionRecipes())]; }
  function findRecipe(id, collectionId) {
    if (collectionId) {
      const collection = visibleCollectionList().find((item) => item.id === collectionId);
      return collection && collection.recipes.find((item) => item.id === id);
    }
    return allRecipes().find((item) => item.id === id);
  }

  function getSpecialProgress(specialId) {
    return (data.specialProgress && data.specialProgress[specialId]) || { scrollY: 0, lastRecipeId: "", lastRecipeIndex: -1, lastRecipeTitle: "", gridMode: false, updatedAt: 0 };
  }

  function persistSpecialScroll(specialId, extra) {
    const prev = getSpecialProgress(specialId);
    data.specialProgress = data.specialProgress || {};
    data.specialProgress[specialId] = {
      ...prev,
      scrollY: Math.max(0, Math.round(window.scrollY || 0)),
      ...(extra || {}),
      updatedAt: Date.now()
    };
    saveData();
  }

  function restoreSpecialScroll(specialId, pulse) {
    const progress = getSpecialProgress(specialId);
    requestAnimationFrame(() => {
      if (progress.scrollY > 0) {
        window.scrollTo({ top: progress.scrollY, behavior: "instant" });
      } else if (progress.lastRecipeId) {
        const card = main.querySelector(`[data-special-recipe="${CSS.escape(progress.lastRecipeId)}"]`);
        if (card) card.scrollIntoView({ block: "center" });
      }
      if (pulse && progress.lastRecipeId) {
        const card = main.querySelector(`[data-special-recipe="${CSS.escape(progress.lastRecipeId)}"]`);
        if (card) {
          card.classList.remove("is-pulse");
          void card.offsetWidth;
          card.classList.add("is-pulse");
        }
      }
    });
  }

  function isThisWeek(timestamp) {
    if (!timestamp) return false;
    const nowDate = new Date();
    const day = nowDate.getDay();
    const diff = day === 0 ? 6 : day - 1;
    const start = new Date(nowDate.getFullYear(), nowDate.getMonth(), nowDate.getDate() - diff);
    return Number(timestamp) >= start.getTime();
  }

  function sealForCuisine(cuisine) {
    const map = { "川菜": ["川", "warm"], "湘菜": ["湘", "warm"], "粤菜": ["粤", ""], "江浙菜": ["浙", ""], "北方菜": ["北", "gold"], "西式": ["西", "gold"], "家常融合": ["家", "gold"] };
    return map[cuisine] || ["味", ""];
  }

  function sealForShelf(shelf) {
    const map = { "肉禽": ["肉", "warm"], "水鲜": ["鲜", ""], "蛋豆": ["豆", "gold"], "时蔬": ["蔬", ""], "谷物": ["谷", "gold"], "水果": ["果", "warm"], "调料": ["味", ""] };
    return map[shelf] || ["余", ""];
  }

  function heroSteamMarkup() {
    return '<svg class="hero-steam" viewBox="0 0 120 120" aria-hidden="true"><path class="steam-wisp" d="M44 52c0-7 5-9 5-16" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/><path class="steam-wisp" d="M60 46c0-7 5-9 5-16" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/><path class="steam-wisp" d="M76 52c0-7 5-9 5-16" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/><path d="M24 68h72c0 21-16 36-36 36S24 89 24 68Z" fill="none" stroke="currentColor" stroke-width="3.2"/><path d="M40 104h40" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>';
  }

  function renderHome(animateFlip) {
    setHeader("懒羊羊当大厨~", "漂亮嘞女明星～");
    const themeMeta = core.getThemeMeta(currentTheme);
    const visibleCollections = visibleCollectionList();
    const pantryReady = data.pantry.filter((item) => item.status !== "用完").length;
    const lowCount = data.pantry.filter((item) => item.status === "不多").length;
    const matches = core.matchRecipes(allRecipes(false), data.pantry);
    const canCookList = matches.filter((item) => item.canCook);
    const heroPool = canCookList.length ? canCookList.map((m) => m.recipe) : (matches.length ? matches.map((m) => m.recipe) : allRecipes(false));
    const heroRecipe = heroPool.length ? heroPool[tonightOffset % heroPool.length] : null;
    const heroTag = canCookList.length ? "今晚可直接开做" : (matches.length ? "接近可做推荐" : "今日厨房灵感");
    const heroMetaText = heroRecipe ? `${heroRecipe.minutes || 15} 分钟 · ${canCookList.length ? "食材已齐" : heroRecipe.cuisine}` : `${allRecipes().length} 道菜谱`;
    const flipCls = animateFlip ? "dish-flip" : "";
    const fengProgress = getSpecialProgress("feng");
    const hasFengAnchor = fengProgress.lastRecipeIndex >= 0 && fengProgress.lastRecipeTitle;

    const resumeCard = hasFengAnchor
      ? `<button class="e-card e-card-press compact-row-card" id="home-resume-feng" type="button">
          <span class="seal warm serif-cn">云</span>
          <span class="row-copy"><strong class="serif-cn">${escapeHtml(fengProgress.lastRecipeTitle)}</strong><span>继续翻看 · 云峰特典 #${String(fengProgress.lastRecipeIndex + 1).padStart(3, "0")}</span></span>
          <span class="pill-tag">续看</span>
        </button>`
      : `<button class="e-card e-card-press compact-row-card" data-go-special="feng" type="button">
          <span class="seal warm serif-cn">云</span>
          <span class="row-copy"><strong class="serif-cn">楚天云岫 · 云峰特典</strong><span>收录 ${yunfeng.length || 150} 道收藏 · 自动记住位置</span></span>
          <span class="pill-tag warm">进入</span>
        </button>`;

    const collectionsCard = `<div class="e-card compact-row-card">
      <span class="seal serif-cn">集</span>
      <button id="home-open-collections" type="button" style="flex:1;min-width:0;border:0;background:transparent;text-align:left;padding:0">
        <span class="row-copy"><strong>个人菜谱集</strong><span>${visibleCollections.length ? `已有 ${visibleCollections.length} 个可见菜谱集` : "创建或获取编号菜谱集"}${data.cloudSyncedAt ? ` · ${formatDate(data.cloudSyncedAt)} 已同步` : ""}</span></span>
      </button>
      <button class="chip" id="home-sync-btn" type="button">${localStorage.getItem(CONFIG.tokenKey) ? "同步" : "配置"}</button>
    </div>`;

    let layoutHtml = "";
    if (themeMeta.layout === "watercolor") {
      layoutHtml = `
        <section class="hero-editorial">
          <div class="hero-sheen"></div>${heroSteamMarkup()}
          <div class="hero-split">
            <div style="min-width:0;flex:1">
              <span class="hero-badge">${heroTag} · ${heroMetaText}</span>
              <h1 class="hero-dish-title serif-cn ${flipCls}" style="margin-top:10px">${heroRecipe ? escapeHtml(heroRecipe.name) : "今天慢慢做顿好饭"}</h1>
              <p class="hero-dish-sub ${flipCls}">${heroRecipe ? `${escapeHtml(heroRecipe.cuisine)} · ${escapeHtml(heroRecipe.flavor)} · ${heroRecipe.servings} 人份` : "先往菜篮添几样食材吧"}</p>
            </div>
            <span class="hero-vtag serif-cn">春膳</span>
          </div>
          <div class="hero-actions">
            <button class="hero-cta-primary" id="hero-open-recipe" type="button">${heroRecipe ? "开始下厨 →" : "去整理菜篮 →"}</button>
            ${heroPool.length > 1 ? '<button class="hero-cta-ghost" id="hero-shuffle" type="button">↻ 换一道</button>' : ""}
          </div>
        </section>
        <section class="pastel-tiles">
          <button class="pastel-tile mint e-card-press" id="stat-pantry" type="button"><span>菜篮可用</span><strong class="tnum">${pantryReady} 种</strong><span>去整理 ›</span></button>
          <button class="pastel-tile cream e-card-press" id="stat-matches" type="button"><span>今晚可做</span><strong class="tnum">${canCookList.length} 道</strong><span>看匹配 ›</span></button>
          <button class="pastel-tile blush e-card-press" id="stat-low" type="button"><span>余量不多</span><strong class="tnum">${lowCount} 种</strong><span>去补货 ›</span></button>
        </section>
        ${resumeCard}
        ${collectionsCard}`;
    } else if (themeMeta.layout === "bento") {
      layoutHtml = `
        <section class="hero-editorial is-centered">
          <div class="hero-sheen"></div>${heroSteamMarkup()}
          <span class="hero-badge">✦ ${heroTag} · ${heroMetaText} ✦</span>
          <h1 class="hero-dish-title serif-cn ${flipCls}" style="margin-top:10px">${heroRecipe ? escapeHtml(heroRecipe.name) : "今天慢慢做顿好饭"}</h1>
          <p class="hero-dish-sub ${flipCls}">${heroRecipe ? `${escapeHtml(heroRecipe.cuisine)} · ${escapeHtml(heroRecipe.flavor)}` : "添入现有食材即可推荐"}</p>
          <div class="hero-actions">
            <button class="hero-cta-primary" id="hero-open-recipe" type="button" style="border-radius:999px">${heroRecipe ? "现在就做 →" : "整理菜篮 →"}</button>
            ${heroPool.length > 1 ? '<button class="hero-cta-ghost" id="hero-shuffle" type="button" style="border-radius:999px">↻ 换一道</button>' : ""}
          </div>
        </section>
        <section class="bento-grid">
          <button class="e-card e-card-press bento-left" id="stat-matches" type="button">
            <div><span class="pill-tag">食材匹配</span><div class="tnum" style="font-size:28px;font-weight:800;margin-top:10px">${canCookList.length} <span style="font-size:13px;color:var(--muted)">道可做</span></div></div>
            <div style="font-size:12px;color:var(--muted)">菜篮现有 ${pantryReady} 种可用<br><strong style="color:var(--accent)">立即搭配 ›</strong></div>
          </button>
          <div class="bento-right">
            <button class="e-card e-card-press bento-mini" id="stat-low" type="button" style="background:var(--warm-soft)">
              <span style="font-size:11px;font-weight:800;color:var(--warm)">余量提醒</span>
              <strong class="tnum" style="display:block;font-size:19px;color:var(--warm);margin-top:2px">${lowCount} 种不多 ›</strong>
            </button>
            <button class="e-card e-card-press bento-mini" id="${hasFengAnchor ? "home-resume-feng" : "home-open-feng"}" data-go-special="feng" type="button" style="background:var(--gold-soft)">
              <span style="font-size:11px;font-weight:800;color:var(--gold)">${hasFengAnchor ? `云峰 #${String(fengProgress.lastRecipeIndex + 1).padStart(3, "0")}` : "云峰特典"}</span>
              <strong class="serif-cn" style="display:block;font-size:15px;margin-top:2px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${hasFengAnchor ? escapeHtml(fengProgress.lastRecipeTitle) : "150 道收藏"} ›</strong>
            </button>
          </div>
        </section>
        ${collectionsCard}`;
    } else if (themeMeta.layout === "magazine") {
      layoutHtml = `
        <section class="hero-editorial">
          <div class="hero-sheen"></div>
          <div class="hero-top-row"><span class="hero-badge">ISSUE · ${heroTag}</span><span class="hero-meta tnum">${heroMetaText}</span></div>
          <h1 class="hero-dish-title serif-cn ${flipCls}">${heroRecipe ? escapeHtml(heroRecipe.name) : "今日厨房"}</h1>
          <div class="hero-actions">
            <button class="hero-cta-primary" id="hero-open-recipe" type="button">${heroRecipe ? "开始制作 →" : "去添食材 →"}</button>
            ${heroPool.length > 1 ? '<button class="hero-cta-ghost" id="hero-shuffle" type="button">↻ 换一道</button>' : ""}
          </div>
        </section>
        <div>
          <div class="section-label">今日灵感书架 · 左右滑动</div>
          <div class="h-rail" style="margin-top:8px">
            <button class="e-card e-card-press rail-card" id="stat-matches" type="button"><span class="special-mark" style="color:var(--accent)">可做推荐</span><strong class="serif-cn" style="display:block;font-size:16px;margin-top:4px">${canCookList.length} 道立即可做</strong><span style="font-size:11px;color:var(--muted)">菜篮 ${pantryReady} 种可用 ›</span></button>
            <button class="e-card e-card-press rail-card warm" id="${hasFengAnchor ? "home-resume-feng" : "home-open-feng"}" data-go-special="feng" type="button"><span class="special-mark">${hasFengAnchor ? `云峰 #${String(fengProgress.lastRecipeIndex + 1).padStart(3, "0")}` : "云峰特典"}</span><strong class="serif-cn" style="display:block;font-size:16px;margin-top:4px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${hasFengAnchor ? escapeHtml(fengProgress.lastRecipeTitle) : "150 道收藏"}</strong><span style="font-size:11px;color:var(--muted)">续看原位置 ›</span></button>
            <button class="e-card e-card-press rail-card gold" id="stat-low" type="button"><span class="special-mark" style="color:var(--gold)">余量提醒</span><strong class="serif-cn" style="display:block;font-size:16px;margin-top:4px">${lowCount} 种不多</strong><span style="font-size:11px;color:var(--muted)">及时补货 ›</span></button>
          </div>
        </div>
        ${collectionsCard}`;
    } else if (themeMeta.layout === "starlight") {
      layoutHtml = `
        <section class="hero-editorial">
          <div class="hero-sheen"></div>${heroSteamMarkup()}
          <div class="hero-top-row"><span class="hero-badge">☾ 深夜暖灶 · ${heroTag}</span><span class="hero-meta tnum">${heroMetaText}</span></div>
          <h1 class="hero-dish-title serif-cn ${flipCls}">${heroRecipe ? escapeHtml(heroRecipe.name) : "深夜小厨房"}</h1>
          <p class="hero-dish-sub ${flipCls}">${heroRecipe ? `${escapeHtml(heroRecipe.cuisine)} · ${escapeHtml(heroRecipe.flavor)}` : "打开菜篮看看今夜食材"}</p>
          <div class="hero-actions">
            <button class="hero-cta-primary" id="hero-open-recipe" type="button">${heroRecipe ? "点亮灶火 →" : "查看菜篮 →"}</button>
            ${heroPool.length > 1 ? '<button class="hero-cta-ghost" id="hero-shuffle" type="button">↻ 换一道</button>' : ""}
          </div>
        </section>
        <section class="two-col-grid">
          <button class="e-card e-card-press" id="stat-matches" type="button" style="padding:14px;text-align:left"><span style="font-size:11px;font-weight:700;color:var(--accent)">现有食材可做</span><strong class="tnum" style="display:block;font-size:22px;margin-top:4px">${canCookList.length} 道 · ${pantryReady} 种材</strong></button>
          <button class="e-card e-card-press" id="stat-low" type="button" style="padding:14px;text-align:left"><span style="font-size:11px;font-weight:700;color:var(--warm)">余量不多提醒</span><strong class="tnum" style="display:block;font-size:22px;color:var(--warm);margin-top:4px">${lowCount} 种待补</strong></button>
        </section>
        ${resumeCard}
        ${collectionsCard}`;
    } else {
      layoutHtml = `
        <section class="hero-editorial">
          <div class="hero-top-row"><span class="hero-badge">${heroTag}</span><span class="hero-meta tnum">${heroMetaText}</span></div>
          <h1 class="hero-dish-title serif-cn ${flipCls}">${heroRecipe ? escapeHtml(heroRecipe.name) : "今天也让厨房轻松一点"}</h1>
          <p class="hero-dish-sub ${flipCls}">${heroRecipe ? `${escapeHtml(heroRecipe.cuisine)} · ${escapeHtml(heroRecipe.flavor)} · ${heroRecipe.servings} 人份` : "菜谱、菜篮与采购清单保存在本机，随时离线使用。"}</p>
          <div class="hero-actions">
            <button class="hero-cta-primary" id="hero-open-recipe" type="button">${heroRecipe ? "开始做这道 →" : "去整理菜篮 →"}</button>
            ${heroPool.length > 1 ? '<button class="hero-cta-ghost" id="hero-shuffle" type="button">↻ 换一道</button>' : ""}
          </div>
        </section>
        <section class="e-card stat-strip">
          <button class="stat-cell" id="stat-pantry" type="button"><strong class="tnum">${pantryReady} 种</strong><span>菜篮可用 ›</span></button>
          <button class="stat-cell is-accent" id="stat-matches" type="button"><strong class="tnum">${canCookList.length} 道</strong><span>今晚可做 ›</span></button>
          <button class="stat-cell is-warm" id="stat-low" type="button"><strong class="tnum">${lowCount} 种</strong><span>余量提醒 ›</span></button>
        </section>
        ${resumeCard}
        ${collectionsCard}
        <section class="two-col-grid">
          <button class="e-card e-card-press compact-row-card" id="home-open-favs" type="button"><span class="seal gold small">★</span><span class="row-copy"><strong>我的收藏</strong><span>${data.favorites.length} 道常做</span></span></button>
          <button class="e-card e-card-press compact-row-card" id="home-open-themes" type="button"><span class="seal small">色</span><span class="row-copy"><strong>皮肤主题</strong><span>${escapeHtml(themeMeta.name)}</span></span></button>
        </section>`;
    }

    shell(`
      <div class="home-stack">
        ${layoutHtml}
        <section class="e-card stat-strip" aria-label="本地数据备份">
          <button class="stat-cell" id="export-data" type="button"><strong class="tnum">${data.customRecipes.length + collectionRecipes().length}</strong><span>导出 JSON</span></button>
          <button class="stat-cell" id="import-data" type="button"><strong>${data.cloudSyncedAt ? formatDate(data.cloudSyncedAt) : "本机"}</strong><span>导入恢复</span></button>
          <button class="stat-cell" id="cloud-settings" type="button"><strong>${localStorage.getItem(CONFIG.tokenKey) ? "已配置" : "未配置"}</strong><span>云端令牌</span></button>
        </section>
        <div class="notice install-only-browser"><strong>添加到 iPhone 主屏幕</strong><br>用 Safari 点“分享” → “添加到主屏幕”，即可独立窗口使用。</div>
      </div>`);

    const openHero = document.getElementById("hero-open-recipe");
    if (openHero) openHero.addEventListener("click", () => { if (heroRecipe) navigate("recipe", { id: heroRecipe.id }); else navigate("pantry"); });
    const shuffleBtn = document.getElementById("hero-shuffle");
    if (shuffleBtn) shuffleBtn.addEventListener("click", () => { tonightOffset += 1; renderHome(true); });
    const stPantry = document.getElementById("stat-pantry");
    if (stPantry) stPantry.addEventListener("click", () => { pantryFilter = "ALL"; navigate("pantry"); });
    const stMatches = document.getElementById("stat-matches");
    if (stMatches) stMatches.addEventListener("click", () => navigate("matches"));
    const stLow = document.getElementById("stat-low");
    if (stLow) stLow.addEventListener("click", () => { pantryFilter = "LOW"; navigate("pantry"); });
    const resumeBtn = document.getElementById("home-resume-feng");
    if (resumeBtn) resumeBtn.addEventListener("click", () => { specialPulseAnchor = true; navigate("specialDetail", { id: "feng" }); });
    main.querySelectorAll("[data-go-special]").forEach((btn) => btn.addEventListener("click", () => navigate("specialDetail", { id: btn.dataset.goSpecial })));
    const openCols = document.getElementById("home-open-collections");
    if (openCols) openCols.addEventListener("click", () => navigate("collections"));
    const syncBtn = document.getElementById("home-sync-btn");
    if (syncBtn) syncBtn.addEventListener("click", syncCollections);
    const favBtn = document.getElementById("home-open-favs");
    if (favBtn) favBtn.addEventListener("click", () => { filters.scope = "favorites"; navigate("recipes"); });
    const themeCardBtn = document.getElementById("home-open-themes");
    if (themeCardBtn) themeCardBtn.addEventListener("click", showThemeSheet);
    document.getElementById("export-data").addEventListener("click", exportBackup);
    document.getElementById("import-data").addEventListener("click", () => importFile.click());
    document.getElementById("cloud-settings").addEventListener("click", showCloudSettings);
  }

  function renderRecipes(options) {
    setHeader("菜谱", "东方食笺 · 按需筛选");
    const source = options && options.recipes ? options.recipes : allRecipes(false);
    let recipes = core.filterRecipes(source, filters, data.favorites);
    recipes = filters.habit ? core.sortByHabit(recipes, data.usage) : recipes.sort((a, b) => a.name.localeCompare(b.name, "zh-CN"));

    const availableSet = new Set(data.pantry.filter((item) => item.status !== "用完").map((item) => core.canonicalizeIngredient(item.name)));
    const hasPantry = availableSet.size > 0;

    const activePills = [];
    if (filters.query) activePills.push(["query", `“${filters.query}”`]);
    if (filters.scope === "favorites") activePills.push(["scope", "我的收藏"]);
    if (filters.scope === "custom") activePills.push(["scope", "自定义"]);
    if (filters.cuisine !== "all") activePills.push(["cuisine", filters.cuisine]);
    if (filters.category !== "all") activePills.push(["category", filters.category]);
    if (filters.habit) activePills.push(["habit", "习惯排序"]);

    const body = filters.categoryMode
      ? core.groupByCuisine(recipes).map(([name, items]) => `<div class="group-heading">${name} · ${items.length} 道</div>${items.map((item) => recipeCard(item, "", hasPantry ? availableSet : null)).join("")}`).join("")
      : recipes.map((item) => recipeCard(item, "", hasPantry ? availableSet : null)).join("");

    shell(`
      <div class="screen-heading">
        <div><h1 class="serif-cn">${options && options.heading ? escapeHtml(options.heading) : "全部菜谱"}</h1><p>${recipes.length} 道结果${filters.habit ? " · 习惯优先" : ""}</p></div>
        <div class="toolbar">
          <button class="icon-button ${filters.query ? "is-active" : ""}" id="search-recipes" type="button" aria-label="搜索菜谱">${icons.search}</button>
          <button class="icon-button ${activePills.length ? "is-active" : ""}" id="filter-recipes" type="button" aria-label="筛选菜谱">${icons.filter}</button>
          <button class="icon-button" id="category-recipes" type="button" aria-label="切换分类模式" aria-pressed="${filters.categoryMode}">${icons.category}</button>
          <button class="icon-button" id="add-recipe" type="button" aria-label="新建菜谱">${icons.add}</button>
        </div>
      </div>
      ${activePills.length ? `<div class="chip-row">${activePills.map(([key, label]) => `<button class="chip is-active" data-clear-filter="${key}" type="button">${escapeHtml(label)} ×</button>`).join("")}</div>` : ""}
      ${recipes.length ? `<div class="recipe-list">${body}</div>` : '<section class="empty-state"><h2>没有符合条件的菜谱</h2><p>点击上方标签或打开筛选工具调整条件。</p></section>'}`);

    bindRecipeCards();
    main.querySelectorAll("[data-clear-filter]").forEach((btn) => btn.addEventListener("click", () => {
      const k = btn.dataset.clearFilter;
      if (k === "query") filters.query = "";
      if (k === "scope") filters.scope = "all";
      if (k === "cuisine") filters.cuisine = "all";
      if (k === "category") filters.category = "all";
      if (k === "habit") filters.habit = false;
      renderRecipes(options);
    }));
    document.getElementById("search-recipes").addEventListener("click", showSearchSheet);
    document.getElementById("filter-recipes").addEventListener("click", showFilterSheet);
    document.getElementById("category-recipes").addEventListener("click", () => { filters.categoryMode = !filters.categoryMode; renderRecipes(options); });
    document.getElementById("add-recipe").addEventListener("click", () => navigate("recipeForm"));
  }

  function recipeCard(recipe, collectionId, availableSet) {
    const favorite = data.favorites.includes(recipe.id);
    const [sealChar, sealTone] = sealForCuisine(recipe.cuisine);
    let readinessHtml = "";
    if (availableSet && recipe.ingredients && recipe.ingredients.length) {
      const req = recipe.ingredients.filter((it) => !it.staple);
      if (req.length) {
        const missingCount = req.filter((it) => !availableSet.has(core.canonicalizeIngredient(it.name))).length;
        readinessHtml = missingCount === 0
          ? '<span class="readiness-tag ready">食材齐</span>'
          : (missingCount <= 2 ? `<span class="readiness-tag missing">缺 ${missingCount} 样</span>` : "");
      }
    }
    const mainNames = (recipe.ingredients || []).filter((it) => !it.staple).slice(0, 4).map((it) => it.name).join("、");
    return `<article class="recipe-card" data-recipe-id="${attr(recipe.id)}" ${collectionId ? `data-collection-id="${attr(collectionId)}"` : ""}>
      <span class="seal ${sealTone} serif-cn" aria-hidden="true">${sealChar}</span>
      <div class="recipe-card-main" role="button" tabindex="0" aria-label="打开菜谱 ${attr(recipe.name)}">
        <div><h2 class="serif-cn">${escapeHtml(recipe.name)}</h2>${readinessHtml}</div>
        <div class="meta tnum"><span>${escapeHtml(recipe.cuisine)}</span><span>${escapeHtml(recipe.category)}</span><span>${recipe.minutes || "-"} 分钟</span><span>${escapeHtml(recipe.difficulty)}</span></div>
        ${mainNames ? `<div class="meta" style="margin-top:3px">${escapeHtml(mainNames)}</div>` : ""}
      </div>
      <button class="favorite-button ${lastFavPopId === recipe.id ? "fav-pop" : ""}" type="button" aria-label="${favorite ? "取消收藏" : "收藏"} ${attr(recipe.name)}" aria-pressed="${favorite}">${icons.favorite}</button>
    </article>`;
  }

  function bindRecipeCards() {
    main.querySelectorAll(".recipe-card").forEach((card) => {
      const open = () => navigate("recipe", { id: card.dataset.recipeId, collectionId: card.dataset.collectionId || "" });
      card.querySelector(".recipe-card-main").addEventListener("click", open);
      card.querySelector(".recipe-card-main").addEventListener("keydown", (event) => { if (event.key === "Enter" || event.key === " ") { event.preventDefault(); open(); } });
      card.querySelector(".favorite-button").addEventListener("click", () => {
        const id = card.dataset.recipeId;
        data.favorites = data.favorites.includes(id) ? data.favorites.filter((item) => item !== id) : [...data.favorites, id];
        lastFavPopId = id;
        saveData(); render();
        setTimeout(() => { lastFavPopId = ""; }, 350);
      });
    });
  }

  async function acquireWakeLock() {
    if (!("wakeLock" in navigator)) {
      showToast("当前浏览器暂不支持自动屏幕常亮");
      wakeLockRequested = false;
      return;
    }
    try {
      wakeLockSentinel = await navigator.wakeLock.request("screen");
      wakeLockRequested = true;
      wakeLockSentinel.addEventListener("release", () => { wakeLockSentinel = null; });
    } catch (_) {
      wakeLockRequested = false;
      showToast("未能开启屏幕常亮");
    }
  }

  function releaseWakeLock() {
    wakeLockRequested = false;
    if (wakeLockSentinel) {
      wakeLockSentinel.release().catch(() => {});
      wakeLockSentinel = null;
    }
  }

  function clearStepTimerInterval() {
    if (stepTickInterval) { clearInterval(stepTickInterval); stepTickInterval = null; }
  }

  function renderRecipeDetail(id, collectionId) {
    const recipe = findRecipe(id, collectionId);
    if (!recipe) { setHeader("菜谱", "内容不存在"); shell('<section class="empty-state"><h2>没有找到这道菜</h2><p>它可能已从菜谱集中移除。</p></section>'); return; }
    setHeader(recipe.name, `${recipe.cuisine} · ${recipe.category}`);

    const pantryByCanonical = new Map();
    data.pantry.forEach((item) => {
      if (item.status !== "用完") pantryByCanonical.set(core.canonicalizeIngredient(item.name), item.status);
    });
    const mainIngredients = (recipe.ingredients || []).filter((it) => !it.staple);
    const missingNames = mainIngredients.filter((it) => !pantryByCanonical.has(core.canonicalizeIngredient(it.name))).map((it) => it.name);
    const haveCount = mainIngredients.length - missingNames.length;
    const favorite = data.favorites.includes(recipe.id);

    const doneSet = stepDoneMap[recipe.id] || new Set();
    stepDoneMap[recipe.id] = doneSet;
    const steps = recipe.steps || [];
    const currentStepIdx = steps.findIndex((_, idx) => !doneSet.has(idx));

    shell(`
      <section class="e-card detail-hero">
        <div class="hero-sheen"></div>
        <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;flex-wrap:wrap">
          <span class="pill-tag warm">${escapeHtml(recipe.cuisine)} · ${escapeHtml(recipe.category)}</span>
          <div style="display:flex;gap:6px">
            <button class="chip ${wakeLockRequested ? "is-active" : ""}" id="toggle-wakelock" type="button">☀ ${wakeLockRequested ? "常亮中" : "屏幕常亮"}</button>
            <button class="chip ${favorite ? "is-active" : ""}" id="toggle-detail-fav" type="button">${favorite ? "★ 已收藏" : "☆ 收藏"}</button>
          </div>
        </div>
        <h1 class="serif-cn">${escapeHtml(recipe.name)}</h1>
        <div class="metric-grid tnum">
          <div><strong>${recipe.minutes || "-"} 分钟</strong><span>预计用时</span></div>
          <div><strong>${recipe.servings} 人份</strong><span>参考份量</span></div>
          <div><strong>${escapeHtml(recipe.difficulty)}</strong><span>${escapeHtml(recipe.flavor)}</span></div>
        </div>
      </section>

      <section class="detail-section">
        <div class="detail-section-head">
          <h2>食材对照${mainIngredients.length ? ` · 已有 ${haveCount}/${mainIngredients.length}` : ""}</h2>
          ${missingNames.length ? `<button class="chip" id="add-ingredients" type="button" style="background:var(--warm-soft);color:var(--warm)">＋ 一键加缺料 (${missingNames.length})</button>` : '<span class="pill-tag">主料已齐</span>'}
        </div>
        <div class="e-card ingredient-card">
          ${(recipe.ingredients || []).map((item) => {
            const st = pantryByCanonical.get(core.canonicalizeIngredient(item.name));
            const dotCls = item.staple ? "" : (st ? "have" : "missing");
            const badge = item.staple ? '<span style="font-size:11px;color:var(--muted)">常备</span>' : (st ? `<span style="font-size:11px;color:var(--accent);font-weight:700">菜篮${st}</span>` : '<span style="font-size:11px;color:var(--warm);font-weight:700">缺料</span>');
            return `<div class="ingredient-row"><button class="ingredient-name-btn" type="button" data-ingredient="${attr(item.name)}"><span class="status-dot ${dotCls}"></span><span>${escapeHtml(item.name)}</span>${badge}</button><span class="tnum" style="color:var(--muted);font-size:13px">${escapeHtml(item.amount || "适量")}</span></div>`;
          }).join("") || '<div class="ingredient-row">尚未记录食材</div>'}
        </div>
      </section>

      <section class="detail-section">
        <div class="detail-section-head">
          <h2>烹饪步骤（轻点勾选进度）</h2>
          <span class="tnum" style="font-size:12px;font-weight:700;color:var(--accent)">${doneSet.size} / ${steps.length}</span>
        </div>
        <div class="step-cards">
          ${steps.map((step, idx) => {
            const done = doneSet.has(idx);
            const isCurrent = idx === currentStepIdx;
            const timerKey = `${recipe.id}:${idx}`;
            const defaultSec = core.extractStepSeconds(step);
            const tState = stepTimers[timerKey];
            const remaining = tState ? tState.remaining : defaultSec;
            const running = Boolean(tState && tState.running);
            return `<div class="e-card step-card ${done ? "is-done" : ""} ${isCurrent ? "is-current" : ""}" data-step-idx="${idx}" role="button" tabindex="0">
              <span class="step-num">${done ? "✓" : idx + 1}</span>
              <div style="flex:1;min-width:0">
                ${isCurrent ? '<div style="font-size:11px;font-weight:800;color:var(--accent);margin-bottom:2px">当前步骤</div>' : ""}
                <div class="step-text">${escapeHtml(step)}</div>
                ${defaultSec > 0 ? `<button class="step-timer-btn tnum ${running ? "is-running" : ""}" data-timer-idx="${idx}" type="button">⏱ ${running ? "计时中 " : "定时 "}${core.formatCountdown(remaining)}</button>` : ""}
              </div>
            </div>`;
          }).join("") || '<div class="notice">尚未记录步骤</div>'}
        </div>
      </section>

      ${recipe.tips ? `<section class="detail-section"><div class="detail-section-head"><h2>小贴士</h2></div><div class="notice" style="background:var(--gold-soft);color:var(--ink)">${escapeHtml(recipe.tips)}</div></section>` : ""}
      ${recipe.custom ? '<section class="detail-section button-row"><button class="secondary-button" id="edit-recipe" type="button">编辑这道菜谱</button></section>' : ""}`);

    document.getElementById("toggle-wakelock").addEventListener("click", async () => {
      if (wakeLockRequested) { releaseWakeLock(); showToast("已关闭屏幕常亮"); }
      else { await acquireWakeLock(); if (wakeLockRequested) showToast("已开启做菜屏幕常亮"); }
      renderRecipeDetail(id, collectionId);
    });
    document.getElementById("toggle-detail-fav").addEventListener("click", () => {
      data.favorites = data.favorites.includes(recipe.id) ? data.favorites.filter((x) => x !== recipe.id) : [...data.favorites, recipe.id];
      saveData(); renderRecipeDetail(id, collectionId);
    });
    const addMissingBtn = document.getElementById("add-ingredients");
    if (addMissingBtn) {
      addMissingBtn.addEventListener("click", () => {
        data.shopping = [...new Set([...data.shopping, ...missingNames])];
        saveData();
        showToast(`已将 ${missingNames.length} 样缺少食材加入采购清单`);
      });
    }
    main.querySelectorAll("[data-ingredient]").forEach((button) => button.addEventListener("click", () => { filters.query = button.dataset.ingredient; navigate("recipes"); }));
    main.querySelectorAll("[data-step-idx]").forEach((card) => {
      card.addEventListener("click", (event) => {
        if (event.target.closest("[data-timer-idx]")) return;
        const idx = Number(card.dataset.stepIdx);
        if (doneSet.has(idx)) doneSet.delete(idx); else doneSet.add(idx);
        renderRecipeDetail(id, collectionId);
      });
    });
    main.querySelectorAll("[data-timer-idx]").forEach((btn) => {
      btn.addEventListener("click", (event) => {
        event.stopPropagation();
        const idx = Number(btn.dataset.timerIdx);
        const timerKey = `${recipe.id}:${idx}`;
        const defaultSec = core.extractStepSeconds(steps[idx]);
        if (!stepTimers[timerKey] || stepTimers[timerKey].remaining <= 0) {
          stepTimers[timerKey] = { remaining: defaultSec, running: true };
        } else {
          stepTimers[timerKey].running = !stepTimers[timerKey].running;
        }
        if (stepTimers[timerKey].running && !stepTickInterval) {
          stepTickInterval = setInterval(() => {
            let active = false;
            Object.entries(stepTimers).forEach(([k, val]) => {
              if (val.running && val.remaining > 0) {
                val.remaining -= 1;
                active = true;
                if (val.remaining === 0) { val.running = false; showToast("步骤计时时间到！"); }
              }
            });
            if (!active) clearStepTimerInterval();
            if (route.name === "recipe" && route.id === id) renderRecipeDetail(id, collectionId);
          }, 1000);
        }
        renderRecipeDetail(id, collectionId);
      });
    });
    const edit = document.getElementById("edit-recipe");
    if (edit) edit.addEventListener("click", () => navigate("recipeForm", { id: recipe.id, collectionId: collectionId || "" }));
  }

  function renderRecipeForm(id, collectionId) {
    const existing = id ? findRecipe(id, collectionId) : null;
    setHeader(existing ? "编辑菜谱" : "新建菜谱", collectionId || "保存在本机");
    const targetCollections = visibleCollectionList().filter((item) => item.editable);
    shell(`
      <form class="form" id="recipe-form">
        <div class="field"><label for="recipe-name">菜名</label><input id="recipe-name" required maxlength="60" value="${attr(existing && existing.name)}"></div>
        <div class="two-column">
          <div class="field"><label for="recipe-cuisine">菜系</label><select id="recipe-cuisine">${core.CUISINES.map((value) => `<option ${existing && existing.cuisine === value ? "selected" : ""}>${value}</option>`).join("")}</select></div>
          <div class="field"><label for="recipe-category">做法</label><select id="recipe-category">${core.CATEGORIES.map((value) => `<option ${existing && existing.category === value ? "selected" : ""}>${value}</option>`).join("")}</select></div>
        </div>
        <div class="two-column"><div class="field"><label for="recipe-minutes">分钟</label><input id="recipe-minutes" type="number" min="0" max="1440" value="${existing ? existing.minutes : 20}"></div><div class="field"><label for="recipe-servings">人份</label><input id="recipe-servings" type="number" min="1" max="99" value="${existing ? existing.servings : 2}"></div></div>
        <div class="field"><label for="recipe-flavor">口味</label><input id="recipe-flavor" maxlength="30" value="${attr(existing && existing.flavor)}"></div>
        <div class="field">
          <label>快捷添加食材（免手打竖线）</label>
          <div class="quick-add-row">
            <input id="quick-ing-name" placeholder="食材名，如 番茄">
            <input id="quick-ing-amt" placeholder="用量，如 2个">
            <button class="secondary-button" id="quick-ing-add" type="button" style="min-height:48px;padding:0 12px">＋</button>
          </div>
        </div>
        <div class="field"><label for="recipe-ingredients">食材清单</label><textarea id="recipe-ingredients" placeholder="每行一个，例如：西红柿 | 2个">${escapeHtml(existing ? existing.ingredients.map((item) => `${item.name}${item.amount ? ` | ${item.amount}` : ""}${item.staple ? " | 常备" : ""}`).join("\n") : "")}</textarea></div>
        <div class="field"><label for="recipe-steps">步骤</label><textarea id="recipe-steps" placeholder="每行一个步骤，写入“10分钟”会自动识别定时">${escapeHtml(existing ? existing.steps.join("\n") : "")}</textarea></div>
        <div class="field"><label for="recipe-tips">小贴士</label><textarea id="recipe-tips">${escapeHtml(existing && existing.tips)}</textarea></div>
        ${!collectionId && targetCollections.length ? `<div class="field"><label for="recipe-target">保存位置</label><select id="recipe-target"><option value="">仅保存在本机</option>${targetCollections.map((item) => `<option value="${attr(item.id)}">${escapeHtml(item.id)} · ${escapeHtml(item.name)}</option>`).join("")}</select></div>` : ""}
        <div class="button-row"><button class="primary-button" type="submit">保存菜谱</button>${existing ? '<button class="danger-button" id="delete-recipe" type="button">删除</button>' : ""}</div>
      </form>`);

    document.getElementById("quick-ing-add").addEventListener("click", () => {
      const nameEl = document.getElementById("quick-ing-name");
      const amtEl = document.getElementById("quick-ing-amt");
      const box = document.getElementById("recipe-ingredients");
      const n = nameEl.value.trim();
      if (!n) return;
      const line = `${n} | ${amtEl.value.trim() || "适量"}`;
      box.value = box.value.trim() ? `${box.value.trim()}\n${line}` : line;
      nameEl.value = ""; amtEl.value = ""; nameEl.focus();
    });

    document.getElementById("recipe-form").addEventListener("submit", (event) => {
      event.preventDefault();
      const ingredients = document.getElementById("recipe-ingredients").value.split(/\r?\n/).map((line) => line.trim()).filter(Boolean).map((line) => { const [name, amount, marker] = line.split(/[|｜]/).map((item) => item.trim()); return { name, amount: amount || "", staple: marker === "常备" }; });
      const recipe = core.normalizeRecipe({
        ...(existing || {}), id: existing ? existing.id : core.uuid("custom"), name: document.getElementById("recipe-name").value,
        cuisine: document.getElementById("recipe-cuisine").value, category: document.getElementById("recipe-category").value,
        minutes: document.getElementById("recipe-minutes").value, servings: document.getElementById("recipe-servings").value,
        flavor: document.getElementById("recipe-flavor").value, difficulty: existing ? existing.difficulty : "简单",
        ingredients, steps: document.getElementById("recipe-steps").value.split(/\r?\n/), tips: document.getElementById("recipe-tips").value, custom: true
      }, true);
      const targetId = collectionId || (document.getElementById("recipe-target") && document.getElementById("recipe-target").value);
      saveRecipeToTarget(recipe, targetId); showToast("菜谱已保存"); history.back();
    });
    const remove = document.getElementById("delete-recipe");
    if (remove) remove.addEventListener("click", () => confirmAction("删除这道菜谱？", "删除后可通过此前导出的备份恢复。", () => { deleteRecipe(existing.id, collectionId); history.back(); }));
  }

  function saveRecipeToTarget(recipe, collectionId) {
    if (collectionId) {
      const collection = data.cloudState.collections[collectionId];
      if (!collection) return;
      collection.recipes = [...collection.recipes.filter((item) => item.id !== recipe.id), recipe];
      collection.updatedAt = Date.now();
      data.dirtyCollections = [...new Set([...data.dirtyCollections, collectionId])];
    } else data.customRecipes = [...data.customRecipes.filter((item) => item.id !== recipe.id), recipe];
    saveData();
  }

  function deleteRecipe(id, collectionId) {
    if (collectionId && data.cloudState.collections[collectionId]) {
      data.cloudState.collections[collectionId].recipes = data.cloudState.collections[collectionId].recipes.filter((item) => item.id !== id);
      data.cloudState.collections[collectionId].updatedAt = Date.now();
      data.dirtyCollections = [...new Set([...data.dirtyCollections, collectionId])];
    } else data.customRecipes = data.customRecipes.filter((item) => item.id !== id);
    data.favorites = data.favorites.filter((item) => item !== id); saveData();
  }

  function showSearchSheet() {
    showModal("搜索菜谱", `<form class="form" id="search-form"><div class="field"><label for="search-query">菜名、口味或食材（支持番茄/西红柿同义词）</label><input id="search-query" type="search" value="${attr(filters.query)}" autofocus></div><div class="button-row"><button class="primary-button" type="submit">查看结果</button><button class="secondary-button" id="clear-search" type="button">清除</button></div></form>`, (sheet) => {
      sheet.querySelector("#search-form").addEventListener("submit", (event) => { event.preventDefault(); filters.query = sheet.querySelector("#search-query").value.trim(); closeModal(); render(); });
      sheet.querySelector("#clear-search").addEventListener("click", () => { filters.query = ""; closeModal(); render(); });
    });
  }

  function showFilterSheet() {
    showModal("筛选与排序", `<form class="form" id="filter-form">
      <div class="field"><label for="filter-scope">范围</label><select id="filter-scope"><option value="all">全部菜谱</option><option value="favorites">我的收藏</option><option value="custom">自定义</option></select></div>
      <div class="field"><label for="filter-cuisine">菜系</label><select id="filter-cuisine"><option value="all">全部菜系</option>${core.CUISINES.map((value) => `<option>${value}</option>`).join("")}</select></div>
      <div class="field"><label for="filter-category">做法</label><select id="filter-category"><option value="all">全部做法</option>${core.CATEGORIES.map((value) => `<option>${value}</option>`).join("")}</select></div>
      <div class="field"><label for="filter-sort">排序</label><select id="filter-sort"><option value="habit">按使用习惯</option><option value="name">按菜名</option></select></div>
      <div class="button-row"><button class="primary-button" type="submit">应用筛选</button><button class="secondary-button" id="reset-filter" type="button">重置</button></div></form>`, (sheet) => {
        sheet.querySelector("#filter-scope").value = filters.scope; sheet.querySelector("#filter-cuisine").value = filters.cuisine; sheet.querySelector("#filter-category").value = filters.category; sheet.querySelector("#filter-sort").value = filters.habit ? "habit" : "name";
        sheet.querySelector("#filter-form").addEventListener("submit", (event) => { event.preventDefault(); filters.scope = sheet.querySelector("#filter-scope").value; filters.cuisine = sheet.querySelector("#filter-cuisine").value; filters.category = sheet.querySelector("#filter-category").value; filters.habit = sheet.querySelector("#filter-sort").value === "habit"; closeModal(); render(); });
        sheet.querySelector("#reset-filter").addEventListener("click", () => { filters = { ...filters, scope: "all", cuisine: "all", category: "all", habit: true }; closeModal(); render(); });
      });
  }

  function renderPantry() {
    setHeader("我的菜篮", "轻点右侧徽章可一步改余量");
    const matches = core.matchRecipes(allRecipes(false), data.pantry);
    const canCook = matches.filter((m) => m.canCook).length;
    const filtered = data.pantry.filter((item) => {
      if (pantryFilter === "WEEK") return isThisWeek(item.purchasedAt);
      if (pantryFilter === "LOW") return item.status === "不多";
      if (pantryFilter === "EMPTY") return item.status === "用完";
      return true;
    });
    const shelves = {};
    core.SHELVES.forEach((s) => { shelves[s] = []; });
    filtered.forEach((item) => {
      const cat = core.SHELVES.includes(item.category) ? item.category : core.guessIngredientCategory(item.name);
      (shelves[cat] = shelves[cat] || []).push(item);
    });
    const nonEmptyShelves = Object.entries(shelves).filter((entry) => entry[1].length);

    shell(`
      <div class="screen-heading">
        <div><h1 class="serif-cn">我的菜篮</h1><p>${data.pantry.length} 种食材 · 支持同义词匹配</p></div>
        <div class="toolbar"><button class="primary-button" id="add-pantry" type="button" style="min-height:44px">＋ 添食材</button></div>
      </div>

      <button class="hero-editorial e-card-press" id="open-matches" type="button" style="width:100%;padding:14px 16px;text-align:left;margin-bottom:12px;border:0;display:flex;align-items:center;justify-content:space-between;gap:10px">
        <div class="hero-sheen"></div>
        <div><strong style="display:block;font-size:15px">看看现在能做什么</strong><span style="font-size:12px;color:var(--hero-muted)">充足与不多参与匹配 · 用完自动排除</span></div>
        <span class="hero-badge" style="white-space:nowrap">${canCook} 道可做 ›</span>
      </button>

      <div class="chip-scroll">
        <button class="chip" data-pf="ALL" aria-pressed="${pantryFilter === "ALL"}" type="button">全部 (${data.pantry.length})</button>
        <button class="chip" data-pf="WEEK" aria-pressed="${pantryFilter === "WEEK"}" type="button">本周新购</button>
        <button class="chip" data-pf="LOW" aria-pressed="${pantryFilter === "LOW"}" type="button">余量不多</button>
        <button class="chip" data-pf="EMPTY" aria-pressed="${pantryFilter === "EMPTY"}" type="button">已经用完</button>
      </div>

      ${nonEmptyShelves.length ? `<div class="pantry-list">${nonEmptyShelves.map(([shelf, items]) => {
        const [sealChar, sealTone] = sealForShelf(shelf);
        return `<section class="pantry-shelf">
          <div class="shelf-head"><span class="seal small ${sealTone} serif-cn">${sealChar}</span><strong>${escapeHtml(shelf)}</strong><span>${items.length} 种</span></div>
          ${items.map((item) => {
            const cls = item.status === "充足" ? "full" : (item.status === "不多" ? "low" : "empty");
            return `<div class="pantry-row">
              <button type="button" data-pantry-lookup="${attr(item.name)}" style="flex:1;min-width:0;border:0;background:transparent;text-align:left;padding:0">
                <strong style="display:block;font-size:15px">${escapeHtml(item.name)}</strong>
                <span style="font-size:12px;color:var(--muted)">${escapeHtml((item.quantity + item.unit).trim() || "未记录数量")}${isThisWeek(item.purchasedAt) ? " · 本周购入" : ""}</span>
              </button>
              <button class="pantry-status-btn ${cls} ${lastToggledPantryId === item.id ? "jelly-tap" : ""}" data-cycle-pantry="${attr(item.id)}" type="button">${escapeHtml(item.status)} ↻</button>
              <button class="text-button" data-edit-pantry="${attr(item.id)}" type="button">调整</button>
            </div>`;
          }).join("")}
        </section>`;
      }).join("")}</div>` : '<section class="empty-state"><h2>当前筛选下没有食材</h2><p>点击右上角添入家里现有的食材，或切换筛选。</p></section>'}`);

    document.getElementById("add-pantry").addEventListener("click", () => showPantryForm());
    document.getElementById("open-matches").addEventListener("click", () => navigate("matches"));
    main.querySelectorAll("[data-pf]").forEach((btn) => btn.addEventListener("click", () => { pantryFilter = btn.dataset.pf; renderPantry(); }));
    main.querySelectorAll("[data-pantry-lookup]").forEach((btn) => btn.addEventListener("click", () => { filters.query = btn.dataset.pantryLookup; navigate("recipes"); }));
    main.querySelectorAll("[data-cycle-pantry]").forEach((btn) => btn.addEventListener("click", () => {
      const id = btn.dataset.cyclePantry;
      const item = data.pantry.find((it) => it.id === id);
      if (!item) return;
      const order = ["充足", "不多", "用完"];
      item.status = order[(order.indexOf(item.status) + 1) % order.length];
      lastToggledPantryId = id;
      saveData();
      renderPantry();
      setTimeout(() => { lastToggledPantryId = ""; }, 300);
      if (item.status === "用完") {
        showToast(`「${item.name}」已标记用完`, false, "加入清单", () => {
          data.shopping = [...new Set([...data.shopping, item.name])];
          saveData();
          showToast(`已将「${item.name}」加入采购清单`);
        });
      }
    }));
    main.querySelectorAll("[data-edit-pantry]").forEach((button) => button.addEventListener("click", () => showPantryForm(data.pantry.find((item) => item.id === button.dataset.editPantry))));
  }

  function showPantryForm(existing) {
    showModal(existing ? "调整食材" : "添入菜篮", `<form class="form" id="pantry-form"><div class="field"><label for="pantry-name">食材名称</label><input id="pantry-name" required value="${attr(existing && existing.name)}"></div><div class="two-column"><div class="field"><label for="pantry-quantity">数量</label><input id="pantry-quantity" value="${attr(existing && existing.quantity)}"></div><div class="field"><label for="pantry-unit">单位</label><input id="pantry-unit" value="${attr(existing && existing.unit)}"></div></div><div class="field"><label for="pantry-category">分类</label><select id="pantry-category">${core.SHELVES.map((value) => `<option ${existing && existing.category === value ? "selected" : ""}>${value}</option>`).join("")}</select></div><div class="field"><label for="pantry-status">余量</label><select id="pantry-status">${["充足", "不多", "用完"].map((value) => `<option ${existing && existing.status === value ? "selected" : ""}>${value}</option>`).join("")}</select></div><div class="button-row"><button class="primary-button" type="submit">保存食材</button>${existing ? '<button class="danger-button" id="delete-pantry" type="button">移出菜篮</button>' : ""}</div></form>`, (sheet) => {
      sheet.querySelector("#pantry-form").addEventListener("submit", (event) => {
        event.preventDefault();
        const name = sheet.querySelector("#pantry-name").value.trim();
        const selectedCat = sheet.querySelector("#pantry-category").value;
        const item = { ...(existing || {}), id: existing ? existing.id : core.uuid("pantry"), name, quantity: sheet.querySelector("#pantry-quantity").value.trim(), unit: sheet.querySelector("#pantry-unit").value.trim(), category: existing ? selectedCat : (selectedCat === "时蔬" ? core.guessIngredientCategory(name) : selectedCat), status: sheet.querySelector("#pantry-status").value, purchasedAt: Date.now(), note: "" };
        data.pantry = [...data.pantry.filter((value) => value.id !== item.id), item];
        saveData(); closeModal(); render();
      });
      const del = sheet.querySelector("#delete-pantry");
      if (del) del.addEventListener("click", () => { data.pantry = data.pantry.filter((it) => it.id !== existing.id); saveData(); closeModal(); render(); });
    });
  }

  function renderMatches() {
    setHeader("现在能做", "支持同义词匹配（如番茄=西红柿）");
    const matches = core.matchRecipes(allRecipes(false), data.pantry);
    shell(`<div class="screen-heading"><div><h1 class="serif-cn">食材匹配</h1><p>${matches.length} 道可做或接近可做</p></div></div>${matches.length ? `<div class="recipe-list">${matches.map((item) => {
      const [sealChar, sealTone] = sealForCuisine(item.recipe.cuisine);
      return `<article class="recipe-card" data-recipe-id="${attr(item.recipe.id)}"><span class="seal ${sealTone} serif-cn">${sealChar}</span><div class="recipe-card-main" role="button" tabindex="0"><div><h2 class="serif-cn">${escapeHtml(item.recipe.name)}</h2><span class="readiness-tag ${item.canCook ? "ready" : "missing"}">${item.canCook ? "可以开做" : `${item.percent}%`}</span></div><div class="meta"><span>${item.canCook ? "主料已齐全" : `还缺：${item.missing.map(escapeHtml).join("、")}`}</span></div></div>${item.missing.length ? `<button class="favorite-button" type="button" aria-label="加入缺少食材到清单">${icons.shopping}</button>` : '<span></span>'}</article>`;
    }).join("")}</div>` : '<section class="empty-state"><h2>暂时没有匹配结果</h2><p>先在菜篮添加现有食材。</p></section>'}`);
    main.querySelectorAll(".recipe-card").forEach((card, index) => {
      const match = matches[index];
      card.querySelector(".recipe-card-main").addEventListener("click", () => navigate("recipe", { id: match.recipe.id }));
      const addBtn = card.querySelector(".favorite-button");
      if (addBtn) addBtn.addEventListener("click", () => { data.shopping = [...new Set([...data.shopping, ...match.missing])]; saveData(); showToast("缺少食材已加入采购清单"); });
    });
  }

  function renderShopping() {
    setHeader("采购清单", "按超市货架自动归类 · 勾选零打断");
    const checkedSet = new Set(data.shoppingChecked || []);
    const todo = data.shopping.filter((item) => !checkedSet.has(item));
    const bought = data.shopping.filter((item) => checkedSet.has(item));
    const groupedTodo = core.groupShoppingItems(todo);

    shell(`
      <div class="screen-heading">
        <div><h1 class="serif-cn">采购清单</h1><p>待买 ${todo.length} 项${bought.length ? ` · 已买到 ${bought.length} 项` : ""}</p></div>
        <div class="toolbar"><button class="primary-button" id="add-shopping" type="button" style="min-height:44px">＋ 记一样</button></div>
      </div>

      ${data.shopping.length ? `
        <div class="shopping-list" style="${bought.length ? "padding-bottom:78px" : ""}">
          ${groupedTodo.length ? groupedTodo.map(([shelf, items]) => `
            <section class="shopping-group">
              <div class="shopping-group-title">${escapeHtml(shelf)}</div>
              ${items.map((item) => `<button class="shopping-row" data-toggle-shop="${attr(item)}" type="button"><span class="check-box"></span><span class="shopping-name" style="flex:1;font-weight:650">${escapeHtml(item)}</span><span style="font-size:11px;color:var(--muted)">轻点划掉</span></button>`).join("")}
            </section>`).join("") : '<section class="notice" style="text-align:center">待买项已全部划掉，点下方一键放入菜篮！</section>'}

          ${bought.length ? `
            <div class="section-label">已买到 · ${bought.length} 项（点击可取消勾选）</div>
            <section class="shopping-group" style="opacity:.78">
              ${bought.map((item) => `<button class="shopping-row is-bought" data-toggle-shop="${attr(item)}" type="button"><span class="check-box">✓</span><span class="shopping-name" style="flex:1">${escapeHtml(item)}</span><span style="font-size:11px;color:var(--muted)">${escapeHtml(core.guessIngredientCategory(item))}</span></button>`).join("")}
            </section>` : ""}

          <div class="button-row" style="margin-top:8px"><button class="danger-button" id="clear-shopping" type="button">清空清单</button></div>
        </div>
        ${bought.length ? `<div class="batch-bar"><span>已买到 ${bought.length} 项</span><button id="batch-restock" type="button">一键放入菜篮 →</button></div>` : ""}`
        : '<section class="empty-state"><h2>采购清单是空的</h2><p>可以手动添加，或从菜谱和匹配结果一键加入缺少食材。</p></section>'}`);

    document.getElementById("add-shopping").addEventListener("click", () => showTextPrompt("添加采购项", "食材名称", "", (value) => { data.shopping = [...new Set([...data.shopping, value])]; saveData(); render(); }));
    main.querySelectorAll("[data-toggle-shop]").forEach((btn) => btn.addEventListener("click", () => {
      const name = btn.dataset.toggleShop;
      const set = new Set(data.shoppingChecked || []);
      if (set.has(name)) set.delete(name); else set.add(name);
      data.shoppingChecked = [...set];
      saveData(); renderShopping();
    }));
    const batchBtn = document.getElementById("batch-restock");
    if (batchBtn) {
      batchBtn.addEventListener("click", () => {
        const toRestock = [...(data.shoppingChecked || [])];
        if (!toRestock.length) return;
        lastRestockedBackup = { shopping: [...data.shopping], shoppingChecked: [...data.shoppingChecked], pantry: data.pantry.map((x) => ({ ...x })) };
        const existingCanonical = new Map(data.pantry.map((it) => [core.canonicalizeIngredient(it.name), it]));
        toRestock.forEach((name) => {
          const hit = existingCanonical.get(core.canonicalizeIngredient(name));
          if (hit) { hit.status = "充足"; hit.purchasedAt = Date.now(); }
          else {
            const added = { id: core.uuid("pantry"), name, category: core.guessIngredientCategory(name), quantity: "", unit: "", status: "充足", purchasedAt: Date.now(), note: "" };
            data.pantry.push(added);
            existingCanonical.set(core.canonicalizeIngredient(name), added);
          }
        });
        const removeSet = new Set(toRestock);
        data.shopping = data.shopping.filter((it) => !removeSet.has(it));
        data.shoppingChecked = [];
        saveData();
        renderShopping();
        showToast(`已将 ${toRestock.length} 项一键补货入菜篮`, false, "撤销", () => {
          if (!lastRestockedBackup) return;
          data.shopping = lastRestockedBackup.shopping;
          data.shoppingChecked = lastRestockedBackup.shoppingChecked;
          data.pantry = lastRestockedBackup.pantry;
          lastRestockedBackup = null;
          saveData();
          renderShopping();
        });
      });
    }
    const clear = document.getElementById("clear-shopping");
    if (clear) clear.addEventListener("click", () => confirmAction("清空采购清单？", "这会移除当前全部采购项。", () => { data.shopping = []; data.shoppingChecked = []; saveData(); render(); }));
  }

  function renderSpecials() {
    setHeader("特典菜谱", "两席特典，独立于个人菜谱集");
    const fengProgress = getSpecialProgress("feng");
    const resumeHint = fengProgress.lastRecipeIndex >= 0 ? `上次看到 #${String(fengProgress.lastRecipeIndex + 1).padStart(3, "0")} · ${fengProgress.lastRecipeTitle}` : `${yunfeng.length || 150} 道收藏 · 自动记忆位置`;
    shell(`<div class="screen-heading"><div><h1 class="serif-cn">特典菜谱</h1><p>云峰已收录 ${yunfeng.length || 150} 道，外链返回保持原位不置顶。</p></div></div><div class="special-list">
      <button class="special-card e-card-press" data-special="ting" type="button" style="padding:18px;text-align:left"><span class="special-mark" style="color:var(--accent)">四时特典</span><h2 class="serif-cn" style="margin:6px 0">婷馔清欢</h2><span style="color:var(--muted);font-size:13px">人间有味，四时清欢。</span></button>
      <button class="special-card e-card-press" data-special="feng" type="button" style="padding:18px;text-align:left"><span class="special-mark">云峰特典</span><h2 class="serif-cn" style="margin:6px 0">楚天云岫 · 云峰特典</h2><span style="color:var(--muted);font-size:13px">${escapeHtml(resumeHint)}</span></button>
    </div>`);
    main.querySelectorAll("[data-special]").forEach((button) => button.addEventListener("click", () => {
      if (button.dataset.special === "feng") specialPulseAnchor = true;
      navigate("specialDetail", { id: button.dataset.special });
    }));
  }

  function renderSpecialDetail(id) {
    const isFeng = id === "feng";
    const heading = isFeng ? "楚天云岫 · 云峰特典" : "婷馔清欢";
    setHeader(heading, isFeng ? "150 道收藏 · 返回自动保持原位" : "四时特典");
    if (!isFeng) {
      shell('<section class="e-card detail-hero"><h1 class="serif-cn">婷馔清欢</h1><p style="color:var(--muted)">人间有味，四时清欢。</p></section><section class="empty-state section"><h2>尚待入席</h2><p>这一席会在后续迭代继续补充。</p></section>');
      return;
    }

    const progress = getSpecialProgress("feng");
    const q = specialQuery.trim().toLowerCase();
    const indexed = yunfeng.map((item, idx) => ({ item, idx }));
    const filtered = q ? indexed.filter(({ item, idx }) => item.title.toLowerCase().includes(q) || String(idx + 1).padStart(3, "0").includes(q)) : indexed;
    const hasAnchor = progress.lastRecipeIndex >= 0 && progress.lastRecipeTitle;
    const anchorPad = String(progress.lastRecipeIndex + 1).padStart(3, "0");

    shell(`
      <div class="screen-heading">
        <div><h1 class="serif-cn">${heading}</h1><p>${filtered.length} / ${yunfeng.length} 道 · 点击跳原菜谱，返回停在原位置</p></div>
        <div class="toolbar">
          <button class="icon-button ${specialSearchOpen ? "is-active" : ""}" id="special-search-toggle" type="button" aria-label="搜索云峰特典">${icons.search}</button>
          <button class="icon-button ${progress.gridMode ? "is-active" : ""}" id="special-grid-toggle" type="button" aria-label="切换列表或双列视图">${icons.category}</button>
        </div>
      </div>

      ${specialSearchOpen ? `<div class="special-search-bar"><input id="special-search-input" type="search" value="${attr(specialQuery)}" placeholder="搜索菜名或 3 位序号，如 虾 / 048"></div>` : ""}
      ${hasAnchor ? `<div class="resume-ribbon"><span class="tnum" style="overflow:hidden;text-overflow:ellipsis;white-space:nowrap">上次看到 #${anchorPad} · ${escapeHtml(progress.lastRecipeTitle)}</span><button id="special-jump-anchor" type="button">回到此处</button></div>` : ""}

      <section class="special-list ${progress.gridMode ? "is-grid" : ""}" style="padding-bottom:68px">
        ${filtered.map(({ item, idx }) => {
          const pad = String(idx + 1).padStart(3, "0");
          const isLast = item.id === progress.lastRecipeId;
          return `<a class="special-card cover-special ${isLast ? "is-anchor" : ""}" data-special-recipe="${attr(item.id)}" data-special-index="${idx}" data-special-title="${attr(item.title)}" href="${attr(item.sourceUrl)}" target="_blank" rel="noopener noreferrer">
            <img src="${attr(item.coverUrl)}" alt="" loading="lazy" referrerpolicy="no-referrer">
            <div style="min-width:0">
              <div style="display:flex;align-items:center;justify-content:space-between;gap:6px">
                <span class="special-mark tnum">第 ${pad} 道</span>
                ${isLast ? '<span class="pill-tag warm" style="padding:1.5px 7px;font-size:10px">上次查看</span>' : ""}
              </div>
              <h2 class="serif-cn" style="margin:3px 0;font-size:15px">${escapeHtml(item.title)}</h2>
              <span style="font-size:11px;color:var(--accent);font-weight:650">下厨房原菜谱 ›</span>
            </div>
          </a>`;
        }).join("") || '<section class="empty-state"><h2>没有找到对应的收藏</h2><p>换个菜名或序号试试。</p></section>'}
      </section>

      <div class="float-capsule">
        ${hasAnchor ? `<button class="is-warm tnum" id="float-anchor" type="button">定位 #${anchorPad}</button>` : ""}
        <button id="float-top" type="button">↑ 顶部</button>
      </div>`);

    document.getElementById("special-search-toggle").addEventListener("click", () => {
      specialSearchOpen = !specialSearchOpen;
      if (!specialSearchOpen) specialQuery = "";
      renderSpecialDetail("feng");
      if (specialSearchOpen) {
        const input = document.getElementById("special-search-input");
        if (input) input.focus();
      }
    });
    const searchInput = document.getElementById("special-search-input");
    if (searchInput) {
      searchInput.addEventListener("input", () => {
        specialQuery = searchInput.value;
        renderSpecialDetail("feng");
        const refocused = document.getElementById("special-search-input");
        if (refocused) { refocused.focus(); refocused.setSelectionRange(refocused.value.length, refocused.value.length); }
      });
    }
    document.getElementById("special-grid-toggle").addEventListener("click", () => {
      persistSpecialScroll("feng", { gridMode: !progress.gridMode });
      renderSpecialDetail("feng");
    });

    const jumpAnchor = () => {
      if (specialQuery) { specialQuery = ""; specialSearchOpen = false; renderSpecialDetail("feng"); }
      requestAnimationFrame(() => {
        const card = main.querySelector(`[data-special-recipe="${CSS.escape(progress.lastRecipeId)}"]`);
        if (card) {
          card.scrollIntoView({ behavior: "smooth", block: "center" });
          card.classList.remove("is-pulse");
          void card.offsetWidth;
          card.classList.add("is-pulse");
        }
      });
    };
    const jumpBtn = document.getElementById("special-jump-anchor");
    if (jumpBtn) jumpBtn.addEventListener("click", jumpAnchor);
    const floatAnchor = document.getElementById("float-anchor");
    if (floatAnchor) floatAnchor.addEventListener("click", jumpAnchor);
    document.getElementById("float-top").addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));

    main.querySelectorAll("[data-special-recipe]").forEach((link) => {
      link.addEventListener("click", () => {
        persistSpecialScroll("feng", {
          scrollY: Math.max(0, Math.round(window.scrollY || 0)),
          lastRecipeId: link.dataset.specialRecipe,
          lastRecipeIndex: Number(link.dataset.specialIndex),
          lastRecipeTitle: link.dataset.specialTitle
        });
        saveResumeRoute();
      });
    });

    if (!specialQuery) {
      restoreSpecialScroll("feng", specialPulseAnchor);
      specialPulseAnchor = false;
    }
  }

  function renderCollections() {
    setHeader("个人菜谱集", "编号菜谱集与定制特典");
    const collections = visibleCollectionList();
    shell(`<div class="screen-heading"><div><h1 class="serif-cn">个人菜谱集</h1><p>先显示本机缓存，再按需从云端同步。</p></div><div class="toolbar"><button class="icon-button" id="sync-collections" type="button" aria-label="同步云端菜谱集">${icons.cloud}</button><button class="icon-button" id="add-collection" type="button" aria-label="创建菜谱集">${icons.add}</button></div></div>
      ${collections.length ? `<div class="collection-list">${collections.map((item) => `<button class="collection-card e-card-press" type="button" data-collection="${attr(item.id)}" style="padding:16px;text-align:left"><span class="special-mark">${item.type === "special" ? "定制特典" : "普通菜谱集"}</span><h2 class="serif-cn" style="margin:4px 0">${escapeHtml(item.name)}</h2><span style="color:var(--muted);font-size:12px">${escapeHtml(item.id)} · ${item.recipes.length} 道菜${data.dirtyCollections.includes(item.id) ? " · 待同步" : ""}</span></button>`).join("")}</div>` : '<section class="empty-state"><h2>还没有菜谱集</h2><p>创建普通菜谱集，或输入密钥解锁定制特典。</p></section>'}
      <section class="section button-row"><button class="secondary-button" id="unlock-special" type="button">输入特典密钥</button><button class="secondary-button" id="cloud-config" type="button">云端设置</button></section>
      <section class="section notice">云端只同步菜谱集和其中的自定义菜谱。皮肤、收藏、菜篮、采购清单、阅读位置和习惯排序只保存在当前设备。</section>`);
    main.querySelectorAll("[data-collection]").forEach((button) => button.addEventListener("click", () => navigate("collection", { id: button.dataset.collection })));
    document.getElementById("add-collection").addEventListener("click", createCollection);
    document.getElementById("unlock-special").addEventListener("click", unlockSpecial);
    document.getElementById("sync-collections").addEventListener("click", syncCollections);
    document.getElementById("cloud-config").addEventListener("click", showCloudSettings);
  }

  function createCollection() {
    showTextPrompt("创建普通菜谱集", "菜谱集名称", "我的菜谱集", async (name) => {
      const token = localStorage.getItem(CONFIG.tokenKey) || "";
      closeModal();
      if (token && navigator.onLine) {
        showToast("正在从云端分配连续编号…", true);
        try {
          const result = await createRemoteCollection(token, name);
          data.cloudState = result.state;
          data.cloudSyncedAt = Date.now();
          saveData();
          navigate("collection", { id: result.collection.id });
          showToast(`菜谱集 ${result.collection.id} 已创建`);
          return;
        } catch (error) {
          showToast(`${error.message || "云端创建失败"}，已改为本机待同步`);
        }
      }
      const result = core.allocateStandardCollection(data.cloudState, name);
      data.cloudState = result.state;
      data.dirtyCollections = [...new Set([...data.dirtyCollections, result.collection.id])];
      saveData();
      navigate("collection", { id: result.collection.id });
    });
  }

  function unlockSpecial() {
    showModal("解锁定制特典", `<form class="form" id="special-key-form"><div class="field"><label for="special-key">特典密钥</label><input id="special-key" autocomplete="off" required></div><div class="field"><label for="special-name">特典名称</label><input id="special-name" maxlength="40" value="${core.SPECIAL_NAME}"></div><button class="primary-button" type="submit">解锁特典</button></form>`, (sheet) => {
      sheet.querySelector("#special-key-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!core.isSpecialKeyValid(sheet.querySelector("#special-key").value)) { showToast("特典密钥不正确"); return; }
        const specialName = sheet.querySelector("#special-name").value;
        data.unlockedSpecials = [...new Set([...data.unlockedSpecials, core.SPECIAL_ID])];
        closeModal();
        const token = localStorage.getItem(CONFIG.tokenKey) || "";
        if (token && navigator.onLine) {
          showToast("正在获取定制特典…", true);
          try {
            const result = await ensureRemoteSpecial(token, specialName);
            data.cloudState = result.state;
            data.cloudSyncedAt = Date.now();
            saveData(); render(); showToast("定制特典已解锁");
            return;
          } catch (error) {
            showToast(`${error.message || "云端获取失败"}，已保留本机解锁`);
          }
        }
        const wasMissing = !data.cloudState.collections[core.SPECIAL_ID];
        const result = core.ensureSpecialCollection(data.cloudState, specialName);
        data.cloudState = result.state;
        if (wasMissing) data.dirtyCollections = [...new Set([...data.dirtyCollections, core.SPECIAL_ID])];
        saveData(); render();
      });
    });
  }

  function renderCollection(id) {
    const collection = visibleCollectionList().find((item) => item.id === id);
    if (!collection) { setHeader("个人菜谱集", "内容不可见"); shell('<section class="empty-state"><h2>没有找到这个菜谱集</h2><p>定制特典需要先输入正确密钥。</p></section>'); return; }
    setHeader(collection.name, `${collection.id} · ${collection.type === "special" ? "定制特典" : "普通菜谱集"}`);
    const recipes = core.sortByHabit(collection.recipes, data.usage);
    shell(`<div class="screen-heading"><div><h1 class="serif-cn">${escapeHtml(collection.name)}</h1><p>${escapeHtml(collection.id)} · ${recipes.length} 道菜${data.dirtyCollections.includes(collection.id) ? " · 待同步" : ""}</p></div><div class="toolbar"><button class="icon-button" id="rename-collection" type="button" aria-label="修改菜谱集名称">${icons.collections}</button><button class="icon-button" id="add-collection-recipe" type="button" aria-label="添加菜谱">${icons.add}</button></div></div>${recipes.length ? `<div class="recipe-list">${recipes.map((item) => recipeCard(item, collection.id, null)).join("")}</div>` : '<section class="empty-state"><h2>菜谱集还是空的</h2><p>添加第一道个人菜谱。</p></section>'}`);
    bindRecipeCards();
    document.getElementById("add-collection-recipe").addEventListener("click", () => navigate("recipeForm", { collectionId: collection.id }));
    document.getElementById("rename-collection").addEventListener("click", () => showTextPrompt("修改菜谱集名称", "名称", collection.name, (value) => { collection.name = value; collection.updatedAt = Date.now(); data.dirtyCollections = [...new Set([...data.dirtyCollections, collection.id])]; saveData(); closeModal(); render(); }));
  }

  function showCloudSettings() {
    const hasToken = Boolean(localStorage.getItem(CONFIG.tokenKey));
    showModal("云端菜谱集设置", `<form class="form" id="cloud-form"><div class="notice">网页中不内置 GitHub 令牌。令牌只保存在当前浏览器，用于访问私有菜谱仓库。</div><div class="field"><label for="cloud-token">GitHub 令牌</label><input id="cloud-token" type="password" autocomplete="off" placeholder="${hasToken ? "已保存，留空保持不变" : "输入可读写菜谱仓库的令牌"}"></div><div class="button-row"><button class="primary-button" type="submit">保存并同步</button>${hasToken ? '<button class="danger-button" id="remove-token" type="button">移除令牌</button>' : ""}</div></form>`, (sheet) => {
      sheet.querySelector("#cloud-form").addEventListener("submit", async (event) => { event.preventDefault(); const token = sheet.querySelector("#cloud-token").value.trim(); if (token) localStorage.setItem(CONFIG.tokenKey, token); closeModal(); await syncCollections(); });
      const remove = sheet.querySelector("#remove-token"); if (remove) remove.addEventListener("click", () => { localStorage.removeItem(CONFIG.tokenKey); closeModal(); render(); showToast("已移除本机云端令牌"); });
    });
  }

  async function syncCollections() {
    const token = localStorage.getItem(CONFIG.tokenKey) || "";
    if (!token) { showCloudSettings(); return; }
    showToast("正在同步云端菜谱集…", true);
    try {
      let snapshot;
      for (let attempt = 0; attempt < 5; attempt += 1) {
        snapshot = await readCloudState(token);
        if (!data.dirtyCollections.length) break;
        const merged = mergeDirtyCollections(snapshot.state);
        try {
          snapshot = await writeCloudState(token, merged, snapshot.sha);
          data.dirtyCollections = [];
          break;
        } catch (error) {
          if ((error.status === 409 || error.status === 422) && attempt < 4) continue;
          throw error;
        }
      }
      if (!snapshot) throw new Error("云端同步未完成");
      data.cloudState = core.normalizeCloudState(snapshot.state);
      data.cloudSyncedAt = Date.now(); saveData(); render(); showToast("云端菜谱集已同步");
    } catch (error) { showToast(error.message || "云端同步失败"); }
  }

  function mergeDirtyCollections(remoteState) {
    let merged = core.normalizeCloudState(remoteState);
    data.dirtyCollections.forEach((id) => {
      const local = data.cloudState.collections[id];
      const remote = merged.collections[id];
      if (!local) return;
      if (remote && local.type === "standard" && remote.createdAt !== local.createdAt) {
        const allocation = core.allocateStandardCollection(merged, local.name, local.createdAt);
        merged = allocation.state;
        allocation.collection.recipes = local.recipes;
        allocation.collection.updatedAt = Date.now();
        return;
      }
      if (remote && local.type === "special" && remote.createdAt !== local.createdAt) {
        const recipes = new Map(remote.recipes.map((recipe) => [recipe.id, recipe]));
        local.recipes.forEach((recipe) => recipes.set(recipe.id, recipe));
        merged.collections[id] = core.normalizeCollection({ ...remote, name: local.name || remote.name, revision: remote.revision + 1, updatedAt: Date.now(), recipes: [...recipes.values()] });
        return;
      }
      if (remote && remote.revision > local.revision) throw new Error(`${id} 云端已有更新，请先导出本机备份后再处理`);
      const next = core.normalizeCollection(local);
      next.revision = remote ? remote.revision + 1 : Math.max(1, next.revision);
      next.createdAt = remote ? remote.createdAt : next.createdAt;
      next.updatedAt = Date.now();
      merged.collections[id] = next;
    });
    merged.nextNormalNumber = Math.max(merged.nextNormalNumber, data.cloudState.nextNormalNumber);
    return core.normalizeCloudState(merged);
  }

  async function createRemoteCollection(token, name) {
    for (let attempt = 0; attempt < 5; attempt += 1) {
      const snapshot = await readCloudState(token);
      const result = core.allocateStandardCollection(snapshot.state, name);
      try {
        const written = await writeCloudState(token, result.state, snapshot.sha);
        return { state: written.state, collection: written.state.collections[result.collection.id] };
      } catch (error) {
        if ((error.status === 409 || error.status === 422) && attempt < 4) continue;
        throw error;
      }
    }
    throw new Error("编号分配繁忙，请重试");
  }

  async function ensureRemoteSpecial(token, name) {
    for (let attempt = 0; attempt < 5; attempt += 1) {
      const snapshot = await readCloudState(token);
      if (snapshot.state.collections[core.SPECIAL_ID]) return { state: snapshot.state, collection: snapshot.state.collections[core.SPECIAL_ID] };
      const result = core.ensureSpecialCollection(snapshot.state, name);
      try {
        const written = await writeCloudState(token, result.state, snapshot.sha);
        return { state: written.state, collection: written.state.collections[core.SPECIAL_ID] };
      } catch (error) {
        if ((error.status === 409 || error.status === 422) && attempt < 4) continue;
        throw error;
      }
    }
    throw new Error("特典创建繁忙，请重试");
  }

  async function readCloudState(token) {
    const url = `https://api.github.com/repos/${CONFIG.cloudOwner}/${CONFIG.cloudRepository}/contents/${CONFIG.cloudStatePath}?ref=main`;
    const response = await githubRequest(url, token);
    if (response.status === 404) return { state: core.createDefaultData(CONFIG.profile).cloudState, sha: "" };
    if (!response.ok) throw await githubError(response);
    const item = await response.json();
    const raw = decodeBase64Utf8(String(item.content || "").replace(/\n/g, ""));
    return { state: core.normalizeCloudState(JSON.parse(raw)), sha: item.sha || "" };
  }

  async function writeCloudState(token, state, sha) {
    const url = `https://api.github.com/repos/${CONFIG.cloudOwner}/${CONFIG.cloudRepository}/contents/${CONFIG.cloudStatePath}`;
    const body = { message: `collections: update from PWA ${CONFIG.profile}`, branch: "main", content: encodeBase64Utf8(JSON.stringify(state, null, 2) + "\n") };
    if (sha) body.sha = sha;
    const response = await githubRequest(url, token, { method: "PUT", body: JSON.stringify(body) });
    if (!response.ok) throw await githubError(response);
    return { state, sha: (await response.json()).content.sha };
  }

  function githubRequest(url, token, options) {
    return fetch(url, { ...(options || {}), headers: { Accept: "application/vnd.github+json", Authorization: `Bearer ${token}`, "X-GitHub-Api-Version": "2022-11-28", "Content-Type": "application/json", ...((options && options.headers) || {}) } });
  }

  async function githubError(response) {
    let message = ""; try { message = (await response.json()).message || ""; } catch (_) { /* no body */ }
    let error;
    if (response.status === 401 || response.status === 403) error = new Error("云端授权无效，请检查令牌");
    else if (response.status === 409 || response.status === 422) error = new Error("云端刚刚被其他设备更新，请重新同步");
    else error = new Error(`云端返回 ${response.status}${message ? `：${message}` : ""}`);
    error.status = response.status;
    return error;
  }

  function encodeBase64Utf8(value) {
    const bytes = new TextEncoder().encode(value);
    let binary = "";
    for (let offset = 0; offset < bytes.length; offset += 0x8000) binary += String.fromCharCode(...bytes.subarray(offset, offset + 0x8000));
    return btoa(binary);
  }
  function decodeBase64Utf8(value) { return new TextDecoder().decode(Uint8Array.from(atob(value), (char) => char.charCodeAt(0))); }

  function exportBackup() {
    const payload = core.exportPayload(data, CONFIG.profile);
    const blob = new Blob([JSON.stringify(payload, null, 2) + "\n"], { type: "application/json" });
    const link = document.createElement("a"); link.href = URL.createObjectURL(blob); link.download = `lazy-sheep-chef-${CONFIG.profile}-${new Date().toISOString().slice(0, 10)}.json`; link.click(); setTimeout(() => URL.revokeObjectURL(link.href), 1000); showToast("备份文件已导出");
  }

  async function importBackupFile(event) {
    const file = event.target.files && event.target.files[0]; event.target.value = ""; if (!file) return;
    try { const payload = JSON.parse(await file.text()); const imported = core.importPayload(payload, CONFIG.profile); confirmAction("导入这份本机备份？", "将替换当前 PWA 的本地菜谱、菜篮、清单和本机设置。云端令牌不受影响。", () => { data = imported; saveData(); navigate("home", {}, true); showToast("本机备份已恢复"); }); } catch (error) { showToast(error.message || "备份文件无法读取"); }
  }

  function showModal(heading, content, onReady) {
    modalRoot.innerHTML = `<div class="modal-backdrop" role="presentation"><section class="modal-sheet" role="dialog" aria-modal="true" aria-labelledby="modal-title"><div class="modal-heading"><h2 id="modal-title">${escapeHtml(heading)}</h2><button class="icon-button" id="modal-close" type="button" aria-label="关闭">${icons.close}</button></div>${content}</section></div>`;
    const sheet = modalRoot.querySelector(".modal-sheet");
    modalRoot.querySelector("#modal-close").addEventListener("click", closeModal);
    modalRoot.querySelector(".modal-backdrop").addEventListener("click", (event) => { if (event.target === event.currentTarget) closeModal(); });
    document.addEventListener("keydown", modalEscape);
    if (onReady) onReady(sheet);
    const focusable = sheet.querySelector("input, select, textarea, button"); if (focusable) focusable.focus({ preventScroll: true });
  }

  function modalEscape(event) { if (event.key === "Escape") closeModal(); }
  function closeModal() { modalRoot.innerHTML = ""; document.removeEventListener("keydown", modalEscape); }

  function showTextPrompt(heading, label, value, onSubmit) {
    showModal(heading, `<form class="form" id="text-prompt"><div class="field"><label for="text-value">${escapeHtml(label)}</label><input id="text-value" maxlength="60" required value="${attr(value)}"></div><button class="primary-button" type="submit">确认</button></form>`, (sheet) => sheet.querySelector("#text-prompt").addEventListener("submit", (event) => { event.preventDefault(); const result = sheet.querySelector("#text-value").value.trim(); if (result) { closeModal(); onSubmit(result); } }));
  }

  function confirmAction(heading, description, onConfirm) {
    showModal(heading, `<p>${escapeHtml(description)}</p><div class="button-row"><button class="danger-button" id="confirm-action" type="button">确认</button><button class="secondary-button" id="cancel-action" type="button">取消</button></div>`, (sheet) => { sheet.querySelector("#confirm-action").addEventListener("click", () => { closeModal(); onConfirm(); }); sheet.querySelector("#cancel-action").addEventListener("click", closeModal); });
  }

  function showToast(message, persistent, actionLabel, onAction) {
    clearTimeout(toastTimer);
    toastMsgNode.textContent = message;
    if (actionLabel && onAction) {
      toastActionNode.hidden = false;
      toastActionNode.textContent = actionLabel;
      toastActionNode.onclick = () => { toastNode.hidden = true; onAction(); };
    } else {
      toastActionNode.hidden = true;
      toastActionNode.onclick = null;
    }
    toastNode.hidden = false;
    if (!persistent) toastTimer = setTimeout(() => { toastNode.hidden = true; }, 3400);
  }

  async function installApp() {
    if (deferredInstallPrompt) { deferredInstallPrompt.prompt(); await deferredInstallPrompt.userChoice; deferredInstallPrompt = null; installButton.hidden = true; return; }
    showModal("添加到主屏幕", '<div class="install-guide"><div class="install-step"><strong>1</strong><span>使用 iPhone 的 Safari 打开本页面。</span></div><div class="install-step"><strong>2</strong><span>点击 Safari 底部的“分享”按钮。</span></div><div class="install-step"><strong>3</strong><span>选择“添加到主屏幕”，再确认“添加”。</span></div></div>');
  }

  function formatDate(timestamp) { return new Intl.DateTimeFormat("zh-CN", { month: "numeric", day: "numeric" }).format(new Date(timestamp)); }

  async function registerServiceWorker() {
    if (!("serviceWorker" in navigator) || location.protocol === "file:") return;
    try { await navigator.serviceWorker.register("./service-worker.js", { scope: "./" }); } catch (_) { showToast("离线缓存暂未启用"); }
  }
})();
