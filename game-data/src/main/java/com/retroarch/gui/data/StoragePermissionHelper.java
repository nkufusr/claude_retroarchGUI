package com.retroarch.gui.data;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

/**
 * Handles storage permission requests across Android API levels.
 * <ul>
 *   <li>API 19-22: No runtime permission needed (manifest only)</li>
 *   <li>API 23-28: Request READ_EXTERNAL_STORAGE at runtime</li>
 *   <li>API 29: requestLegacyExternalStorage in manifest handles it</li>
 *   <li>API 30+: Request MANAGE_EXTERNAL_STORAGE with Settings intent fallback</li>
 * </ul>
 */
public final class StoragePermissionHelper {

    private StoragePermissionHelper() {
        // static utility
    }

    /**
     * Check whether the app currently has storage read access.
     */
    public static boolean hasStoragePermission(Context context) {
        if (Build.VERSION.SDK_INT >= 30) {
            return Environment.isExternalStorageManager();
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
        // API 19-22: permission granted at install time
        return true;
    }

    /**
     * Request storage permission using the appropriate mechanism for the
     * current API level.
     *
     * @param activity    the calling activity
     * @param requestCode code to identify the permission result
     */
    public static void requestStoragePermission(Activity activity, int requestCode) {
        if (Build.VERSION.SDK_INT >= 30) {
            // MANAGE_EXTERNAL_STORAGE requires directing user to Settings
            try {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + activity.getPackageName()));
                activity.startActivityForResult(intent, requestCode);
            } catch (Exception e) {
                // Fallback: open general file access settings
                Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                activity.startActivityForResult(intent, requestCode);
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            activity.requestPermissions(
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    requestCode);
        }
        // API 19-22: no action needed
    }

    /**
     * Helper to interpret the result from {@link Activity#onRequestPermissionsResult}.
     * Only relevant for API 23-29.
     *
     * @return true if permission was granted
     */
    public static boolean onRequestPermissionsResult(int[] grantResults) {
        return grantResults != null
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Returns the minimum API level that requires runtime permission requests.
     * Exposed for testing without mocking Build.VERSION.SDK_INT.
     */
    static int getRuntimePermissionMinApi() {
        return 23;
    }

    /**
     * Returns the API level that requires MANAGE_EXTERNAL_STORAGE.
     * Exposed for testing without mocking Build.VERSION.SDK_INT.
     */
    static int getManageStorageMinApi() {
        return 30;
    }
}
