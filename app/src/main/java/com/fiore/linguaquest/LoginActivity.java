package com.fiore.linguaquest;
import android.content.*; import android.os.*; import android.view.*; import android.widget.*;
import androidx.appcompat.app.*; import com.google.firebase.auth.*; import com.google.firebase.firestore.*; import java.util.*;
public class LoginActivity extends Base {
  EditText email,pass; final FirebaseAuth auth=FirebaseAuth.getInstance();
  protected void onCreate(Bundle b){ super.onCreate(b); screen(R.layout.activity_login); email=findViewById(R.id.email); pass=findViewById(R.id.pass);
    click(R.id.login,()->submit(false)); click(R.id.register,()->submit(true)); click(R.id.google,this::google);
    click(R.id.forgot,()->{ if(!validEmail()||!online())return; load(true);
      auth.sendPasswordResetEmail(mail()).addOnSuccessListener(this,x->{load(false);toast("Reset email sent");}).addOnFailureListener(this,this::fail); }); }
  String mail(){ return email.getText().toString().trim(); }
  boolean validEmail(){ boolean ok=android.util.Patterns.EMAIL_ADDRESS.matcher(mail()).matches(); if(!ok)email.setError("Enter a valid email"); return ok; }
  void submit(boolean create){ String p=pass.getText().toString(); if(!validEmail())return; if(p.length()<6){pass.setError("Too short");return;} if(!online())return; load(true);
    (create?auth.createUserWithEmailAndPassword(mail(),p):auth.signInWithEmailAndPassword(mail(),p))
      .addOnSuccessListener(this,r->done()).addOnFailureListener(this,this::fail); }
  void google(){ if(!online())return; int id=getResources().getIdentifier("default_web_client_id","string",getPackageName());
    if(id==0){toast("Google Sign-In is not configured. See README.");return;}
    com.google.android.gms.auth.api.signin.GoogleSignInOptions o=new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(getString(id)).requestEmail().build();
    startActivityForResult(com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this,o).getSignInIntent(),1); }
  protected void onActivityResult(int q,int r,Intent d){ super.onActivityResult(q,r,d); if(q!=1)return; load(true);
    com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(d)
      .addOnSuccessListener(this,a->auth.signInWithCredential(GoogleAuthProvider.getCredential(a.getIdToken(),null))
        .addOnSuccessListener(this,x->done()).addOnFailureListener(this,this::fail))
      .addOnFailureListener(this,this::fail); }
  void done(){ FirebaseUser u=auth.getCurrentUser(); Map<String,Object> m=new HashMap<>(); m.put("email",u.getEmail()); m.put("name",u.getDisplayName());
    if(u.getMetadata()!=null)m.put("createdAt",new Date(u.getMetadata().getCreationTimestamp()));
    FirebaseFirestore.getInstance().collection("users").document(u.getUid()).set(m,SetOptions.merge());
    toast("Signed in"); go(MainActivity.class); }
}
