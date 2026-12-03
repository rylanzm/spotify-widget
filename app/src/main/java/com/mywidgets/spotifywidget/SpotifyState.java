package com.mywidgets.spotifywidget;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.media.MediaMetadata;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Remembers the last track Spotify reported (title, artist, art, playing), so the
 * widget still shows your last song after Spotify closes or the phone restarts.
 */
final class SpotifyState {

    private static final String PREFS = "spotify_state";
    private static final int ART_SIZE = 320;

    private SpotifyState() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static File artFile(Context ctx) {
        return new File(ctx.getFilesDir(), "album_art.png");
    }

    static String title(Context ctx) { return prefs(ctx).getString("title", null); }
    static String artist(Context ctx) { return prefs(ctx).getString("artist", null); }
    static boolean playing(Context ctx) { return prefs(ctx).getBoolean("playing", false); }

    static Bitmap art(Context ctx) {
        File f = artFile(ctx);
        return f.exists() ? BitmapFactory.decodeFile(f.getAbsolutePath()) : null;
    }

    static void savePlaying(Context ctx, boolean playing) {
        prefs(ctx).edit().putBoolean("playing", playing).apply();
    }

    static void saveMetadata(Context ctx, MediaMetadata md) {
        if (md == null) return;
        String title = md.getString(MediaMetadata.METADATA_KEY_TITLE);
        String artist = md.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (title == null && artist == null) return;

        String key = title + "\u0000" + artist;
        SharedPreferences p = prefs(ctx);
        boolean newTrack = !key.equals(p.getString("track_key", null));

        Bitmap art = md.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (art == null) art = md.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);

        if (art != null) {
            writeArt(ctx, art);
        } else if (newTrack) {
            // New song with no art yet: don't keep showing the old cover.
            //noinspection ResultOfMethodCallIgnored
            artFile(ctx).delete();
        }

        p.edit()
                .putString("track_key", key)
                .putString("title", title)
                .putString("artist", artist)
                .apply();
    }

    private static void writeArt(Context ctx, Bitmap src) {
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(src, ART_SIZE, ART_SIZE, true);
            Bitmap out = Bitmap.createBitmap(ART_SIZE, ART_SIZE, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            float r = ART_SIZE * 0.08f;
            c.drawRoundRect(new RectF(0, 0, ART_SIZE, ART_SIZE), r, r, paint);
            try (FileOutputStream fos = new FileOutputStream(artFile(ctx))) {
                out.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
        } catch (Exception ignored) {
            // Art is cosmetic; never crash over it.
        }
    }
}
