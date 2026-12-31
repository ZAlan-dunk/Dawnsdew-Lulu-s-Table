# 懒羊羊当大厨~ v0.6.9-Bata HCI 交互优化、6 套多布局皮肤与特典阅读锚点设计

## 1. 背景与目标

本轮升级面向 **Android 原生端（`v0.6.9-Bata` / `versionCode 15`）** 与 **iOS/Web PWA 端（`v0.6.9-Bata`）** 同步落地，解决四类核心体验问题：

1. **P0 特典外链返回防置顶**：云峰特典（150 道下厨房收藏）点出外部链接后回到 App/PWA 时，不再自动重置到第 1 道顶部；持久保存每个特典的滚动位置与上次查看菜谱 ID，返回时精准复原并脉冲高亮上次卡片，同时增加局内搜菜名/序号、紧凑单列/双列画廊切换与快捷定位/回顶胶囊。
2. **P1 高频厨房人机交互（HCI）提效**：
   - **菜篮**：余量徽章支持 1 步轻点循环切换（`充足 → 不多 → 用完`），切至“用完”立即弹出带行动按钮的提示条一键加入采购清单；PWA 补齐 8 类冰箱货架、4 态筛选与 11 组食材同义词。
   - **采购清单**：按食材货架自动归类；点击条目直接柔和划掉并沉底至“已买到”区（取消逐项弹窗打断），底部显示浮动聚合条一键批量补货入菜篮并支持撤销。
   - **菜谱详情（做菜专注态）**：顶栏增加屏幕常亮开关（Android `FLAG_KEEP_SCREEN_ON` / PWA Wake Lock API）；食材行自动对照菜篮标出“菜篮充足/不多/缺料”并提供一键将全部缺料加入采购清单；制作步骤支持轻点勾选完成、自动高亮当前步，并自动识别步骤中的分钟时长提供轻量倒计时胶囊。
   - **首页与菜谱页**：首页去重复导航、精简为 4 层信息流，Hero 增加“今晚可直接开做 + 换一道”灵感签，统计区点击直达对应视图/筛选，增加“继续翻看云峰 #xxx”续看卡；菜谱页有筛选时显示可单点 `×` 清除的活跃微标签，卡片弱透出“食材齐 / 缺 N 样”；菜谱表单保留极简同时支持双格食材行便捷输入并兼容旧数据。
3. **视觉升级与 6 套多布局皮肤体系**：
   - 去除满屏 1px 灰框，采用“现代东方食笺 · 温润纸感”无硬框浮层卡片 + 悬浮毛玻璃底栏 + 东方微印章。
   - **保留 2 套基础简约皮肤**（零装饰特效、兼容旧存储值）：
     - `light`：**极简宣纸**（基础浅色，经典一体指标条）
     - `night`（PWA 兼容 `dark`）：**极简墨玉**（基础黑夜，经典一体指标条）
   - **新增 4 套多彩且具备独立首页布局与淡雅特效的特色皮肤**：
     - `plum`：**春日青梅**（东方水彩：竖排“春膳”印签 Hero + 三色柔彩独立贴片 + 极缓浮岚光晕与微蒸汽）
     - `peach`：**晚霞蜜桃**（奶油厨房：28dp 软糯圆角居中餐牌 Hero + 错落 Bento 便当格 + 暖阳流光）
     - `sea`：**晴空海盐**（轻盈杂志：14dp 俐落圆角封面 Hero + 可横滑“今日灵感书架”卡带 + 海面轻波光晕）
     - `star`：**暮色星厨**（暗夜暖灯：顶部暖琥珀吊灯光晕 + 微星柔和闪烁 + 金边夜间便当格）
4. **淡雅特效与静态降级**：所有新增动效（皮肤切换级联浮入、菜名翻换、收藏星环微绽、菜篮果冻微弹、特典锚点脉冲、特色皮肤微光/微蒸汽/微星）均严格检查系统动画开关（Android `MotionSpec.enabled()` / PWA `prefers-reduced-motion`），开启减少动态时立即无动画静态降级。

## 2. 边界与兼容性约束

- **包名与数据兼容**：Android 继续保持 `com.dawns.tingstable`、应用名 `懒羊羊当大厨~`、minSdk 26 / targetSdk 36、零新增第三方库（仅保留 `androidx.core` 与 `androidx.recyclerview`）。
- **旧数据零破坏**：既有自定义菜谱、收藏、菜篮、采购清单、使用习惯、编号菜谱集和 `KKLLTL` 解锁状态完全保留；旧皮肤值 `"light"` / `"night"` / `"dark"` 无缝映射至极简宣纸与极简墨玉。
- **云端边界不变**：皮肤选择、特典阅读进度、采购已勾选暂存态、做菜步骤勾选态均为纯本机状态，绝不进入 `collections/state.json`。
- **安全边界不变**：云峰外链与封面域名白名单不变；PWA 不内置 GitHub Token。

