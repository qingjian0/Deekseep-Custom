package ds.dsh.DeepSeek;

import android.content.pm.ApplicationInfo;
import android.os.Build;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only ChatGPT host reconnaissance entry.
 *
 * This first milestone deliberately does not install application feature hooks. It records only
 * package/build identity and hashes of the installed APK set, providing a stable evidence key
 * before any ChatGPT-specific hook profile can be reviewed and activated.
 */
public final class ChatGPTEntry implements IXposedHookLoadPackage {
    private static final String TARGET_PACKAGE = "com.openai.chatgpt";
    private static final String TAG = "[ROI-CHATGPT]";

    @Override
    public void handleLoadPackage(LoadPackageParam param) {
        if (param == null || !TARGET_PACKAGE.equals(param.packageName)) return;
        ApplicationInfo app = param.appInfo;
        if (app == null) {
            XposedBridge.log(TAG + " appInfo unavailable; discovery-only entry skipped");
            return;
        }

        List<String> artifacts = new ArrayList<String>();
        addArtifact(artifacts, "base", app.sourceDir);
        if (Build.VERSION.SDK_INT >= 21 && app.splitSourceDirs != null) {
            for (int i = 0; i < app.splitSourceDirs.length; i++) {
                addArtifact(artifacts, "split" + i, app.splitSourceDirs[i]);
            }
        }

        XposedBridge.log(TAG + " discovery-only"
                + " package=" + param.packageName
                + " uid=" + app.uid
                + " sdk=" + Build.VERSION.SDK_INT
                + " process=" + String.valueOf(param.processName));
        for (String artifact : artifacts) XposedBridge.log(TAG + " " + artifact);
        XposedBridge.log(TAG + " no feature hooks installed; awaiting reviewed profile");
    }

    private static void addArtifact(List<String> out, String label, String path) {
        if (path == null || path.length() == 0) {
            out.add(label + "=missing");
            return;
        }
        File file = new File(path);
        if (!file.isFile()) {
            out.add(label + "=unavailable");
            return;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            FileInputStream input = new FileInputStream(file);
            try {
                byte[] buffer = new byte[32768];
                int read;
                while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
            } finally {
                input.close();
            }
            out.add(label + ".sha256=" + hex(digest.digest()) + " bytes=" + file.length());
        } catch (Throwable error) {
            out.add(label + "=hash_failed:" + error.getClass().getSimpleName());
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) out.append(String.format(java.util.Locale.US, "%02x", value & 0xff));
        return out.toString();
    }
}
