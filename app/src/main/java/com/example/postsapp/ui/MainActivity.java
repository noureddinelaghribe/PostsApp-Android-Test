package com.example.postsapp.ui;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.postsapp.databinding.ActivityMainBinding;

/**
 * Hosts the posts list and post detail fragments. Only ever reached when
 * the user is logged in (see {@link LoginActivity}).
 * <p>
 * Back stack behaviour:
 * <ul>
 *   <li>Detail fragment on top → Back pops it and returns to the list.</li>
 *   <li>List fragment is the only one showing → Back closes the app
 *       (per spec: "connecté → fermer l'application").</li>
 * </ul>
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(binding.fragmentContainer.getId(), new PostsListFragment())
                    .commit();
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                FragmentManager fm = getSupportFragmentManager();
                if (fm.getBackStackEntryCount() > 0) {
                    fm.popBackStack();
                } else {
                    // Root (posts list) with an active session -> close the app.
                    finish();
                }
            }
        });
    }

}
