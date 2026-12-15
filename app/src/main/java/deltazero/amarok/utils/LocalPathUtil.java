package deltazero.amarok.utils;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import androidx.annotation.Nullable;

import java.io.File;

public final class LocalPathUtil {

    private LocalPathUtil() {
    }

    @Nullable
    public static String getPathFromUri(Context context, Uri uri) {
        String[] splitUri = uri.getPath().split(":");
        if (splitUri.length != 2) {
            return null;
        }

        // Check if removable storage (i.e. SD card)
        String path = SDCardUtil.getSdCardPathFromUri(context, splitUri);
        if (path != null) {
            return path;
        }

        // Check if external storage
        // FIXME: `com.android.externalstorage.documents` can not exactly filter out
        //  whether the path is in external storage or removable SdCard.
        if ("com.android.externalstorage.documents".equals(uri.getAuthority())) {
            return Environment.getExternalStorageDirectory() + File.separator + splitUri[1];
        }

        // Other virtual path
        return null;
    }
}
