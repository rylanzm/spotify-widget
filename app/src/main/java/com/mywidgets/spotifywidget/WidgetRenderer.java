package com.mywidgets.spotifywidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.widget.RemoteViews;

/** Draws the widget from the saved state. */
final class WidgetRenderer {

    private WidgetRenderer() {}

    static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        ComponentName cn = new ComponentName(ctx, SpotifyWidgetProvider.class);
        if (mgr.getAppWidgetIds(cn).length == 0) return;
        mgr.updateAppWidget(cn, build(ctx));
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget);
        boolean access = Controls.hasNotificationAccess(ctx);

        if (!access) {
            v.setTextViewText(R.id.title, ctx.getString(R.string.setup_title));
            v.setTextViewText(R.id.artist, ctx.getString(R.string.setup_subtitle));
        } else {
            String title = SpotifyState.title(ctx);
            String artist = SpotifyState.artist(ctx);
            v.setTextViewText(R.id.title, title != null ? title : ctx.getString(R.string.nothing_playing));
            v.setTextViewText(R.id.artist, artist != null ? artist : ctx.getString(R.string.tap_play));
        }

        Bitmap art = access ? SpotifyState.art(ctx) : null;
        if (art != null) v.setImageViewBitmap(R.id.art, art);
        else v.setImageViewResource(R.id.art, R.drawable.art_placeholder);

        boolean playing = access && SpotifyState.playing(ctx);
        v.setImageViewResource(R.id.btn_play, playing ? R.drawable.ic_pause : R.drawable.ic_play);
        v.setContentDescription(R.id.btn_play, ctx.getString(playing ? R.string.pause : R.string.play));

        v.setOnClickPendingIntent(R.id.btn_prev, action(ctx, SpotifyWidgetProvider.ACTION_PREV, 1));
        v.setOnClickPendingIntent(R.id.btn_play, action(ctx, SpotifyWidgetProvider.ACTION_PLAY_PAUSE, 2));
        v.setOnClickPendingIntent(R.id.btn_next, action(ctx, SpotifyWidgetProvider.ACTION_NEXT, 3));

        // Tapping the cover or text opens Spotify (or this app's setup screen).
        PendingIntent open = openIntent(ctx, access);
        v.setOnClickPendingIntent(R.id.art, open);
        v.setOnClickPendingIntent(R.id.text_area, open);
        return v;
    }

    private static PendingIntent action(Context ctx, String action, int requestCode) {
        Intent i = new Intent(ctx, SpotifyWidgetProvider.class).setAction(action);
        return PendingIntent.getBroadcast(ctx, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent openIntent(Context ctx, boolean access) {
        Intent i = access ? ctx.getPackageManager().getLaunchIntentForPackage(Controls.SPOTIFY) : null;
        if (i == null) i = new Intent(ctx, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(ctx, 10, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
