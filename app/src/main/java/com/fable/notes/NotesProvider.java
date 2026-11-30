package com.fable.notes;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import java.util.List;

/**
 * Lets Fable Launcher read and edit notes. Only apps signed with the same key
 * (holding com.fable.notes.permission.NOTES) can call it.
 */
public final class NotesProvider extends ContentProvider {
    static final String PERM = "com.fable.notes.permission.NOTES";

    @Override public boolean onCreate() { return true; }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        Context c = getContext();
        if (c == null || c.checkCallingPermission(PERM) != PackageManager.PERMISSION_GRANTED)
            throw new SecurityException("Not allowed");
        Bundle out = new Bundle();
        switch (method) {
            case "list":
                out.putString("json", NoteStore.toJson(NoteStore.all(c)));
                break;
            case "put": {
                List<NoteStore.Note> l = NoteStore.parseList("[" + arg + "]");
                if (!l.isEmpty()) NoteStore.put(c, l.get(0));
                NoteStore.refreshWidgets(c);
                break;
            }
            case "delete":
                NoteStore.delete(c, Long.parseLong(arg));
                NoteStore.refreshWidgets(c);
                break;
            case "done":
                if (extras != null) NoteStore.setDone(c, extras.getLong("id"), extras.getInt("idx"), extras.getBoolean("d"));
                NoteStore.refreshWidgets(c);
                break;
            case "sync":
                // pull the computer's changes now (runs on a binder thread; the launcher calls it off its main thread)
                if (Sync.on(c)) Sync.run(c);
                break;
            default:
                throw new IllegalArgumentException("Unknown method");
        }
        return out;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
