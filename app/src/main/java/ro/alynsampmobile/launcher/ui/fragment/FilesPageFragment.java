package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Intent;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

import java.util.List;
import java.util.Locale;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.UpdateActivity;
import ro.alynsampmobile.launcher.utils.ModpackManager;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class FilesPageFragment extends Fragment {

    private TextView filesStatus;
    private LinearLayout modpacksContainer;
    private TextView modpacksEmpty;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_files_page, container, false);

        filesStatus = view.findViewById(R.id.files_status);
        modpacksContainer = view.findViewById(R.id.modpacks_container);
        modpacksEmpty = view.findViewById(R.id.modpacks_empty);

        View ambientLogo = view.findViewById(R.id.ambient_logo);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ambientLogo.setRenderEffect(RenderEffect.createBlurEffect(80f, 80f, Shader.TileMode.CLAMP));
        }

        view.findViewById(R.id.download_files_btn).setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), UpdateActivity.class);
            intent.putExtra("mode", UpdateActivity.UpdateMode.GameUpdate.name());
            startActivity(intent);
        });

        loadModpacks();
        return view;
    }

    private void loadModpacks() {
        new Thread(() -> {
            List<ModpackManager.Modpack> modpacks = ModpackManager.loadModpacks(requireContext());
            handler.post(() -> {
                if (!isAdded()) return;
                modpacksContainer.removeAllViews();
                if (modpacks.isEmpty()) {
                    modpacksEmpty.setVisibility(View.VISIBLE);
                    return;
                }
                modpacksEmpty.setVisibility(View.GONE);
                LayoutInflater inflater = LayoutInflater.from(requireContext());
                for (ModpackManager.Modpack modpack : modpacks) {
                    addModpackItem(inflater, modpack);
                }
            });
        }).start();
    }

    private void addModpackItem(LayoutInflater inflater, ModpackManager.Modpack modpack) {
        View item = inflater.inflate(R.layout.item_modpack, modpacksContainer, false);

        TextView name = item.findViewById(R.id.modpack_name);
        TextView desc = item.findViewById(R.id.modpack_desc);
        TextView status = item.findViewById(R.id.modpack_status);
        androidx.appcompat.widget.AppCompatButton installBtn = item.findViewById(R.id.modpack_install_btn);

        name.setText(modpack.name);
        desc.setText(modpack.description);

        String installed = ModpackManager.installedVersion(requireContext(), modpack.id);
        String sizeStr = modpack.size > 0 ? " • " + Utils.convertBytesToString(modpack.size) : "";
        if (installed != null) {
            status.setText("Terinstall: v" + installed + sizeStr);
            installBtn.setText("REINSTALL");
        } else {
            status.setText("Belum terinstall" + sizeStr);
        }

        installBtn.setOnClickListener(v -> {
            if (!Utils.isOnline(requireActivity())) {
                Toast.makeText(requireContext(), "Tidak ada koneksi internet!", Toast.LENGTH_LONG).show();
                return;
            }
            installBtn.setEnabled(false);
            status.setText("Mengunduh...");
            ModpackManager.install(requireContext(), modpack, new ModpackManager.ProgressListener() {
                @Override
                public void onProgress(long current, long total, String fileName) {
                    handler.post(() -> {
                        if (!isAdded()) return;
                        if (total > 0) {
                            status.setText(String.format(Locale.US, "Mengunduh... %d%%",
                                    (int) ((100L * current) / total)));
                        } else {
                            status.setText("Extracting...");
                        }
                    });
                }

                @Override
                public void onDone(boolean success, String message) {
                    handler.post(() -> {
                        if (!isAdded()) return;
                        installBtn.setEnabled(true);
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        if (success) {
                            loadModpacks();
                        } else {
                            status.setText("Gagal — coba lagi");
                        }
                    });
                }
            });
        });

        modpacksContainer.addView(item);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
