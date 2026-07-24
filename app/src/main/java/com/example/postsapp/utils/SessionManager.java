package com.example.postsapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Persists the (fake) login state using EncryptedSharedPreferences: both
 * the keys and values are encrypted at rest with a key held in the
 * Android Keystore, instead of plain-text SharedPreferences.
 *
 */
public class SessionManager {

    private static final String TAG = "SessionManager";
    private static final String PREF_NAME = "posts_app_session_encrypted";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USERNAME = "username";

    private final SharedPreferences prefs;

    /** @param context any context; only the application context is retained. */
    public SessionManager(Context context) {
        prefs = buildEncryptedPrefs(context.getApplicationContext());
    }

    /** Builds the AES-256/Keystore-backed prefs, falling back to plain prefs on failure. */
    private SharedPreferences buildEncryptedPrefs(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            return EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Extremely unlikely on a real device; fall back to regular
            // prefs rather than crashing the whole app.
            Log.e(TAG, "Falling back to plain SharedPreferences", e);
            return context.getSharedPreferences(PREF_NAME + "_fallback", Context.MODE_PRIVATE);
        }
    }

    /** Marks the given login as signed in. */
    public void setLoggedIn(String username) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USERNAME, username)
                .apply();
    }

    /** True if a login session is currently stored. */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /** The stored username, or an empty string if none is stored. */
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    /** Clears all stored session data (login state and username). */
    public void logout() {
        prefs.edit().clear().apply();
    }
}
