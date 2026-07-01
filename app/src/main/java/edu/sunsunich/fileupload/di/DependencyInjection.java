package edu.sunsunich.fileupload.di;


import edu.sunsunich.fileupload.logic.FileUploader;

public class DependencyInjection {

    private static class LazyHolder {
        static final DependencyInjection INSTANCE = new DependencyInjection();
    }

    public static DependencyInjection getInstance() {
        return LazyHolder.INSTANCE;
    }

    private DependencyInjection() {
    }

    private final FileUploader fileUploader = new FileUploader();

    public FileUploader getFileUploader() {
        return fileUploader;
    }
}
