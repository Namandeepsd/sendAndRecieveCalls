package com.example.sendandrecievecalls;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class CallLogAdapter extends RecyclerView.Adapter<CallLogAdapter.ViewHolder> {

    List<CallLogModel> list;

    public CallLogAdapter(List<CallLogModel> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvType;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(android.R.id.text1);
            tvType = itemView.findViewById(android.R.id.text2);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CallLogModel call = list.get(position);
        holder.tvNumber.setText(call.getNumber());
        holder.tvType.setText(call.getType());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}