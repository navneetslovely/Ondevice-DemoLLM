package com.example.llmdemo.fragments;

import android.os.Bundle;
import android.view.*;
import androidx.fragment.app.Fragment;
import com.example.llmdemo.MainActivity;
import com.example.llmdemo.R;

public class HomeFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Navigate to Cloud LLM screen
        view.findViewById(R.id.btn_cloud_llm).setOnClickListener(v ->
                ((MainActivity) requireActivity()).loadFragment(new CloudLLMFragment(), true));

        // Navigate to On-Device LLM screen
        view.findViewById(R.id.btn_on_device_llm).setOnClickListener(v ->
                ((MainActivity) requireActivity()).loadFragment(new OnDeviceLLMFragment(), true));

        // Navigate to Ollama LLM screen
        view.findViewById(R.id.btn_ollama_llm).setOnClickListener(v ->
                ((MainActivity) requireActivity()).loadFragment(new OllamaLLMFragment(), true));

        return view;
    }
}
