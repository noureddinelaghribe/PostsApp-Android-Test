package com.example.postsapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.postsapp.R;
import com.example.postsapp.databinding.ActivityLoginBinding;
import com.example.postsapp.utils.SessionManager;

/**
 * Displays the login screen. Authentication is intentionally fake per the
 * spec: any non-empty login and password fields are accepted.
 * <p>
 * Also responsible for:
 * <ul>
 *   <li>Auto-redirecting to {@link MainActivity} if a session already exists
 *       ({@link SessionManager#isLoggedIn()}).</li>
 *   <li>Showing the app's splash screen while that session check happens.</li>
 *   <li>Blocking screenshots/screen recording ({@code FLAG_SECURE}) since
 *       this screen handles credentials.</li>
 * </ul>
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Must be called before super.onCreate() / setContentView().
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);

        // Prevent screenshots/screen recording on the credentials screen.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            goToPostsList();
            return;
        }

        binding.btnConnect.setOnClickListener(v -> attemptLogin());
    }

    /** Accepts any non-empty login/password pair, then marks the user as logged in. */
    private void attemptLogin() {
        String login = binding.editUsername.getText() != null
                ? binding.editUsername.getText().toString().trim() : "";
        String password = binding.editPassword.getText() != null
                ? binding.editPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(login) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.error_empty_fields));
            return;
        }

        binding.textError.setVisibility(View.GONE);
        sessionManager.setLoggedIn(login);
        goToPostsList();
    }

    private void showError(String message) {
        binding.textError.setVisibility(View.VISIBLE);
        binding.textError.setText(message);
    }

    /** Navigates to the posts list and finishes this Activity so Back can't return here. */
    private void goToPostsList() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
