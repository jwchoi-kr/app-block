package kr.jwchoi.appblock;

import android.content.*;
import android.content.pm.*;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Picker extends Screen {
    private final Map<String,String> selected=new LinkedHashMap<>();
    private final List<Entry> all=new ArrayList<>(),visible=new ArrayList<>();
    private TextView add,empty;
    private EditText search;
    private final Adapter adapter=new Adapter();
    private static class Entry {
        String pkg,name,searchText;
        ApplicationInfo info;
    }
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        root=box(true);
        mount(root);
        LinearLayout top=box(true);
        top.setPadding(dp(20),0,dp(20),0);
        root.addView(top);
        bar(top,"앱 추가");
        LinearLayout field=box(false);
        field.setBackground(round(PANEL,16));
        place(top,field,-1,50,0,16,0);
        place(field,glyph(R.drawable.ic_search,MUTED,20),20,20,16,0,0);
        search=new EditText(this);
        search.setSingleLine();
        search.setBackground(null);
        search.setHint("앱 검색");
        search.setHintTextColor(MUTED);
        search.setTextColor(TEXT);
        search.setTextSize(16);
        place(field,search,0,-1,10,0,1);
        empty=text("앱 불러오는 중…",15,MUTED,500);
        empty.setGravity(Gravity.CENTER);
        place(root,empty,-1,0,0,0,1);
        ListView list=new ListView(this);
        list.setDivider(null);
        list.setAdapter(adapter);
        list.setEmptyView(empty);
        list.setOnItemClickListener((p,v,pos,id)->{
            Entry e=visible.get(pos);
            if(selected.remove(e.pkg)==null)selected.put(e.pkg,e.name);
            update();
        });
        place(root,list,-1,0,0,14,1);
        add=footer("앱 추가",()->{
            Bundle apps=new Bundle();
            for(String pkg:selected.keySet())apps.putString(pkg,selected.get(pkg));
            startActivityForResult(new Intent(this,SchedulePage.class).putExtra("apps",apps),1);
        });
        search.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable e){filter();}
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });
        Set<String> skip=rules().all();
        skip.add(getPackageName());
        Collections.addAll(skip,"android","com.android.systemui","com.android.settings",
            "com.android.phone","com.android.server.telecom","com.android.emergency");
        android.telecom.TelecomManager telecom=getSystemService(android.telecom.TelecomManager.class);
        if(telecom!=null){
            String dialer=telecom.getDefaultDialerPackage();
            if(dialer!=null)skip.add(dialer);
            String systemDialer=telecom.getSystemDialerPackage();
            if(systemDialer!=null)skip.add(systemDialer);
        }
        if(saved!=null)search.setText(saved.getString("query"));
        update();
        new Thread(()->{
            PackageManager pm=getPackageManager();
            for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))
                skip.add(r.activityInfo.packageName);
            List<Entry> items=new ArrayList<>();
            for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
                ApplicationInfo info=r.activityInfo.applicationInfo;
                if(!skip.add(info.packageName))continue;
                Entry e=new Entry();
                e.info=info;e.pkg=info.packageName;e.name=r.loadLabel(pm).toString();
                e.searchText=(e.name+" "+e.pkg).toLowerCase(Locale.ROOT);
                if(e.pkg.equals("com.google.android.youtube"))e.searchText+=" 유튜브";
                items.add(e);
            }
            java.text.Collator order=java.text.Collator.getInstance(Locale.KOREAN);
            items.sort((a,b)->order.compare(a.name,b.name));
            runOnUiThread(()->{
                if(isDestroyed())return;
                all.addAll(items);
                if(saved!=null){
                    ArrayList<String> keys=saved.getStringArrayList("selection");
                    for(Entry e:all)if(keys!=null&&keys.contains(e.pkg))selected.put(e.pkg,e.name);
                }
                filter();
            });
        }).start();
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==1 && result==RESULT_OK)finish();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putString("query",search.getText().toString());
        out.putStringArrayList("selection",new ArrayList<>(selected.keySet()));
    }
    void filter(){
        String query=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        visible.clear();
        for(Entry e:all)if(e.searchText.contains(query))visible.add(e);
        empty.setText(query.isEmpty()?"추가할 앱이 없습니다":"검색 결과가 없습니다");
        update();
    }
    void update(){
        add.setEnabled(!selected.isEmpty());
        add.setAlpha(selected.isEmpty()?.4f:1f);
        add.setText(selected.isEmpty()?"앱 추가":"앱 "+selected.size()+"개 추가");
        adapter.notifyDataSetChanged();
    }
    class Adapter extends BaseAdapter {
        public int getCount(){return visible.size();}
        public Entry getItem(int i){return visible.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int pos,View recycled,ViewGroup parent){
            Entry e=getItem(pos);
            LinearLayout row=(LinearLayout)recycled;
            if(row==null){
                row=box(false);
                row.setMinimumHeight(dp(66));
                row.setPadding(dp(26),0,dp(31),0);
                place(row,new ImageView(Picker.this),40,40,0,0,0);
                title(row,"",16);
                place(row,glyph(R.drawable.ic_yes,INK,16),22,22,8,0,0);
            }
            ((ImageView)row.getChildAt(0)).setImageDrawable(e.info.loadIcon(getPackageManager()));
            ((TextView)row.getChildAt(1)).setText(e.name);
            ImageView check=(ImageView)row.getChildAt(2);
            boolean on=selected.containsKey(e.pkg);
            android.graphics.drawable.GradientDrawable bg=round(on?MINT:0,11);
            if(!on)bg.setStroke(dp(2),DIM);
            check.setBackground(bg);
            check.setPadding(dp(3),dp(3),dp(3),dp(3));
            check.setImageAlpha(on?255:0);
            if(android.os.Build.VERSION.SDK_INT>=30)row.setStateDescription(on?"선택됨":"선택 안 됨");
            return row;
        }
    }
}
