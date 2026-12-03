package com.bytesnrust.spiriteddrive;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.view.InputDevice;
import android.view.KeyEvent;

import org.libsdl.app.SDLActivity;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ShieldActivity extends SDLActivity {
    private static final int FIND_GAME_DATA_MESSAGE = 0x8001;
    private static final int STORAGE_PERMISSION_REQUEST = 0x5344;

    private static native void nativeGameDataCandidatesResult(boolean succeeded, String paths, String error);

    @Override
    public void onBackPressed() {
        SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_BACK);
        SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_BACK);
    }

    private static boolean isGamepadBack(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_SELECT) {
            return true;
        }
        if (event.getKeyCode() != KeyEvent.KEYCODE_BACK) {
            return false;
        }
        int source = event.getSource();
        if (source == InputDevice.SOURCE_UNKNOWN) {
            InputDevice device = InputDevice.getDevice(event.getDeviceId());
            if (device != null) {
                source = device.getSources();
            }
        }
        return (source & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (source & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (isGamepadBack(event)) {
            if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                SDLActivity.onNativeKeyDown(KeyEvent.KEYCODE_BACK);
            } else if (event.getAction() == KeyEvent.ACTION_UP) {
                SDLActivity.onNativeKeyUp(KeyEvent.KEYCODE_BACK);
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected boolean onUnhandledMessage(int command, Object parameter) {
        if (command == FIND_GAME_DATA_MESSAGE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                    && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                try {
                    requestPermissions(new String[] { Manifest.permission.READ_EXTERNAL_STORAGE }, STORAGE_PERMISSION_REQUEST);
                } catch (SecurityException error) {
                    nativeGameDataCandidatesResult(false, "", "Could not request shared-storage access. Check Android's app permissions and restart.");
                }
            } else {
                scanForGameData();
            }
            return true;
        }
        return super.onUnhandledMessage(command, parameter);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                scanForGameData();
            } else {
                nativeGameDataCandidatesResult(false, "", "Storage access is needed to read /sdcard/nfsse. Allow the permission and restart the game.");
            }
        }
    }

    private void scanForGameData() {
        new Thread(() -> {
            String paths = "";
            String error = "";
            try {
                paths = findGameDataDirectories();
                if (paths.isEmpty()) {
                    error = "No game files were found in /sdcard/nfsse or an nfsse folder on mounted storage. Copy the PC Special Edition files there and restart.";
                }
            } catch (SecurityException errorReading) {
                error = "Could not read shared storage. Allow storage access in Android's app permissions and restart.";
            }
            final String resultPaths = paths;
            final String resultError = error;
            runOnUiThread(() -> nativeGameDataCandidatesResult(!resultPaths.isEmpty(), resultPaths, resultError));
        }, "find-game-data").start();
    }

    private String findGameDataDirectories() {
        Set<String> candidates = new LinkedHashSet<>();
        candidates.add(new File("/sdcard/nfsse").getAbsolutePath());
        candidates.add(new File(Environment.getExternalStorageDirectory(), "nfsse").getAbsolutePath());

        File[] appDirectories = getExternalFilesDirs(null);
        if (appDirectories != null) {
            for (File appDirectory : appDirectories) {
                File volumeRoot = externalVolumeRoot(appDirectory);
                if (volumeRoot != null) {
                    candidates.add(new File(volumeRoot, "nfsse").getAbsolutePath());
                }
            }
        }

        StringBuilder found = new StringBuilder();
        for (String path : candidates) {
            File candidate = new File(path);
            try {
                if (containsGameExecutable(candidate)) {
                    if (found.length() > 0) {
                        found.append('\n');
                    }
                    found.append(candidate.getAbsolutePath());
                }
            } catch (SecurityException ignored) {
                // Continue in case another mounted volume is readable.
            }
        }
        return found.toString();
    }

    private File externalVolumeRoot(File appDirectory) {
        if (appDirectory == null) {
            return null;
        }
        File packageDirectory = appDirectory.getParentFile();
        File dataDirectory = packageDirectory == null ? null : packageDirectory.getParentFile();
        File androidDirectory = dataDirectory == null ? null : dataDirectory.getParentFile();
        if (!"files".equals(appDirectory.getName())
                || !getPackageName().equals(packageDirectory == null ? "" : packageDirectory.getName())
                || !"data".equals(dataDirectory == null ? "" : dataDirectory.getName())
                || !"Android".equals(androidDirectory == null ? "" : androidDirectory.getName())) {
            return null;
        }
        return androidDirectory.getParentFile();
    }

    private static boolean containsGameExecutable(File directory) {
        if (!directory.isDirectory()) {
            return false;
        }
        File[] children = directory.listFiles();
        if (children == null) {
            return false;
        }
        for (File child : children) {
            if (child.isFile() && "NFS_WIN.EXE".equalsIgnoreCase(child.getName())) {
                return true;
            }
        }
        for (File child : children) {
            if (child.isDirectory()) {
                File[] nested = child.listFiles();
                if (nested == null) {
                    continue;
                }
                for (File file : nested) {
                    if (file.isFile() && "NFS_WIN.EXE".equalsIgnoreCase(file.getName())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
