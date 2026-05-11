package com.example.myapplication.network;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

public class GroqClient {

    private static final String BASE_URL = "https://api.groq.com/openai/v1/";
    
    private static final String API_KEY = ;
    // -------------------------------------

    public interface GroqService {
        @POST("chat/completions")
        Call<GroqResponse> chat(@Body GroqRequest request);
    }

    public static class GroqRequest {
        public String model = "llama-3.3-70b-versatile";
        public List<Message> messages;

        public GroqRequest(String prompt) {
            this.messages = new ArrayList<>();
            this.messages.add(new Message("user", prompt));
        }

        public static class Message {
            public String role;
            public String content;

            public Message(String role, String content) {
                this.role = role;
                this.content = content;
            }
        }
    }

    public static class GroqResponse {
        public List<Choice> choices;

        public static class Choice {
            public Message message;
        }

        public static class Message {
            public String content;
        }

        public String getText() {
            if (choices != null && !choices.isEmpty()) {
                return choices.get(0).message.content;
            }
            return "";
        }
    }

    private static GroqService service;

    public static GroqService getService() {
        if (service == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            Interceptor auth = chain -> {
                Request request = chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer " + API_KEY)
                        .addHeader("Content-Type", "application/json")
                        .build();
                return chain.proceed(request);
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(auth)
                    .addInterceptor(logging)
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            service = retrofit.create(GroqService.class);
        }
        return service;
    }

    public interface GroqCallback {
        void onSuccess(String result);
        void onError(Throwable t);
    }

    public static void generate(String prompt, GroqCallback callback) {
        GroqRequest request = new GroqRequest(prompt);
        getService().chat(request).enqueue(new Callback<GroqResponse>() {
            @Override
            public void onResponse(Call<GroqResponse> call, retrofit2.Response<GroqResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().getText());
                } else {
                    callback.onError(new Exception("API Error: " + response.code()));
                }
            }

            @Override
            public void onFailure(Call<GroqResponse> call, Throwable t) {
                callback.onError(t);
            }
        });
    }
}
