package com.mykola.tasks;

import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.ArrayList;
import java.util.List;

/** Постачає рядки для списку у віджеті. */
public class TaskWidgetService extends RemoteViewsService {

    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    static class Factory implements RemoteViewsFactory {
        private final Context context;
        private final List<TaskStore.Task> items = new ArrayList<>();

        Factory(Context context) {
            this.context = context;
        }

        @Override public void onCreate() { items.addAll(TaskStore.sorted(context)); }

        @Override
        public void onDataSetChanged() {
            items.clear();
            items.addAll(TaskStore.sorted(context));
        }

        @Override public void onDestroy() { items.clear(); }
        @Override public int getCount() { return items.size(); }

        @Override
        public RemoteViews getViewAt(int position) {
            RemoteViews row = new RemoteViews(context.getPackageName(), R.layout.widget_item);
            if (position >= items.size()) return row;
            TaskStore.Task t = items.get(position);

            String mark = t.done ? "☑  " : "☐  ";
            SpannableString s = new SpannableString(mark + t.text);
            if (t.done) {
                s.setSpan(new StrikethroughSpan(), mark.length(), s.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            row.setTextViewText(R.id.widget_item_text, s);
            row.setTextColor(R.id.widget_item_text, t.done ? 0x99FFFFFF : 0xFFFFFFFF);

            Intent fill = new Intent();
            fill.putExtra(TaskWidgetProvider.EXTRA_ID, t.id);
            row.setOnClickFillInIntent(R.id.widget_item_text, fill);
            return row;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) {
            return position < items.size() ? items.get(position).id : position;
        }
        @Override public boolean hasStableIds() { return true; }
    }
}
