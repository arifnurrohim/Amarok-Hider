package deltazero.amarok.filehider;

import android.content.Context;
import android.util.Log;

import com.topjohnwu.superuser.Shell;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import deltazero.amarok.PrefMgr;
import deltazero.amarok.R;
import deltazero.amarok.utils.ExcludeFilter;
import deltazero.amarok.utils.MediaStoreHelper;

public class ChmodFileHider extends BaseFileHider {

    public ChmodFileHider(Context context) {
        super(context);
    }

    @Override
    protected void process(Set<String> targetDirs, ProcessMethod method) throws InterruptedException {
        ExcludeFilter excludeFilter = new ExcludeFilter(PrefMgr.getExcludeFilePath());
        List<String> dataMediaExcludes = getDataMediaExcludes();
        var processDirs = new HashSet<String>();

        for (var d : targetDirs) {
            if (d.startsWith("/storage/emulated/")) {
                if (excludeFilter.isExcluded(Paths.get(d))) {
                    Log.i("ChmodFileHider", String.format("Skipping excluded path: %s", d));
                    continue;
                }
                processDirs.add(d.replace("/storage/emulated/", "/data/media/"));
            } else {
                Log.w("ChmodFileHider", String.format("Unsupported path: %s", d));
            }
        }

        Shell.Job processJob = Shell.getShell().newJob();

        int mode = method == ProcessMethod.HIDE ? 0 : 2770;
        processDirs.stream()
                .map(d -> buildChmodCommand(d, mode, dataMediaExcludes))
                .forEach(processJob::add);

        processJob.submit(result -> MediaStoreHelper.scan(context, processDirs));
    }

    private static String buildChmodCommand(String dir, int mode, List<String> excludes) {
        if (excludes.isEmpty())
            return String.format("chmod -R %d %s", mode, shellQuote(dir));

        StringBuilder command = new StringBuilder("find ").append(shellQuote(dir));
        for (String exclude : excludes) {
            command.append(" -path ")
                    .append(shellQuote(escapeFindPattern(exclude)))
                    .append(" -prune -o");
        }
        command.append(" -exec chmod ").append(mode).append(" {} +");
        return command.toString();
    }

    private static List<String> getDataMediaExcludes() {
        List<String> excludes = new ArrayList<>();
        for (String rawPath : PrefMgr.getExcludeFilePath()) {
            String path = ExcludeFilter.normalizePath(rawPath);
            if (path == null)
                continue;

            if (path.startsWith("/storage/emulated/")) {
                excludes.add("/data/media/" + path.substring("/storage/emulated/".length()));
            } else if (path.startsWith("/data/media/")) {
                excludes.add(path);
            }
        }
        return excludes;
    }

    private static String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }

    private static String escapeFindPattern(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '*' || c == '?' || c == '[' || c == ']') {
                escaped.append('\\');
            }
            escaped.append(c);
        }
        return escaped.toString();
    }

    @Override
    public void tryToActive(ActivationCallbackListener activationCallbackListener) {
        Shell.getShell(shell -> {
            if (shell.isRoot()) {
                activationCallbackListener.onActivateCallback(ChmodFileHider.this.getClass(), true, 0);
            } else {
                activationCallbackListener.onActivateCallback(ChmodFileHider.this.getClass(), false, R.string.root_not_ava);
            }
        });
    }

    @Override
    public String getName() {
        return "Chmod";
    }
}
