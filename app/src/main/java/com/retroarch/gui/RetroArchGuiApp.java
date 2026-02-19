package com.retroarch.gui;

import androidx.multidex.MultiDexApplication;

/**
 * Application entry point. Extends MultiDexApplication for API 19 compatibility
 * where the DEX file limit (65536 methods) may be exceeded with dependencies.
 */
public class RetroArchGuiApp extends MultiDexApplication {

    @Override
    public void onCreate() {
        super.onCreate();
    }
}
