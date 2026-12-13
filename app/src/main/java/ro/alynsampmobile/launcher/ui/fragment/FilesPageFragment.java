package ro.alynsampmobile.launcher.ui.fragment;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.joom.paranoid.Obfuscate;

import java.util.ArrayList;
import java.util.List;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.utils.Utils;
import org.json.JSONObject;

@Obfuscate
public class FilesPageFragment extends Fragment {

    private RecyclerView filesList;
    private FileItemAdapter fileAdapter;
    private List<FileItem> fileList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_files_page, container, false);

        MaterialButton downloadBtn = view.findViewById(R.id.download_files_btn);
        downloadBtn.setOnClickListener(v -> {
            // Download game files from manifest
            downloadGameFiles();
        });

        TextView tabGame = view.findViewById(R.id.tab_game);
        TextView tabMod = view.findViewById(R.id.tab_mod);

        tabGame.setOnClickListener(v -> {
            selectTab(tabGame, tabMod);
            loadGameFiles();
        });

        tabMod.setOnClickListener(v -> {
            selectTab(tabMod, tabGame);
            loadModFiles();
        });

        filesList = view.findViewById(R.id.files_list);
        filesList.setLayoutManager(new LinearLayoutManager(getContext()));

        // Add item decoration for spacing
        filesList.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                int position = parent.getChildAdapterPosition(view);
                outRect.left = 0;
                outRect.right = 0;
                outRect.top = 0;
                outRect.bottom = 8; // 8dp spacing between items
            }
        });

        fileList = new ArrayList<>();
        fileAdapter = new FileItemAdapter(fileList);
        filesList.setAdapter(fileAdapter);

        selectTab(tabGame, tabMod);
        loadGameFiles();

        return view;
    }

    private void selectTab(TextView selectedTab, TextView unselectedTab) {
        selectedTab.setTextColor(0xFF2E7BFF);
        unselectedTab.setTextColor(0xFF8A8A8A);
    }

    private void loadGameFiles() {
        fileList.clear();
        // Load from manifest
        String manifestJson = Utils.loadAssetText(requireContext(), "launcher/game_files.json");
        if (manifestJson != null) {
            try {
                org.json.JSONObject manifest = new org.json.JSONObject(manifestJson);
                org.json.JSONArray files = manifest.getJSONArray("game_files");
                for (int i = 0; i < files.length(); i++) {
                    org.json.JSONObject file = files.getJSONObject(i);
                    String path = file.getString("path");
                    long size = file.getLong("size");
                    String url = file.getString("url");
                    String sizeStr = formatFileSize(size);
                    fileList.add(new FileItem(path, sizeStr, "Unduh", url));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            // Fallback to hardcoded
            fileList.add(new FileItem("data", "120 berkas", "Unduh", ""));
            fileList.add(new FileItem("models", "85 berkas", "Unduh", ""));
            fileList.add(new FileItem("texdb", "42 berkas", "Unduh", ""));
            fileList.add(new FileItem("audio", "12 berkas", "Unduh", ""));
        }
        fileAdapter.notifyDataSetChanged();
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        int exp = (int) (Math.log(size) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.1f %sB", size / Math.pow(1024, exp), pre);
    }

    private void loadModFiles() {
        fileList.clear();
        fileList.add(new FileItem("modpack", "0 berkas", "Kosong", ""));
        fileAdapter.notifyDataSetChanged();
    }

    private void downloadGameFiles() {
        // Load manifest from assets
        String manifestJson = Utils.loadAssetText(requireContext(), "launcher/game_files.json");
        if (manifestJson == null) {
            android.widget.Toast.makeText(requireContext(), "Manifest tidak ditemukan", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            org.json.JSONObject manifest = new org.json.JSONObject(manifestJson);
            org.json.JSONArray files = manifest.getJSONArray("game_files");

            // Show progress dialog
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
            builder.setTitle("Download Game Files");
            builder.setMessage("Memulai download...");
            builder.setCancelable(false);
            builder.setNegativeButton("Batal", (dialog, which) -> {
                // TODO: Cancel download
            });
            android.app.AlertDialog dialog = builder.create();
            dialog.show();

            // Download files sequentially
            new Thread(() -> {
                try {
                    for (int i = 0; i < files.length(); i++) {
                        final int currentIndex = i;
                        org.json.JSONObject file = files.getJSONObject(i);
                        String path = file.getString("path");
                        String url = file.getString("url");
                        long size = file.getLong("size");

                        // Update progress
                        requireActivity().runOnUiThread(() -> {
                            dialog.setMessage("Downloading: " + path + " (" + (currentIndex + 1) + "/" + files.length() + ")");
                        });

                        // TODO: Implement actual download using PRDownloader or OkHttp
                        // For now, just simulate
                        Thread.sleep(1000);
                    }

                    requireActivity().runOnUiThread(() -> {
                        dialog.dismiss();
                        android.widget.Toast.makeText(requireContext(), "Download selesai!", android.widget.Toast.LENGTH_SHORT).show();
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    requireActivity().runOnUiThread(() -> {
                        dialog.dismiss();
                        android.widget.Toast.makeText(requireContext(), "Download gagal: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    });
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            android.widget.Toast.makeText(requireContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void downloadSingleFile(FileItem item) {
        android.widget.Toast.makeText(requireContext(), "Downloading: " + item.name, android.widget.Toast.LENGTH_SHORT).show();
        // TODO: Implement actual download for single file
    }

    private static class FileItem {
        String name;
        String count;
        String status;
        String url;

        FileItem(String name, String count, String status, String url) {
            this.name = name;
            this.count = count;
            this.status = status;
            this.url = url;
        }
    }

    private static class FileItemAdapter extends RecyclerView.Adapter<FileItemAdapter.ViewHolder> {

        private final List<FileItem> items;

        FileItemAdapter(List<FileItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.layout_file_item, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FileItem item = items.get(position);
            holder.nameText.setText(item.name);
            holder.countText.setText(item.count);
            holder.statusButton.setText(item.status);

            // Set click listener for download button
            holder.statusButton.setOnClickListener(v -> {
                if (item.status.equals("Unduh") && !item.url.isEmpty()) {
                    downloadSingleFile(item);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText;
            TextView countText;
            MaterialButton statusButton;

            ViewHolder(View view) {
                super(view);
                nameText = view.findViewById(R.id.file_name);
                countText = view.findViewById(R.id.file_count);
                statusButton = view.findViewById(R.id.file_status);
            }
        }
    }
}
