package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.R;

@Obfuscate
public class ServersPageFragment extends Fragment {

    private FragmentManager fragmentManager;
    private Fragment currentFragment;

    private final FragmentManager.OnBackStackChangedListener backStackListener = () -> {
        if (isAdded() && getChildFragmentManager().getBackStackEntryCount() == 0) {
            showDefaultFragment();
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_servers_page, container, false);

        fragmentManager = getChildFragmentManager();

        TextView tabSaved = view.findViewById(R.id.tab_saved);
        TextView tabOfficial = view.findViewById(R.id.tab_official);

        tabSaved.setOnClickListener(v -> {
            selectTab(tabSaved, tabOfficial);
            showFragment(new FavoriteServersFragment());
        });

        tabOfficial.setOnClickListener(v -> {
            selectTab(tabOfficial, tabSaved);
            showFragment(new HostedServersFragment());
        });

        selectTab(tabSaved, tabOfficial);
        showDefaultFragment();

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (isAdded()) {
            fragmentManager.addOnBackStackChangedListener(backStackListener);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (isAdded()) {
            fragmentManager.removeOnBackStackChangedListener(backStackListener);
        }
    }

    private void showDefaultFragment() {
        showFragment(new FavoriteServersFragment());
    }

    private void showFragment(Fragment fragment) {
        if (currentFragment != null && currentFragment.getClass().equals(fragment.getClass())) {
            return;
        }

        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .setReorderingAllowed(true)
                .commit();

        currentFragment = fragment;
    }

    private void selectTab(TextView selectedTab, TextView unselectedTab) {
        selectedTab.setBackground(requireContext().getDrawable(R.drawable.round_back_whiite10_20));
        selectedTab.setTextColor(0xFF2E7BFF);

        unselectedTab.setBackground(null);
        unselectedTab.setTextColor(0xFF8A8A8A);
    }
}
