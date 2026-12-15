package deltazero.amarok.filehider;

import android.content.Context;
import android.util.Log;

import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

import deltazero.amarok.PrefMgr;
import deltazero.amarok.utils.ExcludeFilter;
import deltazero.amarok.utils.MediaStoreHelper;

public class NoMediaFileHider extends BaseFileHider {

    private static final String TAG = "NoMediaFileHider";

    public NoMediaFileHider(Context context) {
        super(context);
    }

    @Override
    protected void process(Set<String> targetDirs, ProcessMethod method) throws InterruptedException {
        ExcludeFilter excludeFilter = new ExcludeFilter(PrefMgr.getExcludeFilePath());
        Set<String> processedDirs = new HashSet<>();

        for (var dir : targetDirs) {

            if (Thread.interrupted())
                throw new InterruptedException();

            Log.i(TAG, String.format("Processing: %s", dir));

            try {

                var path = Paths.get(dir);
                if (excludeFilter.isExcluded(path)) {
                    Log.i(TAG, String.format("Skipping excluded path: %s", dir));
                    continue;
                }
                var nomediaFile = path.resolve(".nomedia").toFile();
                processedDirs.add(dir);

                if (method == ProcessMethod.HIDE) {

                    var result = nomediaFile.createNewFile();
                    if (!result) Log.w(TAG, String.format(".nomedia already exist: %s", path));

                } else if (method == ProcessMethod.UNHIDE) {

                    if (!nomediaFile.isFile()) {
                        Log.w(TAG, String.format(".nomedia not file: %s", path));
                        continue;
                    }

                    var result = nomediaFile.delete();
                    if (!result) Log.w(TAG, String.format("Failed to remove .nomedia: %s", path));
                }

            } catch (Exception e) {
                Log.w(TAG, String.format("Error while processing %s: ", dir), e);
            }
        }

        if (!processedDirs.isEmpty())
            MediaStoreHelper.scan(context, processedDirs);
    }

    @Override
    public void tryToActive(ActivationCallbackListener activationCallbackListener) {
        activationCallbackListener.onActivateCallback(this.getClass(), true, 0);
    }

    @Override
    public String getName() {
        return "NoMedia";
    }
}
