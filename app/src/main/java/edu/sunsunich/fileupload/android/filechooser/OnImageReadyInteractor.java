package edu.sunsunich.fileupload.android.filechooser;


import android.graphics.Bitmap;
import androidx.annotation.WorkerThread;
import edu.sunsunich.common.android.CreateImageThumbnailInput;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

public class OnImageReadyInteractor {

    public final int maxImageWidth;
    public final int maxImageHeight;

    public OnImageReadyInteractor(int maxImageWidth, int maxImageHeight) {
        this.maxImageWidth = maxImageWidth;
        this.maxImageHeight = maxImageHeight;
    }

    @WorkerThread
    public Pair<Integer, ImageData> invoke(File imageFile, boolean isPhoto) {
        String path = imageFile.getPath();
        Pair<Integer, Bitmap> createThumbnailResult = ImageTasks.createImageThumbnail(
                new CreateImageThumbnailInput(isPhoto, path, maxImageWidth, maxImageHeight)
        );
        Integer errorCode = createThumbnailResult.getLeft();
        if (errorCode != null) {
            return Pair.of(errorCode, null);
        }
        return Pair.of(null, new ImageData(path, createThumbnailResult.getRight()));
    }
}
