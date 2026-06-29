package edu.sunsunich.fileupload.android.filechooser;


import org.apache.commons.lang3.tuple.Pair;
import androidx.annotation.Nullable;
import edu.sunsunich.common.Globals;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.logic.FileUploadDTO;

import java.util.ArrayList;
import java.util.List;

public class FileAdditionValidator {

    public static Pair<Integer, FileUploadDTO> getFileUploadDTO(@Nullable List<ImageData> images) {
        if (images == null || images.isEmpty()) {
            return Pair.of(R.string.error_images_too_few, null);
        }
        long totalFilesSizeBytes = 0;
        for (ImageData imageData : images) {
            totalFilesSizeBytes += imageData.fileSizeBytes;
        }
        if (totalFilesSizeBytes > Globals.MAX_IMAGE_SIZE) {
            return Pair.of(R.string.error_images_too_many, null);
        }
        List<String> filePaths = new ArrayList<>(images.size());
        for (ImageData image : images) {
            filePaths.add(image.path);
        }
        return Pair.of(null, new FileUploadDTO(filePaths));
    }

    private FileAdditionValidator() {
    }
}
