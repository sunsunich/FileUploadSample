package edu.sunsunich.fileupload.android.filechooser;


import android.graphics.Bitmap;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.Nullable;
import edu.sunsunich.common.android.CreateImageThumbnailInput;
import edu.sunsunich.common.android.ImageUtil;
import edu.sunsunich.common.android.StorageUtil;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.android.MainApplication;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageTasks {

    @Nullable
    public static File createImageFile() {
        try {
            return StorageUtil.createTmpImageFile(MainApplication.getAppContext());
        } catch (IOException ignored) {
            return null;
        }
    }

    public static Pair<Integer, File> copyImageFile(Uri arg) {
        try {
            MainApplication context = MainApplication.getAppContext();
            File tmpImageFile = StorageUtil.createTmpImageFile(context);
            try (InputStream inputStream = context.getContentResolver().openInputStream(arg);
                 FileOutputStream fileOutputStream = new FileOutputStream(tmpImageFile)
            ) {
                IOUtils.copy(inputStream, fileOutputStream);
            }
            if (!StorageUtil.validateFileSize(tmpImageFile.getPath())) {
                tmpImageFile.delete();
                return Pair.of(R.string.error_image_too_big, null);
            }
            return Pair.of(null, tmpImageFile);
        } catch (Exception e) {
            Log.e(ImageTasks.class.getName(), "error while copying to file from uri: " + arg, e);
            return Pair.of(R.string.error_image_creation, null);
        }
    }

    public static Pair<Integer, Bitmap> createImageThumbnail(CreateImageThumbnailInput arg) {
        String imagePath = arg.path;
        if (!StorageUtil.validateFileSize(imagePath)) {
            return returnError(arg.isPhoto, imagePath, R.string.error_photo_too_big, R.string.error_image_too_big);
        }
        Bitmap bitmap = ImageUtil.createThumbnail(arg);
        if (bitmap == null) {
            return returnError(arg.isPhoto,
                               imagePath,
                               R.string.error_photo_cannot_read,
                               R.string.error_image_cannot_read);
        }
        return Pair.of(null, bitmap);
    }

    private static Pair<Integer, Bitmap> returnError(boolean isPhoto,
                                                     String imagePath,
                                                     int photoErrorCode,
                                                     int imageErrorCode) {
        new File(imagePath).delete();
        if (isPhoto) {
            return Pair.of(photoErrorCode, null);
        } else {
            return Pair.of(imageErrorCode, null);
        }
    }


    private ImageTasks() {
    }
}
