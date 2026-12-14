package kr.jwchoi.appblock;

import android.widget.*;
public class SettingsPage extends Preferences {
    @Override protected void onResume(){
        super.onResume();
        startPage();
        bar(body,"설정");
        place(body,text("권한",14,MINT,600),-1,-2,4,38,0);
        LinearLayout card=box(true);
        card.setBackground(round(PANEL,20));
        place(body,card,-1,-2,0,16,0);
        row(card,false,enabled());
        divider(card,56);
        row(card,true,protectedApp());
        place(body,text("앱 정보",14,MINT,600),-1,-2,4,48,0);
        LinearLayout version=box(false);
        version.setBackground(round(PANEL,20));
        place(body,version,-1,70,0,16,0);
        place(version,glyph(R.drawable.ic_info,MUTED,21),21,21,18,0,0);
        title(version,"버전",16);
        String value="";
        try {value=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(android.content.pm.PackageManager.NameNotFoundException ignored){}
        place(version,text(value,15,MUTED,500),56,-2,0,0,0);
    }
    void row(LinearLayout card,boolean admin,boolean on){
        LinearLayout row=box(false),labels=box(true);
        place(card,row,-1,75,0,0,0);
        place(row,glyph(admin?R.drawable.ic_lock:R.drawable.ic_shield,on?MINT:MUTED,22),22,22,18,0,0);
        place(row,labels,0,-2,16,0,1);
        labels.addView(text(admin?"삭제 보호":"실행 차단",16,TEXT,600));
        place(labels,text(admin?"기기 관리자":"접근성 서비스",13,MUTED,400),-1,-2,0,3,0);
        place(row,text(on?"켜짐":"꺼짐",14,on?MINT:MUTED,600),38,-2,0,0,0);
        place(row,glyph(R.drawable.ic_next,MUTED,18),18,18,0,0,0);
        row.setPadding(0,0,dp(18),0);
        click(row,()->{if(on)openPermission(admin);else permission(admin);});
    }
}
