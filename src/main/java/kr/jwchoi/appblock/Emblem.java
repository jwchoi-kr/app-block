package kr.jwchoi.appblock;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class Emblem extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shield=new Path();
    private final boolean active;
    Emblem(Context context,boolean active) {
        super(context);
        this.active=active;
        shield.moveTo(0,-36);
        shield.cubicTo(7,-36,17,-29,27,-27);
        shield.quadTo(32,-26,32,-20);
        shield.lineTo(32,-5);
        shield.cubicTo(32,15,19,29,4,36);
        shield.quadTo(0,38,-4,36);
        shield.cubicTo(-19,29,-32,15,-32,-5);
        shield.lineTo(-32,-20);
        shield.quadTo(-32,-26,-27,-27);
        shield.cubicTo(-17,-29,-7,-36,0,-36);
        shield.close();
    }
    @Override protected void onDraw(Canvas c) {
        c.translate(getWidth()/2f,getHeight()/2f);
        float scale=getHeight()/196f;
        c.scale(scale,scale);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(2);
        for(int j=0;j<72;j++){
            p.setColor(!active?0xff37454b:j%6==0?Screen.MINT:0xff407d74);
            c.drawLine(0,j%6==0?-95:-92,0,j%6==0?-81:-84,p);
            c.rotate(5);
        }
        c.translate(0,-23);
        c.scale(.58f,.58f);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(active?Screen.MINT:Screen.MUTED);
        p.setStrokeWidth(6);
        c.drawPath(shield,p);
        if(active) {
            c.drawLine(-12,-2,-3,7,p);
            c.drawLine(-3,7,13,-10,p);
        }
    }
}
