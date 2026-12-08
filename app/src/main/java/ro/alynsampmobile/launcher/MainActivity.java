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

import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.ui.fragment.FilesPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.InformationPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.ServersPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SettingsPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SupportPageFragment;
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

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        final LinearLayout homeLayout = findViewById(R.id.homeLayout);
        final LinearLayout playLayout = findViewById(R.id.playLayout);
        final LinearLayout filesLayout = findViewById(R.id.filesLayout);
        final LinearLayout settingsLayout = findViewById(R.id.settingsLayout);
        final LinearLayout supportLayout = findViewById(R.id.supportLayout);

        final ImageView homeImage = findViewById(R.id.homeImage);
        final ImageView playImage = findViewById(R.id.playImage);
        final ImageView filesImage = findViewById(R.id.filesImage);
        final ImageView settingsImage = findViewById(R.id.settingsImage);
        final ImageView supportImage = findViewById(R.id.supportImage);

        final TextView homeTxt = findViewById(R.id.homeTxt);
        final TextView playTxt = findViewById(R.id.playTxt);
        final TextView filesTxt = findViewById(R.id.filesTxt);
        final TextView settingsTxt = findViewById(R.id.settingsTxt);
        final TextView supportTxt = findViewById(R.id.supportTxt);

        if (Utils.isTester(this)) {
            new AlertDialog.Builder(this).setTitle("Tester")
                    .setMessage("You are a tester! You have access to the latest features and updates.")
                    .setPositiveButton("Oke", null).setCancelable(false).show();
        }

        // set home fragment by default
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                .commit();

        // VEYRON: rate dialog disabled (sideloaded app, no Play Store listing)

        homeLayout.setOnClickListener(v -> {
            // check if home is already selected or not.
            if (selectedTab != 1) {
                // set home fragment
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                        .commit();

                // unselect other tabs expect home tab
                playTxt.setVisibility(View.GONE);
                filesTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                playImage.setImageResource(R.drawable.play_icon);
                filesImage.setImageResource(R.drawable.files_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                filesLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                // select home tab
                homeTxt.setVisibility(View.VISIBLE);
                homeImage.setImageResource(R.drawable.home_selected_icon);
                homeLayout.setBackgroundResource(R.drawable.round_back_navbg);

                // create animation
                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 0.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                homeLayout.startAnimation(scaleAnimation);

                // set 1st tab as selected tab
                selectedTab = 1;
            }
        });

        playLayout.setOnClickListener(v -> {
            // check if play tab is already selected or not.
            if (selectedTab != 2) {
                // set play fragment
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, ServersPageFragment.class, null)
                        .commit();

                // unselect other tabs expect play tab
                homeTxt.setVisibility(View.GONE);
                filesTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                filesImage.setImageResource(R.drawable.files_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                filesLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                // select home tab
                playTxt.setVisibility(View.VISIBLE);
                playImage.setImageResource(R.drawable.play_selected_icon);
                playLayout.setBackgroundResource(R.drawable.round_back_navbg);

                // create animation
                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                playLayout.startAnimation(scaleAnimation);

                // set 2nd tab as selected tab
                selectedTab = 2;

            }
        });

        filesLayout.setOnClickListener(v -> {
            // check if files tab is already selected or not.
            if (selectedTab != 3) {
                // set files fragment
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, FilesPageFragment.class, null)
                        .commit();

                // unselect other tabs expect files tab
                homeTxt.setVisibility(View.GONE);
                playTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                playImage.setImageResource(R.drawable.play_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                // select files tab
                filesTxt.setVisibility(View.VISIBLE);
                filesImage.setImageResource(R.drawable.files_selected_icon);
                filesLayout.setBackgroundResource(R.drawable.round_back_navbg);

                // create animation
                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 0.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                filesLayout.startAnimation(scaleAnimation);

                // set 3rd tab as selected tab
                selectedTab = 3;
            }
        });

        settingsLayout.setOnClickListener(v -> {
            // check if settings tab is already selected or not.
            if (selectedTab != 4) {
                // set settings fragment
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SettingsPageFragment.class, null)
                        .commit();

                // unselect other tabs expect settings tab
                homeTxt.setVisibility(View.GONE);
                playTxt.setVisibility(View.GONE);
                filesTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                playImage.setImageResource(R.drawable.play_icon);
                filesImage.setImageResource(R.drawable.files_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                filesLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                // select home tab
                settingsTxt.setVisibility(View.VISIBLE);
                settingsImage.setImageResource(R.drawable.settings_selected_icon);
                settingsLayout.setBackgroundResource(R.drawable.round_back_navbg);

                // create animation
                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                settingsLayout.startAnimation(scaleAnimation);

                // set 4th tab as selected tab
                selectedTab = 4;

                /*try {
                    if (interstitialAd.isReady()) {
                        interstitialAd.showAd();
                    } else {
                        Log.e("interstitialAd", "interstitialAd not ready!");
                    }
                } catch (Exception e) {
                    Log.e("MainActivity", "Error showing interstitialAd: " + e.getMessage());
                }*/
            }
        });

        supportLayout.setOnClickListener(v -> {
            // check if support tab is already selected or not.
            if (selectedTab != 5) {
                // set support fragment
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SupportPageFragment.class, null)
                        .commit();

                // unselect other tabs expect support tab
                homeTxt.setVisibility(View.GONE);
                playTxt.setVisibility(View.GONE);
                filesTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                playImage.setImageResource(R.drawable.play_icon);
                filesImage.setImageResource(R.drawable.files_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                filesLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                // select home tab
                supportTxt.setVisibility(View.VISIBLE);
                supportImage.setImageResource(R.drawable.support_selected_icon);
                supportLayout.setBackgroundResource(R.drawable.round_back_navbg);

                // create animation
                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                supportLayout.startAnimation(scaleAnimation);

                // set 5th tab as selected tab
                selectedTab = 5;
            }
        });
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
