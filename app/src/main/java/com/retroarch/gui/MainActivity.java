package com.retroarch.gui;

import android.os.Bundle;
import android.util.Log;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.retroarch.gui.theme.EmuElecThemeParser;
import com.retroarch.gui.theme.ThemeConfig;
import com.retroarch.gui.theme.ThemeTokens;
import com.retroarch.gui.ui.CarouselViewFactory;
import com.retroarch.gui.ui.SystemViewFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Main launcher activity. Loads theme and displays system carousel.
 */
public class MainActivity extends AppCompatActivity
        implements SystemViewFragment.OnSystemSelectedListener {

    private static final String TAG = "RAGUI/Main";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ThemeTokens tokens = loadTheme();

        if (savedInstanceState == null) {
            SystemViewFragment fragment = SystemViewFragment.newInstance();
            fragment.setThemeTokens(tokens);
            fragment.setSystems(createMockSystems());
            fragment.setOnSystemSelectedListener(this);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.root, fragment)
                    .commit();
        }
    }

    private ThemeTokens loadTheme() {
        try {
            // Copy bundled theme from assets to cache dir for file-based parsing
            File themeDir = new File(getCacheDir(), "themes/es-theme-supersweet");
            if (!themeDir.exists()) {
                copyAssetDir("themes/es-theme-supersweet", themeDir);
                Log.i(TAG, "Copied theme to: " + themeDir.getAbsolutePath());
            }
            Log.i(TAG, "Theme dir exists=" + themeDir.exists()
                    + " files=" + (themeDir.listFiles() != null ? themeDir.listFiles().length : -1));

            EmuElecThemeParser parser = new EmuElecThemeParser();
            boolean canParse = parser.canParse(themeDir);
            Log.i(TAG, "canParse=" + canParse);
            if (canParse) {
                ThemeConfig config = ThemeConfig.forSystem("nes");
                ThemeTokens tokens = parser.parse(themeDir, config);
                Log.i(TAG, "Theme loaded: bg=" + Integer.toHexString(tokens.backgroundColor)
                        + " carousel=" + tokens.carouselType
                        + " pos=[" + tokens.carouselPos[0] + "," + tokens.carouselPos[1] + "]"
                        + " size=[" + tokens.carouselSize[0] + "," + tokens.carouselSize[1] + "]");
                return tokens;
            } else {
                Log.w(TAG, "Parser cannot parse theme dir");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to load theme, using defaults", e);
        }
        Log.w(TAG, "Using default theme tokens");
        return ThemeTokens.defaults();
    }

    /**
     * Mock platform data for Sprint 2. Real data comes from ImportService in Sprint 3.
     */
    private List<CarouselViewFactory.SystemItem> createMockSystems() {
        List<CarouselViewFactory.SystemItem> systems = new ArrayList<>();
        systems.add(new CarouselViewFactory.SystemItem("nes", "Nintendo", null));
        systems.add(new CarouselViewFactory.SystemItem("snes", "Super Nintendo", null));
        systems.add(new CarouselViewFactory.SystemItem("gba", "Game Boy Advance", null));
        systems.add(new CarouselViewFactory.SystemItem("genesis", "Sega Genesis", null));
        systems.add(new CarouselViewFactory.SystemItem("psx", "PlayStation", null));
        systems.add(new CarouselViewFactory.SystemItem("psp", "PSP", null));
        systems.add(new CarouselViewFactory.SystemItem("n64", "Nintendo 64", null));
        systems.add(new CarouselViewFactory.SystemItem("arcade", "Arcade", null));
        return systems;
    }

    @Override
    public void onSystemSelected(String systemId) {
        Log.i(TAG, "System selected: " + systemId);
        // Game list navigation will be added in Sprint 3
    }

    private void copyAssetDir(String assetPath, File destDir) throws IOException {
        String[] list = getAssets().list(assetPath);
        if (list == null || list.length == 0) {
            // It's a file
            copyAssetFile(assetPath, destDir);
            return;
        }
        destDir.mkdirs();
        for (String child : list) {
            copyAssetDir(assetPath + "/" + child, new File(destDir, child));
        }
    }

    private void copyAssetFile(String assetPath, File destFile) throws IOException {
        destFile.getParentFile().mkdirs();
        try (InputStream in = getAssets().open(assetPath);
             FileOutputStream out = new FileOutputStream(destFile)) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
        }
    }
}
