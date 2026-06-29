package edu.sunsunich.fileupload.logic;


import java.io.Serializable;
import java.util.List;
import java.util.UUID;

public class FileUploadDTO implements Serializable {

    public final String requestId;
    public final List<String> filePaths;

    public FileUploadDTO(List<String> filePaths) {
        requestId = UUID.randomUUID().toString();
        this.filePaths = filePaths;
    }
}
