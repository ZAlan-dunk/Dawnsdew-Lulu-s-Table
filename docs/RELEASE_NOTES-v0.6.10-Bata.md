## Updates

- Fixed a layout measurement bug where the Home Hero and Recipe Detail Hero cards expanded to full screen height on Android devices (replaced raw `View` flex spacers with `android.widget.Space(0, 0, 1f)` and disabled `ScrollView.fillViewport`).
- Upgraded all 5 bottom navigation icons (`首页`, `菜谱`, `菜篮`, `特典`, `清单`) to crisp stroke-only vector drawables so they stay sharp and distinct under all 6 skins.

## Compatibility

- Same package ID (`com.dawns.tingstable`), display name (`懒羊羊当大厨~`), repository signing certificate, and all local storage keys; bumps to `versionCode 16` / `versionName 0.6.10-Bata` for seamless cover-install over `v0.6.5`–`v0.6.9-Bata` without losing any local data.