## 3. 核心数据结构与模块拆分

### Android 端
1. `model/ThemeMode.java`：扩展为 6 套枚举（`LIGHT`, `NIGHT`, `PLUM`, `PEACH`, `SEA`, `STAR`），提供 `id()`, `displayName()`, `groupLabel()`, `isDark()`, `isMinimalist()`, `isSpecialFxEnabled()`, `layoutStyle()`, `fromId(String)`（兼容 `"dark"` → `NIGHT`）。
2. `model/SpecialReadingState.java` & `data/SpecialReadingRepository.java`：按 `specialId` 持久化 `position`, `offsetPx`, `lastRecipeId`, `lastRecipeIndex`, `lastRecipeTitle`, `gridMode`, `updatedAt`，写入 `SharedPreferences("special_reading_v01")`。
3. `util/RecipeStepTimers.java`：纯正则工具，从中文步骤文本解析时长秒数（如“腌制10分钟”“蒸8至10分钟”“焯水1分钟”），供详情页步骤倒计时按钮使用。
4. `util/ShoppingCategorizer.java`：基于与 `PantryRepository` 一致的分类规则将采购项按超市货架（时蔬/肉禽/水鲜/蛋豆/谷物/水果/调料/其他）稳定分组。
5. `util/AmbientBackdropView.java`：轻量自绘 `Canvas` 氛围视图，仅在特色皮肤且 `MotionSpec.enabled()` 时绘制极低成本柔和径向光晕与微星点；简约皮肤下自动 `GONE`、零重绘开销。
6. `util/MotionSpec.java`：新增 `jellyTap`, `starSpark`, `anchorPulse`, `dishSwap`, `staggeredChildren`（全部在 `!enabled()` 时安全静态降级）。
7. `MainActivity.java`：
   - 接入 6 套 `ThemePalette` 色彩与圆角体系、底部皮肤选择器面板、悬浮胶囊底栏。
   - 重构 6 个核心页面（首页多布局切换、菜谱微印章与活跃微标签、详情库存对照/屏幕常亮/步骤勾选与计时、菜篮单点改余量与用完补货条、云峰特典滚动/锚点持久化+搜索+双列切换、采购清单分组+零弹窗勾选+一键批量入篮带撤销）。

### PWA 端（`docs/pwa/`）
1. `core.js`：升级至 `v0.6.9-Bata`；新增 6 套皮肤白名单与归一化、11 组同义词 `canonicalizeIngredient` & `matchRecipes`、菜谱步骤时长解析 `extractStepMinutes`、采购品类分组 `guessIngredientCategory`、`specialProgress` 状态读写与导入导出兼容。
2. `styles.css`：完整实现 6 套皮肤 CSS 变量（含基础简约 `light`/`dark` 与特色 `plum`/`peach`/`sea`/`star`）、悬浮毛玻璃底栏、柔白无硬框浮卡、东方微印章、淡雅光晕/流光/蒸汽/微星/星环/果冻动效与 `prefers-reduced-motion` 全量降级。
3. `app.js`：实现 6 套皮肤与 5 种首页布局、顶部 6 皮肤切换面板、云峰特典滚动位置与路由持久化（含 `visibilitychange`/`pagehide` 与外链点击前落盘，解决 iOS standalone 切回重载置顶）、菜篮货架分层与单点改余量、采购清单分组与批量入篮、菜谱详情 Wake Lock 与步骤勾选/倒计时。
4. `service-worker.js`：更新 `CACHE_NAME` 为 `lazy-sheep-chef-lulu-v0.6.9-bata-1`。

## 4. 验证标准

- Android：新增针对 `ThemeMode`（6 皮肤兼容）、`SpecialReadingState`、`RecipeStepTimers`、`ShoppingCategorizer`、`RecipeMatcher` 的 JUnit 单测；通过 `testDebugUnitTest`、`lintDebug`、`lintRelease`、`assembleRelease`。
- PWA：扩展 `docs/pwa/tests/core.test.js` 与 `static.test.js`，覆盖 6 皮肤、同义词匹配、步骤时长解析、特典进度序列化、无硬编码 Token 与静态语法检查；全部 `node --test` 通过。
- 推送后确认 GitHub Actions `Android verification` 与 `PWA verification and Pages deployment` 工作流全部通过。
