package edu.sunsunich.fileupload.logic;

import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.List;

public class UploadResultTDO implements Serializable {

    public final State uploadState;

    @Nullable
    public final String errorCode;
    public final String requestId;

    public final List<String> initialFilePaths;

    public UploadResultTDO(State uploadState, @Nullable String errorCode, String requestId, List<String> initialFilePaths) {
        this.uploadState = uploadState;
        this.errorCode = errorCode;
        this.requestId = requestId;
        this.initialFilePaths = initialFilePaths;
    }

    public enum State {
        IN_PROGRESS, SUCCESS, ERROR
    }
}
