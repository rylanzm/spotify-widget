package com.mywidgets.spotifywidget;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.KeyEvent;

import java.util.List;

/** Finds Spotify's media session and sends it commands. */
final class Controls {

    static final String SPOTIFY = "com.spotify.music";

    private Controls() {}

    static boolean hasNotificationAccess(Context ctx) {
        String enabled = Settings.Secure.getString(
                ctx.getContentResolver(), "enabled_notification_listeners");
        return enabled != null && enabled.contains(ctx.getPackageName());
    }

    static boolean isPlaying(PlaybackState state) {
        if (state == null) return false;
        int s = state.getState();
        return s == PlaybackState.STATE_PLAYING
                || s == PlaybackState.STATE_BUFFERING
                || s == PlaybackState.STATE_CONNECTING;
    }

    static MediaController findSpotify(Context ctx) {
        try {
            MediaSessionManager msm = ctx.getSystemService(MediaSessionManager.class);
            List<MediaController> list = msm.getActiveSessions(
                    new ComponentName(ctx, MediaListenerService.class));
            for (MediaController c : list) {
                if (SPOTIFY.equals(c.getPackageName())) return c;
            }
        } catch (SecurityException ignored) {
            // No notification access yet.
        }
        return null;
    }

    static void previous(Context ctx) {
        MediaController mc = findSpotify(ctx);
        if (mc != null) mc.getTransportControls().skipToPrevious();
        else sendKeyToSpotify(ctx, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
    }

    static void next(Context ctx) {
        MediaController mc = findSpotify(ctx);
        if (mc != null) mc.getTransportControls().skipToNext();
        else sendKeyToSpotify(ctx, KeyEvent.KEYCODE_MEDIA_NEXT);
    }

    /**
     * Toggles play/pause. Returns true if Spotify had no session and we had to
     * try waking it up (the caller then checks whether that worked).
     */
    static boolean playPause(Context ctx) {
        MediaController mc = findSpotify(ctx);
        if (mc != null) {
            if (isPlaying(mc.getPlaybackState())) mc.getTransportControls().pause();
            else mc.getTransportControls().play();
            return false;
        }
        resumeFromCold(ctx);
        return true;
    }

    /**
     * Spotify isn't running a session. Send a system "play" media key, which Android
     * routes to the app that last played audio, so Spotify resumes your last track,
     * the same way a Bluetooth headset's play button does.
     */
    static void resumeFromCold(Context ctx) {
        AudioManager am = ctx.getSystemService(AudioManager.class);
        long now = SystemClock.uptimeMillis();
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN,
                KeyEvent.KEYCODE_MEDIA_PLAY, 0));
        am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP,
                KeyEvent.KEYCODE_MEDIA_PLAY, 0));
    }

    /** Fallback: deliver a media button straight to Spotify's own receiver. */
    static void sendKeyToSpotify(Context ctx, int keyCode) {
        long now = SystemClock.uptimeMillis();
        for (int action : new int[]{KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP}) {
            Intent i = new Intent(Intent.ACTION_MEDIA_BUTTON);
            i.setPackage(SPOTIFY);
            i.putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, action, keyCode, 0));
            ctx.sendBroadcast(i);
        }
    }
}
