package edu.sunsunich.fileupload.android;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import edu.sunsunich.fileupload.R;
import edu.sunsunich.fileupload.android.filechooser.FileAdditionFragment;
import edu.sunsunich.fileupload.databinding.MainActivityBinding;


public class MainActivity extends AppCompatActivity {

    private MainActivityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.main_activity);
        replaceFragment(this, FileAdditionFragment.newInstance());
    }

    public static void replaceFragment(FragmentActivity activity, Fragment fragment) {
        activity.getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commitNow();
    }

    public static void reportError(FragmentActivity activity, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.error_header);
        builder.setMessage(message);
        builder.setPositiveButton(android.R.string.ok, (dialog, arg1) -> dialog.dismiss());
        builder.setCancelable(false);
        AlertDialog myAlertDialog = builder.create();
        myAlertDialog.show();
    }

    public static void reportSuccess(FragmentActivity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(R.string.upload_success_header);
        builder.setPositiveButton(android.R.string.ok, (dialog, arg1) -> dialog.dismiss());
        builder.setCancelable(false);
        AlertDialog myAlertDialog = builder.create();
        myAlertDialog.show();
    }
}