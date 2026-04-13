package com.example.llmdemo.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.google.mediapipe.tasks.genai.llminference.LlmInference;
import com.google.mediapipe.tasks.genai.llminference.LlmInference.LlmInferenceOptions;
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession;

public class OnDeviceLLMHelper {

    private LlmInference llmInference;
    private LlmInferenceSession llmSession;
    private boolean isReady = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface OnModelReadyListener {
        void onReady();
        void onError(String error);
    }

    public interface OnResponseListener {
        void onPartialResponse(String token);
        void onComplete(String fullResponse);
        void onError(String error);
    }

    /**
     * Model setup:
     * 1. Download gemma-3-270m-it-int8.task from HuggingFace:
     *    https://huggingface.co/litert-community/Gemma3-270M-IT
     * 2. Push to device:
     *    adb shell mkdir -p /data/local/tmp/llm/
     *    adb push gemma-3-270m-it-int8.task /data/local/tmp/llm/gemma-3-270m-it-int8.task
     */
    public void initialize(Context context, OnModelReadyListener listener) {
        new Thread(() -> {
            try {
                String modelPath = "/data/local/tmp/llm/gemma-3-270m-it-int8.task";

                // ✅ LlmInferenceOptions — only model-level settings here
                LlmInferenceOptions inferenceOptions = LlmInferenceOptions.builder()
                        .setModelPath(modelPath)
                        .setMaxTokens(1024)
                        .setMaxTopK(64)           // ✅ use setMaxTopK (not setTopK)
                        .build();

                llmInference = LlmInference.createFromOptions(context, inferenceOptions);

                // ✅ Session-level settings: topK, temperature, randomSeed go HERE
                LlmInferenceSession.LlmInferenceSessionOptions sessionOptions =
                        LlmInferenceSession.LlmInferenceSessionOptions.builder()
                                .setTopK(40)
                                .setTemperature(0.8f)
                                .build();

                llmSession = LlmInferenceSession.createFromOptions(llmInference, sessionOptions);

                isReady = true;
                mainHandler.post(listener::onReady);

            } catch (Exception e) {
                mainHandler.post(() -> listener.onError(
                        "Failed to load model: " + e.getMessage()
                                + "\n\nMake sure gemma-3-270m-it-int8.task is at /data/local/tmp/llm/gemma-3-270m-it-int8.task"
                ));
            }
        }).start();
    }

    /**
     * Run inference with streaming response
     */
    public void generate(String prompt, OnResponseListener listener) {
        if (!isReady || llmSession == null) {
            listener.onError("Model not ready. Call initialize() first.");
            return;
        }

        new Thread(() -> {
            try {
                // ✅ New API: add prompt via addQueryChunk first, then call generateResponseAsync
                llmSession.addQueryChunk(prompt);
                llmSession.generateResponseAsync(
                        (partialResult, done) -> mainHandler.post(() -> {
                            if (done) {
                                listener.onComplete(partialResult != null ? partialResult : "");
                            } else {
                                listener.onPartialResponse(partialResult != null ? partialResult : "");
                            }
                        })
                );
            } catch (Exception e) {
                mainHandler.post(() -> listener.onError("Inference error: " + e.getMessage()));
            }
        }).start();
    }

    public boolean isReady() { return isReady; }

    public void close() {
        if (llmSession != null) { llmSession.close(); llmSession = null; }
        if (llmInference != null) { llmInference.close(); llmInference = null; }
        isReady = false;
    }
}