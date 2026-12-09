package dev.mike.ssdwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Environment;
import android.os.StatFs;
import android.widget.RemoteViews;

/**
 * Minimal home-screen widget: shows free space on the phone's main storage.
 * Refreshes every 30 minutes (system minimum) and instantly on tap.
 */
public class StorageWidget extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "dev.mike.ssdwidget.REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        updateAll(context, mgr, ids);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            updateAll(context, mgr,
                    mgr.getAppWidgetIds(new android.content.ComponentName(
                            context, StorageWidget.class)));
        }
    }

    private void updateAll(Context context, AppWidgetManager mgr, int[] ids) {
        StatFs stat = new StatFs(Environment.getDataDirectory().getAbsolutePath());
        long total = stat.getTotalBytes();
        long free = stat.getAvailableBytes();
        long usedPct = total > 0 ? (total - free) * 100 / total : 0;

        // Red bar variant when less than 10% of storage is free
        int layout = total > 0 && free * 10 < total
                ? R.layout.widget_red : R.layout.widget;

        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(),
                    layout);
            views.setTextViewText(R.id.title, "Storage");
            views.setTextViewText(R.id.detail,
                    fmt(free) + " free of " + fmt(total));

            views.setProgressBar(R.id.bar, 100, (int) usedPct, false);

            PendingIntent refresh = PendingIntent.getBroadcast(
                    context, 0,
                    new Intent(context, StorageWidget.class)
                            .setAction(ACTION_REFRESH),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.widget_root, refresh);

            mgr.updateAppWidget(id, views);
        }
    }

    private static String fmt(long bytes) {
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double v = bytes;
        int u = 0;
        while (v >= 1024 && u < units.length - 1) {
            v /= 1024;
            u++;
        }
        return v < 10 && u > 0 ? String.format("%.1f %s", v, units[u])
                : String.format("%.0f %s", v, units[u]);
    }
}