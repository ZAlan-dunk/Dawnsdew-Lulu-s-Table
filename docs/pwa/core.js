(function initCore(root, factory) {
  const api = factory();
  if (typeof module === "object" && module.exports) module.exports = api;
  root.LazyChefCore = api;
})(typeof globalThis !== "undefined" ? globalThis : this, function createCore() {
  "use strict";

  const VERSION = "v0.6.9-Bata";
  const SCHEMA_VERSION = 1;
  const SPECIAL_ID = "KKLLTL";
  const SPECIAL_KEY = "TL123";
  const SPECIAL_NAME = "露露的小厨房";
  const CUISINES = ["家常融合", "川菜", "湘菜", "粤菜", "江浙菜", "北方菜", "西式", "其他"];
  const CATEGORIES = ["主食", "汤羹", "炒菜", "蒸菜", "炖煮", "凉拌", "空气炸锅", "煎烤", "烘焙", "其他"];
  const SHELVES = ["时蔬", "肉禽", "水鲜", "蛋豆", "谷物", "水果", "调料", "其他"];

  const THEME_LIST = [
    { id: "light", name: "极简宣纸", group: "基础简约", dark: false, minimalist: true, layout: "classic", dots: ["#F6F3EC", "#476859", "#C06E5C"] },
    { id: "night", name: "极简墨玉", group: "基础简约", dark: true, minimalist: true, layout: "classic", dots: ["#111513", "#94BFA9", "#DF9584"] },
    { id: "plum", name: "春日青梅", group: "多彩 · 水彩", dark: false, minimalist: false, layout: "watercolor", dots: ["#EEF5F0", "#3F7D63", "#D67268", "#E3C16B"] },
    { id: "peach", name: "晚霞蜜桃", group: "多彩 · Bento", dark: false, minimalist: false, layout: "bento", dots: ["#FDF3EC", "#D97762", "#E3996F", "#6A9379"] },
    { id: "sea", name: "晴空海盐", group: "多彩 · 杂志", dark: false, minimalist: false, layout: "magazine", dots: ["#EEF4F8", "#38688A", "#D46C55", "#C89738"] },
    { id: "star", name: "暮色星厨", group: "多彩 · 夜灯", dark: true, minimalist: false, layout: "starlight", dots: ["#121520", "#E5B567", "#E38B82", "#7EC4AE"] }
  ];
  const THEMES = THEME_LIST.map((item) => item.id);

  const ALIAS_GROUPS = [
    ["西红柿", "番茄"],
    ["土豆", "马铃薯", "洋芋"],
    ["淀粉", "玉米淀粉", "生粉"],
    ["姜", "生姜"],
    ["葱", "小葱", "香葱"],
    ["菜花", "花椰菜", "椰菜花"],
    ["西兰花", "绿花椰菜"],
    ["青椒", "柿子椒", "甜椒"],
    ["猪肉", "瘦肉", "猪瘦肉"],
    ["牛肉", "牛腩"],
    ["食用油", "植物油", "炒菜油"]
  ];
  const ALIAS_MAP = new Map();
  ALIAS_GROUPS.forEach((group) => {
    const canonical = group[0];
    group.forEach((name) => ALIAS_MAP.set(name, canonical));
  });

  function now() { return Date.now(); }

  function uuid(prefix) {
    const value = typeof crypto !== "undefined" && crypto.randomUUID
      ? crypto.randomUUID()
      : "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, (letter) => {
          const random = Math.random() * 16 | 0;
          return (letter === "x" ? random : (random & 3 | 8)).toString(16);
        });
    return `${prefix || "custom"}-${value}`;
  }

  function text(value, fallback) {
    const result = value == null ? "" : String(value).trim();
    return result || fallback || "";
  }

  function uniqueStrings(values) {
    return [...new Set((Array.isArray(values) ? values : []).map((value) => text(value)).filter(Boolean))];
  }

  function normalizeTheme(value) {
    const raw = text(value).toLowerCase();
    if (raw === "dark") return "night";
    return THEMES.includes(raw) ? raw : "light";
  }

  function getThemeMeta(value) {
    const id = normalizeTheme(value);
    return THEME_LIST.find((item) => item.id === id) || THEME_LIST[0];
  }

  function canonicalizeIngredient(value) {
    const normalized = text(value).toLowerCase().replace(/[\s\u3000]+/g, "");
    return ALIAS_MAP.get(normalized) || normalized;
  }

  function queryMatchesIngredient(query, ingredientName) {
    const q = canonicalizeIngredient(query);
    if (!q) return true;
    const ing = canonicalizeIngredient(ingredientName);
    return ing.includes(q) || q.includes(ing) || text(ingredientName).toLowerCase().includes(text(query).toLowerCase());
  }

  function guessIngredientCategory(name) {
    const value = text(name);
    if (/[猪牛羊鸭鹅肉]|鸡翅|鸡胸|鸡肉|排骨/.test(value)) return "肉禽";
    if (/[鱼虾蟹贝]|紫菜|海带|鱿鱼/.test(value)) return "水鲜";
    if (/[蛋]|豆腐|豆干|豆皮|牛奶|奶酪|酸奶/.test(value)) return "蛋豆";
    if (/大米|米饭|小米|糯米|黑米|糙米|面条|面粉|挂面|馒头|饼|燕麦/.test(value)) return "谷物";
    if (/[油盐糖醋酱]|料酒|花椒|辣椒|豆瓣/.test(value)) return "调料";
    if (/苹果|香蕉|橙|梨|葡萄|桃|莓|水果/.test(value)) return "水果";
    if (/[菜瓜椒菇菌笋葱姜蒜藕]|上海青|西兰花|木耳|豆芽|土豆|番茄|西红柿|萝卜|茄子|南瓜/.test(value)) return "时蔬";
    return "其他";
  }

  function groupShoppingItems(items) {
    const map = {};
    SHELVES.forEach((shelf) => { map[shelf] = []; });
    uniqueStrings(items).forEach((item) => {
      const shelf = guessIngredientCategory(item);
      (map[shelf] = map[shelf] || []).push(item);
    });
    return Object.entries(map).filter((entry) => entry[1].length);
  }

  function extractStepSeconds(step) {
    const value = text(step);
    if (!value) return 0;
    const minMatch = value.match(/(\d{1,3})\s*(?:[至到\-~～]\s*\d{1,3}\s*)?分钟/);
    if (minMatch) return clampSeconds(Number(minMatch[1]) * 60);
    if (value.includes("半小时") || value.includes("半个小时")) return 1800;
    const hourMatch = value.match(/(\d{1,2})\s*(?:[至到\-~～]\s*\d{1,2}\s*)?(?:个)?小时/);
    if (hourMatch) return clampSeconds(Number(hourMatch[1]) * 3600);
    const secMatch = value.match(/(\d{1,3})\s*(?:[至到\-~～]\s*\d{1,3}\s*)?秒/);
    if (secMatch) return clampSeconds(Number(secMatch[1]));
    return 0;
  }

  function clampSeconds(seconds) {
    if (!Number.isFinite(seconds) || seconds < 10) return 0;
    return Math.min(Math.round(seconds), 14400);
  }

  function formatCountdown(totalSeconds) {
    const s = Math.max(0, Math.round(Number(totalSeconds) || 0));
    const hours = Math.floor(s / 3600);
    const minutes = Math.floor((s % 3600) / 60);
    const seconds = s % 60;
    const mm = String(minutes).padStart(2, "0");
    const ss = String(seconds).padStart(2, "0");
    return hours > 0 ? `${hours}:${mm}:${ss}` : `${mm}:${ss}`;
  }

  function matchRecipes(recipes, pantryItems) {
    const available = new Set(
      (Array.isArray(pantryItems) ? pantryItems : [])
        .filter((item) => item && item.status !== "用完" && text(item.name))
        .map((item) => canonicalizeIngredient(item.name))
    );
    return (Array.isArray(recipes) ? recipes : []).map((recipe) => {
      const seen = new Set();
      let required = 0;
      let matched = 0;
      const missing = [];
      (Array.isArray(recipe.ingredients) ? recipe.ingredients : []).forEach((item) => {
        if (!item || item.staple || !text(item.name)) return;
        const canonical = canonicalizeIngredient(item.name);
        if (seen.has(canonical)) return;
        seen.add(canonical);
        required += 1;
        if (available.has(canonical)) matched += 1;
        else missing.push(item.name);
      });
      const percent = required ? Math.round((matched * 100) / required) : 0;
      const canCook = required > 0 && missing.length === 0;
      const almost = !canCook && matched >= 1 && missing.length <= 3 && percent >= 50;
      return { recipe, missing, required, matched, percent, canCook, almost };
    })
      .filter((item) => item.canCook || item.almost)
      .sort((a, b) =>
        Number(b.canCook) - Number(a.canCook)
        || a.missing.length - b.missing.length
        || b.percent - a.percent
        || (a.recipe.minutes || 0) - (b.recipe.minutes || 0)
        || a.recipe.name.localeCompare(b.recipe.name, "zh-CN")
      );
  }

  function normalizeIngredient(value) {
    const source = value && typeof value === "object" ? value : {};
    return {
      name: text(source.name),
      amount: text(source.amount),
      staple: Boolean(source.staple)
    };
  }

  function normalizeRecipe(value, forceCustom) {
    const source = value && typeof value === "object" ? value : {};
    const isCustom = forceCustom == null ? Boolean(source.custom) : Boolean(forceCustom);
    return {
      id: text(source.id, uuid(isCustom ? "custom" : "recipe")),
      name: text(source.name, "未命名菜谱"),
      category: CATEGORIES.includes(source.category) ? source.category : text(source.category, "其他"),
      cuisine: CUISINES.includes(source.cuisine) ? source.cuisine : "家常融合",
      flavor: text(source.flavor, "家常"),
      difficulty: text(source.difficulty, "简单"),
      minutes: Math.max(0, Number(source.minutes) || 0),
      servings: Math.max(1, Number(source.servings) || 2),
      ingredients: (Array.isArray(source.ingredients) ? source.ingredients : []).map(normalizeIngredient).filter((item) => item.name),
      steps: uniqueStrings(source.steps),
      tips: text(source.tips),
      custom: isCustom
    };
  }

  function normalizeCollection(value) {
    const source = value && typeof value === "object" ? value : {};
    const type = source.type === "special" ? "special" : "standard";
    const createdAt = Math.max(0, Number(source.createdAt) || now());
    return {
      schemaVersion: SCHEMA_VERSION,
      id: text(source.id),
      name: text(source.name, "未命名菜谱集"),
      type,
      revision: Math.max(0, Number(source.revision) || 0),
      createdAt,
      updatedAt: Math.max(createdAt, Number(source.updatedAt) || createdAt),
      editable: source.editable !== false,
      recipes: dedupeRecipes(source.recipes)
    };
  }

  function dedupeRecipes(values) {
    const map = new Map();
    (Array.isArray(values) ? values : []).forEach((value) => {
      const recipe = normalizeRecipe(value, true);
      if (recipe.id && recipe.name) map.set(recipe.id, recipe);
    });
    return [...map.values()];
  }

  function createEmptyCloudState() {
    return { schemaVersion: SCHEMA_VERSION, nextNormalNumber: 1, legacyMigratedProfiles: [], collections: {} };
  }

  function normalizeCloudState(value) {
    const source = value && typeof value === "object" ? value : createEmptyCloudState();
    if (Number(source.schemaVersion || SCHEMA_VERSION) !== SCHEMA_VERSION) throw new Error("暂不支持这个云端菜谱集版本");
    const items = {};
    const input = Array.isArray(source.collections)
      ? Object.fromEntries(source.collections.map((item) => [item.id, item]))
      : (source.collections && typeof source.collections === "object" ? source.collections : {});
    Object.values(input).forEach((entry) => {
      const collection = normalizeCollection(entry);
      if (collection.id) items[collection.id] = collection;
    });
    const highest = Math.max(0, ...Object.values(items)
      .filter((item) => item.type === "standard" && /^Dew-\d{4,}$/.test(item.id))
      .map((item) => Number(item.id.slice(4)) || 0));
    return {
      schemaVersion: SCHEMA_VERSION,
      nextNormalNumber: Math.max(1, Number(source.nextNormalNumber) || 1, highest + 1),
      legacyMigratedProfiles: uniqueStrings(source.legacyMigratedProfiles),
      collections: items
    };
  }

  function allocateStandardCollection(state, name, timestamp) {
    const output = normalizeCloudState(state);
    let number = output.nextNormalNumber;
    let id = `Dew-${String(number).padStart(4, "0")}`;
    while (output.collections[id]) {
      number += 1;
      id = `Dew-${String(number).padStart(4, "0")}`;
    }
    const createdAt = timestamp || now();
    const collection = normalizeCollection({ id, name, type: "standard", revision: 1, createdAt, updatedAt: createdAt, editable: true, recipes: [] });
    output.collections[id] = collection;
    output.nextNormalNumber = number + 1;
    return { state: output, collection };
  }

  function ensureSpecialCollection(state, name, timestamp) {
    const output = normalizeCloudState(state);
    if (!output.collections[SPECIAL_ID]) {
      const createdAt = timestamp || now();
      output.collections[SPECIAL_ID] = normalizeCollection({
        id: SPECIAL_ID,
        name: text(name, SPECIAL_NAME),
        type: "special",
        revision: 1,
        createdAt,
        updatedAt: createdAt,
        editable: true,
        recipes: []
      });
    }
    return { state: output, collection: output.collections[SPECIAL_ID] };
  }

  function isSpecialKeyValid(value) { return text(value) === SPECIAL_KEY; }

  function visibleCollections(state, unlockedIds) {
    const unlocked = new Set(uniqueStrings(unlockedIds));
    return Object.values(normalizeCloudState(state).collections)
      .filter((item) => item.type !== "special" || unlocked.has(item.id))
      .sort((left, right) => left.id.localeCompare(right.id));
  }

  function sortByHabit(recipes, usage) {
    const history = usage && typeof usage === "object" ? usage : {};
    return [...recipes].sort((left, right) => {
      const a = history[left.id] || {};
      const b = history[right.id] || {};
      const count = (Number(b.count) || 0) - (Number(a.count) || 0);
      if (count) return count;
      const recent = (Number(b.lastOpenedAt) || 0) - (Number(a.lastOpenedAt) || 0);
      if (recent) return recent;
      return left.name.localeCompare(right.name, "zh-CN");
    });
  }

  function groupByCuisine(recipes) {
    const groups = {};
    CUISINES.forEach((name) => { groups[name] = []; });
    recipes.forEach((recipe) => {
      const cuisine = CUISINES.includes(recipe.cuisine) ? recipe.cuisine : "其他";
      groups[cuisine].push(recipe);
    });
    return Object.entries(groups).filter((entry) => entry[1].length);
  }

  function filterRecipes(recipes, filters, favorites) {
    const query = text(filters && filters.query).toLocaleLowerCase("zh-CN");
    const scope = text(filters && filters.scope, "all");
    const cuisine = text(filters && filters.cuisine, "all");
    const category = text(filters && filters.category, "all");
    const favoriteSet = new Set(uniqueStrings(favorites));
    return recipes.filter((recipe) => {
      if (scope === "favorites" && !favoriteSet.has(recipe.id)) return false;
      if (scope === "custom" && !recipe.custom) return false;
      if (cuisine !== "all" && recipe.cuisine !== cuisine) return false;
      if (category !== "all" && recipe.category !== category) return false;
      if (!query) return true;
      const metaHit = [recipe.name, recipe.flavor, recipe.cuisine, recipe.category]
        .join(" ").toLocaleLowerCase("zh-CN").includes(query);
      if (metaHit) return true;
      return (recipe.ingredients || []).some((item) => queryMatchesIngredient(query, item.name));
    });
  }

  function recordOpen(usage, recipeId, timestamp) {
    const output = { ...(usage || {}) };
    const previous = output[recipeId] || {};
    output[recipeId] = { count: (Number(previous.count) || 0) + 1, lastOpenedAt: timestamp || now() };
    return output;
  }

  function normalizeSpecialProgress(value) {
    const source = value && typeof value === "object" ? value : {};
    const result = {};
    Object.entries(source).forEach(([specialId, item]) => {
      if (!item || typeof item !== "object") return;
      const id = text(specialId);
      if (!id) return;
      result[id] = {
        scrollY: Math.max(0, Math.round(Number(item.scrollY) || 0)),
        lastRecipeId: text(item.lastRecipeId),
        lastRecipeIndex: Number.isFinite(Number(item.lastRecipeIndex)) ? Math.max(-1, Math.round(Number(item.lastRecipeIndex))) : -1,
        lastRecipeTitle: text(item.lastRecipeTitle),
        gridMode: Boolean(item.gridMode),
        updatedAt: Math.max(0, Number(item.updatedAt) || 0)
      };
    });
    return result;
  }

  function createDefaultData(profile) {
    return {
      schemaVersion: SCHEMA_VERSION,
      version: VERSION,
      profile: text(profile, "tings"),
      customRecipes: [],
      favorites: [],
      pantry: [],
      shopping: [],
      shoppingChecked: [],
      usage: {},
      specialProgress: {},
      cloudState: createEmptyCloudState(),
      unlockedSpecials: [],
      dirtyCollections: [],
      cloudSyncedAt: 0
    };
  }

  function normalizeData(value, profile) {
    const source = value && typeof value === "object" ? value : {};
    const targetProfile = text(profile, text(source.profile, "tings"));
    const fallback = createDefaultData(targetProfile);
    const shopping = uniqueStrings(source.shopping);
    const shoppingSet = new Set(shopping);
    return {
      ...fallback,
      profile: targetProfile,
      customRecipes: dedupeRecipes(source.customRecipes),
      favorites: uniqueStrings(source.favorites),
      pantry: (Array.isArray(source.pantry) ? source.pantry : []).map((item) => ({
        id: text(item.id, uuid("pantry")),
        name: text(item.name),
        category: SHELVES.includes(item.category) ? item.category : guessIngredientCategory(item.name),
        quantity: text(item.quantity),
        unit: text(item.unit),
        status: ["充足", "不多", "用完"].includes(item.status) ? item.status : "充足",
        purchasedAt: Number(item.purchasedAt) || 0,
        note: text(item.note)
      })).filter((item) => item.name),
      shopping,
      shoppingChecked: uniqueStrings(source.shoppingChecked).filter((item) => shoppingSet.has(item)),
      usage: source.usage && typeof source.usage === "object" ? source.usage : {},
      specialProgress: normalizeSpecialProgress(source.specialProgress),
      cloudState: normalizeCloudState(source.cloudState),
      unlockedSpecials: uniqueStrings(source.unlockedSpecials),
      dirtyCollections: uniqueStrings(source.dirtyCollections),
      cloudSyncedAt: Math.max(0, Number(source.cloudSyncedAt) || 0)
    };
  }

  function exportPayload(data, profile) {
    return {
      app: "懒羊羊当大厨~",
      version: VERSION,
      exportedAt: new Date().toISOString(),
      data: normalizeData(data, profile)
    };
  }

  function importPayload(payload, profile) {
    if (!payload || typeof payload !== "object" || !payload.data) throw new Error("备份文件格式不正确");
    return normalizeData(payload.data, profile);
  }

  return {
    VERSION, SCHEMA_VERSION, SPECIAL_ID, SPECIAL_KEY, SPECIAL_NAME,
    CUISINES, CATEGORIES, SHELVES, THEMES, THEME_LIST,
    uuid, normalizeTheme, getThemeMeta,
    canonicalizeIngredient, queryMatchesIngredient, guessIngredientCategory,
    groupShoppingItems, extractStepSeconds, formatCountdown, matchRecipes,
    normalizeRecipe, normalizeCollection, normalizeCloudState, allocateStandardCollection,
    ensureSpecialCollection, isSpecialKeyValid, visibleCollections, sortByHabit, groupByCuisine,
    filterRecipes, recordOpen, normalizeSpecialProgress,
    createDefaultData, normalizeData, exportPayload, importPayload
  };
});
