package com.fiore.linguaquest;
import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.*; import com.google.firebase.auth.*; import com.google.firebase.firestore.*; import java.util.*;
public class ResultActivity extends Base {
  final Handler h=new Handler(Looper.getMainLooper()); Button coach; int request;
  protected void onCreate(Bundle b){ super.onCreate(b); screen(R.layout.activity_result); load(true);
    DocumentReference ref=attempts().document(getIntent().getStringExtra("id"));
    ref.get().addOnSuccessListener(this,d->{ load(false); if(!d.exists()){toast("Attempt not found");return;}
      long s=d.getLong("score"); set(R.id.percent,s*10+"%"); ((ProgressBar)findViewById(R.id.progress)).setProgress((int)s);
      set(R.id.summary,"Score: "+s+"/10\nTotal: 10\nCorrect: "+s+"\nWrong: "+(10-s)+"\n"+(s>=8?"Excellent!":s>=5?"Good, keep practising.":"Review and try again."));
      List<String> words=(List<String>)d.get("wrongWords"); String saved=d.getString("aiFeedback");
      if(words.isEmpty())cards("No wrong words. Great work!"); else if(saved!=null)cards(saved); else { coach=button("Get AI feedback",()->ask(ref,words)); ask(ref,words); }
    }).addOnFailureListener(this,this::fail); }
  void cards(String s){ for(String part:s.split("###")) if(!part.trim().isEmpty()){ TextView v=(TextView)getLayoutInflater().inflate(R.layout.item_feedback,root,false); v.setText(part.trim()); root.addView(v); } }
  void ask(DocumentReference ref,List<String> words){ if(!online()){coach.setEnabled(true);return;} coach.setEnabled(false); load(true); int mine=++request; long t=SystemClock.elapsedRealtime();
    h.postDelayed(()->{ if(mine==request){request++; retry("The AI timed out.");} },30000);
    try{ com.google.firebase.ai.java.GenerativeModelFutures model=com.google.firebase.ai.java.GenerativeModelFutures.from(
        com.google.firebase.ai.FirebaseAI.getInstance(com.google.firebase.ai.type.GenerativeBackend.googleAI()).generativeModel(getString(R.string.gemini_model)));
      String prompt="For each English word give: Word, Meaning, simple Explanation, Example sentence, Study Tip and a Vocabulary improvement suggestion. Plain text, no markdown. Separate words with ###. Words: "+words;
      com.google.common.util.concurrent.Futures.addCallback(model.generateContent(new com.google.firebase.ai.type.Content.Builder().addText(prompt).build()),
        new com.google.common.util.concurrent.FutureCallback<com.google.firebase.ai.type.GenerateContentResponse>(){
          public void onSuccess(com.google.firebase.ai.type.GenerateContentResponse r){ if(mine!=request||isDestroyed())return; request++;
            android.util.Log.d("Perf","AI ok ms="+(SystemClock.elapsedRealtime()-t)); String out=r.getText();
            if(out==null||out.trim().isEmpty()){retry("The AI returned nothing.");return;}
            load(false); coach.setVisibility(View.GONE); cards(out); ref.update("aiFeedback",out).addOnFailureListener(e->toast("Feedback not saved")); }
          public void onFailure(Throwable e){ if(mine!=request||isDestroyed())return; request++; android.util.Log.w("Perf","AI failed",e); retry("AI unavailable. Check internet and setup."); }
        },androidx.core.content.ContextCompat.getMainExecutor(this));
    }catch(Exception e){ request++; retry("AI is not configured."); } }
  void retry(String s){ load(false); coach.setEnabled(true); toast(s+" Tap the button to retry."); }
  protected void onDestroy(){ h.removeCallbacksAndMessages(null); super.onDestroy(); }
}
