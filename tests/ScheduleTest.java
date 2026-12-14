package kr.jwchoi.appblock;

import java.time.LocalDateTime;
import java.util.*;

public final class ScheduleTest {
    private static final LocalDateTime MON=LocalDateTime.of(2026,12,14,0,0);
    private static int assertions;
    private static void check(boolean condition,String label){
        if(!condition)throw new AssertionError(label);
        assertions++;
    }
    public static void main(String[] args){
        Schedule office=Schedule.decode("31,600,1080");
        Schedule night=Schedule.decode("127,1380,480");
        Schedule both=Schedule.decode("31,600,1080;127,1380,480");
        Schedule wrap=Schedule.decode("64,1380,480");
        Schedule overlap=Schedule.decode("31,600,900;31,840,1080");
        check(Schedule.decode("").always(),"legacy defaults");
        check(office.reduces(Schedule.ALWAYS),"always to weekday");
        check(!Schedule.ALWAYS.reduces(office),"weekday to always");
        check(!both.reduces(office),"add time");
        check(office.reduces(both),"delete time");
        check(!overlap.reduces(office)&&!office.reduces(overlap),"union");
        check(Schedule.decode("62,600,1080").reduces(office),"shift weekdays");
        check(Schedule.decode("31,600,1079").reduces(office),"one minute reduction");
        check(office.status(MON.plusMinutes(581)).equals("오늘 10:00부터 차단"),"next start");
        check(office.status(MON.plusDays(4).plusHours(20)).equals("월요일 10:00부터 차단"),"weekend");
        check(wrap.status(MON.minusMinutes(5)).equals("내일 08:00까지 차단 중"),"Sunday night");
        check(overlap.status(MON.plusHours(11)).equals("18:00까지 차단 중"),"merged status");
        check(Schedule.decode(both.encode()).encode().equals(both.encode()),"round trip");
        for(int t=0;t<10080;t++){
            int d=t/1440,m=t%1440;
            LocalDateTime now=MON.plusMinutes(t);
            boolean daytime=d<5&&m>=600&&m<1080;
            boolean overnight=m>=1380||m<480;
            check(office.active(now)==daytime,"weekday");
            check(night.active(now)==overnight,"overnight");
            check(both.active(now)==(daytime||overnight),"multiple");
            check(wrap.active(now)==(d==6&&m>=1380||d==0&&m<480),"Sunday wrap");
            check(overlap.active(now)==daytime,"overlap");
        }
        System.out.println("PASS "+assertions+" schedule assertions");
    }
}
