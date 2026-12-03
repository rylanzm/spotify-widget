package com.mywidgets.spotifywidget;

import android.content.ComponentName;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;

import java.util.List;

/**
 * Runs while notification access is granted. Watches for Spotify's media session
 * and pushes track/art/play state to the widget whenever it changes.
 */
public class MediaListenerService extends NotificationListenerService {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaSessionManager sessionManager;
    private MediaController spotify;

    private final MediaSessionManager.OnActiveSessionsChangedListener sessionsListener =
            this::onSessionsChanged;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            SpotifyState.savePlaying(MediaListenerService.this, Controls.isPlaying(state));
            WidgetRenderer.updateAll(MediaListenerService.this);
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            SpotifyState.saveMetadata(MediaListenerService.this, metadata);
            WidgetRenderer.updateAll(MediaListenerService.this);
        }

        @Override
        public void onSessionDestroyed() {
            detach();
            SpotifyState.savePlaying(MediaListenerService.this, false);
            WidgetRenderer.updateAll(MediaListenerService.this);
        }
    };

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        sessionManager = getSystemService(MediaSessionManager.class);
        ComponentName me = new ComponentName(this, MediaListenerService.class);
        try {
            sessionManager.addOnActiveSessionsChangedListener(sessionsListener, me, handler);
            onSessionsChanged(sessionManager.getActiveSessions(me));
        } catch (SecurityException ignored) {
            // Access was revoked between connect and this call.
        }
        WidgetRenderer.updateAll(this);
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        if (sessionManager != null) {
            sessionManager.removeOnActiveSessionsChangedListener(sessionsListener);
        }
        detach();
    }

    private void onSessionsChanged(List<MediaController> controllers) {
        MediaController found = null;
        if (controllers != null) {
            for (MediaController c : controllers) {
                if (Controls.SPOTIFY.equals(c.getPackageName())) {
                    found = c;
                    break;
                }
            }
        }

        if (found != null && spotify != null
                && found.getSessionToken().equals(spotify.getSessionToken())) {
            return; // Same session we're already watching.
        }

        detach();
        if (found != null) {
            spotify = found;
            spotify.registerCallback(callback, handler);
            SpotifyState.saveMetadata(this, spotify.getMetadata());
            SpotifyState.savePlaying(this, Controls.isPlaying(spotify.getPlaybackState()));
        } else {
            SpotifyState.savePlaying(this, false);
        }
        WidgetRenderer.updateAll(this);
    }

    private void detach() {
        if (spotify != null) {
            spotify.unregisterCallback(callback);
            spotify = null;
        }
    }
}
