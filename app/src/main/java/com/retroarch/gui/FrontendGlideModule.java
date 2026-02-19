package com.retroarch.gui;

import android.content.Context;

import com.bumptech.glide.Glide;
import com.bumptech.glide.GlideBuilder;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.load.DecodeFormat;
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory;
import com.bumptech.glide.load.engine.cache.LruResourceCache;
import com.bumptech.glide.module.AppGlideModule;
import com.bumptech.glide.request.RequestOptions;

/**
 * Glide configuration optimized for low-memory ARM7 devices.
 * <ul>
 *   <li>RGB_565 to halve bitmap memory vs ARGB_8888</li>
 *   <li>24MB memory cache</li>
 *   <li>100MB disk cache</li>
 * </ul>
 */
@GlideModule
public final class FrontendGlideModule extends AppGlideModule {

    private static final int MEMORY_CACHE_SIZE = 24 * 1024 * 1024;  // 24MB
    private static final int DISK_CACHE_SIZE = 100 * 1024 * 1024;   // 100MB

    @Override
    public void applyOptions(Context context, GlideBuilder builder) {
        builder.setMemoryCache(new LruResourceCache(MEMORY_CACHE_SIZE));
        builder.setDiskCache(new InternalCacheDiskCacheFactory(context, DISK_CACHE_SIZE));
        builder.setDefaultRequestOptions(
                new RequestOptions().format(DecodeFormat.PREFER_RGB_565));
    }

    @Override
    public boolean isManifestParsingEnabled() {
        return false;
    }
}
