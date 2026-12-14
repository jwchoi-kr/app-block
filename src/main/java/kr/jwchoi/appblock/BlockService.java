package kr.jwchoi.appblock;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.os.*;
import android.view.accessibility.AccessibilityEvent;
import java.time.LocalDateTime;
import java.util.*;

public class BlockService extends AccessibilityService {
    static final String NAVER = "com.nhn.android.webtoon";
    static SharedPreferences prefs(Context c) {return c.getSharedPreferences("rules", MODE_PRIVATE);}
    private final Map<String,Schedule> plans=new HashMap<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private String foreground;
    private boolean registered;
    private final SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{
        if(key==null||key.equals("blocked")||key.startsWith("plan:"))refresh();
    };
    private final BroadcastReceiver receiver=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent intent){reschedule();}
    };
    private final Runnable boundary=this::reschedule;
    @Override protected void onServiceConnected(){
        prefs(this).registerOnSharedPreferenceChangeListener(listener);
        if(!registered){
            IntentFilter f=new IntentFilter(Intent.ACTION_TIME_CHANGED);
            f.addAction(Intent.ACTION_TIMEZONE_CHANGED);
            f.addAction(Intent.ACTION_SCREEN_ON);
            f.addAction(Intent.ACTION_USER_PRESENT);
            f.addAction(Intent.ACTION_SCREEN_OFF);
            registerReceiver(receiver,f);
            registered=true;
        }
        refresh();
    }
    private void refresh(){
        Rules rules=new Rules(this);
        plans.clear();
        for(String pkg:rules.all())plans.put(pkg,rules.plan(pkg));
        android.accessibilityservice.AccessibilityServiceInfo info=getServiceInfo();
        if(info==null)return;
        // While schedules exist, observe transitions away from a target as well.
        info.packageNames=plans.values().stream().anyMatch(p->!p.always())?null:
            plans.isEmpty()?new String[]{getPackageName()}:plans.keySet().toArray(new String[0]);
        setServiceInfo(info);
        foreground=null;
        handler.removeCallbacks(boundary);
    }
    private void reschedule(){
        handler.removeCallbacks(boundary);
        Schedule plan=plans.get(foreground);
        if(plan==null||!getSystemService(PowerManager.class).isInteractive())return;
        if(plan.active(LocalDateTime.now())){
            if(performGlobalAction(GLOBAL_ACTION_HOME))foreground=null;
        }else{
            handler.postDelayed(boundary,60000-System.currentTimeMillis()%60000+30);
        }
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||event.getPackageName()==null)return;
        String pkg=event.getPackageName().toString();
        foreground=plans.containsKey(pkg)?pkg:null;
        reschedule();
    }
    @Override public void onInterrupt(){}
    @Override public void onDestroy(){
        handler.removeCallbacks(boundary);
        if(registered)unregisterReceiver(receiver);
        prefs(this).unregisterOnSharedPreferenceChangeListener(listener);
        super.onDestroy();
    }
}
