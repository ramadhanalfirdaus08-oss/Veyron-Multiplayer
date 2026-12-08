package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.joom.paranoid.Obfuscate;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.SplashActivity;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class SettingsPageFragment extends Fragment {
    private MaterialAutoCompleteTextView samp_version, game_version;
    private Switch voice, timestamp, fullscreen, displayfps, systemkeyboard, cleo, aml, monet, modloader, modify_files;
    private Switch toggleReconnect, toggleFullscreen, toggleFps, toggleTimestamp, toggleModify, toggleCleo, toggleAml, toggleModloader;
    private MaterialButton data_full, data_lite, restore_button;
    private MaterialButton chat_minus, chat_strings, chat_plus;
    private TextInputEditText chatposx, chatposy, chatsizex, chatsizey, fontsize;
    private SharedPreferences settings_prefs;

    private LinearLayout mods_layout;
    private RelativeLayout game_version_layout;

    public SettingsPageFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings_page, container, false);
        settings_prefs = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);

        initViews(view);
        setupListeners();
        setWidgetsForSettings();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.sampIcon).setOnClickListener(v ->
                showOptionInfo("SA-MP Version", "Select whichever SA-MP version you prefer from the dropdown."));

        view.findViewById(R.id.restore_button).setOnClickListener(v ->
                showAlertDialog("Yakin mau kembalikan pengaturan default?", (dialog, which) -> {
                    Utils.restoreSettings(requireContext());
                    setWidgetsForSettings();
                    dialog.dismiss();
                }, (dialog, which) -> dialog.dismiss()));
    }

    private void initViews(View view) {
        samp_version = view.findViewById(R.id.samp_version);
        game_version = view.findViewById(R.id.game_version);
        game_version_layout = view.findViewById(R.id.game_version_layout);
        voice = view.findViewById(R.id.voice_switch);
        timestamp = view.findViewById(R.id.timestamp_switch);
        fullscreen = view.findViewById(R.id.fullscreen_switch);
        displayfps = view.findViewById(R.id.displayfps_switch);
        systemkeyboard = view.findViewById(R.id.systemkeyboard_switch);
        mods_layout = view.findViewById(R.id.mods_layout);
        cleo = view.findViewById(R.id.cleo_switch);
        aml = view.findViewById(R.id.aml_switch);
        monet = view.findViewById(R.id.monet_switch);
        modloader = view.findViewById(R.id.modloader_switch);
        modify_files = view.findViewById(R.id.modify_switch);

        toggleReconnect = view.findViewById(R.id.toggle_reconnect);
        toggleFullscreen = view.findViewById(R.id.toggle_fullscreen);
        toggleFps = view.findViewById(R.id.toggle_fps);
        toggleTimestamp = view.findViewById(R.id.toggle_timestamp);
        toggleModify = view.findViewById(R.id.toggle_modify);
        toggleCleo = view.findViewById(R.id.toggle_cleo);
        toggleAml = view.findViewById(R.id.toggle_aml);
        toggleModloader = view.findViewById(R.id.toggle_modloader);

        data_full = view.findViewById(R.id.data_full);
        data_lite = view.findViewById(R.id.data_lite);
        restore_button = view.findViewById(R.id.restore_button);
        chat_minus = view.findViewById(R.id.chat_minus);
        chat_strings = view.findViewById(R.id.chat_strings);
        chat_plus = view.findViewById(R.id.chat_plus);
        chatposx = view.findViewById(R.id.chatposx);
        chatposy = view.findViewById(R.id.chatposy);
        chatsizex = view.findViewById(R.id.chatsizex);
        chatsizey = view.findViewById(R.id.chatsizey);

        fontsize = view.findViewById(R.id.fontsize);
    }

    private void setupListeners() {
        String[] items = {"0.3.7", "0.3.7-R4"};
        ArrayAdapter<String> selectCoreAdapter = new ArrayAdapter<>(requireContext(), R.layout.layout_setting_version, items);
        samp_version.setAdapter(selectCoreAdapter);
        samp_version.setText(items[settings_prefs.getInt("samp_version", 0)], false);
        samp_version.setOnItemClickListener((adapterView, v, i, l) -> savePreference("samp_version", i));

        savePreference("game_version", 0);
        game_version_layout.setVisibility(View.GONE);

        setupSwitchListeners();
    }

    private void setupSwitchListeners() {
        Map<CompoundButton, String> switchMap = new HashMap<>();
        switchMap.put(systemkeyboard, "system_keyboard");
        switchMap.put(timestamp, "timestamp");
        switchMap.put(fullscreen, "fullscreen");
        switchMap.put(displayfps, "display_fps");
        switchMap.put(voice, "voice_chat");
        switchMap.put(cleo, "cleo_scripts");
        switchMap.put(aml, "aml_scripts");
        switchMap.put(monet, "monet_scripts");
        switchMap.put(modloader, "modloader");

        if (toggleReconnect != null) switchMap.put(toggleReconnect, "auto_reconnect");
        if (toggleFullscreen != null) switchMap.put(toggleFullscreen, "fullscreen");
        if (toggleFps != null) switchMap.put(toggleFps, "display_fps");
        if (toggleTimestamp != null) switchMap.put(toggleTimestamp, "timestamp");
        if (toggleModify != null) switchMap.put(toggleModify, "modify_files");
        if (toggleCleo != null) switchMap.put(toggleCleo, "cleo_scripts");
        if (toggleAml != null) switchMap.put(toggleAml, "aml_scripts");
        if (toggleModloader != null) switchMap.put(toggleModloader, "modloader");

        for (Map.Entry<CompoundButton, String> entry : switchMap.entrySet()) {
            setupSwitch(entry.getKey(), entry.getValue());
        }

        setupSwitchWithWarning(modify_files);
    }

    private void setupSwitch(CompoundButton switchButton, String key) {
        switchButton.setOnCheckedChangeListener(null);
        switchButton.setChecked(settings_prefs.getBoolean(key, false));
        switchButton.setOnCheckedChangeListener((buttonView, isChecked) -> savePreference(key, isChecked));
    }

    private void setupSwitchWithWarning(CompoundButton switchButton) {
        switchButton.setOnCheckedChangeListener(null);
        switchButton.setChecked(settings_prefs.getBoolean("modify_files", false));

        switchButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && buttonView.isPressed()) {
                showAlertDialog("If you enable this feature, the launcher will not ask you to update game files anymore. If you face crashes, disable this option and update game files!",
                        (dialog, which) -> dialog.dismiss(), (dialog, which) -> {
                            switchButton.setChecked(false);
                            dialog.dismiss();
                        });
            }
            savePreference("modify_files", isChecked);
        });
    }

    private void setWidgetsForSettings() {
        Map<CompoundButton, String> switchMap = new HashMap<>();
        switchMap.put(systemkeyboard, "system_keyboard");
        switchMap.put(timestamp, "timestamp");
        switchMap.put(fullscreen, "fullscreen");
        switchMap.put(displayfps, "display_fps");
        switchMap.put(voice, "voice_chat");
        switchMap.put(cleo, "cleo_scripts");
        switchMap.put(aml, "aml_scripts");
        switchMap.put(monet, "monet_scripts");
        switchMap.put(modloader, "modloader");
        switchMap.put(modify_files, "modify_files");

        if (toggleReconnect != null) switchMap.put(toggleReconnect, "auto_reconnect");
        if (toggleFullscreen != null) switchMap.put(toggleFullscreen, "fullscreen");
        if (toggleFps != null) switchMap.put(toggleFps, "display_fps");
        if (toggleTimestamp != null) switchMap.put(toggleTimestamp, "timestamp");
        if (toggleModify != null) switchMap.put(toggleModify, "modify_files");
        if (toggleCleo != null) switchMap.put(toggleCleo, "cleo_scripts");
        if (toggleAml != null) switchMap.put(toggleAml, "aml_scripts");
        if (toggleModloader != null) switchMap.put(toggleModloader, "modloader");

        if (settings_prefs.getInt("game_version", 0) == 0) {
            mods_layout.setVisibility(View.GONE);
        } else {
            mods_layout.setVisibility(View.VISIBLE);
        }

        for (Map.Entry<CompoundButton, String> entry : switchMap.entrySet()) {
            entry.getKey().setChecked(settings_prefs.getBoolean(entry.getValue(), false));
        }

        String fileType = settings_prefs.getString("files_type", "none");
        data_full.setChecked("full".equals(fileType));
        data_lite.setChecked("lite".equals(fileType));
    }

    private void savePreference(String key, Object value) {
        SharedPreferences.Editor editor = settings_prefs.edit();

        if (value instanceof Integer) editor.putInt(key, (Integer) value);
        else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        else if (value instanceof Float) editor.putFloat(key, (Float) value);
        else if (value instanceof String) editor.putString(key, (String) value);

        editor.apply();
        Utils.saveSettings(getContext());
    }

    private void showAlertDialog(String message, DialogInterface.OnClickListener positiveListener, DialogInterface.OnClickListener negativeListener) {
        new AlertDialog.Builder(requireActivity())
                .setTitle("Warning:")
                .setMessage(message)
                .setPositiveButton("Oke", positiveListener)
                .setNegativeButton("Cancel", negativeListener)
                .show();
    }

    private void showOptionInfo(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("Oke", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
