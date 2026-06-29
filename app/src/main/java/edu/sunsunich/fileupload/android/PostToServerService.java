package edu.sunsunich.fileupload.android;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleService;
import edu.sunsunich.common.Globals;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.di.DependencyInjection;
import edu.sunsunich.fileupload.logic.FileUploadDTO;
import edu.sunsunich.fileupload.logic.FileUploader;
import edu.sunsunich.fileupload.logic.UploadResultTDO;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PostToServerService extends LifecycleService {

    public static final String CHANNEL_ID = "PostToServerService";
    public static final String START_FOREGROUND_ACTION = "PostToServerServiceStart";
    public static final String STOP_FOREGROUND_ACTION = "PostToServerServiceStop";
    public static final String POST_TO_SERVICE_INPUT_KEY = "FileUploadDTO";
    public static final String POST_TO_SERVICE_RESULT_KEY = "UploadResultTDO";

    private static final int POST_TO_SERVER_NOTIFICATION_ID = 1;

    private final FileUploader fileUploader = DependencyInjection.getInstance().getFileUploader();

    @Nullable
    private FileUploadDTO currentFileUploadDTO = null;

    private final FileUploader.UploadListener uploadListener = new FileUploader.UploadListener() {
        @Override
        public void onProgress(double progressPercent) {
            reportProgress(progressPercent);
        }

        @Override
        public void onUploadFinished(UploadResultTDO result) {
            reportResult(currentFileUploadDTO, result);
        }
    };

    @Nullable
    @Override
    public IBinder onBind(@NotNull Intent intent) {
        return super.onBind(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        fileUploader.addListener(uploadListener);
    }

    @Override
    public void onDestroy() {
        fileUploader.removeListener(uploadListener);
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent.getAction();
        Log.d("Foreground", "onStartCommand action=" + action);
        if (STOP_FOREGROUND_ACTION.equals(action)) {
            stopSelf();
        } else if (START_FOREGROUND_ACTION.equals(action)) {
            FileUploadDTO fileUploadDTO;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                fileUploadDTO = intent.getSerializableExtra(POST_TO_SERVICE_INPUT_KEY, FileUploadDTO.class);
            } else {
                fileUploadDTO = (FileUploadDTO) intent.getSerializableExtra(POST_TO_SERVICE_INPUT_KEY);
            }
            if (fileUploadDTO == null) {
                stopSelf();
            } else {
                currentFileUploadDTO = fileUploadDTO;
                Notification notification = getNotification(getString(R.string.upload_progress_header),
                                                            getString(R.string.upload_progress_text),
                                                            createDefaultNotificationIntent(fileUploadDTO)
                );
                int foregroundServiceType;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // mandatory FGS type
                    foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC;
                } else {
                    foregroundServiceType = POST_TO_SERVER_NOTIFICATION_ID;
                }
                ServiceCompat.startForeground(
                        this, // service
                        POST_TO_SERVER_NOTIFICATION_ID, // notification ID
                        notification, // actual notification to display
                        foregroundServiceType
                );
            }
        }

        return super.onStartCommand(intent, flags, startId);
    }

    private void reportProgress(double progressPercent) {
        Notification taskInProgress = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.file_upload_in_progress))
                .setContentText(getString(R.string.progress_complete, (int)progressPercent))
                .setSmallIcon(android.R.drawable.ic_menu_upload)
                .setColor(ContextCompat.getColor(this, R.color.negative))
                .setProgress(Globals.HUNDRED, (int) progressPercent, false)
                .build();
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.notify(POST_TO_SERVER_NOTIFICATION_ID, taskInProgress);
    }

    private void reportResult(FileUploadDTO fileUploadDTO, UploadResultTDO uploadResultTDO) {
        if (fileUploadDTO == null || !fileUploadDTO.requestId.equals(uploadResultTDO.requestId)) {
            return;
        }
        String header = "";
        String notificationText = "";
        switch (uploadResultTDO.uploadState){
            case IN_PROGRESS:
                return;
            case SUCCESS:
                header = getString(R.string.upload_success_header);
                notificationText = getString(R.string.upload_success_text);
                break;
            case ERROR:
                Log.e(getClass().getName(), "error code:" + uploadResultTDO.errorCode);
                header = getString(R.string.upload_failure_header);
                notificationText = uploadResultTDO.errorCode;
                break;
        }

        Intent notificationIntent = createDefaultNotificationIntent(fileUploadDTO);
        notificationIntent.putExtra(POST_TO_SERVICE_RESULT_KEY, uploadResultTDO);
        Notification notification = getNotification(header, notificationText, notificationIntent);
        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(POST_TO_SERVER_NOTIFICATION_ID, notification);
    }

    private Notification getNotification(String header,
                                         String notificationText,
                                         Intent notificationIntent) {
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(header)
                .setContentText(notificationText)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .build();
    }

    private Intent createDefaultNotificationIntent(FileUploadDTO fileUploadDTO) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(POST_TO_SERVICE_INPUT_KEY, fileUploadDTO);
        return intent;
    }
}
