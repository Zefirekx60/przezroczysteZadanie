package com.example.przezroczystezadanie;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;

public class MainActivity extends AppCompatActivity {

    private static final int BASE_COLOR = Color.parseColor("#CC121212");
    private static final int BASE_TEXT_COLOR = Color.WHITE;

    private LinearLayout panel;
    private TextView tvInfo;
    private RadioGroup radioGroup;
    private EditText etAlpha;
    private SeekBar seekAlpha;

    private TextView znikajacyText;
    private SeekBar seekTextAlpha;
    private TextView textAlphaProcent;

    private View kwadratView;
    private TextView kwadratProcent;
    private Button btnMinus10;
    private Button btnPlus10;
    private int aktualnyProcentKwadratu = 100;

    private static final int BASE_PANEL3_COLOR = Color.parseColor("#3B7C3F");
    private LinearLayout panelZad3;
    private TextView tekstZad3;
    private RadioGroup rgZad3;
    private SeekBar seekZad3;

    private boolean updating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        panel = findViewById(R.id.panel);
        tvInfo = findViewById(R.id.tvInfo);
        radioGroup = findViewById(R.id.radioGroup);
        etAlpha = findViewById(R.id.etAlpha);
        seekAlpha = findViewById(R.id.seekAlpha);

        znikajacyText = findViewById(R.id.znikajacyText);
        seekTextAlpha = findViewById(R.id.seekTextAlpha);
        textAlphaProcent = findViewById(R.id.textAlphaProcent);

        kwadratView = findViewById(R.id.kwadratView);
        kwadratProcent = findViewById(R.id.kwadratProcent);
        btnMinus10 = findViewById(R.id.btnMinus10);
        btnPlus10 = findViewById(R.id.btnPlus10);

        panelZad3 = findViewById(R.id.panelZad3);
        tekstZad3 = findViewById(R.id.tekstZad3);
        rgZad3 = findViewById(R.id.rgZad3);
        seekZad3 = findViewById(R.id.seekZad3);

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (updating) return;
            int percent = 100;
            if (checkedId == R.id.rb75) percent = 75;
            else if (checkedId == R.id.rb50) percent = 50;
            else if (checkedId == R.id.rb25) percent = 25;
            applyAlpha(percent, true, true, true);
        });

        etAlpha.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override
            public void afterTextChanged(Editable s) {
                if (updating) return;
                String text = s.toString().trim();
                if (text.isEmpty()) return;
                int percent;
                try {
                    percent = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    return;
                }
                percent = Math.max(0, Math.min(100, percent));
                applyAlpha(percent, true, false, true);
            }
        });

        seekAlpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (updating) return;
                applyAlpha(progress, true, true, false);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        seekTextAlpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int alpha = 255 * progress / 100;
                int newTextColor = ColorUtils.setAlphaComponent(BASE_TEXT_COLOR, alpha);

                znikajacyText.setTextColor(newTextColor);
                textAlphaProcent.setText("Przezroczystość tekstu: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnMinus10.setOnClickListener(v -> {
            aktualnyProcentKwadratu = Math.max(0, aktualnyProcentKwadratu - 10);
            aktualizujKwadrat();
        });

        btnPlus10.setOnClickListener(v -> {
            aktualnyProcentKwadratu = Math.min(100, aktualnyProcentKwadratu + 10);
            aktualizujKwadrat();
        });

        rgZad3.setOnCheckedChangeListener((group, checkedId) -> {
            panelZad3.setAlpha(1.0f);
            panelZad3.setBackgroundColor(BASE_PANEL3_COLOR);
            tekstZad3.setTextColor(BASE_TEXT_COLOR);
            aktualizujZad3(seekZad3.getProgress());
        });

        seekZad3.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                aktualizujZad3(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void aktualizujKwadrat() {
        kwadratView.setAlpha(aktualnyProcentKwadratu / 100f);
        kwadratProcent.setText("Przezroczystość kwadratu: " + aktualnyProcentKwadratu + "%");
    }

    private void aktualizujZad3(int progress) {

        //Różnica między "tylko tło" a "cały panel" jest taka, że SeekBar przy "tylko tło"
        //ustawia dosłownie przezroczystość tylko dla tła w panelu, natomiast "cały panel"
        //ustawia przezroczystość całego panelu w tym tło znajdujące się tam:)
        int checkedId = rgZad3.getCheckedRadioButtonId();
        int alpha = 255 * progress / 100;

        if (checkedId == R.id.rbTylkoTlo) {
            panelZad3.setBackgroundColor(ColorUtils.setAlphaComponent(BASE_PANEL3_COLOR, alpha));
        } else if (checkedId == R.id.rbTylkoTekst) {
            tekstZad3.setTextColor(ColorUtils.setAlphaComponent(BASE_TEXT_COLOR, alpha));
        } else if (checkedId == R.id.rbCalyPanel) {
            panelZad3.setAlpha(progress / 100f);
        }
    }

    private void applyAlpha(int percent, boolean setPanel, boolean setEdit, boolean setSeek) {
        updating = true;
        try {
            int alpha = Color.alpha(BASE_COLOR) * percent / 100;
            if (setPanel) {
                panel.setBackgroundColor(ColorUtils.setAlphaComponent(BASE_COLOR, alpha));
            }
            if (setEdit) {
                etAlpha.setText(String.valueOf(percent));
                etAlpha.setSelection(etAlpha.getText().length());
            }
            if (setSeek) {
                seekAlpha.setProgress(percent);
            }
            if (percent == 100) radioGroup.check(R.id.rb100);
            else if (percent == 75) radioGroup.check(R.id.rb75);
            else if (percent == 50) radioGroup.check(R.id.rb50);
            else if (percent == 25) radioGroup.check(R.id.rb25);
            else radioGroup.clearCheck();

            tvInfo.setText("Przezroczystość panelu: " + percent + "%");
        } finally {
            updating = false;
        }
    }
}
