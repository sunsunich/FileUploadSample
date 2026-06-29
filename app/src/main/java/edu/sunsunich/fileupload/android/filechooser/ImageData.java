package edu.sunsunich.fileupload.android.filechooser;

import android.graphics.Bitmap;

import java.io.File;

public class ImageData {

    public final String path;
    public final long fileSizeBytes;
    public final Bitmap thumbnail;

    public ImageData(String path, Bitmap thumbnail) {
        this.path = path;
        this.fileSizeBytes = new File(path).length();
        this.thumbnail = thumbnail;
    }
}
