package ro.alynsampmobile.launcher.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.Signature;
import android.util.Log;

import com.joom.paranoid.Obfuscate;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Obfuscate
public class SignatureChecker {
    // SHA-256 hex of the VEYRON MULTIPLAYER release signing certificate.
    // While this is empty or "REPLACE_ME", any signature is accepted so debug
    // builds keep working. Set it to the real fingerprint once the VEYRON
    // keystore is created (keytool -list -v -keystore <keystore>).
    private static final String EXPECTED_SIGNATURE = "REPLACE_ME";

    public static native boolean nativeCheckSignature(String computedSignature);

    public static boolean isSignatureValid(Context ctx, String packageName) {
        if (EXPECTED_SIGNATURE == null || EXPECTED_SIGNATURE.isEmpty() || EXPECTED_SIGNATURE.equals("REPLACE_ME")) {
            return true;
        }
        try {
            PackageInfo packageInfo = getPackageInfo(ctx, packageName);
            String signature = getSignature(packageInfo);
            return signature != null && signature.equalsIgnoreCase(EXPECTED_SIGNATURE);
        } catch (Exception e) {
            Log.e("SignatureChecker", "Signature check failed: " + e.getMessage());
            return false;
        }
    }

    private static PackageInfo getPackageInfo(Context ctx, String packageName) throws NameNotFoundException {
        PackageManager pm = ctx.getPackageManager();
        return pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES);
    }

    private static String getSignature(PackageInfo packageInfo) throws NoSuchAlgorithmException {
        Signature[] signatures = packageInfo.signatures;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (Signature signature : signatures) {
            byte[] signatureBytes = signature.toByteArray();
            byte[] digest = md.digest(signatureBytes);
            return byteArrayToHexString(digest);
        }
        return null;
    }

    private static String byteArrayToHexString(byte[] array) {
        StringBuilder sb = new StringBuilder(array.length * 2);
        for (byte b : array) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
