package com.mykola.tasks;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Зберігає завдання в SharedPreferences у вигляді JSON. */
public final class TaskStore {

    public static final class Task {
        public long id;
        public String text;
        public boolean done;

        Task(long id, String text, boolean done) {
            this.id = id;
            this.text = text;
            this.done = done;
        }
    }

    private static final String PREFS = "tasks_prefs";
    private static final String KEY = "tasks";

    private TaskStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized List<Task> load(Context c) {
        List<Task> list = new ArrayList<>();
        String raw = prefs(c).getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Task(o.getLong("id"), o.getString("text"), o.optBoolean("done")));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    private static void save(Context c, List<Task> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Task t : list) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("text", t.text);
                o.put("done", t.done);
                arr.put(o);
            }
        } catch (JSONException ignored) {
        }
        prefs(c).edit().putString(KEY, arr.toString()).apply();
    }

    public static synchronized void add(Context c, String text) {
        List<Task> list = load(c);
        list.add(0, new Task(System.currentTimeMillis(), text, false));
        save(c, list);
    }

    public static synchronized void toggle(Context c, long id) {
        List<Task> list = load(c);
        for (Task t : list) {
            if (t.id == id) {
                t.done = !t.done;
                break;
            }
        }
        save(c, list);
    }

    public static synchronized void delete(Context c, long id) {
        List<Task> list = load(c);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id == id) {
                list.remove(i);
                break;
            }
        }
        save(c, list);
    }

    public static synchronized void clearDone(Context c) {
        List<Task> list = load(c);
        List<Task> keep = new ArrayList<>();
        for (Task t : list) if (!t.done) keep.add(t);
        save(c, keep);
    }

    /** Невиконані зверху, виконані знизу. */
    public static List<Task> sorted(Context c) {
        List<Task> all = load(c);
        List<Task> out = new ArrayList<>();
        for (Task t : all) if (!t.done) out.add(t);
        for (Task t : all) if (t.done) out.add(t);
        return out;
    }

    public static int countOpen(Context c) {
        int n = 0;
        for (Task t : load(c)) if (!t.done) n++;
        return n;
    }
}
