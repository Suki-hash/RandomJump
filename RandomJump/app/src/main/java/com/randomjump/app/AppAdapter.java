package com.randomjump.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.ViewHolder> {

    private final List<MainActivity.AppInfo> apps;
    private final Set<String> selected = new HashSet<>();

    public AppAdapter(List<MainActivity.AppInfo> apps) {
        this.apps = apps;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvLabel;
        TextView tvPackage;
        MaterialCheckBox checkBox;

        public ViewHolder(View view) {
            super(view);
            ivIcon = view.findViewById(R.id.ivIcon);
            tvLabel = view.findViewById(R.id.tvLabel);
            tvPackage = view.findViewById(R.id.tvPackage);
            checkBox = view.findViewById(R.id.checkBox);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MainActivity.AppInfo app = apps.get(position);
        holder.ivIcon.setImageDrawable(app.icon);
        holder.tvLabel.setText(app.label);
        holder.tvPackage.setText(app.packageName);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selected.contains(app.packageName));

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selected.add(app.packageName);
            } else {
                selected.remove(app.packageName);
            }
        });

        holder.itemView.setOnClickListener(v -> holder.checkBox.toggle());
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    public Set<String> getSelectedPackages() {
        return new HashSet<>(selected);
    }

    public void selectAll() {
        selected.clear();
        for (MainActivity.AppInfo app : apps) {
            selected.add(app.packageName);
        }
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selected.clear();
        notifyDataSetChanged();
    }
}
