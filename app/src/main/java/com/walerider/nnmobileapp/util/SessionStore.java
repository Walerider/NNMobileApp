package com.walerider.nnmobileapp.util;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * Small helper for persisting the currently logged-in user's full name in a
 * private app file. Previously this logic was copy-pasted into three classes.
 */
public final class SessionStore {

    private static final String TAG = "SessionStore";
    public static final String FILE_NAME = "login.txt";

    private SessionStore() {
    }

    /** @return the saved value, or {@code null} when nobody is logged in. */
    public static String read(Context context) {
        try (InputStreamReader reader =
                     new InputStreamReader(context.openFileInput(FILE_NAME), "UTF-8");
             BufferedReader in = new BufferedReader(reader)) {
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            return result.toString();
        } catch (FileNotFoundException e) {
            return null;
        } catch (IOException e) {
            Log.e(TAG, "Can not read file: " + e);
            return null;
        }
    }

    public static void write(Context context, String data) {
        try (OutputStreamWriter writer =
                     new OutputStreamWriter(context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE))) {
            writer.write(data);
        } catch (IOException e) {
            Log.e(TAG, "File write failed: " + e);
        }
    }

    public static void clear(Context context) {
        context.deleteFile(FILE_NAME);
    }
}
