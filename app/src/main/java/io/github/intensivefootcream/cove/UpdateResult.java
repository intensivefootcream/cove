package io.github.intensivefootcream.cove;

import android.content.*;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

/** Only the explicit PackageInstaller callback can deliver a result here. */
public final class UpdateResult extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent result) {
        int status=result.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
        if(status==PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent approve=result.getParcelableExtra(Intent.EXTRA_INTENT);
            if(approve!=null) {
                try {
                    context.startActivity(approve.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    return;
                }catch(RuntimeException ignored){}
            }
        }
        if(status!=PackageInstaller.STATUS_SUCCESS)
            Toast.makeText(context,"Update not installed. Retry in Cove settings.",Toast.LENGTH_LONG).show();
    }
}
