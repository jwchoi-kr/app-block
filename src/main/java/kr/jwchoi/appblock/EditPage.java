package kr.jwchoi.appblock;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.Locale;

public class EditPage extends Preferences {
    private int days,start,end;
    private final TextView[] weekdays=new TextView[7];
    private TextView from,to,overnight;
    private Switch allDay;

    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        Bundle data=saved==null?getIntent().getExtras():saved;
        days=data.getInt("days",127);
        start=data.getInt("start",600);
        end=data.getInt("end",1080);
        boolean fullDay=data.getBoolean("allDay",end==Schedule.DAY);
        if(end==Schedule.DAY){start=600;end=1080;}
        startPage();
        bar(body,"시간대 편집");
        place(body,text("반복 요일",15,MUTED,600),-1,-2,4,40,0);
        LinearLayout row=box(false);
        place(body,row,-1,48,0,16,0);
        for(int i=0;i<7;i++){
            final int bit=1<<i;
            TextView day=text(Schedule.DAYS.substring(i,i+1),15,TEXT,700);
            weekdays[i]=day;
            day.setGravity(Gravity.CENTER);
            day.setContentDescription(day.getText()+"요일");
            click(day,()->{days^=bit;refresh();});
            place(row,day,0,40,i==0?0:6,0,1);
        }
        place(body,text("차단 시간",15,MUTED,600),-1,-2,4,42,0);
        LinearLayout card=box(true);
        card.setBackground(round(PANEL,20));
        place(body,card,-1,-2,0,17,0);
        allDay=new Switch(this);
        allDay.setText("하루 종일");
        allDay.setTextColor(TEXT);
        allDay.setTextSize(17);
        allDay.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
        allDay.setPadding(dp(18),0,dp(18),0);
        allDay.setChecked(fullDay);
        place(card,allDay,-1,68,0,0,0);
        LinearLayout times=box(true);
        place(card,times,-1,-2,0,0,0);
        divider(times,18);
        from=timeRow(times,true);
        divider(times,18);
        to=timeRow(times,false);
        times.setVisibility(fullDay?View.GONE:View.VISIBLE);
        allDay.setOnCheckedChangeListener((v,on)->times.setVisibility(on?View.GONE:View.VISIBLE));
        if(getIntent().getBooleanExtra("existing",false)){
            TextView remove=button("시간대 삭제",0,0xffffaaa2,()->{
                setResult(RESULT_OK,new Intent().putExtra("delete",true));
                finish();
            });
            remove.setTextSize(15);
            place(body,remove,-1,-2,0,22,0);
        }
        footer("저장",()->{
            if(days==0||(!allDay.isChecked()&&start==end)){
                Toast.makeText(this,days==0?"요일을 선택하세요":"시작과 종료 시간을 다르게 설정하세요",Toast.LENGTH_SHORT).show();
                return;
            }
            Bundle result=values();
            if(allDay.isChecked()){
                result.putInt("start",0);
                result.putInt("end",Schedule.DAY);
            }
            setResult(RESULT_OK,new Intent().putExtras(result));
            finish();
        });
        refresh();
    }
    private Bundle values(){
        Bundle out=new Bundle();
        out.putInt("days",days);out.putInt("start",start);out.putInt("end",end);
        return out;
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putAll(values());
        out.putBoolean("allDay",allDay.isChecked());
    }
    private TextView timeRow(LinearLayout card,boolean first){
        LinearLayout row=box(false);
        row.setPadding(dp(18),0,dp(18),0);
        place(card,row,-1,74,0,0,0);
        place(row,text(first?"시작":"종료",17,TEXT,600),0,-2,0,0,1);
        if(!first){
            overnight=text("다음 날",14,MINT,500);
            row.addView(overnight);
        }
        TextView value=text("",22,TEXT,600);
        place(row,value,-2,-2,10,0,0);
        place(row,glyph(R.drawable.ic_next,MUTED,18),18,18,12,0,0);
        click(row,()->pick(first));
        return value;
    }
    private void refresh(){
        for(int i=0;i<7;i++){
            boolean on=(days&(1<<i))!=0;
            weekdays[i].setSelected(on);
            weekdays[i].setBackground(round(on?MINT:PANEL,22));
            weekdays[i].setTextColor(on?INK:MUTED);
        }
        from.setText(Schedule.time(start));to.setText(Schedule.time(end));
        overnight.setVisibility(end<start?View.VISIBLE:View.GONE);
    }
    private NumberPicker wheel(int max,int value,String label){
        NumberPicker p=new NumberPicker(this);
        p.setMinValue(0);p.setMaxValue(max);
        p.setFormatter(v->String.format(Locale.ROOT,"%02d",v));
        p.setValue(value);
        p.setWrapSelectorWheel(true);
        p.setContentDescription(label);
        p.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        p.setTextColor(MINT);
        p.setTextSize(dp(28));
        p.setSelectionDividerHeight(0);
        return p;
    }
    private void pick(boolean first){
        LinearLayout panel=sheet();
        place(panel,text(first?"시작 시간":"종료 시간",20,TEXT,700),-2,-2,0,26,0);
        TextView hint=text("",15,MINT,600);
        place(panel,hint,-2,24,0,8,0);
        int initial=first?start:end;
        NumberPicker hour=wheel(23,initial/60,"시"),minute=wheel(59,initial%60,"분");
        Runnable update=()->{
            int t=hour.getValue()*60+minute.getValue();
            hint.setText((first?end<t:t<start)?"다음 날 종료":"");
        };
        hour.setOnValueChangedListener((v,o,n)->update.run());
        minute.setOnValueChangedListener((v,o,n)->update.run());
        update.run();
        FrameLayout frame=new FrameLayout(this);
        place(panel,frame,-1,180,0,10,0);
        View highlight=new View(this);
        highlight.setBackground(round(0xff283639,16));
        frame.addView(highlight,new FrameLayout.LayoutParams(-1,dp(60),Gravity.CENTER));
        LinearLayout row=box(false);
        row.setGravity(Gravity.CENTER);
        place(row,hour,104,180,0,0,0);
        row.addView(text(":",28,TEXT,500));
        place(row,minute,104,180,0,0,0);
        frame.addView(row,-1,-1);
        place(panel,button("확인",MINT,INK,()->{
            int result=hour.getValue()*60+minute.getValue();
            if(first)start=result;else end=result;
            dialog.dismiss();
            refresh();
        }),-1,-2,0,24,0);
    }
}
