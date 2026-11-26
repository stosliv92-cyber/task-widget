package com.mykola.tasks;

import android.app.Activity;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private final List<TaskStore.Task> tasks = new ArrayList<>();
    private TaskAdapter adapter;
    private EditText input;
    private TextView counter;
    private TextView empty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        input = findViewById(R.id.input);
        counter = findViewById(R.id.counter);
        empty = findViewById(R.id.empty);
        ListView list = findViewById(R.id.list);
        adapter = new TaskAdapter();
        list.setAdapter(adapter);
        list.setEmptyView(empty);

        findViewById(R.id.add_button).setOnClickListener(v -> addTask());
        input.setOnEditorActionListener((TextView v, int actionId, KeyEvent e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEND) {
                addTask();
                return true;
            }
            return false;
        });
        findViewById(R.id.clear_done).setOnClickListener(v -> {
            TaskStore.clearDone(this);
            changed();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void addTask() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        TaskStore.add(this, text);
        input.setText("");
        changed();
    }

    private void changed() {
        reload();
        TaskWidgetProvider.refreshAll(this);
    }

    private void reload() {
        tasks.clear();
        tasks.addAll(TaskStore.sorted(this));
        adapter.notifyDataSetChanged();
        int open = TaskStore.countOpen(this);
        counter.setText(getString(R.string.counter, open, tasks.size()));
    }

    private class TaskAdapter extends BaseAdapter {
        @Override public int getCount() { return tasks.size(); }
        @Override public Object getItem(int i) { return tasks.get(i); }
        @Override public long getItemId(int i) { return tasks.get(i).id; }

        @Override
        public View getView(int position, View view, ViewGroup parent) {
            if (view == null) {
                view = getLayoutInflater().inflate(R.layout.item_task, parent, false);
            }
            TaskStore.Task t = tasks.get(position);
            CheckBox check = view.findViewById(R.id.check);
            TextView text = view.findViewById(R.id.text);
            ImageButton del = view.findViewById(R.id.delete);

            check.setOnCheckedChangeListener(null);
            check.setChecked(t.done);
            text.setText(t.text);
            if (t.done) {
                text.setPaintFlags(text.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                text.setAlpha(0.5f);
            } else {
                text.setPaintFlags(text.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                text.setAlpha(1f);
            }

            check.setOnCheckedChangeListener((b, c) -> {
                TaskStore.toggle(MainActivity.this, t.id);
                changed();
            });
            view.setOnClickListener(v -> {
                TaskStore.toggle(MainActivity.this, t.id);
                changed();
            });
            del.setOnClickListener(v -> {
                TaskStore.delete(MainActivity.this, t.id);
                changed();
            });
            return view;
        }
    }
}
