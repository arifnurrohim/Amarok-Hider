package deltazero.amarok.ui.settings;


import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceScreen;

import deltazero.amarok.PrefMgr;
import deltazero.amarok.R;
import deltazero.amarok.ui.ExcludePathsActivity;

public class WorkmodeCategory extends BaseCategory {

    Preference switchFileHiderPref;
    Preference excludePathsPref;

    public WorkmodeCategory(@NonNull FragmentActivity activity, PreferenceScreen screen) {
        super(activity, screen);
        setTitle(R.string.workmode);

        switchFileHiderPref = new Preference(activity);
        switchFileHiderPref.setKey(PrefMgr.FILE_HIDER_MODE);
        switchFileHiderPref.setTitle(R.string.switch_file_hider);
        switchFileHiderPref.setIntent(new Intent(activity, SwitchFileHiderActivity.class));
        switchFileHiderPref.setOnPreferenceChangeListener((preference, newValue) -> {
            preference.setSummary(activity.getString(R.string.current_mode, PrefMgr.getFileHider(activity).getName()));
            return true;
        });
        switchFileHiderPref.setIcon(R.drawable.folder_black_24dp);
        addPreference(switchFileHiderPref);

        excludePathsPref = new Preference(activity);
        excludePathsPref.setKey(PrefMgr.EXCLUDE_FILE_PATH);
        excludePathsPref.setTitle(R.string.exclude_paths);
        excludePathsPref.setSummary(R.string.exclude_paths_description);
        excludePathsPref.setIcon(R.drawable.ic_filter);
        excludePathsPref.setIntent(new Intent(activity, ExcludePathsActivity.class));
        addPreference(excludePathsPref);
    }

    @Override
    protected void onUpdate() {
        switchFileHiderPref.callChangeListener(PrefMgr.getFileHider(activity).getName());
        int count = PrefMgr.getExcludeFilePath().size();
        excludePathsPref.setSummary(count == 0
                ? activity.getString(R.string.exclude_paths_description)
                : activity.getString(R.string.exclude_paths_summary, count));
    }
}
