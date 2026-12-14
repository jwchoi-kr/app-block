package kr.jwchoi.appblock;

import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Preferences {
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final Map<String,TextView> countdowns=new HashMap<>();
    private Rules rules;
    private java.time.LocalDateTime rendered;
    private boolean offerProtection;
    private boolean lastEnabled;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        rules=rules();
        if(saved!=null){
            offerProtection=saved.getBoolean("offer");
        }
    }
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);
        state.putBoolean("offer",offerProtection);
    }
    @Override protected void onResume(){
        super.onResume();
        render();
        tick();
    }
    @Override protected void onPause(){
        timer.removeCallbacksAndMessages(null);
        super.onPause();
    }
    private String duration(long ms){
        long seconds=(ms+999)/1000;
        return String.format(Locale.US,"%02d:%02d",seconds/60,seconds%60);
    }
    private void tick(){
        if(enabled()!=lastEnabled || !minute().equals(rendered))render();
        if(offerProtection && lastEnabled){
            offerProtection=false;
            if(!protectedApp() && (dialog==null||!dialog.isShowing())) permission(true);
        }
        for(Map.Entry<String,TextView> e:countdowns.entrySet()){
            long left=rules.remaining(e.getKey());
            e.getValue().setText(waitLabel(e.getKey(),left));
        }
        timer.postDelayed(this::tick,1000);
    }
    private String waitLabel(String pkg,long left){
        String action=rules.changing(pkg)?"변경":"해제";
        return left==0?action+" 가능":action+"까지 "+duration(left);
    }
    private java.time.LocalDateTime minute(){
        return java.time.LocalDateTime.now().withSecond(0).withNano(0);
    }
    private class Target {
        Schedule plan;
        String pkg,name;
        Drawable icon;
        Target(String id){
            pkg=id;
            plan=rules.plan(pkg);
            name=rules.label(id);
            PackageManager pm=getPackageManager();
            try {
                ApplicationInfo info=pm.getApplicationInfo(id,0);
                name=info.loadLabel(pm).toString();
                icon=info.loadIcon(pm);
            } catch(PackageManager.NameNotFoundException ignored){}
        }
        ImageView image(){
            ImageView v=new ImageView(MainActivity.this);
            if(icon!=null)v.setImageDrawable(icon);
            else {v.setImageResource(R.drawable.ic_ban);v.setColorFilter(MUTED);v.setPadding(dp(9),dp(9),dp(9),dp(9));v.setBackground(round(LINE,12));}
            return v;
        }
    }
    private void render(){
        lastEnabled=enabled();
        boolean admin=protectedApp();
        int scrollY=body==null?0:((View)body.getParent()).getScrollY();
        startPage();
        countdowns.clear();
        List<Target> apps=new ArrayList<>();
        for(String pkg:rules.all())apps.add(new Target(pkg));
        apps.sort((a,b)->a.name.compareToIgnoreCase(b.name));
        rendered=minute();
        boolean active=lastEnabled&&apps.stream().anyMatch(a->a.icon!=null && a.plan.active(rendered));
        boolean dense=apps.size()>1;
        LinearLayout header=box(false);
        place(body,header,-1,64,0,4,0);
        place(header,text("앱 차단",21,TEXT,700),0,-2,2,0,1);
        ImageView settings=glyph(R.drawable.ic_gear,TEXT,24);
        settings.setPadding(dp(12),dp(12),dp(12),dp(12));
        settings.setContentDescription("설정");
        click(settings,()->startActivity(new Intent(this,SettingsPage.class)));
        place(header,settings,48,48,0,0,0);
        FrameLayout dial=new FrameLayout(this);
        place(body,dial,-1,dense?156:196,0,dense?0:20,0);
        dial.addView(new Emblem(this,active),-1,-1);
        TextView status=text(!lastEnabled?"차단 꺼짐":active?"차단 중":"차단 대기",dense?20:23,TEXT,700);
        status.setGravity(Gravity.CENTER);
        status.setTranslationY(dp(dense?24:30));
        dial.addView(status,-1,-1);
        LinearLayout lock=box(false);
        lock.setGravity(Gravity.CENTER);
        place(body,lock,-1,48,0,5,0);
        place(lock,glyph(R.drawable.ic_lock,MUTED,14),14,14,0,0,0);
        place(lock,text(admin?"삭제 보호 켜짐":"삭제 보호 꺼짐",14,MUTED,500),-2,-2,6,0,0);
        click(lock,()->{if(admin)startActivity(new Intent(this,SettingsPage.class));else permission(true);});
        List<Target> always=new ArrayList<>(),scheduled=new ArrayList<>();
        for(Target a:apps)(a.plan.always()?always:scheduled).add(a);
        if(!always.isEmpty()||apps.isEmpty())section(apps.isEmpty()?"차단 목록":"항상 차단",always,dense?6:42);
        if(!scheduled.isEmpty())section("시간대별 차단",scheduled,always.isEmpty()?10:16);
        if(lastEnabled)footer("＋  앱 추가",this::pick);
        else footer("차단 시작하기",()->{offerProtection=true;permission(false);});
        if(scrollY>0)((View)body.getParent()).post(()->((View)body.getParent()).scrollTo(0,scrollY));
    }
    private void section(String heading,List<Target> apps,int gap){
        LinearLayout head=box(false);
        place(body,head,-1,32,2,gap,0);
        head.addView(text(heading,17,TEXT,700));
        place(head,text(""+apps.size(),16,apps.isEmpty()?MUTED:MINT,600),-2,-2,10,0,0);
        LinearLayout list=box(true);
        place(body,list,-1,-2,0,10,0);
        list.setBackground(round(PANEL,20));
        for(Target app:apps){
            if(list.getChildCount()>0)divider(list,72);
            LinearLayout row=box(false),labels=box(true);
            row.setPadding(dp(16),dp(12),dp(18),dp(12));
            row.setMinimumHeight(dp(73));
            place(list,row,-1,-2,0,0,0);
            place(row,app.image(),42,42,0,0,0);
            place(row,labels,0,-2,14,0,1);
            TextView name=text(app.name,17,TEXT,600);
            name.setSingleLine();
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            labels.addView(name);
            long left=rules.remaining(app.pkg);
            if(left>=0){
                TextView time=text(waitLabel(app.pkg,left),13,MINT,500);
                countdowns.put(app.pkg,time);
                labels.addView(time);
            } else if(app.icon==null)labels.addView(text("재설치 시 자동 차단",13,MUTED,500));
            else if(!app.plan.always()){
                boolean on=lastEnabled && app.plan.active(rendered);
                labels.addView(text(lastEnabled?app.plan.status(rendered):"차단 꺼짐",13,on?MINT:MUTED,500));
            }
            place(row,glyph(R.drawable.ic_next,MUTED,18),18,18,8,0,0);
            click(row,()->startActivity(new Intent(this,SchedulePage.class).putExtra("pkg",app.pkg)));
        }
        if(apps.isEmpty()){
            android.graphics.drawable.GradientDrawable border=round(0,20);
            border.setStroke(dp(1),LINE);
            list.setBackground(border);
            TextView empty=text("차단할 앱을 추가하세요",15,MUTED,500);
            empty.setGravity(Gravity.CENTER);
            place(list,empty,-1,78,0,0,0);
            click(list,this::pick);
        }
    }
    private void pick(){startActivity(new Intent(this,Picker.class));}
}
