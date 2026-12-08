package ro.alynsampmobile.launcher.ui.fragment;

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
        fileList.add(new FileItem("data", "120 berkas", "hilang"));
        fileList.add(new FileItem("models", "85 berkas", "hilang"));
        fileList.add(new FileItem("texdb", "42 berkas", "hilang"));
        fileList.add(new FileItem("audio", "12 berkas", "hilang"));
        fileAdapter.notifyDataSetChanged();
    }

    private void loadModFiles() {
        fileList.clear();
        fileList.add(new FileItem("modpack", "0 berkas", "kosong"));
        fileAdapter.notifyDataSetChanged();
    }

    private static class FileItem {
        String name;
        String count;
        String status;

        FileItem(String name, String count, String status) {
            this.name = name;
            this.count = count;
            this.status = status;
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
            holder.statusText.setText(item.status);

            if (item.status.equals("hilang")) {
                holder.statusText.setTextColor(0xFFE10600);
            } else if (item.status.equals("terunduh")) {
                holder.statusText.setTextColor(0xFF2E7BFF);
            } else {
                holder.statusText.setTextColor(0xFF8A8A8A);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText;
            TextView countText;
            TextView statusText;

            ViewHolder(View view) {
                super(view);
                nameText = view.findViewById(R.id.file_name);
                countText = view.findViewById(R.id.file_count);
                statusText = view.findViewById(R.id.file_status);
            }
        }
    }
}
