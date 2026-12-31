package com.dawns.tingstable.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.dawns.tingstable.model.SpecialReadingState;

import org.json.JSONObject;

import java.util.Iterator;

/** Local-only persistence for Special recipe scroll position and last-viewed anchor. */
public final class SpecialReadingRepository {
    private static final String PREFS = "special_reading_v01";
    private static final String KEY_STATES = "states";

    private final SharedPreferences preferences;

    public SpecialReadingRepository(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public SpecialReadingState get(String specialId) {
        String id = specialId == null ? "" : specialId.trim();
        if (id.isEmpty()) return SpecialReadingState.empty("");
        try {
            JSONObject root = new JSONObject(preferences.getString(KEY_STATES, "{}"));
            return SpecialReadingState.fromJson(id, root.optJSONObject(id));
        } catch (Exception ignored) {
            return SpecialReadingState.empty(id);
        }
    }

    public void save(SpecialReadingState state, boolean synchronous) {
        if (state == null || state.specialId.isEmpty()) return;
        try {
            JSONObject root = new JSONObject(preferences.getString(KEY_STATES, "{}"));
            root.put(state.specialId, state.toJson());
            SharedPreferences.Editor editor = preferences.edit().putString(KEY_STATES, root.toString());
            if (synchronous) editor.commit();
            else editor.apply();
        } catch (Exception ignored) { }
    }

    public SpecialReadingState getMostRecentAnchor() {
        SpecialReadingState best = null;
        try {
            JSONObject root = new JSONObject(preferences.getString(KEY_STATES, "{}"));
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                SpecialReadingState item = SpecialReadingState.fromJson(id, root.optJSONObject(id));
                if (!item.hasAnchor()) continue;
                if (best == null || item.updatedAt > best.updatedAt) best = item;
            }
        } catch (Exception ignored) { }
        return best;
    }
}
