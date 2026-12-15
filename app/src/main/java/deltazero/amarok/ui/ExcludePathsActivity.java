package deltazero.amarok.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Set;

import deltazero.amarok.AmarokActivity;
import deltazero.amarok.PrefMgr;
import deltazero.amarok.R;
import deltazero.amarok.utils.ExcludeFilter;
import deltazero.amarok.utils.LocalPathUtil;

public class ExcludePathsActivity extends AmarokActivity {

    private static final String TAG = "ExcludePaths";
    private ActivityResultLauncher<Uri> mDirRequest;
    private FileListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hidefiles);

        RecyclerView rvFileList = findViewById(R.id.hidefiles_rv_filelist);
        MaterialToolbar tbToolBar = findViewById(R.id.hidefiles_tb_toolbar);
        tbToolBar.setTitle(R.string.exclude_paths);

        adapter = new FileListAdapter(this, FileListAdapter.Mode.EXCLUDE);
        rvFileList.setAdapter(adapter);
        rvFileList.setLayoutManager(new LinearLayoutManager(this));

        mDirRequest = registerForActivityResult(
                new ActivityResultContracts.OpenDocumentTree(),
                uri -> {
                    if (uri == null) {
                        Log.i(TAG, "Add excluded path cancelled");
                        return;
                    }

                    getContentResolver().takePersistableUriPermission(uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                    String newPath = LocalPathUtil.getPathFromUri(this, uri);
                    if (newPath == null) {
                        Log.w(TAG, "Not supported Directory: " + uri);
                        new MaterialAlertDialogBuilder(this)
                                .setTitle(R.string.not_local_storage)
                                .setMessage(R.string.not_local_storage_description)
                                .setPositiveButton(R.string.ok, null)
                                .setNeutralButton(R.string.help, null)
                                .show();
                        return;
                    }

                    String normalized = ExcludeFilter.normalizePath(newPath);
                    if (normalized == null) {
                        Toast.makeText(this, R.string.invalid_path, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Set<String> excludePaths = PrefMgr.getExcludeFilePath();
                    if (!excludePaths.add(normalized))
                        return;
                    PrefMgr.setExcludeFilePath(excludePaths);

                    adapter.lsPath.add(normalized);
                    adapter.notifyItemInserted(adapter.lsPath.size() - 1);
                    Log.i(TAG, "Added excluded path: " + normalized);
                }
        );

        tbToolBar.setNavigationOnClickListener(v -> finish());
    }

    public void addHideFolder(View view) {
        try {
            mDirRequest.launch(null);
        } catch (Exception e) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.failed_to_open_doc_tree)
                    .setMessage(R.string.failed_to_open_doc_tree_description)
                    .show();
        }
    }
}
