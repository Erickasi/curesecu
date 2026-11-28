package com.overlaytranslate;

import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class DictionaryActivity extends Activity {
    LinearLayout list; EditText from,to;
    @Override public void onCreate(Bundle b){super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,24,18,18); root.setBackgroundColor(0xff10131d);
        TextView title=new TextView(this); title.setText("Dicionário pessoal"); title.setTextSize(24); title.setTextColor(-1); root.addView(title);
        TextView help=new TextView(this); help.setText("A tradução do Google continua acontecendo; estas substituições são aplicadas ao texto exibido."); help.setTextColor(0xffcbd1df); help.setPadding(0,8,0,12); root.addView(help);
        from=new EditText(this); from.setHint("Palavra traduzida (ex.: Rapaz)"); root.addView(from);
        to=new EditText(this); to.setHint("Sua alternativa (ex.: Garoto)"); root.addView(to);
        Button add=new Button(this); add.setText("Adicionar / atualizar"); add.setOnClickListener(v->addRule()); root.addView(add);
        ScrollView sc=new ScrollView(this); list=new LinearLayout(this); list.setOrientation(1); sc.addView(list); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root); refresh();
    }
    void addRule(){String a=from.getText().toString().trim(),b=to.getText().toString().trim(); if(a.isEmpty()||b.isEmpty()){Toast.makeText(this,"Preencha os dois campos",0).show();return;}
        Map<String,String> m=load(); m.put(a,b); save(m); from.setText("");to.setText("");refresh();}
    Map<String,String> load(){Map<String,?> raw=getSharedPreferences("dictionary",0).getAll(); Map<String,String> m=new LinkedHashMap<>(); for(String k:raw.keySet())m.put(k,String.valueOf(raw.get(k))); return m;}
    void save(Map<String,String> m){android.content.SharedPreferences.Editor e=getSharedPreferences("dictionary",0).edit().clear();for(String k:m.keySet())e.putString(k,m.get(k));e.apply();}
    void refresh(){list.removeAllViews();for(String k:load().keySet()){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);TextView t=new TextView(this);t.setText(k+"  →  "+load().get(k));t.setTextColor(-1);t.setPadding(8,12,8,12);row.addView(t,new LinearLayout.LayoutParams(0,-2,1));Button del=new Button(this);del.setText("Excluir");del.setOnClickListener(v->{Map<String,String> m=load();m.remove(k);save(m);refresh();});row.addView(del);list.addView(row);}}
}