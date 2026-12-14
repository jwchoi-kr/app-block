package kr.jwchoi.appblock;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class SchedulePage extends Preferences {
    private String pkg,name;
    private final Map<String,String> adding=new LinkedHashMap<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Rules rules;
    private Schedule plan;
    private int editing;
    private TextView timer;
    private static final int RED=0xffffaaa2;

    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        rules=rules();
        Bundle apps=getIntent().getBundleExtra("apps");
        if(apps!=null)for(String k:apps.keySet())adding.put(k,apps.getString(k));
        pkg=adding.isEmpty()?getIntent().getStringExtra("pkg"):adding.keySet().iterator().next();
        if(pkg==null||adding.isEmpty()&&!rules.all().contains(pkg)){finish();return;}
        name=adding.isEmpty()?rules.label(pkg):adding.get(pkg);
        try{name=getPackageManager().getApplicationInfo(pkg,0).loadLabel(getPackageManager()).toString();}
        catch(PackageManager.NameNotFoundException ignored){}
        if(adding.size()>1)name+=" 외 "+(adding.size()-1)+"개";
        editing=saved==null?-1:saved.getInt("index",-1);
        plan=adding.isEmpty()?rules.plan(pkg):Schedule.decode(saved==null?"":saved.getString("draft",""));
        render();
        if(rules.remaining(pkg)>=0)waiting();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putInt("index",editing);
        if(plan!=null)out.putString("draft",plan.encode());
    }
    @Override protected void onDestroy(){
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
    private ImageView icon(){
        ImageView icon=new ImageView(this);
        try{icon.setImageDrawable(getPackageManager().getApplicationIcon(pkg));}
        catch(PackageManager.NameNotFoundException e){icon.setImageResource(R.drawable.ic_ban);}
        return icon;
    }
    private void render(){
        startPage();
        bar(body,"차단 설정");
        LinearLayout header=box(false);
        place(body,header,-1,-2,4,30,0);
        place(header,icon(),48,48,0,0,0);
        TextView title=text(name,23,TEXT,700);
        title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        place(header,title,0,-2,16,0,1);
        LinearLayout mode=box(false);
        mode.setPadding(dp(5),dp(5),dp(5),dp(5));
        mode.setBackground(round(PANEL,17));
        place(body,mode,-1,-2,0,36,0);
        for(boolean always:new boolean[]{true,false}){
            boolean chosen=always==plan.always();
            TextView tab=text(always?"항상 차단":"시간대별 차단",16,chosen?MINT:MUTED,chosen?700:500);
            tab.setGravity(Gravity.CENTER);
            tab.setSelected(chosen);
            if(chosen)tab.setBackground(round(0xff294440,13));
            click(tab,()->{
                if(chosen||pending())return;
                if(always)change(Schedule.ALWAYS);else edit(-1);
            });
            place(mode,tab,0,44,0,0,1);
        }
        if(!plan.always()){
            place(body,text("차단 시간대",17,TEXT,700),-1,-2,4,44,0);
            LinearLayout card=box(true);
            card.setBackground(round(PANEL,20));
            place(body,card,-1,-2,0,20,0);
            for(int j=0;j<plan.slots.size();j++){
                int index=j;
                Schedule.Slot slot=plan.slots.get(j);
                LinearLayout row=box(false),labels=box(true);
                row.setPadding(dp(18),dp(14),dp(18),dp(14));
                row.setMinimumHeight(dp(90));
                place(card,row,-1,-2,0,0,0);
                place(row,labels,0,-2,0,0,1);
                LinearLayout range=box(false);
                labels.addView(range);
                range.addView(text(Schedule.time(slot.start)+"  →  "+Schedule.time(slot.end),20,TEXT,600));
                if(slot.end<slot.start)place(range,text("다음 날",13,MINT,500),-2,-2,10,0,0);
                place(labels,text(slot.weekdays(),14,MUTED,500),-1,-2,0,6,0);
                place(row,glyph(R.drawable.ic_next,MUTED,18),18,18,0,0,0);
                click(row,()->{if(!pending())edit(index);});
                divider(card,18);
            }
            TextView add=button("＋  시간대 추가",0,MINT,()->{if(!pending())edit(-1);});
            add.setTextSize(16);
            place(card,add,-1,64,0,0,0);
        }
        if(!adding.isEmpty()){
            footer("앱 "+adding.size()+"개 추가",()->{rules.add(adding,plan);setResult(RESULT_OK);finish();});
        }else if(rules.remaining(pkg)>=0){
            footer(rules.changing(pkg)?"변경 신청 확인":"해제 신청 확인",this::waiting);
        }else{
            TextView remove=footer("차단 해제",()->review(null));
            remove.setBackground(null);remove.setTextColor(RED);remove.setTextSize(16);
        }
    }
    private boolean pending(){
        if(rules.remaining(pkg)<0)return false;
        waiting();
        return true;
    }
    private void edit(int index){
        editing=index;
        Intent intent=new Intent(this,EditPage.class);
        if(index>=0){
            Schedule.Slot s=plan.slots.get(index);
            intent.putExtra("existing",true).putExtra("days",s.days).putExtra("start",s.start).putExtra("end",s.end);
        }else intent.putExtra("existing",false);
        startActivityForResult(intent,1);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=1||result!=RESULT_OK||data==null)return;
        List<Schedule.Slot> slots=new ArrayList<>(plan.slots);
        if(data.getBooleanExtra("delete",false)){
            slots.remove(editing);
            if(slots.isEmpty()&&adding.isEmpty()){review(null);return;}
        }else{
            Schedule.Slot s=new Schedule.Slot(data.getIntExtra("days",0),data.getIntExtra("start",0),data.getIntExtra("end",0));
            if(editing<0)slots.add(s);else slots.set(editing,s);
        }
        change(new Schedule(slots));
    }
    private void change(Schedule next){
        if(adding.isEmpty()){
            if(pending())return;
            if(next.reduces(plan)){review(next);return;}
            rules.applyChange(pkg,next);
        }
        plan=next;
        render();
    }
    private void line(LinearLayout panel,String value,int size,int color,int top){
        TextView label=text(value,size,color,size>=19?700:500);
        label.setGravity(Gravity.CENTER);
        place(panel,label,-1,-2,0,top,0);
    }
    private String summary(Schedule next){
        if(next.slots.size()==plan.slots.size()){
            for(int i=0;i<next.slots.size();i++){
                Schedule.Slot a=plan.slots.get(i),b=next.slots.get(i);
                if(a.days==b.days&&a.start==b.start&&a.end!=b.end)
                    return "종료 시간    "+Schedule.time(a.end)+"  →  "+Schedule.time(b.end);
                if(a.days==b.days&&a.end==b.end&&a.start!=b.start)
                    return "시작 시간    "+Schedule.time(a.start)+"  →  "+Schedule.time(b.start);
            }
        }
        StringJoiner lines=new StringJoiner("\n");
        for(Schedule.Slot s:next.slots)lines.add(s.weekdays()+"   "+s.range());
        return lines.toString();
    }
    private void review(Schedule next){
        LinearLayout panel=sheet();
        place(panel,icon(),48,48,0,26,0);
        line(panel,next==null?name:"차단 시간을 줄일까요?",21,TEXT,14);
        if(next!=null)line(panel,summary(next),16,TEXT,18);
        line(panel,next==null?"신청 후 10분이 지나면 해제할 수 있어요.":"10분 후 직접 확정하면 적용됩니다.",15,MUTED,20);
        options(panel,button(next==null?"차단 해제 신청":"변경 신청",MINT,INK,()->{
            rules.applyChange(pkg,next);
            dialog.dismiss();
            render();
            waiting();
        }),"취소",()->dialog.dismiss());
    }
    private void waiting(){
        handler.removeCallbacksAndMessages(null);
        long left=rules.remaining(pkg);
        if(left<0)return;
        boolean modify=rules.changing(pkg);
        LinearLayout panel=sheet();
        place(panel,icon(),44,44,0,26,0);
        line(panel,modify?(left>0?"변경 대기 중":"변경을 적용할까요?"):name,21,TEXT,14);
        if(modify)line(panel,summary(rules.proposed(pkg)),16,TEXT,16);
        if(left>0){
            timer=text("",46,MINT,700);
            timer.setFontFeatureSettings("tnum");
            place(panel,timer,-2,-2,0,10,0);
            line(panel,modify?"확정 전까지 기존 시간이 유지됩니다.":"남은 시간 동안 계속 차단됩니다.",14,MUTED,12);
            options(panel,button(modify?"변경 신청 취소":"해제 신청 취소",0xff2a363a,TEXT,this::cancel),"닫기",()->dialog.dismiss());
            android.app.Dialog current=dialog;
            current.setOnDismissListener(d->{if(dialog==current)handler.removeCallbacksAndMessages(null);});
            updateClock();
        }else{
            if(!modify)line(panel,"10분이 지났어요. 차단을 해제할까요?",15,MUTED,18);
            options(panel,button(modify?"변경 확정":"차단 해제",0xff432b2c,RED,()->{
                rules.confirm(pkg);dialog.dismiss();finish();
            }),modify?"기존 시간 유지":"계속 차단하기",this::cancel);
        }
    }
    private void updateClock(){
        long ms=rules.remaining(pkg);
        if(ms<=0){waiting();return;}
        long s=(ms+999)/1000;
        timer.setText(String.format(Locale.ROOT,"%02d:%02d",s/60,s%60));
        handler.postDelayed(this::updateClock,(ms-1)%1000+1);
    }
    private void cancel(){
        rules.cancel(pkg);
        dialog.dismiss();
        render();
    }
}
