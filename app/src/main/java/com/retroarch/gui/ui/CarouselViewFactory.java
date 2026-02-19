package com.retroarch.gui.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.retroarch.gui.theme.ResolutionHelper;
import com.retroarch.gui.theme.ThemeTokens;

import java.io.File;
import java.util.List;

/**
 * Creates a horizontal carousel View hierarchy from ThemeTokens and display metrics.
 * Each system item is a vertical stack: logo image + system name text.
 * <p>
 * The carousel is a horizontal LinearLayout inside a FrameLayout positioned
 * according to theme-defined normalized coordinates.
 */
public final class CarouselViewFactory {

    /**
     * Represents a single system entry in the carousel.
     */
    public static class SystemItem {
        public final String systemId;
        public final String displayName;
        public final String logoPath;

        public SystemItem(String systemId, String displayName, String logoPath) {
            this.systemId = systemId;
            this.displayName = displayName;
            this.logoPath = logoPath;
        }
    }

    /**
     * Callback for image loading. Allows the caller to use Glide or any other
     * image loader without this class depending on it directly.
     */
    public interface ImageLoader {
        void load(String path, ImageView target);
    }

    private final ThemeTokens tokens;
    private final ResolutionHelper resolution;

    public CarouselViewFactory(ThemeTokens tokens, ResolutionHelper resolution) {
        this.tokens = tokens;
        this.resolution = resolution;
    }

    /**
     * Build the complete carousel container view with system items.
     *
     * @param context     Android context
     * @param systems     list of system items to display
     * @param imageLoader callback to load logo images
     * @return a FrameLayout containing the carousel
     */
    public FrameLayout createCarousel(Context context, List<SystemItem> systems,
                                       ImageLoader imageLoader) {
        FrameLayout container = new FrameLayout(context);
        container.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        int carouselColor = tokens.carouselColor;
        if (carouselColor != 0) {
            container.setBackgroundColor(carouselColor);
        }

        // Position the carousel according to theme tokens
        int posX = resolution.toPixelX(tokens.carouselPos[0]);
        int posY = resolution.toPixelY(tokens.carouselPos[1]);
        int width = resolution.toPixelWidth(tokens.carouselSize[0]);
        int height = resolution.toPixelHeight(tokens.carouselSize[1]);

        FrameLayout.LayoutParams containerParams = new FrameLayout.LayoutParams(width, height);
        containerParams.leftMargin = posX;
        containerParams.topMargin = posY;
        container.setLayoutParams(containerParams);

        // Horizontal LinearLayout for carousel items
        LinearLayout carouselStrip = new LinearLayout(context);
        carouselStrip.setOrientation(LinearLayout.HORIZONTAL);
        carouselStrip.setGravity(Gravity.CENTER);
        carouselStrip.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        // Determine item size based on maxLogoCount
        int maxVisible = Math.max(1, tokens.carouselMaxLogoCount);
        int itemWidth = width / maxVisible;

        for (SystemItem system : systems) {
            View itemView = createSystemItemView(context, system, itemWidth, height,
                    imageLoader);
            carouselStrip.addView(itemView);
        }

        container.addView(carouselStrip);
        return container;
    }

    private View createSystemItemView(Context context, SystemItem system,
                                       int itemWidth, int containerHeight,
                                       ImageLoader imageLoader) {
        LinearLayout itemLayout = new LinearLayout(context);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                itemWidth, ViewGroup.LayoutParams.MATCH_PARENT);
        itemLayout.setLayoutParams(itemParams);

        // Logo image
        ImageView logo = new ImageView(context);
        int logoSize = (int) (Math.min(itemWidth, containerHeight) * 0.6
                * tokens.carouselLogoScale);
        logoSize = Math.max(1, logoSize);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(logoSize, logoSize);
        logoParams.gravity = Gravity.CENTER_HORIZONTAL;
        logo.setLayoutParams(logoParams);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        if (system.logoPath != null && !system.logoPath.isEmpty()
                && new File(system.logoPath).isFile()) {
            imageLoader.load(system.logoPath, logo);
        }

        itemLayout.addView(logo);

        // System name text
        TextView nameText = new TextView(context);
        nameText.setText(system.displayName);
        nameText.setTextColor(Color.WHITE);
        nameText.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                resolution.toPixelFontSize(0.03));
        nameText.setGravity(Gravity.CENTER);

        // Load theme font if available
        if (tokens.primaryFontPath != null && !tokens.primaryFontPath.isEmpty()) {
            try {
                File fontFile = new File(tokens.primaryFontPath);
                if (fontFile.isFile()) {
                    Typeface tf = Typeface.createFromFile(fontFile);
                    nameText.setTypeface(tf);
                }
            } catch (Exception ignored) {
                // fall back to default font
            }
        }

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = 8;
        nameText.setLayoutParams(textParams);

        itemLayout.addView(nameText);

        // Tag for identification in navigation
        itemLayout.setTag(system.systemId);
        itemLayout.setFocusable(true);
        itemLayout.setClickable(true);

        return itemLayout;
    }
}
