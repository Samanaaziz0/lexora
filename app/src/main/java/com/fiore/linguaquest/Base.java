package com.fiore.linguaquest;
import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.*; import com.google.firebase.auth.*; import com.google.firebase.firestore.*; import java.util.*;
public class Base extends AppCompatActivity {
  LinearLayout root; ProgressBar busy;
  void screen(int layout){ setContentView(layout); root=findViewById(R.id.root); busy=findViewById(R.id.busy); }
  void click(int id,Runnable r){ findViewById(id).setOnClickListener(v->r.run()); }
  void set(int id,String s){ ((TextView)findViewById(id)).setText(s); }
  boolean online(){ android.net.ConnectivityManager c=getSystemService(android.net.ConnectivityManager.class);
    android.net.NetworkCapabilities n=c.getNetworkCapabilities(c.getActiveNetwork());
    boolean ok=n!=null&&n.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET); if(!ok)toast("No internet connection"); return ok; }
  <V extends View> V add(V v){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,12,0,12); root.addView(v,p); return v; }
  TextView text(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(0xFF14213D); return add(t); }
  TextView card(String s){ TextView t=text(s,16); t.setPadding(36,36,36,36);
    android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable(); g.setColor(-1); g.setCornerRadius(36); t.setBackground(g); return t; }
  Button button(String s,Runnable r){ Button b=new com.google.android.material.button.MaterialButton(this); b.setText(s); b.setOnClickListener(v->r.run()); return add(b); }
  void load(boolean on){ busy.setVisibility(on?View.VISIBLE:View.GONE); }
  void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
  void fail(Exception e){ load(false); toast(e.getLocalizedMessage()); }
  void go(Class<?> c){ startActivity(new Intent(this,c)); finish(); }
  String uid(){ return FirebaseAuth.getInstance().getUid(); }
  CollectionReference attempts(){ return FirebaseFirestore.getInstance().collection("users").document(uid()).collection("quizAttempts"); }
}
