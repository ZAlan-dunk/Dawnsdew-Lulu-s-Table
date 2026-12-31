package com.dawns.tingstable.model;

import org.json.JSONException;
import org.json.JSONObject;

/** Persistent scroll position and last-viewed anchor for a Special collection. */
public final class SpecialReadingState {
    public final String specialId;
    public final int position;
    public final int offsetPx;
    public final String lastRecipeId;
    public final int lastRecipeIndex;
    public final String lastRecipeTitle;
    public final boolean gridMode;
    public final long updatedAt;

    public SpecialReadingState(String specialId, int position, int offsetPx,
                               String lastRecipeId, int lastRecipeIndex,
                               String lastRecipeTitle, boolean gridMode, long updatedAt) {
        this.specialId = specialId == null ? "" : specialId.trim();
        this.position = Math.max(0, position);
        this.offsetPx = offsetPx;
        this.lastRecipeId = lastRecipeId == null ? "" : lastRecipeId.trim();
        this.lastRecipeIndex = Math.max(-1, lastRecipeIndex);
        this.lastRecipeTitle = lastRecipeTitle == null ? "" : lastRecipeTitle.trim();
        this.gridMode = gridMode;
        this.updatedAt = Math.max(0L, updatedAt);
    }

    public static SpecialReadingState empty(String specialId) {
        return new SpecialReadingState(specialId, 0, 0, "", -1, "", false, 0L);
    }

    public boolean hasAnchor() {
        return !lastRecipeId.isEmpty() && lastRecipeIndex >= 0;
    }

    public boolean hasScrollPosition() {
        return position > 0 || offsetPx != 0;
    }

    public SpecialReadingState withScroll(int nextPosition, int nextOffsetPx, long now) {
        return new SpecialReadingState(specialId, nextPosition, nextOffsetPx,
                lastRecipeId, lastRecipeIndex, lastRecipeTitle, gridMode, now);
    }

    public SpecialReadingState withAnchor(int nextPosition, int nextOffsetPx,
                                          String recipeId, int recipeIndex, String recipeTitle,
                                          long now) {
        return new SpecialReadingState(specialId, nextPosition, nextOffsetPx,
                recipeId, recipeIndex, recipeTitle, gridMode, now);
    }

    public SpecialReadingState withGridMode(boolean nextGridMode, long now) {
        return new SpecialReadingState(specialId, position, offsetPx,
                lastRecipeId, lastRecipeIndex, lastRecipeTitle, nextGridMode, now);
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("specialId", specialId);
        json.put("position", position);
        json.put("offsetPx", offsetPx);
        json.put("lastRecipeId", lastRecipeId);
        json.put("lastRecipeIndex", lastRecipeIndex);
        json.put("lastRecipeTitle", lastRecipeTitle);
        json.put("gridMode", gridMode);
        json.put("updatedAt", updatedAt);
        return json;
    }

    public static SpecialReadingState fromJson(String fallbackId, JSONObject json) {
        if (json == null) return empty(fallbackId);
        String id = json.optString("specialId", fallbackId == null ? "" : fallbackId);
        return new SpecialReadingState(
                id.isEmpty() ? fallbackId : id,
                json.optInt("position", 0),
                json.optInt("offsetPx", 0),
                json.optString("lastRecipeId", ""),
                json.optInt("lastRecipeIndex", -1),
                json.optString("lastRecipeTitle", ""),
                json.optBoolean("gridMode", false),
                json.optLong("updatedAt", 0L)
        );
    }
}
