package com.example.llmdemo.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.llmdemo.R;
import com.example.llmdemo.network.*;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class CloudLLMFragment extends Fragment {


//    for API GOTO: https://aistudio.google.com/app/api-keys and please log in your google account and then genrate API
    private static final String API_KEY = "Add Your API Here";

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";

    private EditText etPrompt;
    private TextView tvPromptLabel, tvResponse;
    private Button btnSend;
    private ProgressBar progressBar;
    private GeminiApiService apiService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cloud_llm, container, false);

        etPrompt      = view.findViewById(R.id.et_prompt);
        tvPromptLabel = view.findViewById(R.id.tv_prompt_label);
        tvResponse    = view.findViewById(R.id.tv_response);
        btnSend       = view.findViewById(R.id.btn_send);
        progressBar   = view.findViewById(R.id.progress_bar);

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(GeminiApiService.class);

        view.findViewById(R.id.btn_preset_1).setOnClickListener(v ->
                etPrompt.setText("Explain what machine learning is in 3 simple sentences."));
        view.findViewById(R.id.btn_preset_2).setOnClickListener(v ->
                etPrompt.setText("Create 3 flashcards about the water cycle."));
        view.findViewById(R.id.btn_preset_3).setOnClickListener(v ->
                etPrompt.setText("Give me a hint for: What is the powerhouse of the cell?"));

        btnSend.setOnClickListener(v -> sendToGemini());

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        return view;
    }

    private void sendToGemini() {
        String prompt = etPrompt.getText().toString().trim();

        if (prompt.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a prompt", Toast.LENGTH_SHORT).show();
            return;
        }

        tvPromptLabel.setText("Prompt sent:\n" + prompt);
        tvResponse.setText("Waiting for Gemini...");
        progressBar.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);

        GeminiRequest request = new GeminiRequest(prompt);

        apiService.generateContent(API_KEY, request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call,
                                   @NonNull Response<GeminiResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    progressBar.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    tvResponse.setText("Gemini says:\n\n" + response.body().getFirstText());
                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        if (isAdded()) btnSend.setEnabled(true);
                    }, 5000); // 5 second cooldown between requests

                } else if (response.code() == 429) {
                    String errorBody = "";
                    try {
                        errorBody = response.errorBody() != null ? response.errorBody().string() : "";
                    } catch (Exception e) { /* ignore */ }

                    progressBar.setVisibility(View.GONE);
                    btnSend.setEnabled(true);

                    if (errorBody.contains("PerDay")) {
                        tvResponse.setText("Daily quota exhausted.\n\nPlease use a new API key from a different Google account.");
                    } else {
                        tvResponse.setText("Rate limited. Retrying in 45 seconds...");
                        progressBar.setVisibility(View.VISIBLE);
                        btnSend.setEnabled(false);
                        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                            if (isAdded()) sendToGemini();
                        }, 45000);
                    }

                } else {
                    progressBar.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    tvResponse.setText("Error " + response.code() + ": " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                tvResponse.setText("Network error:\n" + t.getMessage());
            }
        });
    }
}