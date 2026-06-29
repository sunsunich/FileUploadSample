package edu.sunsunich.fileupload.android;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.graphics.Color;
import android.os.Build;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.di.DependencyInjection;

public class MainApplication extends Application {

    private static MainApplication context;

    public static MainApplication getAppContext() {
        return MainApplication.context;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        DependencyInjection.getInstance();
        MainApplication.context = this;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelName = getString(R.string.upload_progress_header);
            NotificationChannel channel = new NotificationChannel(
                    PostToServerService.CHANNEL_ID,
                    channelName,
                    NotificationManager.IMPORTANCE_MAX
            );
            channel.setDescription(channelName);
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);

        }
    }
}
