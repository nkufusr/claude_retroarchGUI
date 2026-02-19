package com.retroarch.gui.data;

import android.content.pm.PackageManager;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for StoragePermissionHelper logic that does not require Android context.
 * API-level branching behavior is tested via the exposed constants.
 */
public class StoragePermissionHelperTest {

    @Test
    public void runtimePermissionMinApiIs23() {
        assertEquals(23, StoragePermissionHelper.getRuntimePermissionMinApi());
    }

    @Test
    public void manageStorageMinApiIs30() {
        assertEquals(30, StoragePermissionHelper.getManageStorageMinApi());
    }

    @Test
    public void onRequestPermissionsResultGranted() {
        int[] granted = {PackageManager.PERMISSION_GRANTED};
        assertTrue(StoragePermissionHelper.onRequestPermissionsResult(granted));
    }

    @Test
    public void onRequestPermissionsResultDenied() {
        int[] denied = {PackageManager.PERMISSION_DENIED};
        assertFalse(StoragePermissionHelper.onRequestPermissionsResult(denied));
    }

    @Test
    public void onRequestPermissionsResultNull() {
        assertFalse(StoragePermissionHelper.onRequestPermissionsResult(null));
    }

    @Test
    public void onRequestPermissionsResultEmpty() {
        assertFalse(StoragePermissionHelper.onRequestPermissionsResult(new int[0]));
    }
}
