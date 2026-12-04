package com.bytesnrust.spiriteddrive;

import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.database.Cursor;
import android.app.ProgressDialog;
import android.app.AlertDialog;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.widget.Toast;

import org.libsdl.app.SDLActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ShieldActivity extends SDLActivity {
    private static final int PICK_GAME_FOLDER_MESSAGE = 0x8001;
    private static final int PICK_GAME_FOLDER_REQUEST = 0x5344;
    private static final String[] DOCUMENT_COLUMNS = {
        DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME,
        DocumentsContract.Document.COLUMN_MIME_TYPE
    };

    private static native void nativeGameFolderResult(boolean succeeded, String error);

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
        if (command == PICK_GAME_FOLDER_MESSAGE) {
            try {
                new AlertDialog.Builder(this)
                        .setTitle("Game data required")
                        .setMessage("To start the game, choose the folder containing your own Need for Speed Special Edition game data. The files will be copied into private app storage.")
                        .setPositiveButton("Choose folder", (dialog, which) -> openGameFolderPicker())
                        .setNegativeButton("Cancel", (dialog, which) -> nativeGameFolderResult(false, ""))
                        .setOnCancelListener(dialog -> nativeGameFolderResult(false, ""))
                        .show();
            } catch (Exception error) {
                Toast.makeText(this, "No Android folder picker is available", Toast.LENGTH_LONG).show();
                nativeGameFolderResult(false, "No Android folder picker is available");
            }
            return true;
        }
        return super.onUnhandledMessage(command, parameter);
    }

    private void openGameFolderPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, PICK_GAME_FOLDER_REQUEST);
        } catch (Exception error) {
            Toast.makeText(this, "No Android folder picker is available", Toast.LENGTH_LONG).show();
            nativeGameFolderResult(false, "No Android folder picker is available");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != PICK_GAME_FOLDER_REQUEST) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            nativeGameFolderResult(false, "");
            return;
        }
        final Uri selected = data.getData();
        final ProgressDialog progress = ProgressDialog.show(this, "Importing game data", "Copying files to private storage...", true, false);
        new Thread(() -> {
            String failure = "";
            try {
                File destination = new File(getFilesDir(), "gamedata-import");
                deleteTree(destination);
                if (!destination.mkdirs() && !destination.isDirectory()) {
                    throw new IOException("Could not create the private import folder");
                }
                String documentId = DocumentsContract.getTreeDocumentId(selected);
                copyDirectory(selected, documentId, destination);
            } catch (Exception error) {
                failure = error.getMessage() == null ? error.toString() : error.getMessage();
            }
            final String result = failure;
            runOnUiThread(() -> {
                progress.dismiss();
                if (result.isEmpty()) {
                    nativeGameFolderResult(true, "");
                } else {
                    Toast.makeText(this, "Could not import game data: " + result, Toast.LENGTH_LONG).show();
                    nativeGameFolderResult(false, result);
                }
            });
        }, "game-data-import").start();
    }

    private void copyDirectory(Uri tree, String documentId, File destination) throws IOException {
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, documentId);
        try (Cursor cursor = getContentResolver().query(children, DOCUMENT_COLUMNS, null, null, null)) {
            if (cursor == null) {
                throw new IOException("The selected folder could not be read");
            }
            while (cursor.moveToNext()) {
                String childId = cursor.getString(0);
                String name = cursor.getString(1);
                String mime = cursor.getString(2);
                File child = childFile(destination, name);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                    if (!child.mkdirs() && !child.isDirectory()) {
                        throw new IOException("Could not create " + name);
                    }
                    copyDirectory(tree, childId, child);
                } else {
                    copyFile(DocumentsContract.buildDocumentUriUsingTree(tree, childId), child);
                }
            }
        }
    }

    private File childFile(File parent, String name) throws IOException {
        if (name == null || name.isEmpty() || ".".equals(name) || "..".equals(name)
                || name.indexOf('/') >= 0 || name.indexOf('\\') >= 0) {
            throw new IOException("The selected folder contains an invalid file name");
        }
        File parentPath = parent.getCanonicalFile();
        File child = new File(parentPath, name);
        if (!parentPath.equals(child.getCanonicalFile().getParentFile())) {
            throw new IOException("The selected folder contains a file outside its directory");
        }
        return child;
    }

    private void copyFile(Uri source, File destination) throws IOException {
        try (InputStream input = getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) {
                throw new IOException("A selected game file could not be opened");
            }
            byte[] buffer = new byte[65536];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        }
    }

    private void deleteTree(File target) throws IOException {
        if (target.isDirectory()) {
            File[] children = target.listFiles();
            if (children == null) {
                throw new IOException("Could not clear the previous import");
            }
            for (File child : children) {
                deleteTree(child);
            }
        }
        if (target.exists() && !target.delete()) {
            throw new IOException("Could not clear the previous import");
        }
    }
}
