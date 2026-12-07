package ro.alynsampmobile.launcher.utils;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.joom.paranoid.Obfuscate;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Obfuscate
public class ModpackManager {

    public interface ProgressListener {
        void onProgress(long current, long total, String fileName);
        void onDone(boolean success, String message);
    }

    public static class Modpack {
        public final String id;
        public final String name;
        public final String description;
        public final String version;
        public final long size;
        public final String url;

        public Modpack(String id, String name, String description, String version, long size, String url) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.version = version;
            this.size = size;
            this.url = url;
        }
    }

    private static final String PREFS = "installed_modpacks";

    public static List<Modpack> loadModpacks(Context ctx) {
        ArrayList<Modpack> list = new ArrayList<>();
        try {
            String json = Utils.loadAssetText(ctx, "launcher/modpacks.json");
            JSONObject root = new JSONObject(json);
            JSONArray arr = root.optJSONArray("modpacks");
            if (arr == null) return list;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Modpack(
                        o.optString("id", "mod" + i),
                        o.optString("name", "Modpack"),
                        o.optString("description", ""),
                        o.optString("version", "1.0"),
                        o.optLong("size", 0),
                        o.optString("url", "")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String installedVersion(Context ctx, String id) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(id, null);
    }

    private static void setInstalledVersion(Context ctx, String id, String version) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(id, version).apply();
    }

    public static void install(Context ctx, Modpack modpack, ProgressListener listener) {
        new Thread(() -> {
            File zipFile = null;
            try {
                File baseDir = ctx.getExternalFilesDir(null);
                if (baseDir == null) {
                    listener.onDone(false, "Storage tidak tersedia");
                    return;
                }

                File cacheDir = new File(ctx.getCacheDir(), "modpacks");
                //noinspection ResultOfMethodCallIgnored
                cacheDir.mkdirs();
                zipFile = new File(cacheDir, modpack.id + "_" + modpack.version + ".zip");

                // 1. Download zip (skip if already cached with matching size)
                if (!zipFile.exists() || (modpack.size > 0 && zipFile.length() != modpack.size)) {
                    Request request = new Request.Builder().url(modpack.url).build();
                    try (Response response = new OkHttpClient.Builder()
                            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                            .build().newCall(request).execute()) {
                        if (!response.isSuccessful() || response.body() == null) {
                            listener.onDone(false, "Download gagal: HTTP " + response.code());
                            return;
                        }
                        try (InputStream is = response.body().byteStream();
                             FileOutputStream fos = new FileOutputStream(zipFile)) {
                            byte[] buffer = new byte[65536];
                            int read;
                            long current = 0;
                            long total = response.body().contentLength();
                            while ((read = is.read(buffer)) != -1) {
                                fos.write(buffer, 0, read);
                                current += read;
                                listener.onProgress(current, total, modpack.name);
                            }
                        }
                    }
                } else {
                    listener.onProgress(modpack.size, modpack.size, modpack.name);
                }

                // 2. Extract ke folder game files
                listener.onProgress(-1, -1, "Extracting...");
                try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
                    ZipEntry entry;
                    byte[] buffer = new byte[65536];
                    String basePath = baseDir.getCanonicalPath();
                    while ((entry = zis.getNextEntry()) != null) {
                        String name = entry.getName().replace('\\', '/');
                        if (name.contains("..") || name.startsWith("/")) {
                            continue; // path traversal protection
                        }
                        File outFile = new File(baseDir, name);
                        String canonical = outFile.getCanonicalPath();
                        if (!canonical.startsWith(basePath)) {
                            continue;
                        }
                        if (entry.isDirectory()) {
                            //noinspection ResultOfMethodCallIgnored
                            outFile.mkdirs();
                        } else {
                            File parent = outFile.getParentFile();
                            if (parent != null) {
                                //noinspection ResultOfMethodCallIgnored
                                parent.mkdirs();
                            }
                            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                                int read;
                                while ((read = zis.read(buffer)) != -1) {
                                    fos.write(buffer, 0, read);
                                }
                            }
                        }
                        zis.closeEntry();
                    }
                }

                // 3. Cleanup zip + mark installed
                //noinspection ResultOfMethodCallIgnored
                zipFile.delete();
                setInstalledVersion(ctx, modpack.id, modpack.version);
                listener.onDone(true, modpack.name + " v" + modpack.version + " terinstall");
            } catch (Exception e) {
                e.printStackTrace();
                listener.onDone(false, "Error: " + e.getMessage());
            }
        }).start();
    }
}
