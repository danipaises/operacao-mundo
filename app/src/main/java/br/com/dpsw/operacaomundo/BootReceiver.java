package br.com.dpsw.operacaomundo;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {public void onReceive(Context c,Intent i){DailyReminder.schedule(c);}}
