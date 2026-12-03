package com.mywidgets.spotifywidget;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.widget.Button;
import android.widget.TextView;

/** One-time setup screen: grant notification access, then add the widget. */
public class MainActivity extends Activity {

    private TextView status;
    private Button grant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);
        grant = findViewById(R.id.grant);

        grant.setOnClickListener(v -> openListenerSettings());

        findViewById(R.id.app_info).setOnClickListener(v -> startActivity(
                new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null))));
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean ok = Controls.hasNotificationAccess(this);
        status.setText(ok ? R.string.status_ok : R.string.status_needed);
        grant.setText(ok ? R.string.grant_again : R.string.grant);
        if (ok) {
            NotificationListenerService.requestRebind(
                    new ComponentName(this, MediaListenerService.class));
        }
        WidgetRenderer.updateAll(this);
    }

    private void openListenerSettings() {
        Intent i;
        if (Build.VERSION.SDK_INT >= 30) {
            i = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS);
            i.putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    new ComponentName(this, MediaListenerService.class).flattenToString());
        } else {
            i = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
        }
        try {
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        }
    }
}
