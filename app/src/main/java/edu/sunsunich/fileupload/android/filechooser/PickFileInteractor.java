package edu.sunsunich.fileupload.android.filechooser;


import android.net.Uri;
import androidx.annotation.WorkerThread;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;

public class PickFileInteractor {

    private final OnImageReadyInteractor onImageReadyInteractor;

    public PickFileInteractor(OnImageReadyInteractor onImageReadyInteractor) {
        this.onImageReadyInteractor = onImageReadyInteractor;
    }

    @WorkerThread
    public Pair<Integer, ImageData> invoke(Uri selectedImageUri) {
        Pair<Integer, File> result = ImageTasks.copyImageFile(selectedImageUri);
        Integer errorCode = result.getLeft();
        if (errorCode != null) {
            return Pair.of(errorCode, null);
        }
        return onImageReadyInteractor.invoke(result.getRight(), false);
    }
}
