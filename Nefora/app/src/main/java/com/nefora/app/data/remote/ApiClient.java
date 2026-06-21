package com.nefora.app.data.remote;

import android.content.Context;
import android.content.SharedPreferences;
import com.nefora.app.util.Constants;
import com.nefora.app.util.LocaleHelper;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

public class ApiClient {

    private static NeforaApiService apiService;

    public static synchronized NeforaApiService getApiService(Context context) {
        if (apiService == null) {
            Context appContext = context.getApplicationContext();
            
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(new Interceptor() {
                        @Override
                        public Response intercept(Chain chain) throws IOException {
                            Request original = chain.request();
                            Request.Builder builder = original.newBuilder();

                            // Retrieve token from SharedPreferences
                            SharedPreferences prefs = appContext.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                            String token = prefs.getString("auth_token", null);
                            if (token != null && !token.isEmpty()) {
                                builder.addHeader("Authorization", "Bearer " + token);
                            }

                            // Retrieve language preference
                            String lang = LocaleHelper.getPersistedLanguage(appContext);
                            builder.addHeader("Accept-Language", lang);
                            builder.addHeader("X-Locale", lang);

                            Response response = chain.proceed(builder.build());
                            if (response.code() == 401) {
                                // Clear stored auth token
                                SharedPreferences.Editor editor = prefs.edit();
                                editor.remove("auth_token");
                                editor.apply();

                                // Navigate to SignInActivity
                                android.content.Intent intent = new android.content.Intent(appContext, com.nefora.app.ui.auth.SignInActivity.class);
                                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                appContext.startActivity(intent);
                            }
                            return response;
                        }
                    })
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ApiConfig.BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(NeforaApiService.class);
        }
        return apiService;
    }

    /** Call this after sign-in or sign-out to force a fresh Retrofit client on next use. */
    public static synchronized void resetInstance() {
        apiService = null;
    }
}
