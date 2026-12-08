package ro.alynsampmobile.launcher.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.joom.paranoid.Obfuscate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.ui.adapter.ServerAdapter;
import ro.alynsampmobile.launcher.utils.ServerModel;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class OpenMpServersFragment extends Fragment {
    private static final String API_URL = "https://api.open.mp/servers";

    private ServerAdapter serverAdapter;
    private List<ServerModel> serverModel;
    private SwipeRefreshLayout swipeRefreshLayout;

    public OpenMpServersFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.layout_servers, container, false);

        serverModel = new ArrayList<>();

        RecyclerView recyclerView = view.findViewById(R.id.servers_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        serverAdapter = new ServerAdapter(getActivity(), serverModel, true);
        recyclerView.setAdapter(serverAdapter);

        TextInputEditText searchEditText = view.findViewById(R.id.search_edit_text);

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(Objects.requireNonNull(searchEditText.getText()).toString());
                return true;
            }
            return false;
        });

        View btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        MaterialButton add_server = view.findViewById(R.id.add_server);
        add_server.setOnClickListener(view1 -> {
            View v = inflater.inflate(R.layout.layout_server_add, null);

            AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(requireActivity()).setView(v);
            AlertDialog dialog = dialogBuilder.create();

            TextInputEditText address = v.findViewById(R.id.address_input_text);
            MaterialButton add_server2 = v.findViewById(R.id.add_server);

            address.setOnEditorActionListener((textView, i, keyEvent) -> i == EditorInfo.IME_ACTION_DONE || i == EditorInfo.IME_ACTION_NEXT || i == EditorInfo.IME_ACTION_UNSPECIFIED);

            add_server2.setOnClickListener(view2 -> {
                address.setText(Objects.requireNonNull(address.getText()).toString().replace("\n", ""));

                Pattern pattern = Pattern.compile("^(((?!-)[A-Za-z0-9-]{1,63}(?<!-)\\.)+[A-Za-z]{2,6}|localhost|(([0-9]{1,3}\\.){3})[0-9]{1,3}):[0-9]{1,5}$");
                Pattern pattern2 = Pattern.compile("^(((?!-)[A-Za-z0-9-]{1,63}(?<!-)\\.)+[A-Za-z]{2,6}|localhost|(([0-9]{1,3}\\.){3})[0-9]{1,3})$");

                Matcher matcher = pattern.matcher(Objects.requireNonNull(address.getText()).toString());
                Matcher matcher2 = pattern2.matcher(address.getText().toString());

                if (matcher.find() || matcher2.find()) {
                    if (!address.getText().toString().contains(":")) {
                        address.setText(address.getText().toString() + ":7777");
                    }
                    try {
                        if (Utils.addServerToFavorites(getActivity(), address.getText().toString())) {
                            Toast.makeText(getActivity(), "Server berhasil ditambahkan ke favorit.", Toast.LENGTH_LONG).show();
                            dialog.dismiss();
                        } else {
                            Toast.makeText(getActivity(), "Server sudah ada di daftar favorit.", Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Toast.makeText(getActivity(), "Host tidak valid. (Gunakan format HOST:PORT atau HOST)", Toast.LENGTH_LONG).show();
                }
            });

            dialog.show();
        });

        swipeRefreshLayout = view.findViewById(R.id.refresh);
        swipeRefreshLayout.setOnRefreshListener(this::refreshServers);

        refreshServers();

        return view;
    }

    private void refreshServers() {
        swipeRefreshLayout.setRefreshing(true);
        new Thread(() -> {
            List<ServerModel> list = new ArrayList<>();
            try {
                String json = Utils.getStringOutputByURL(API_URL);
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    String ip = o.optString("ip", "");
                    if (!ip.contains(":")) continue;
                    String[] parts = ip.split(":");
                    String host = parts[0];
                    String port = parts.length > 1 ? parts[1] : "7777";
                    String name = o.optString("hn", host);
                    String gamemode = o.optString("gm", "");
                    if (o.optBoolean("omp", false)) {
                        gamemode += (gamemode.isEmpty() ? "" : " • ") + "open.mp";
                    }
                    String players = String.valueOf(o.optInt("pc", 0));
                    String maxplayers = String.valueOf(o.optInt("pm", 0));
                    String language = o.optString("la", "");
                    String password = o.optBoolean("pa", false) ? "1" : "0";
                    list.add(new ServerModel(name, host, port, password, gamemode, players, maxplayers, language));
                }
                // server dengan pemain aktif di atas
                list.sort(Comparator.comparingInt((ServerModel s) -> Integer.parseInt(s.server_players)).reversed());
            } catch (Exception e) {
                e.printStackTrace();
            }

            final List<ServerModel> result = list;
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    serverModel.clear();
                    serverModel.addAll(result);
                    serverAdapter.notifyDataSetChanged();
                    swipeRefreshLayout.setRefreshing(false);
                    if (result.isEmpty()) {
                        Toast.makeText(getActivity(), "Gagal memuat daftar server open.mp", Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    private void performSearch(String query) {
        List<ServerModel> model = new ArrayList<>();

        if (query.isEmpty()) {
            model.addAll(serverModel);
        } else {
            query = query.toLowerCase();
            for (ServerModel server : serverModel) {
                if (server.server_host.toLowerCase().contains(query) || server.server_name.toLowerCase().contains(query)) {
                    model.add(server);
                }
            }
        }

        serverAdapter.serverModel = model;
        serverAdapter.notifyDataSetChanged();
    }
}
