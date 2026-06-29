package edu.sunsunich.fileupload.android.filechooser;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.android.MainActivity;
import edu.sunsunich.fileupload.android.PostToServerService;
import edu.sunsunich.fileupload.databinding.FileAdditionFragmentBinding;
import edu.sunsunich.fileupload.logic.FileUploadDTO;
import edu.sunsunich.fileupload.logic.UploadResultTDO;

import java.io.File;

public class FileAdditionFragment extends Fragment {

    private FileAdditionFragmentBinding binding;
    private ImagesAdapter imagesAdapter;

    private FileAdditionViewModel fileAdditionViewModel;

    private final ActivityResultLauncher<Intent> takePhotoActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        fileAdditionViewModel.onPhotoTaken();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> pickPhotoActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Intent data = result.getData();
                    if (result.getResultCode() == Activity.RESULT_OK && data != null && data.getData() != null) {
                        Uri selectedImageUri = data.getData();
                        fileAdditionViewModel.onPickFileFromDisk(selectedImageUri);
                    }
                }
            });

    public static FileAdditionFragment newInstance() {
        return new FileAdditionFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        fileAdditionViewModel = new ViewModelProvider(requireActivity()).get(FileAdditionViewModel.class);

        binding = DataBindingUtil.inflate(inflater, R.layout.file_addition_fragment, container, false);

        binding.images.setLayoutManager(new LinearLayoutManager(requireContext()));
        imagesAdapter = new ImagesAdapter(fileAdditionViewModel);
        binding.images.setAdapter(imagesAdapter);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        FragmentActivity activity = requireActivity();
        LifecycleOwner lifecycleOwner = this;

        activity.getOnBackPressedDispatcher().addCallback(
                lifecycleOwner, new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        UploadResultTDO upload = fileAdditionViewModel.uploadResultLiveData.getValue();
                        if (upload == null || upload.uploadState != UploadResultTDO.State.IN_PROGRESS) {
                            activity.finish();
                        }
                    }
                }
        );

        fileAdditionViewModel.errorCode.observe(lifecycleOwner, errorCode -> {
            MainActivity.reportError(activity, getString(errorCode));
        });

        fileAdditionViewModel.tmpImageFile.observe(lifecycleOwner, this::dispatchTakePictureIntent);

        fileAdditionViewModel.images.observe(lifecycleOwner, images -> {
            imagesAdapter.clear();
            for (ImageData image : images) {
                imagesAdapter.addImage(image.thumbnail);
            }
            binding.images.scrollToPosition(imagesAdapter.getItemCount() - 1);
        });

        fileAdditionViewModel.uploadResultLiveData.observe(lifecycleOwner, result -> {
            switch (result.uploadState) {
                case IN_PROGRESS:
                    toggleLoader(true);
                    break;
                case SUCCESS:
                    stopUpload();
                    MainActivity.reportSuccess(requireActivity());
                    break;
                case ERROR:
                    stopUpload();
                    String errorMessage = result.errorCode;
                    MainActivity.reportError(requireActivity(), errorMessage);
                    break;
            }
        });
        setupButtons();
        fileAdditionViewModel.initViewData(getThumbnailWidth());
    }

    private void stopUpload() {
        toggleLoader(false);
        Intent serviceIntent = new Intent(requireContext(), PostToServerService.class);
        requireActivity().stopService(serviceIntent);
      //  serviceIntent.setAction(PostToServerService.STOP_FOREGROUND_ACTION);
       // ContextCompat.startForegroundService(requireContext(), serviceIntent);
    }

    private void setupButtons() {
        binding.bntBack.setOnClickListener((v) -> getParentFragmentManager().popBackStackImmediate());

        binding.bntRegister.setOnClickListener((v) -> {
            FileUploadDTO fileUploadDTO = fileAdditionViewModel.onSubmit();
            if (fileUploadDTO != null) {
                toggleLoader(true);
                Intent serviceIntent = new Intent(requireContext(), PostToServerService.class);
                serviceIntent.putExtra(PostToServerService.POST_TO_SERVICE_INPUT_KEY, fileUploadDTO);
                serviceIntent.setAction(PostToServerService.START_FOREGROUND_ACTION);
                ContextCompat.startForegroundService(requireContext(), serviceIntent);
            }
        });

        binding.addImage.setOnClickListener((v) -> {
            FragmentActivity context = requireActivity();
            final Dialog dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.image_select_dialog);
            Button fromCamera = dialog.findViewById(R.id.btn1);
            fromCamera.setOnClickListener(v12 -> {
                fileAdditionViewModel.onTakePhoto();
                dialog.dismiss();
            });
            Button fromGallery = dialog.findViewById(R.id.btn2);
            fromGallery.setOnClickListener(v1 -> {
                Intent photoPickerIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                pickPhotoActivityResultLauncher.launch(photoPickerIntent);
                dialog.dismiss();
            });
            dialog.findViewById(R.id.cancel).setOnClickListener(v13 -> dialog.dismiss());
            dialog.show();
        });
    }

    private void dispatchTakePictureIntent(File photoFile) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        Uri photoURI = FileProvider.getUriForFile(requireContext(),
                                                  "edu.sunsunich.fileupload.android.fileprovider",
                                                  photoFile);
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
        takePhotoActivityResultLauncher.launch(takePictureIntent);
    }


    private int getThumbnailWidth() {
        Context context = requireContext();
        return (int) ((double) binding.images.getWidth() / 1.5d)
               - context.getDrawable(R.drawable.button_delete).getIntrinsicWidth()
               - (int) (context.getResources().getDimension(R.dimen.checkbox_text_padding) * 2);
    }

    private void toggleLoader(boolean visible) {
        if (visible) {
            binding.loadingPanel.setVisibility(View.VISIBLE);
            binding.controlsPanel.setVisibility(View.GONE);
        } else {
            binding.loadingPanel.setVisibility(View.GONE);
            binding.controlsPanel.setVisibility(View.VISIBLE);
        }
    }
}
