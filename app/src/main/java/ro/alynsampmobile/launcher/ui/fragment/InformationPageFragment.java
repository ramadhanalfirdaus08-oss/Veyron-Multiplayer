package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.joom.paranoid.Obfuscate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.ui.adapter.ServerAdapter;
import ro.alynsampmobile.launcher.utils.ServerModel;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class InformationPageFragment extends Fragment {

    private ServerAdapter popularServerAdapter;
    private List<ServerModel> popularServerList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_information_page, container, false);

        View ambientLogo = view.findViewById(R.id.ambient_logo);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ambientLogo.setRenderEffect(RenderEffect.createBlurEffect(80f, 80f, Shader.TileMode.CLAMP));
        }

        SharedPreferences settingsPrefs = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
        String nickname = settingsPrefs.getString("nick_name", "");
        TextView profileNickname = view.findViewById(R.id.profile_nickname);
        if (!nickname.isEmpty()) {
            profileNickname.setText(nickname);
        }

        View mainOnlineBtn = view.findViewById(R.id.main_online_btn);
        mainOnlineBtn.setOnClickListener(v -> showQuickConnectDialog());

        View mainOfflineBtn = view.findViewById(R.id.main_offline_btn);
        mainOfflineBtn.setOnClickListener(v -> {
            AlertDialog alertDialog = new AlertDialog.Builder(getContext())
                    .setTitle("Mode Offline")
                    .setMessage("Yakin mau main GTA: SA offline?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit()
                                .putBoolean("offline_mode", true).apply();
                        try {
                            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
                            intent.putExtra("extra_check", "alynsampmobile1337");
                            requireActivity().startActivity(intent);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    })
                    .setNegativeButton("Tidak", null)
                    .create();
            alertDialog.show();
        });

        popularServerList = new ArrayList<>();
        RecyclerView popularServersList = view.findViewById(R.id.popular_servers_list);
        popularServersList.setLayoutManager(new LinearLayoutManager(getContext()));
        popularServerAdapter = new ServerAdapter(getActivity(), popularServerList, true);
        popularServersList.setAdapter(popularServerAdapter);

        return view;
    }

    private void showQuickConnectDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.layout_server_add, null);
        EditText addressInput = dialogView.findViewById(R.id.address_input_text);
        EditText nickInput = new EditText(getContext());
        nickInput.setHint("Nickname");
        nickInput.setSingleLine(true);
        nickInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});

        LinearLayout container = new LinearLayout(getContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 24, 24, 24);
        container.addView(addressInput);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 16, 0, 0);
        container.addView(nickInput, params);

        SharedPreferences settingsPrefs = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
        nickInput.setText(settingsPrefs.getString("nick_name", ""));

        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity())
                .setTitle("Main Online")
                .setView(container)
                .setPositiveButton("MAINKAN", (dialog, which) -> {
                    String address = Objects.requireNonNull(addressInput.getText()).toString().trim();
                    String nickname = Objects.requireNonNull(nickInput.getText()).toString().trim();
                    quickConnect(address, nickname);
                })
                .setNegativeButton("Batal", null);
        builder.show();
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}
