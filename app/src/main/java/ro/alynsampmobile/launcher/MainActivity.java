package ro.alynsampmobile.launcher;

import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.ui.fragment.FilesPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.InformationPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.ServersPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SettingsPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SupportPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.UpdatesFragment;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class MainActivity extends AppCompatActivity {
    private int selectedTab = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);

        if (!getIntent().getStringExtra("extra_check").equals("alynsampmobile1337")) {
            Log.e("MainActivity", "Not joined from launcher!");
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final LinearLayout homeLayout = findViewById(R.id.homeLayout);
        final LinearLayout serverLayout = findViewById(R.id.serverLayout);
        final LinearLayout filesLayout = findViewById(R.id.filesLayout);
        final LinearLayout updatesLayout = findViewById(R.id.updatesLayout);
        final LinearLayout settingsLayout = findViewById(R.id.settingsLayout);
        final LinearLayout aboutLayout = findViewById(R.id.aboutLayout);

        final ImageView homeImage = findViewById(R.id.homeImage);
        final ImageView serverImage = findViewById(R.id.serverImage);
        final ImageView filesImage = findViewById(R.id.filesImage);
        final ImageView updatesImage = findViewById(R.id.updatesImage);
        final ImageView settingsImage = findViewById(R.id.settingsImage);
        final ImageView aboutImage = findViewById(R.id.aboutImage);

        final TextView homeTxt = findViewById(R.id.homeTxt);
        final TextView serverTxt = findViewById(R.id.serverTxt);
        final TextView filesTxt = findViewById(R.id.filesTxt);
        final TextView updatesTxt = findViewById(R.id.updatesTxt);
        final TextView settingsTxt = findViewById(R.id.settingsTxt);
        final TextView aboutTxt = findViewById(R.id.aboutTxt);

        if (Utils.isTester(this)) {
            new AlertDialog.Builder(this).setTitle("Tester")
                    .setMessage("You are a tester! You have access to the latest features and updates.")
                    .setPositiveButton("Oke", null).setCancelable(false).show();
        }

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                .commit();

        homeLayout.setOnClickListener(v -> {
            if (selectedTab != 1) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(homeLayout, homeImage, homeTxt, "#2E7BFF");
                selectedTab = 1;
            }
        });

        serverLayout.setOnClickListener(v -> {
            if (selectedTab != 2) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, ServersPageFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(serverLayout, serverImage, serverTxt, "#2E7BFF");
                selectedTab = 2;
            }
        });

        filesLayout.setOnClickListener(v -> {
            if (selectedTab != 3) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, FilesPageFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(filesLayout, filesImage, filesTxt, "#E10600");
                selectedTab = 3;
            }
        });

        updatesLayout.setOnClickListener(v -> {
            if (selectedTab != 4) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, UpdatesFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(updatesLayout, updatesImage, updatesTxt, "#2E7BFF");
                selectedTab = 4;
            }
        });

        settingsLayout.setOnClickListener(v -> {
            if (selectedTab != 5) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SettingsPageFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(settingsLayout, settingsImage, settingsTxt, "#2E7BFF");
                selectedTab = 5;
            }
        });

        aboutLayout.setOnClickListener(v -> {
            if (selectedTab != 6) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SupportPageFragment.class, null)
                        .commit();
                resetAllTabs();
                selectTab(aboutLayout, aboutImage, aboutTxt, "#2E7BFF");
                selectedTab = 6;
            }
        });
    }

    private void resetAllTabs() {
        LinearLayout homeLayout = findViewById(R.id.homeLayout);
        LinearLayout serverLayout = findViewById(R.id.serverLayout);
        LinearLayout filesLayout = findViewById(R.id.filesLayout);
        LinearLayout updatesLayout = findViewById(R.id.updatesLayout);
        LinearLayout settingsLayout = findViewById(R.id.settingsLayout);
        LinearLayout aboutLayout = findViewById(R.id.aboutLayout);

        ImageView homeImage = findViewById(R.id.homeImage);
        ImageView serverImage = findViewById(R.id.serverImage);
        ImageView filesImage = findViewById(R.id.filesImage);
        ImageView updatesImage = findViewById(R.id.updatesImage);
        ImageView settingsImage = findViewById(R.id.settingsImage);
        ImageView aboutImage = findViewById(R.id.aboutImage);

        TextView homeTxt = findViewById(R.id.homeTxt);
        TextView serverTxt = findViewById(R.id.serverTxt);
        TextView filesTxt = findViewById(R.id.filesTxt);
        TextView updatesTxt = findViewById(R.id.updatesTxt);
        TextView settingsTxt = findViewById(R.id.settingsTxt);
        TextView aboutTxt = findViewById(R.id.aboutTxt);

        homeLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        serverLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        filesLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        updatesLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        settingsLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));
        aboutLayout.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent));

        homeImage.clearColorFilter();
        serverImage.clearColorFilter();
        filesImage.clearColorFilter();
        updatesImage.clearColorFilter();
        settingsImage.clearColorFilter();
        aboutImage.clearColorFilter();

        homeTxt.setTextColor(0xFF888888);
        serverTxt.setTextColor(0xFF888888);
        filesTxt.setTextColor(0xFF888888);
        updatesTxt.setTextColor(0xFF888888);
        settingsTxt.setTextColor(0xFF888888);
        aboutTxt.setTextColor(0xFF888888);
    }

    private void selectTab(LinearLayout layout, ImageView icon, TextView text, String accentColor) {
        layout.setBackgroundResource(R.drawable.round_back_whiite10_20);
        icon.setColorFilter(Integer.parseInt(accentColor.substring(2), 16) | 0xFF000000);
        text.setTextColor(0xFFFFFFFF);

        ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 0.0f, Animation.RELATIVE_TO_SELF, 0.0f);
        scaleAnimation.setDuration(200);
        scaleAnimation.setFillAfter(true);
        layout.startAnimation(scaleAnimation);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        quitApp();
    }

    private long quit_time = 0;

    public void quitApp() {
        if ((System.currentTimeMillis() - quit_time) > 2000) {
            Toast.makeText(this, "Tekan lagi untuk keluar.", Toast.LENGTH_LONG).show();
            quit_time = System.currentTimeMillis();
        } else {
            finish();
        }
    }
}
