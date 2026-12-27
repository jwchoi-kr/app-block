package kr.jwchoi.appblock;

import android.content.*;
import android.os.SystemClock;
import java.util.*;

final class Rules {
    private final SharedPreferences store;
    private final ForegroundWait wait=new ForegroundWait();
    Rules(Context c) {
        store = BlockService.prefs(c);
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
            if (apps.add(pkg)) editor.remove("requested:"+pkg).putString(pkg,names.get(pkg)).putString("plan:"+pkg,plan.encode()).remove("until:"+pkg).remove("pending:"+pkg);
        }
        editor.putStringSet("blocked",apps).apply();
    }
    boolean requested(String pkg){
        // Old versions saved a deadline. Preserve the request, never the elapsed time.
        return store.contains("requested:"+pkg)||store.contains("until:"+pkg);
    }
    void interruptWait(){wait.reset();}
    long remaining(boolean focused){
        return wait.remaining(SystemClock.uptimeMillis(),focused);
    }
    Schedule plan(String pkg){
        return Schedule.decode(store.getString("plan:"+pkg,""));
    }
    boolean changing(String pkg){return store.contains("pending:"+pkg);}
    Schedule proposed(String pkg){return Schedule.decode(store.getString("pending:"+pkg,""));}
    private SharedPreferences.Editor clearWait(String pkg){
        interruptWait();
        return store.edit().remove("requested:"+pkg).remove("until:"+pkg).remove("boot:"+pkg).remove("pending:"+pkg);
    }
    void applyChange(String pkg,Schedule next){
        if(!all().contains(pkg)||requested(pkg))return;
        SharedPreferences.Editor edit=clearWait(pkg);
        if(next!=null && !next.reduces(plan(pkg))){
            edit.putString("plan:"+pkg,next.encode());
        }else{
            if(next!=null)edit.putString("pending:"+pkg,next.encode());
            edit.putBoolean("requested:"+pkg,true);
        }
        edit.apply();
    }
    void cancel(String pkg){clearWait(pkg).apply();}
    boolean confirm(String pkg,boolean focused){
        if(!requested(pkg)||remaining(focused)!=0)return false;
        SharedPreferences.Editor edit=clearWait(pkg);
        if(changing(pkg)){
            edit.putString("plan:"+pkg,proposed(pkg).encode());
        }else{
            Set<String> apps=all();
            apps.remove(pkg);
            edit.putStringSet("blocked",apps).remove(pkg).remove("plan:"+pkg);
        }
        edit.apply();
        return true;
    }
}
