package kr.jwchoi.appblock;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;

import android.view.*;
import android.widget.*;

abstract class Screen extends Activity {
    static final int TEXT=0xfff4f5f7, MUTED=0xffa1adb2, DIM=0xff536268,
        MINT=0xff73e1ca, PANEL=0xff1b2327, LINE=0xff2b3539;
    int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    GradientDrawable round(int color,int radius) {
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(radius));
        return bg;
    }
    void mount(View root) {
        root.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(root);
    }
    LinearLayout box(boolean vertical) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    void place(LinearLayout parent,View child,int width,int height,int left,int top,float weight) {
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(width<0?width:dp(width),height<0?height:dp(height),weight);
        lp.setMargins(dp(left),dp(top),0,0);
        parent.addView(child,lp);
    }
    TextView text(String name,int size,int color,int weight) {
        TextView t=new TextView(this);
        t.setText(name);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(Typeface.DEFAULT,weight,false));
        t.setLetterSpacing(-0.022f);
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }
    void title(LinearLayout row,String name,int left) {
        TextView t=text(name,16,TEXT,500);
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        place(row,t,0,-2,left,0,1);
    }
    void click(View v,Runnable action) {
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(0x20ffffff),null,round(Color.WHITE,14)));
        v.setOnClickListener(view->action.run());
    }
    ImageView glyph(int icon,int color,int size) {
        ImageView v=new ImageView(this);
        v.setImageResource(icon);
        v.setColorFilter(color);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setAdjustViewBounds(true);
        v.setMaxWidth(dp(size));
        return v;
    }
    void divider(LinearLayout parent,int start) {
        View line=new View(this);
        line.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,1);
        lp.setMargins(dp(start),0,dp(18),0);
        parent.addView(line,lp);
    }
    static final int INK=0xff0b2f29;
    final Rules rules() { return new Rules(this); }
    LinearLayout root,body;
    void startPage() {
        root=box(true);
        mount(root);
        body=box(true);
        body.setGravity(Gravity.TOP);
        body.setPadding(dp(20),0,dp(20),0);
        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(body);
        place(root,scroll,-1,0,0,0,1);
    }
    void bar(LinearLayout parent,String name) {
        LinearLayout row=box(false);
        place(parent,row,-1,64,0,0,0);
        ImageView back=glyph(R.drawable.ic_back,TEXT,24);
        back.setPadding(dp(12),dp(12),dp(12),dp(12));
        back.setContentDescription("뒤로");
        click(back,this::finish);
        place(row,back,48,48,-12,0,0);
        TextView header=text(name,19,TEXT,700);
        header.setGravity(Gravity.CENTER);
        place(row,header,0,-2,0,0,1);
        place(row,new Space(this),36,1,0,0,0);
    }
    TextView button(String label,int bg,int fg,Runnable fn) {
        TextView b=text(label,17,fg,700);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(bg,19));
        b.setMinHeight(dp(58));
        click(b,fn);
        return b;
    }
    TextView footer(String label,Runnable fn) {
        TextView b=button(label,MINT,INK,fn);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(20),dp(12),dp(20),dp(20));
        root.addView(b,lp);
        return b;
    }
}
