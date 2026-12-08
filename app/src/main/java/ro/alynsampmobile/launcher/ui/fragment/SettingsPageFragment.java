package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.joom.paranoid.Obfuscate;

import java.util.HashMap;
import java.util.Map;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class SettingsPageFragment extends Fragment {
    private MaterialAutoCompleteTextView samp_version;
    private Switch toggleReconnect, toggleFullscreen, toggleFps, toggleTimestamp, toggleModify, toggleCleo, toggleAml, toggleModloader;
    private MaterialButton restore_button;
    private SharedPreferences settings_prefs;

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
                showOptionInfo("Versi SA-MP", "Pilih versi SA-MP yang kamu mau dari dropdown."));

        view.findViewById(R.id.restore_button).setOnClickListener(v ->
                showAlertDialog("Yakin mau kembalikan pengaturan default?", (dialog, which) -> {
                    Utils.restoreSettings(requireContext());
                    setWidgetsForSettings();
                    dialog.dismiss();
                }, (dialog, which) -> dialog.dismiss()));
    }

    private void initViews(View view) {
        samp_version = view.findViewById(R.id.samp_version);
        toggleReconnect = view.findViewById(R.id.toggle_reconnect);
        toggleFullscreen = view.findViewById(R.id.toggle_fullscreen);
        toggleFps = view.findViewById(R.id.toggle_fps);
        toggleTimestamp = view.findViewById(R.id.toggle_timestamp);
        toggleModify = view.findViewById(R.id.toggle_modify);
        toggleCleo = view.findViewById(R.id.toggle_cleo);
        toggleAml = view.findViewById(R.id.toggle_aml);
        toggleModloader = view.findViewById(R.id.toggle_modloader);
        restore_button = view.findViewById(R.id.restore_button);
    }

    private void setupListeners() {
        String[] items = {"0.3.7", "0.3.7-R4"};
        ArrayAdapter<String> selectCoreAdapter = new ArrayAdapter<>(requireContext(), R.layout.layout_setting_version, items);
        samp_version.setAdapter(selectCoreAdapter);
        samp_version.setText(items[settings_prefs.getInt("samp_version", 0)], false);
        samp_version.setOnItemClickListener((adapterView, v, i, l) -> savePreference("samp_version", i));

        setupSwitchListeners();
    }

    private void setupSwitchListeners() {
        Map<CompoundButton, String> switchMap = new HashMap<>();
        switchMap.put(toggleReconnect, "auto_reconnect");
        switchMap.put(toggleFullscreen, "fullscreen");
        switchMap.put(toggleFps, "display_fps");
        switchMap.put(toggleTimestamp, "timestamp");
        switchMap.put(toggleModify, "modify_files");
        switchMap.put(toggleCleo, "cleo_scripts");
        switchMap.put(toggleAml, "aml_scripts");
        switchMap.put(toggleModloader, "modloader");

        for (Map.Entry<CompoundButton, String> entry : switchMap.entrySet()) {
            setupSwitch(entry.getKey(), entry.getValue());
        }

        setupSwitchWithWarning(toggleModify);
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
                showAlertDialog("Jika kamu aktifkan fitur ini, launcher tidak akan minta update game files lagi. Kalau crash, matikan fitur ini dan update game files!",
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
        switchMap.put(toggleReconnect, "auto_reconnect");
        switchMap.put(toggleFullscreen, "fullscreen");
        switchMap.put(toggleFps, "display_fps");
        switchMap.put(toggleTimestamp, "timestamp");
        switchMap.put(toggleModify, "modify_files");
        switchMap.put(toggleCleo, "cleo_scripts");
        switchMap.put(toggleAml, "aml_scripts");
        switchMap.put(toggleModloader, "modloader");

        for (Map.Entry<CompoundButton, String> entry : switchMap.entrySet()) {
            entry.getKey().setChecked(settings_prefs.getBoolean(entry.getValue(), false));
        }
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
                .setTitle("Peringatan:")
                .setMessage(message)
                .setPositiveButton("Oke", positiveListener)
                .setNegativeButton("Batal", negativeListener)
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
