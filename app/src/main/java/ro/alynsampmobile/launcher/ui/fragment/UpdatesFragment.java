package ro.alynsampmobile.launcher.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class UpdatesFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_updates, container, false);

        TextView versionText = view.findViewById(R.id.version_text);
        versionText.setText("Menjalankan versi " + ro.alynsampmobile.launcher.BuildConfig.VERSION_NAME);

        TextView changelogText = view.findViewById(R.id.changelog_text);
        changelogText.setText(Utils.getChangelog(requireContext()));

        return view;
    }
}
