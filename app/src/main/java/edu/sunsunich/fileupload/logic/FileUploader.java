package edu.sunsunich.fileupload.logic;


import android.util.Log;
import io.reactivex.Completable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import org.jetbrains.annotations.Nullable;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class FileUploader {

    public interface UploadListener {
        void onProgress(double progressPercent);

        void onUploadFinished(UploadResultTDO result);
    }

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private Disposable disposable = null;

    private final List<UploadListener> listeners = new ArrayList<>();

    public void addListener(UploadListener listener) {
        listeners.add(listener);
    }

    public void removeListener(UploadListener listener) {
        listeners.remove(listener);
    }

    public void clearListeners() {
        listeners.clear();
    }

    private final SecureRandom random = new SecureRandom();

    public void uploadFiles(FileUploadDTO fileUploadDTO) {
        disposable = Completable.fromAction(
                                        () -> {
                                            for (int i = 0; i < 10; i++) {
                                                Thread.sleep(1000L);
                                                reportProgress(i * 10.0);
                                            }

                                            reportResult(
                                                    random.nextBoolean() ? "test error" : null,
                                                    fileUploadDTO
                                            );
                                        }
                                ).subscribeOn(Schedulers.io())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe();
        compositeDisposable.add(disposable);
    }

    public boolean inProgress() {
        return disposable != null && !disposable.isDisposed();
    }

    private void reportProgress(double progress) {
        for (UploadListener listener : listeners) {
            try {
                listener.onProgress(progress);
            } catch (Throwable t) {
                Log.d(getClass().getName(), t.getMessage(), t);
            }
        }

    }

    private void reportResult(@Nullable String result, FileUploadDTO fileUploadDTO) {
        List<String> filePaths = fileUploadDTO.filePaths;
        UploadResultTDO.State state;
        if (result == null) {
            state = UploadResultTDO.State.SUCCESS;
        } else {
            state = UploadResultTDO.State.ERROR;
        }
        for (UploadListener listener : listeners) {
            try {
                listener.onUploadFinished(new UploadResultTDO(state, result, fileUploadDTO.requestId, filePaths));
            } catch (Throwable t) {
                Log.d(getClass().getName(), t.getMessage(), t);
            }
        }
    }
}
