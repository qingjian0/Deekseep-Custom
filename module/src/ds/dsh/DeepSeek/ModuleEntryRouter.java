package ds.dsh.DeepSeek;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/** Routes Xposed package callbacks to strictly isolated host entry points. */
public final class ModuleEntryRouter implements IXposedHookLoadPackage {
    private static final String DEEPSEEK = "com.deepseek.chat";
    private static final String CHATGPT = "com.openai.chatgpt";

    @Override
    public void handleLoadPackage(LoadPackageParam param) throws Throwable {
        if (param == null || param.packageName == null) return;
        if (DEEPSEEK.equals(param.packageName)) {
            new Main().handleLoadPackage(param);
        } else if (CHATGPT.equals(param.packageName)) {
            new ChatGPTEntry().handleLoadPackage(param);
        }
    }
}
