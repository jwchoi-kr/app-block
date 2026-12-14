package kr.jwchoi.appblock;

import android.content.*;
import android.os.SystemClock;
import android.provider.Settings;
import java.util.*;

final class Rules {
    static final long WAIT = 600_000L;
    private final SharedPreferences store;
    private final int boot;
    Rules(Context c) {
        store = BlockService.prefs(c);
        boot = Settings.Global.getInt(c.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
    }
    Set<String> all() {
        return new TreeSet<>(store.getStringSet("blocked", Collections.singleton(BlockService.NAVER)));
    }
    String label(String pkg) {
        return store.getString(pkg, pkg.equals(BlockService.NAVER) ? "네이버웹툰" : pkg);
    }
    void add(Map<String,String> names,Schedule plan) {
        Set<String> apps=all();
        SharedPreferences.Editor editor=store.edit();
        for (String pkg:names.keySet()) {
            if (apps.add(pkg)) editor.putString(pkg,names.get(pkg)).putString("plan:"+pkg,plan.encode()).remove("until:"+pkg).remove("pending:"+pkg);
        }
        editor.putStringSet("blocked",apps).apply();
    }
    // Monotonic time includes sleep and cannot be advanced by changing the wall clock.
    long remaining(String pkg) {
        long end=store.getLong("until:"+pkg,-1);
        if (end<0) return -1;
        if (store.getInt("boot:"+pkg,-1)!=boot) end=WAIT;
        return Math.max(0,end-SystemClock.elapsedRealtime());
    }
    Schedule plan(String pkg){
        return Schedule.decode(store.getString("plan:"+pkg,""));
    }
    boolean changing(String pkg){return store.contains("pending:"+pkg);}
    Schedule proposed(String pkg){return Schedule.decode(store.getString("pending:"+pkg,""));}
    private SharedPreferences.Editor clearWait(String pkg){
        return store.edit().remove("until:"+pkg).remove("boot:"+pkg).remove("pending:"+pkg);
    }
    void applyChange(String pkg,Schedule next){
        if(!all().contains(pkg)||remaining(pkg)>=0)return;
        SharedPreferences.Editor edit=clearWait(pkg);
        if(next!=null && !next.reduces(plan(pkg))){
            edit.putString("plan:"+pkg,next.encode());
        }else{
            if(next!=null)edit.putString("pending:"+pkg,next.encode());
            edit.putLong("until:"+pkg,SystemClock.elapsedRealtime()+WAIT).putInt("boot:"+pkg,boot);
        }
        edit.apply();
    }
    void cancel(String pkg){clearWait(pkg).apply();}
    void confirm(String pkg){
        if(remaining(pkg)!=0)return;
        SharedPreferences.Editor edit=clearWait(pkg);
        if(changing(pkg)){
            edit.putString("plan:"+pkg,proposed(pkg).encode());
        }else{
            Set<String> apps=all();
            apps.remove(pkg);
            edit.putStringSet("blocked",apps).remove(pkg).remove("plan:"+pkg);
        }
        edit.apply();
    }
}
