package com.zqstudio.easyxposed.easy;

import com.zqstudio.easyxposed.EasyHooker;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class XposedLoder implements IXposedHookLoadPackage {

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        new EasyHooker().handleLoadPackage(lpparam);
    }
}
