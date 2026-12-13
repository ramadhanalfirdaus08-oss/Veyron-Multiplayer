package ro.alynsampmobile.launcher;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import java.util.List;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import pub.devrel.easypermissions.EasyPermissions;
import ro.alynsampmobile.launcher.utils.Logcat;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class SplashActivity extends AppCompatActivity implements GLSurfaceView.Renderer, EasyPermissions.PermissionCallbacks {
    private static final int PERMISSION_REQUEST_CODE = 1337;
    private static String[] permissions = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.RECORD_AUDIO
    };

    public IncomingHandler mInHandler;
    public Messenger mMessenger;
    public Messenger mService;
    GLSurfaceView glSurfaceView;

    Logcat logcat;

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(@NonNull ComponentName componentName, @NonNull IBinder service) {
            mService = new Messenger(service);
            checkUpdate();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        getExternalFilesDir(null);
        getObbDir();
        getExternalMediaDirs();

        logcat = new Logcat(this);
        logcat.start();

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        mInHandler = new IncomingHandler();
        mMessenger = new Messenger(mInHandler);

        glSurfaceView = findViewById(R.id.surface);
        glSurfaceView.setRenderer(this);

        Toast.makeText(this, "VEYRON MULTIPLAYER v" + BuildConfig.VERSION_NAME, Toast.LENGTH_SHORT).show();

        // Start animated intro
        startAnimatedIntro();

        if (EasyPermissions.hasPermissions(this, permissions)) {
            startApp();
        } else {
            EasyPermissions.requestPermissions(this, "Allow app permisions", PERMISSION_REQUEST_CODE, permissions);
        }
    }

    private void startAnimatedIntro() {
        // Logo scale animation
        ImageView iconView = findViewById(R.id.icon);
        Animation logoAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_logo_scale);
        iconView.setVisibility(View.VISIBLE);
        iconView.startAnimation(logoAnimation);

        // Text fade animations
        TextView titleText = findViewById(R.id.title_text);
        TextView secondTitleText = findViewById(R.id.second_title_text);
        Animation textAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_text_fade);
        
        titleText.setVisibility(View.VISIBLE);
        titleText.startAnimation(textAnimation);
        
        secondTitleText.setVisibility(View.VISIBLE);
        secondTitleText.startAnimation(textAnimation);

        // Light trail animations
        View lightTrail1 = findViewById(R.id.light_trail_1);
        View lightTrail2 = findViewById(R.id.light_trail_2);
        Animation lightAnimation = AnimationUtils.loadAnimation(this, R.anim.light_trail_animation);
        
        lightTrail1.setVisibility(View.VISIBLE);
        lightTrail1.startAnimation(lightAnimation);
        
        lightTrail2.setVisibility(View.VISIBLE);
        lightTrail2.startAnimation(lightAnimation);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mService != null) {
            unbindService(mConnection);
        }
        dismissDialog();
        //logcat.stop();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    public void onPermissionsGranted(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            startApp();
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, @NonNull List<String> list) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            // Toast.makeText(this, "App permissions not granted! (try to give from app settings)", Toast.LENGTH_LONG).show();
            startApp();
        }
    }

    private AlertDialog filesSelectionDialog;

    private void startApp() {
        if (!Utils.isOnline(this)) {
            // dialog
            new AlertDialog.Builder(this)
                    .setTitle("Tidak ada koneksi internet!")
                    .setMessage("Hubungkan ke internet lalu coba lagi.")
                    .setPositiveButton("Coba Lagi", (dialog, which) -> {
                        dialog.dismiss();
                        startApp();
                    }).setNegativeButton("Mode Offline", (dialog, which) -> {
                        AlertDialog alertDialog = new AlertDialog.Builder(this)
                                .setTitle(R.string.offline_mode)
                                .setMessage("Yakin mau main GTA: SA offline?")
                                .setPositiveButton("Ya", (dialog2, which2) -> {
                                    getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit().putBoolean("offline_mode", true).apply();
                                    // start game
                                    try {
                                        Intent intent = new Intent(this, ro.alynsampmobile.game.SAMP.class);
                                        intent.putExtra("extra_check", "alynsampmobile1337");
                                        startActivity(intent);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                })
                                .setNegativeButton("Tidak", null)
                                .create();
                        alertDialog.show();
                    }).setCancelable(false).show();
            return;
        }

        getSharedPreferences("samp_settings", Context.MODE_PRIVATE).edit().putString("files_type", "standard").apply();
        new Handler().postDelayed(() -> bindService(new Intent(this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE), 1000);
    }

    private void dismissDialog() {
        if (filesSelectionDialog != null && filesSelectionDialog.isShowing()) {
            filesSelectionDialog.dismiss();
            filesSelectionDialog = null;
        }
    }

    private void startMain() {
        if (!isFinishing()) {
            try {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                intent.putExtra("extra_check", "alynsampmobile1337");
                startActivity(intent);
                finish();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
        String renderer = gl10.glGetString(gl10.GL_RENDERER);
        Log.i("SplashActivity", "Renderer: " + renderer);

        String extensions = gl10.glGetString(gl10.GL_EXTENSIONS);
        Log.i("SplashActivity", "Extensions: " + extensions);

        Utils.GPUType type;

        if (extensions.contains("GL_IMG_texture_compression_pvrtc")) {
            type = Utils.GPUType.PVR;
        } else if (extensions.contains("GL_EXT_texture_compression_dxt1") || extensions.contains("GL_EXT_texture_compression_s3tc") || extensions.contains("GL_AMD_compressed_ATC_texture")) {
            type = Utils.GPUType.DXT;
        } else {
            type = Utils.GPUType.ETC;
        }

        /*if (extensions.contains("pvr")) {
            type = Utils.GPUType.PVR;
        } else if (extensions.contains("dxt")) {
            type = Utils.GPUType.DXT;
        } else {
            type = Utils.GPUType.ETC;
        }*/

        Utils.GPU_TYPE = type;
        Log.i("SplashActivity", "GPU_TYPE: " + Utils.GPU_TYPE.name());

        int error = gl10.glGetError();
        if (error != gl10.GL_NO_ERROR) {
            Log.e("SplashActivity", "OpenGL error: " + error);
        }

        runOnUiThread(() -> glSurfaceView.setVisibility(View.GONE));
    }

    @Override
    public void onSurfaceChanged(GL10 gl10, int i, int i1) {

    }

    @Override
    public void onDrawFrame(GL10 gl10) {

    }

    public void checkUpdate() {
        // Log.i("SplashActivity", "checkUpdate");

        Message obtain = Message.obtain(null, 0);
        obtain.replyTo = mMessenger;

        try {
            mService.send(obtain);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    private class IncomingHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 4) {
                UpdateActivity.UpdateStatus updateStatus = UpdateActivity.UpdateStatus.valueOf(message.getData().getString("status", ""));
                if (updateStatus == UpdateActivity.UpdateStatus.Undefined) {
                    Message obtain = Message.obtain(null, 5);
                    obtain.replyTo = mMessenger;
                    Messenger messenger = mService;
                    try {
                        messenger.send(obtain);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                } else if (updateStatus == UpdateActivity.UpdateStatus.CheckUpdate) {
                    Message obtain2 = Message.obtain(null, 4);
                    obtain2.replyTo = mMessenger;
                    Messenger messenger = mService;
                    try {
                        messenger.send(obtain2);
                    } catch (RemoteException e2) {
                        e2.printStackTrace();
                    }
                }
            } else if (i == 5) {
                UpdateActivity.GameStatus gameStatus = UpdateActivity.GameStatus.valueOf(message.getData().getString("status", ""));
                Log.i("SplashActivity", "gameStatus = " + gameStatus);

                if (!Utils.appStatus()) {
                    Utils.showAppStatusWarning(SplashActivity.this);
                }

                if (gameStatus == UpdateActivity.GameStatus.GameFilesUpdateRequired) {
                    try {
                        new AlertDialog.Builder(SplashActivity.this)
                                .setTitle("Game Data:")
                                .setMessage("Data game GTA SA perlu diunduh/diperbarui agar game berjalan normal. Unduh data game sekarang?")
                                .setPositiveButton("Unduh Data", (dialog, which) -> {
                                    Intent intent = new Intent(SplashActivity.this, UpdateActivity.class);
                                    intent.putExtra("mode", UpdateActivity.UpdateMode.GameUpdate.name());
                                    startActivity(intent);
                                    finish();
                                }).setNegativeButton("Lewati (Masuk Menu)", (dialog, which) -> {
                                    startMain();
                                }).setCancelable(false).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                        startMain();
                    }
                } else {
                    startMain();
                }
            }
        }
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
