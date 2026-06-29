package edu.sunsunich.fileupload.android.filechooser;


import android.net.Uri;
import android.util.Log;
import androidx.annotation.UiThread;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.di.DependencyInjection;
import edu.sunsunich.fileupload.logic.FileUploadDTO;
import edu.sunsunich.fileupload.logic.FileUploader;
import edu.sunsunich.fileupload.logic.UploadResultTDO;
import io.reactivex.Single;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

public class FileAdditionViewModel extends ViewModel implements ImagesAdapter.ImageDeletionListener {

    private final FileUploader fileUploader = DependencyInjection.getInstance().getFileUploader();

    private final MutableLiveData<Integer> _errorCode = new MutableLiveData<>();
    public final LiveData<Integer> errorCode = _errorCode;
    private final MutableLiveData<List<ImageData>> _images = new MutableLiveData<>();
    public final LiveData<List<ImageData>> images = _images;

    private final MutableLiveData<File> _tmpImageFile = new MutableLiveData<>();
    public final LiveData<File> tmpImageFile = _tmpImageFile;

    private final MutableLiveData<UploadResultTDO> _uploadResultLiveData = new MutableLiveData<>();
    public final LiveData<UploadResultTDO> uploadResultLiveData = _uploadResultLiveData;

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();
    private final FileUploader.UploadListener uploadListener = new FileUploader.UploadListener() {
        @Override
        public void onProgress(double progressPercent) {

        }

        @Override
        public void onUploadFinished(UploadResultTDO result) {
            _uploadResultLiveData.postValue(result);
        }
    };

    private volatile int maxImageWidth = 0;

    public FileAdditionViewModel() {
        fileUploader.addListener(uploadListener);
    }

    @UiThread
    public void initViewData(int maxImageWidth) {
        this.maxImageWidth = maxImageWidth;
    }

    @Override
    protected void onCleared() {
        fileUploader.removeListener(uploadListener);
    }

    @UiThread
    public FileUploadDTO onSubmit() {
        Pair<Integer, FileUploadDTO> validationResult = FileAdditionValidator.getFileUploadDTO(images.getValue());
        Integer errorCode = validationResult.getLeft();
        if (errorCode != null) {
            _errorCode.postValue(errorCode);
            return null;
        }
        FileUploadDTO fileUploadDTO = validationResult.getRight();
        _uploadResultLiveData.postValue(
                new UploadResultTDO(
                        UploadResultTDO.State.IN_PROGRESS, null, fileUploadDTO.requestId, Collections.emptyList()
                )
        );
        fileUploader.uploadFiles(fileUploadDTO);
        return fileUploadDTO;
    }

    @UiThread
    public void onPickFileFromDisk(Uri selectedImageUri) {
        startImageAdditionTask(() ->
                                       new PickFileInteractor(
                                               new OnImageReadyInteractor(maxImageWidth, maxImageWidth)
                                       ).invoke(selectedImageUri)
        );
    }

    @UiThread
    public void onTakePhoto() {
        Disposable disposable = Single.fromCallable(ImageTasks::createImageFile)
                                      .subscribeOn(Schedulers.io())
                                      .observeOn(AndroidSchedulers.mainThread())
                                      .subscribe(imageFile -> {
                                                     if (imageFile == null) {
                                                         _errorCode.postValue(R.string.error_image_creation);
                                                     } else {
                                                         _tmpImageFile.postValue(imageFile);
                                                     }
                                                 },
                                                 error -> {
                                                     Log.e(getClass().getName(), error.getMessage(), error);
                                                 }
                                      );
        compositeDisposable.add(disposable);
    }

    @UiThread
    public void onPhotoTaken() {
        File tmpImageFileValue = this.tmpImageFile.getValue();
        if (tmpImageFileValue != null) {
            startImageAdditionTask(() -> new OnImageReadyInteractor(maxImageWidth, maxImageWidth).invoke(
                    tmpImageFileValue,
                    true)
            );
        }
    }

    private void startImageAdditionTask(Callable<Pair<Integer, ImageData>> task) {
        Disposable disposable = Single.fromCallable(task)
                                      .subscribeOn(Schedulers.io())
                                      .observeOn(AndroidSchedulers.mainThread())
                                      .subscribe(this::processImageAdditionResult,
                                                 error -> {
                                                     Log.e(getClass().getName(), error.getMessage(), error);
                                                 }
                                      );
        compositeDisposable.add(disposable);
    }

    private void processImageAdditionResult(Pair<Integer, ImageData> imageAdditionResult) {
        Integer errorCode = imageAdditionResult.getLeft();
        if (errorCode != null) {
            _errorCode.postValue(errorCode);
            return;
        }
        List<ImageData> oldImages = images.getValue();
        List<ImageData> newImages;
        if (oldImages == null) {
            newImages = new ArrayList<>();
        } else {
            newImages = new ArrayList<>(oldImages);
        }
        newImages.add(imageAdditionResult.getRight());
        _images.postValue(newImages);
    }

    @UiThread
    @Override
    public void onDeleteImage(int position) {
        List<ImageData> imagesValue = images.getValue();
        if (imagesValue == null) {
            return;
        }
        if (position < imagesValue.size()) {
            List<ImageData> newImages = new ArrayList<>(imagesValue);
            newImages.remove(position);
            _images.postValue(newImages);
        }
    }
}
