package com.mykola.tasks;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.widget.RemoteViews;

public class TaskWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_TOGGLE = "com.mykola.tasks.ACTION_TOGGLE";
    public static final String EXTRA_ID = "task_id";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateWidget(context, manager, id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_TOGGLE.equals(intent.getAction())) {
            long taskId = intent.getLongExtra(EXTRA_ID, -1);
            if (taskId != -1) {
                TaskStore.toggle(context, taskId);
                refreshAll(context);
            }
            return;
        }
        super.onReceive(context, intent);
    }

    /** Оновити всі віджети після зміни завдань. */
    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, TaskWidgetProvider.class));
        for (int id : ids) updateWidget(context, manager, id);
        manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_list);
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_tasks);

        int open = TaskStore.countOpen(context);
        views.setTextViewText(R.id.widget_title,
                context.getString(R.string.widget_title, open));

        // Список завдань
        Intent svc = new Intent(context, TaskWidgetService.class);
        svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
        views.setRemoteAdapter(R.id.widget_list, svc);
        views.setEmptyView(R.id.widget_list, R.id.widget_empty);

        int immutable = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        int mutable = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;

        // Тап по завданню -> відмітити виконаним / зняти відмітку
        Intent toggle = new Intent(context, TaskWidgetProvider.class);
        toggle.setAction(ACTION_TOGGLE);
        PendingIntent togglePi = PendingIntent.getBroadcast(context, widgetId, toggle,
                PendingIntent.FLAG_UPDATE_CURRENT | mutable);
        views.setPendingIntentTemplate(R.id.widget_list, togglePi);

        // Заголовок і «+» відкривають застосунок
        Intent open1 = new Intent(context, MainActivity.class);
        open1.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(context, 0, open1,
                PendingIntent.FLAG_UPDATE_CURRENT | immutable);
        views.setOnClickPendingIntent(R.id.widget_add, openPi);
        views.setOnClickPendingIntent(R.id.widget_title, openPi);
        views.setOnClickPendingIntent(R.id.widget_empty, openPi);

        manager.updateAppWidget(widgetId, views);
    }
}
