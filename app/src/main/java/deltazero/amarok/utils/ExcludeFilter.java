package deltazero.amarok.utils;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ExcludeFilter {

    private final List<Path> excludedPaths = new ArrayList<>();

    public ExcludeFilter(Set<String> rawPaths) {
        if (rawPaths == null)
            return;

        for (String rawPath : rawPaths) {
            String normalized = normalizePath(rawPath);
            if (normalized == null)
                continue;

            try {
                excludedPaths.add(Paths.get(normalized));
            } catch (InvalidPathException ignored) {
            }
        }
    }

    public boolean isEmpty() {
        return excludedPaths.isEmpty();
    }

    public boolean isExcluded(Path path) {
        if (excludedPaths.isEmpty())
            return false;

        Path normalized = path.toAbsolutePath().normalize();
        for (Path excluded : excludedPaths) {
            if (normalized.startsWith(excluded))
                return true;
        }
        return false;
    }

    public static String normalizePath(String rawPath) {
        if (rawPath == null)
            return null;

        String path = rawPath.trim();
        if (path.isEmpty())
            return null;

        if (path.endsWith("/*"))
            path = path.substring(0, path.length() - 2);

        while (path.length() > 1 && path.endsWith("/"))
            path = path.substring(0, path.length() - 1);

        try {
            return Paths.get(path).toAbsolutePath().normalize().toString();
        } catch (InvalidPathException e) {
            return null;
        }
    }
}
