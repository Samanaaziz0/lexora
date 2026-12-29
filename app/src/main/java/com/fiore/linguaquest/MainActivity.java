package com.fiore.linguaquest;
import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.*; import com.google.firebase.auth.*; import com.google.firebase.firestore.*; import java.util.*;
public class MainActivity extends Base {
  final FirebaseFirestore db=FirebaseFirestore.getInstance();
  List<DocumentSnapshot> quiz; final List<String> wrong=new ArrayList<>(); int i,score; Spinner cat,level;
  com.google.mlkit.nl.translate.Translator translator;
  protected void onCreate(Bundle b){ super.onCreate(b); translator=com.google.mlkit.nl.translate.Translation.getClient(
      new com.google.mlkit.nl.translate.TranslatorOptions.Builder().setSourceLanguage("en").setTargetLanguage("ur").build()); home(); }
  void home(){ quiz=null; screen(R.layout.activity_home); cat=findViewById(R.id.cat); level=findViewById(R.id.level);
    click(R.id.start,this::start); click(R.id.history,this::history); click(R.id.seed,this::seed);
    click(R.id.logout,()->{FirebaseAuth.getInstance().signOut();
      com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this,com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).signOut(); go(LoginActivity.class);}); }
  void start(){ if(busy.getVisibility()==View.VISIBLE)return; load(true); long t=SystemClock.elapsedRealtime();
    Query q=db.collection("questions"); String c=cat.getSelectedItem().toString(),l=level.getSelectedItem().toString();
    if(!c.equals("All"))q=q.whereEqualTo("category",c); if(!l.equals("All"))q=q.whereEqualTo("difficulty",l);
    q.get().addOnSuccessListener(this,s->{ load(false); android.util.Log.d("Perf","questions ms="+(SystemClock.elapsedRealtime()-t));
      if(s.size()<10){toast("Need 10 questions, found "+s.size()+". Check filters or internet.");return;}
      List<DocumentSnapshot> all=new ArrayList<>(s.getDocuments()); Collections.shuffle(all); quiz=all.subList(0,10); wrong.clear(); i=score=0; show(); })
      .addOnFailureListener(this,this::fail); }
  void show(){ screen(R.layout.activity_quiz); DocumentSnapshot d=quiz.get(i); String word=d.getString("word"), question=d.getString("question");
    set(R.id.count,"Question "+(i+1)+" of 10"); ((ProgressBar)findViewById(R.id.progress)).setProgress(i+1); set(R.id.word,word+"\n\n"+question);
    TextView urdu=findViewById(R.id.urdu); click(R.id.translate,()->translate(word+". "+question,urdu)); click(R.id.english,()->urdu.setVisibility(View.GONE));
    List<String> opts=new ArrayList<>((List<String>)d.get("options")); Collections.shuffle(opts);
    RadioGroup g=findViewById(R.id.group); int[] ids={R.id.o1,R.id.o2,R.id.o3,R.id.o4};
    for(int k=0;k<4;k++)set(ids[k],opts.get(k));
    if(i==9)set(R.id.next,"Finish");
    click(R.id.next,()->{ RadioButton r=g.findViewById(g.getCheckedRadioButtonId());
      if(r==null){toast("Select an answer");return;}
      if(r.getText().toString().equals(d.getString("correctAnswer")))score++; else wrong.add(word);
      if(++i<10)show(); else finishQuiz(); }); }
  void translate(String s,TextView out){ out.setVisibility(View.VISIBLE); out.setText("Preparing Urdu model…"); long t=SystemClock.elapsedRealtime();
    translator.downloadModelIfNeeded().addOnSuccessListener(this,x->{ android.util.Log.d("Perf","model ms="+(SystemClock.elapsedRealtime()-t));
      translator.translate(s).addOnSuccessListener(this,out::setText).addOnFailureListener(this,e->out.setText("Translation failed. Try again.")); })
      .addOnFailureListener(this,e->out.setText("Model download failed. Check internet and retry.")); }
  void finishQuiz(){ Map<String,Object> m=new HashMap<>(); m.put("score",score); m.put("totalQuestions",10); m.put("correctAnswers",score);
    m.put("wrongAnswers",10-score); m.put("percentage",score*10); m.put("wrongWords",new ArrayList<>(wrong)); m.put("timestamp",new Date());
    m.put("category",cat.getSelectedItem().toString()); m.put("difficulty",level.getSelectedItem().toString());
    DocumentReference ref=attempts().document(); Context app=getApplicationContext();
    ref.set(m).addOnFailureListener(e->Toast.makeText(app,"Save failed: "+e.getMessage(),Toast.LENGTH_LONG).show());
    home(); open(ref.getId()); }
  void open(String id){ startActivity(new Intent(this,ResultActivity.class).putExtra("id",id)); }
  void history(){ startActivity(new Intent(this,HistoryActivity.class)); }
  void seed(){ if(!online())return; try(Scanner in=new Scanner(getAssets().open("questions.txt"),"UTF-8")){ WriteBatch w=db.batch(); int n=0;
    while(in.hasNextLine()){ String[] a=in.nextLine().split("\\|"); Map<String,Object> m=new HashMap<>(); String id="q"+(++n);
      m.put("id",id); m.put("word",a[0]); m.put("question",a[1]); m.put("correctAnswer",a[2]); m.put("options",Arrays.asList(a[2],a[3],a[4],a[5]));
      m.put("category",a[6]); m.put("difficulty",a[7]); w.set(db.collection("questions").document(id),m); }
    load(true); w.commit().addOnSuccessListener(this,x->{load(false);toast("Questions uploaded");}).addOnFailureListener(this,this::fail);
  }catch(Exception e){fail(e);} }
  protected void onDestroy(){ translator.close(); super.onDestroy(); }
}
