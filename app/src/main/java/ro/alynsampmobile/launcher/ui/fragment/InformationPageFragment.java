package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

import java.util.Objects;
import java.util.regex.Pattern;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class InformationPageFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_information_page, container, false);

        View ambientLogo = view.findViewById(R.id.ambient_logo);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ambientLogo.setRenderEffect(RenderEffect.createBlurEffect(80f, 80f, Shader.TileMode.CLAMP));
        }

        ImageView website = view.findViewById(R.id.icon_website);
        ImageView changelogs = view.findViewById(R.id.icon_changelogs);

        website.setOnClickListener(v -> openUrl(Utils.web));
        changelogs.setOnClickListener(v -> new AlertDialog.Builder(requireActivity()).setTitle("Changelog:").setMessage(Utils.getChangelog(requireContext())).setPositiveButton("Oke", (dialog, which) -> dialog.dismiss()).show());

        EditText addressInput = view.findViewById(R.id.quick_connect_address);
        EditText nickInput = view.findViewById(R.id.quick_connect_nick);
        View connectButton = view.findViewById(R.id.quick_connect_btn);

        SharedPreferences settingsPrefs = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
        nickInput.setText(settingsPrefs.getString("nick_name", ""));

        connectButton.setOnClickListener(v -> quickConnect(
                Objects.requireNonNull(addressInput.getText()).toString().trim(),
                Objects.requireNonNull(nickInput.getText()).toString().trim()));

        return view;
    }

    private void quickConnect(String address, String nickname) {
        if (!Utils.isOnline(requireActivity())) {
            Toast.makeText(requireActivity(), "Tidak ada koneksi internet!", Toast.LENGTH_LONG).show();
            return;
        }

        if (!Utils.appStatus()) {
            Utils.showAppStatusWarning(requireActivity());
            return;
        }

        if (address.isEmpty()) {
            Toast.makeText(requireActivity(), "Masukkan alamat server (HOST:PORT).", Toast.LENGTH_LONG).show();
            return;
        }

        if (!address.contains(":")) {
            address = address + ":7777";
        }

        Pattern pattern = Pattern.compile("^(((?!-)[A-Za-z0-9-]{1,63}(?<!-)\\.)+[A-Za-z]{2,6}|localhost|(([0-9]{1,3}\\.){3})[0-9]{1,3}):[0-9]{1,5}$");
        if (!pattern.matcher(address).find()) {
            Toast.makeText(requireActivity(), "Alamat server tidak valid.", Toast.LENGTH_LONG).show();
            return;
        }

        if (nickname.isEmpty()) {
            Toast.makeText(requireActivity(), "Masukkan nickname.", Toast.LENGTH_LONG).show();
            return;
        }

        if (nickname.length() > 24) {
            Toast.makeText(requireActivity(), "Nickname maksimal 24 karakter.", Toast.LENGTH_LONG).show();
            return;
        }

        String[] parts = address.split(":");
        String host = parts[0];
        String port = parts[1];

        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit()
                .putString("nick_name", nickname).apply();

        SharedPreferences.Editor edit = requireActivity().getSharedPreferences("samp_server", Context.MODE_PRIVATE).edit();
        edit.putString("host", host);
        edit.putString("port", port);
        edit.putString("password", "");
        edit.apply();

        Utils.saveSettings(requireActivity());

        try {
            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            requireActivity().startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
