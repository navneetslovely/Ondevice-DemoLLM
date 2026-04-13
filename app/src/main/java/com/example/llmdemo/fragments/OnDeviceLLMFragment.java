package com.example.llmdemo.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import com.example.llmdemo.R;
import com.example.llmdemo.utils.OnDeviceLLMHelper;

public class OnDeviceLLMFragment extends Fragment {

    private OnDeviceLLMHelper llmHelper;
    private EditText etPrompt;
    private TextView tvStatus, tvPromptLabel, tvResponse;
    private Button btnAsk;
    private ProgressBar progressBar;
    private StringBuilder streamBuffer = new StringBuilder();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_on_device_llm, container, false);

        etPrompt      = view.findViewById(R.id.et_prompt);
        tvStatus      = view.findViewById(R.id.tv_status);
        tvPromptLabel = view.findViewById(R.id.tv_prompt_label);
        tvResponse    = view.findViewById(R.id.tv_response);
        btnAsk        = view.findViewById(R.id.btn_ask);
        progressBar   = view.findViewById(R.id.progress_bar);

        llmHelper = new OnDeviceLLMHelper();

        // Disable button until model loads
        btnAsk.setEnabled(false);
        tvStatus.setText("Loading Gemma 3 on-device model...");

        llmHelper.initialize(requireContext(), new OnDeviceLLMHelper.OnModelReadyListener() {
            @Override
            public void onReady() {
                tvStatus.setText("Gemma 3 loaded! Running 100% on-device — no internet needed.");
                btnAsk.setEnabled(true);
            }

            @Override
            public void onError(String error) {
                tvStatus.setText("❌" + error);
            }
        });

        // Preset prompts
        view.findViewById(R.id.btn_preset_1).setOnClickListener(v ->
                etPrompt.setText("What is photosynthesis? Explain simply."));
        view.findViewById(R.id.btn_preset_2).setOnClickListener(v ->
                etPrompt.setText("Give me 3 flashcards about Newton's laws of motion."));
        view.findViewById(R.id.btn_preset_3).setOnClickListener(v ->
                etPrompt.setText("Suggest a 3-day study plan for learning Java basics."));

        btnAsk.setOnClickListener(v -> runInference());

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());

        return view;
    }

    private void runInference() {
        String prompt = etPrompt.getText().toString().trim();
        if (prompt.isEmpty()) {
            Toast.makeText(getContext(), "Enter a prompt first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reset UI
        streamBuffer.setLength(0);
        tvPromptLabel.setText("Prompt sent:\n" + prompt);
        tvResponse.setText("Gemma 3 is thinking...");
        progressBar.setVisibility(View.VISIBLE);
        btnAsk.setEnabled(false);

        llmHelper.generate(prompt, new OnDeviceLLMHelper.OnResponseListener() {

            @Override
            public void onPartialResponse(String token) {
                // Stream tokens live into the TextView
                streamBuffer.append(token);
                tvResponse.setText(streamBuffer.toString());
            }

            @Override
            public void onComplete(String fullResponse) {
                progressBar.setVisibility(View.GONE);
                btnAsk.setEnabled(true);
                // Use streamed buffer if fullResponse is empty
                String finalText = (fullResponse != null && !fullResponse.isEmpty())
                        ? fullResponse : streamBuffer.toString();
                tvResponse.setText("Gemma 3 (on-device):\n\n" + finalText);
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                btnAsk.setEnabled(true);
                tvResponse.setText("Error: " + error);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (llmHelper != null) llmHelper.close();
    }
}