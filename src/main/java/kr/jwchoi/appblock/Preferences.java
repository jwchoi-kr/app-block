package kr.jwchoi.appblock;

import android.app.admin.DevicePolicyManager;
import android.content.*;
import android.provider.Settings;
import android.view.*;
import android.view.accessibility.AccessibilityManager;
import android.widget.*;

abstract class Preferences extends Screen {
    boolean protectedApp() {
        return getSystemService(DevicePolicyManager.class).isAdminActive(new ComponentName(this,Admin.class));
    }
    boolean enabled() {
        return getSystemService(AccessibilityManager.class).getEnabledAccessibilityServiceList(-1)
            .stream().anyMatch(s->getPackageName().equals(s.getResolveInfo().serviceInfo.packageName));
    }
    android.app.Dialog dialog;
    LinearLayout sheet() {
        if(dialog!=null) dialog.dismiss();
        dialog=new android.app.Dialog(this,android.R.style.Theme_Material_Dialog_NoActionBar);
        LinearLayout panel=box(true);
        panel.setBackground(round(0xff192125,28));
        panel.setPadding(dp(20),0,dp(20),dp(38));
        View handle=new View(this);
        handle.setBackground(round(0xff485257,2));
        place(panel,handle,38,4,0,12,0);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        ScrollView wrap=new ScrollView(this);
        wrap.addView(panel);
        dialog.setContentView(wrap);
        Window win=dialog.getWindow();
        win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));
        win.setGravity(Gravity.BOTTOM);
        win.setDimAmount(.66f);
        win.setWindowAnimations(android.R.style.Animation_InputMethod);
        win.setLayout(-1,-2);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        return panel;
    }
    void options(LinearLayout panel,TextView action,String other,Runnable fn) {
        place(panel,action,-1,-2,0,40,0);
        TextView cancel=button(other,0,MUTED,fn);
        cancel.setTextSize(15);
        place(panel,cancel,-1,-2,0,2,0);
    }
    void permission(boolean admin) {
        LinearLayout panel=sheet();
        panel.setGravity(Gravity.TOP);
        ((LinearLayout.LayoutParams)panel.getChildAt(0).getLayoutParams()).gravity=Gravity.CENTER_HORIZONTAL;
        place(panel,glyph(admin?R.drawable.ic_lock:R.drawable.ic_person,MINT,32),32,32,4,30,0);
        place(panel,text(admin?"삭제 보호를 켤까요?":"접근성 권한이 필요해요",23,TEXT,700),-1,-2,4,18,0);
        TextView desc=text(admin?"앱을 삭제하려면 먼저 기기 관리자 설정에서\n삭제 보호를 꺼야 합니다.":"선택한 앱이 열리면 홈 화면으로 돌아갑니다.\n화면 내용은 읽거나 저장하지 않습니다.",15,0xffc4ced1,400);
        desc.setLineSpacing(dp(5),1);
        place(panel,desc,-1,-2,4,20,0);
        if(!admin) place(panel,text("접근성   ›   설치된 앱   ›   App Block",15,MINT,600),-1,-2,4,28,0);
        options(panel,button(admin?"기기 관리자 설정 열기":"설정 열기",MINT,INK,()->{
            dialog.dismiss();
            openPermission(admin);
        }),"나중에",()->dialog.dismiss());
    }
    void openPermission(boolean admin) {
        Intent intent=admin?new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,new ComponentName(this,Admin.class)):
            new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        try {startActivity(intent);}
        catch(ActivityNotFoundException e){startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));}
    }
    @Override protected void onDestroy(){
        if(dialog!=null)dialog.dismiss();
        super.onDestroy();
    }
}
