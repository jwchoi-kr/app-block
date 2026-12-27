package kr.jwchoi.appblock;

import java.time.LocalDateTime;
import java.util.*;

final class Schedule {
    static final int DAY=1440, WEEK=DAY*7;
    static final String DAYS="월화수목금토일";
    static final Schedule ALWAYS=new Schedule(Collections.emptyList());
    static final class Slot {
        final int days, start, end;
        Slot(int days,int start,int end){
            if(days<1 || days>127 || start<0 || end<0 || start>=DAY || end>DAY || (end==DAY && start!=0) || start==end)
                throw new IllegalArgumentException("Invalid interval");
            this.days=days;this.start=start;this.end=end;
        }
        boolean allDay(){return start==0 && end==DAY;}
        String weekdays(){
            if(days==127)return "매일";
            StringJoiner labels=new StringJoiner(" ");
            for(int i=0;i<7;i++)if((days & (1<<i))!=0)labels.add(DAYS.substring(i,i+1));
            return labels.toString();
        }
        String range(){return allDay()?"하루 종일":time(start)+"  →  "+(end<start?"다음 날 ":"")+time(end);}
    }
    final List<Slot> slots;
    private final BitSet minutes=new BitSet(WEEK);
    Schedule(List<Slot> list){
        slots=Collections.unmodifiableList(new ArrayList<>(list));
        if(slots.isEmpty())minutes.set(0,WEEK);
        for(Slot s:slots)for(int d=0;d<7;d++){
            if((s.days & (1<<d))==0)continue;
            int from=d*DAY+s.start;
            int to=d*DAY+s.end+(s.end<s.start?DAY:0);
            minutes.set(from,Math.min(to,WEEK));
            if(to>WEEK)minutes.set(0,to-WEEK);
        }
    }
    boolean always(){return slots.isEmpty();}
    boolean reduces(Schedule old){
        BitSet lost=(BitSet)old.minutes.clone();
        lost.andNot(minutes);
        return !lost.isEmpty();
    }
    private int index(LocalDateTime now){
        return (now.getDayOfWeek().getValue()-1)*DAY+now.getHour()*60+now.getMinute();
    }
    boolean active(LocalDateTime now){return minutes.get(index(now));}
    static String time(int minute){return String.format(Locale.ROOT,"%02d:%02d",minute/60,minute%60);}
    String status(LocalDateTime now){
        int here=index(now);
        boolean on=minutes.get(here);
        int next=on?minutes.nextClearBit(here):minutes.nextSetBit(here);
        if(next<0||next>=WEEK)next=WEEK+(on?minutes.nextClearBit(0):minutes.nextSetBit(0));
        if(next>=here+WEEK)return "항상 차단 중";
        int delta=next/DAY-here/DAY;
        String day=delta==0?(on?"":"오늘 "):delta==1?"내일 ":DAYS.charAt(next/DAY%7)+"요일 ";
        return day+time(next%DAY)+(on?"까지 차단 중":"부터 차단");
    }
    String encode(){
        StringJoiner out=new StringJoiner(";");
        for(Slot s:slots)out.add(s.days+","+s.start+","+s.end);
        return out.toString();
    }
    static Schedule decode(String raw){
        if(raw.isEmpty())return ALWAYS;
        List<Slot> list=new ArrayList<>();
        for(String record:raw.split(";")){
            String[] v=record.split(",");
            list.add(new Slot(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2])));
        }
        return new Schedule(list);
    }
}
