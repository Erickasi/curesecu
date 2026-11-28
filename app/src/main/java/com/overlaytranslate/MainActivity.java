package com.overlaytranslate;

import android.app.*;
import android.os.*;
import android.provider.Settings;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
    EditText key;
    TextView status;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,32,24,24);
        root.setBackgroundColor(0xff10131d);
        TextView title=new TextView(this); title.setText("Overlay Translate"); title.setTextSize(28); title.setTextColor(-1); root.addView(title);
        TextView desc=new TextView(this); desc.setText("Traduza textos visíveis de outros aplicativos para português brasileiro."); desc.setTextColor(0xffcbd1df); desc.setPadding(0,12,0,18); root.addView(desc);
        key=new EditText(this); key.setSingleLine(true); key.setHint("Google Cloud Translation API key"); key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD); key.setText(getSharedPreferences("app",0).getString("api_key","")); root.addView(key);
        Button save=new Button(this); save.setText("Salvar chave"); save.setOnClickListener(v->{getSharedPreferences("app",0).edit().putString("api_key",key.getText().toString().trim()).apply(); Toast.makeText(this,"Chave salva",0).show();}); root.addView(save);
        Button overlay=new Button(this); overlay.setText("1. Permitir sobreposição"); overlay.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)) startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:"+getPackageName()))); else Toast.makeText(this,"Permissão já concedida",0).show();}); root.addView(overlay);
        Button access=new Button(this); access.setText("2. Ativar serviço de acessibilidade"); access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(access);
        Button start=new Button(this); start.setText("3. Iniciar ícone flutuante"); start.setOnClickListener(v->{if(!Settings.canDrawOverlays(this)){Toast.makeText(this,"Conceda a permissão de sobreposição primeiro",0).show();return;} startService(new Intent(this,FloatingService.class)); Toast.makeText(this,"Ícone iniciado",0).show();}); root.addView(start);
        Button dict=new Button(this); dict.setText("Abrir dicionário"); dict.setOnClickListener(v->startActivity(new Intent(this,DictionaryActivity.class))); root.addView(dict);
        status=new TextView(this); status.setTextColor(0xffaeb8cc); status.setText("Configure uma chave da Google Cloud Translation API. O serviço de acessibilidade precisa ser ativado manualmente."); status.setPadding(0,20,0,0); root.addView(status);
        setContentView(root);
    }
}