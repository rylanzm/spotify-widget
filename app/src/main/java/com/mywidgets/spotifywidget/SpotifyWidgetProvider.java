package com.mywidgets.spotifywidget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

/** The home-screen widget. Handles its own button presses. */
public class SpotifyWidgetProvider extends AppWidgetProvider {

    static final String ACTION_PREV = "com.mywidgets.spotifywidget.PREV";
    static final String ACTION_PLAY_PAUSE = "com.mywidgets.spotifywidget.PLAY_PAUSE";
    static final String ACTION_NEXT = "com.mywidgets.spotifywidget.NEXT";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        WidgetRenderer.updateAll(ctx);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String action = intent.getAction();
        if (action == null) return;

        switch (action) {
            case ACTION_PREV:
                Controls.previous(ctx);
                break;
            case ACTION_NEXT:
                Controls.next(ctx);
                break;
            case ACTION_PLAY_PAUSE:
                if (Controls.playPause(ctx)) {
                    // Spotify wasn't running. If the system media key didn't wake it
                    // within a few seconds, knock on Spotify's door directly.
                    final PendingResult pending = goAsync();
                    final Context app = ctx.getApplicationContext();
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        try {
                            if (Controls.findSpotify(app) == null) {
                                Controls.sendKeyToSpotify(app, android.view.KeyEvent.KEYCODE_MEDIA_PLAY);
                            }
                        } finally {
                            pending.finish();
                        }
                    }, 3000);
                }
                break;
            default:
                break;
        }
    }
}
