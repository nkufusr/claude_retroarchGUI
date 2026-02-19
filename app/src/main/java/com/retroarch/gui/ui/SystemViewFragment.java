package com.retroarch.gui.ui;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.retroarch.gui.theme.ResolutionHelper;
import com.retroarch.gui.theme.ThemeTokens;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Fragment that displays the system selection carousel.
 * Renders systems from ThemeTokens using CarouselViewFactory.
 */
public class SystemViewFragment extends Fragment {

    private ThemeTokens themeTokens;
    private List<CarouselViewFactory.SystemItem> systems;
    private OnSystemSelectedListener listener;

    public interface OnSystemSelectedListener {
        void onSystemSelected(String systemId);
    }

    public static SystemViewFragment newInstance() {
        return new SystemViewFragment();
    }

    public void setThemeTokens(ThemeTokens tokens) {
        this.themeTokens = tokens;
    }

    public void setSystems(List<CarouselViewFactory.SystemItem> systems) {
        this.systems = systems;
    }

    public void setOnSystemSelectedListener(OnSystemSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        if (themeTokens == null) {
            themeTokens = ThemeTokens.defaults();
        }
        if (systems == null) {
            systems = new ArrayList<>();
        }

        DisplayMetrics dm = getResources().getDisplayMetrics();
        ResolutionHelper resolution = new ResolutionHelper(dm.widthPixels, dm.heightPixels);

        // Root container with background
        FrameLayout root = new FrameLayout(requireContext());
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Background color from theme
        root.setBackgroundColor(themeTokens.backgroundColor);

        // Background image from theme
        if (themeTokens.backgroundPath != null && !themeTokens.backgroundPath.isEmpty()) {
            ImageView bgImage = new ImageView(requireContext());
            bgImage.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            bgImage.setScaleType(ImageView.ScaleType.CENTER_CROP);

            File bgFile = new File(themeTokens.backgroundPath);
            if (bgFile.isFile()) {
                Glide.with(this).load(bgFile).into(bgImage);
            }
            root.addView(bgImage);
        }

        // Build carousel
        CarouselViewFactory factory = new CarouselViewFactory(themeTokens, resolution);
        CarouselViewFactory.ImageLoader imageLoader = (path, target) -> {
            File f = new File(path);
            if (f.isFile()) {
                Glide.with(SystemViewFragment.this).load(f).into(target);
            } else {
                target.setImageDrawable(new ColorDrawable(Color.DKGRAY));
            }
        };

        FrameLayout carousel = factory.createCarousel(requireContext(), systems, imageLoader);
        root.addView(carousel);

        // Set click listeners on system items
        setupClickListeners(carousel);

        return root;
    }

    private void setupClickListeners(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getTag() instanceof String) {
                String systemId = (String) child.getTag();
                child.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onSystemSelected(systemId);
                    }
                });
            }
            if (child instanceof ViewGroup) {
                setupClickListeners((ViewGroup) child);
            }
        }
    }
}
