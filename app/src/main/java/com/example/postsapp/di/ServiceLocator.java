package com.example.postsapp.di;

import android.content.Context;

import androidx.room.Room;

import com.example.postsapp.data.local.AppDatabase;
import com.example.postsapp.data.local.PostDao;
import com.example.postsapp.domain.GetPostsUseCase;
import com.example.postsapp.network.ApiService;
import com.example.postsapp.network.ConnectivityInterceptor;
import com.example.postsapp.network.RetryInterceptor;
import com.example.postsapp.repository.PostRepository;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Manual dependency provider, used instead of a DI framework (Dagger/Hilt).
 * <p>
 * <b>Why no Hilt/Dagger here:</b> this project deliberately avoids annotation
 * -processor-based DI. Hilt/Dagger add real value on larger, multi-module
 * apps with many interchangeable implementations and heavy testing needs,
 * but for a single-module app of this size they mainly add build-time
 * complexity (kapt/annotationProcessor setup, generated code that's harder
 * to step through, a steeper interview-explanation cost) without buying
 * much. A hand-written Service Locator gives the same practical benefit —
 * one place that knows how to build each dependency, so classes like
 * {@link PostRepository} just receive their collaborators through their
 * constructor and stay unit-testable — with plain, traceable Java.
 * <p>
 * <b>Alternatives considered:</b>
 * <ul>
 *   <li><b>Dagger 2 (bare, no Hilt)</b> — same compile-time safety as Hilt,
 *       less "magic" wiring, but still requires component/module boilerplate
 *       and an annotation processor.</li>
 *   <li><b>Koin</b> — a lightweight, reflection-based DI library; very
 *       popular in Kotlin codebases, but this project is Java and Koin's
 *       Java ergonomics are noticeably worse than its Kotlin DSL.</li>
 *   <li><b>Manual constructor injection via a Service Locator (chosen)</b> —
 *       zero extra dependencies, no annotation processing, trivial to
 *       reason about and to swap real dependencies for fakes in tests.</li>
 * </ul>
 * <p>
 * Every getter here lazily builds its singleton once and reuses it, mirroring
 * what a DI framework's {@code @Singleton} scope would do.
 */
public final class ServiceLocator {

    private static volatile ServiceLocator instance;

    private final Context appContext;

    private OkHttpClient okHttpClient;
    private Retrofit retrofit;
    private ApiService apiService;
    private AppDatabase appDatabase;
    private PostRepository postRepository;
    private GetPostsUseCase getPostsUseCase;

    private ServiceLocator(Context appContext) {
        this.appContext = appContext.getApplicationContext();
    }

    /** Returns the single, process-wide instance, creating it on first call. */
    public static ServiceLocator getInstance(Context context) {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator(context);
                }
            }
        }
        return instance;
    }

    /** Swaps the singleton for a test double; call from test setup only. */
    public static void setInstanceForTests(ServiceLocator testInstance) {
        instance = testInstance;
    }

    private Gson provideGson() {
        return new GsonBuilder().create();
    }

    private OkHttpClient provideOkHttpClient() {
        if (okHttpClient == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);

            Cache cache = new Cache(new File(appContext.getCacheDir(), "http_cache"),
                    10L * 1024 * 1024); // 10 MB HTTP cache honoring Cache-Control headers

            okHttpClient = new OkHttpClient.Builder()
                    .cache(cache)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(new ConnectivityInterceptor(appContext))
                    .addInterceptor(new RetryInterceptor())
                    .addInterceptor(logging)
                    .build();
        }
        return okHttpClient;
    }

    private Retrofit provideRetrofit() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl("https://jsonplaceholder.typicode.com/")
                    .client(provideOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create(provideGson()))
                    .build();
        }
        return retrofit;
    }

    /** The Retrofit-backed API client for the JSONPlaceholder posts endpoint. */
    public ApiService provideApiService() {
        if (apiService == null) {
            apiService = provideRetrofit().create(ApiService.class);
        }
        return apiService;
    }

    /** The Room database instance backing the local posts cache. */
    public AppDatabase provideDatabase() {
        if (appDatabase == null) {
            appDatabase = Room.databaseBuilder(appContext, AppDatabase.class, "posts_app.db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return appDatabase;
    }

    private PostDao providePostDao() {
        return provideDatabase().postDao();
    }

    /** The single source of truth for Post data (cache + network). */
    public PostRepository providePostRepository() {
        if (postRepository == null) {
            postRepository = new PostRepository(provideApiService(), providePostDao());
        }
        return postRepository;
    }

    /** The use case the ViewModel talks to instead of the Repository directly. */
    public GetPostsUseCase provideGetPostsUseCase() {
        if (getPostsUseCase == null) {
            getPostsUseCase = new GetPostsUseCase(providePostRepository());
        }
        return getPostsUseCase;
    }
}
