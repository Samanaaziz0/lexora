package com.fiore.linguaquest;
import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.*; import com.google.firebase.auth.*; import com.google.firebase.firestore.*; import java.util.*;
public class SplashActivity extends Base {
  final Handler h=new Handler(Looper.getMainLooper());
  final Runnable next=()->go(uid()==null?LoginActivity.class:MainActivity.class);
  protected void onCreate(Bundle b){ super.onCreate(b); screen(R.layout.activity_splash);
    root.setAlpha(0); root.setScaleX(.85f); root.setScaleY(.85f); root.animate().alpha(1).scaleX(1).scaleY(1).setDuration(1200); }
  protected void onStart(){ super.onStart(); h.postDelayed(next,2000); }
  protected void onStop(){ super.onStop(); h.removeCallbacks(next); }
}
