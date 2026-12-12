package org.lineageos.settings.parts;

import android.app.ActionBar;
import android.app.Activity;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;

public class PerfProfileActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        String[] entries = getResources().getStringArray(R.array.perf_profile_entries);
        ListView listView = new ListView(this);
        listView.setFitsSystemWindows(true);
        listView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        listView.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_single_choice, entries));
        listView.setItemChecked(PerfProfileUtils.getProfile(), true);
        listView.setOnItemClickListener((parent, view, position, id) ->
                PerfProfileUtils.setProfile(position));

        setContentView(listView);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
