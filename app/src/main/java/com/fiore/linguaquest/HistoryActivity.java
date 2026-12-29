package com.fiore.linguaquest;
import android.content.Intent; import android.os.Bundle; import android.view.*; import android.widget.TextView;
import androidx.recyclerview.widget.*; import com.google.firebase.firestore.*; import java.util.*;
public class HistoryActivity extends Base {
  final List<DocumentSnapshot> items=new ArrayList<>();
  class Holder extends RecyclerView.ViewHolder { Holder(View v){super(v);} }
  final RecyclerView.Adapter<Holder> adapter=new RecyclerView.Adapter<Holder>(){
    public Holder onCreateViewHolder(ViewGroup p,int type){ return new Holder(LayoutInflater.from(p.getContext()).inflate(R.layout.item_history,p,false)); }
    public int getItemCount(){ return items.size(); }
    public void onBindViewHolder(Holder h,int i){ DocumentSnapshot d=items.get(i);
      ((TextView)h.itemView).setText(d.getLong("score")+"/10  •  "+d.getString("category")+"\n"+d.getDate("timestamp"));
      h.itemView.setOnClickListener(v->startActivity(new Intent(HistoryActivity.this,ResultActivity.class).putExtra("id",d.getId()))); }
  };
  protected void onCreate(Bundle b){ super.onCreate(b); screen(R.layout.activity_history);
    RecyclerView list=findViewById(R.id.list); list.setLayoutManager(new LinearLayoutManager(this)); list.setAdapter(adapter); load(true);
    attempts().orderBy("timestamp",Query.Direction.DESCENDING).limit(20).get().addOnSuccessListener(this,s->{ load(false);
      items.addAll(s.getDocuments()); adapter.notifyDataSetChanged(); if(items.isEmpty())findViewById(R.id.empty).setVisibility(View.VISIBLE); })
      .addOnFailureListener(this,this::fail); }
}
