package edu.sunsunich.fileupload.di;


import edu.sunsunich.fileupload.logic.FileUploader;

public class DependencyInjection {

    private static final Object MONITOR = new Object();
    private static DependencyInjection instance;

    private final FileUploader fileUploader = new FileUploader();

    public static DependencyInjection getInstance() {
        if (instance != null) {
            return instance;
        }
        synchronized (MONITOR) {
            if (instance == null) {
                instance = new DependencyInjection();
            }
        }
        return instance;
    }
    private DependencyInjection() {}

    public FileUploader getFileUploader() {
        return fileUploader;
    }
}
