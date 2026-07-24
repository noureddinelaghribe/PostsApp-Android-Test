package com.example.postsapp.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * Fails fast with a clear IOException when there is no active network,
 * instead of letting OkHttp attempt (and slowly time out) a doomed request.
 */
public class ConnectivityInterceptor implements Interceptor {

    private final Context appContext;

    /** @param context any context; only the application context is retained. */
    public ConnectivityInterceptor(Context context) {
        this.appContext = context.getApplicationContext();
    }

    /** Throws before the request is sent at all if there is no active network. */
    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        if (!isConnected()) {
            throw new IOException("Pas de connexion internet disponible");
        }
        return chain.proceed(chain.request());
    }

    /** True if the device currently has an active Wi-Fi, cellular, or Ethernet connection. */
    @SuppressWarnings("deprecation")
    private boolean isConnected() {
        ConnectivityManager cm = (ConnectivityManager)
                appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            android.net.Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null &&
                    (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                            || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                            || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
        } else {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
    }
}
