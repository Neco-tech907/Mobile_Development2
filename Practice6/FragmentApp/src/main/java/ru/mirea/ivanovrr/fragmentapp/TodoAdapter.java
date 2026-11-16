package ru.mirea.ivanovrr.fragmentapp;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    private final List<Todo> items;

    public TodoAdapter(List<Todo> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        CheckBox view = (CheckBox) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class TodoViewHolder extends RecyclerView.ViewHolder {

        private final CheckBox checkBox;

        TodoViewHolder(@NonNull CheckBox itemView) {
            super(itemView);
            checkBox = itemView;
        }

        void bind(Todo todo) {
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setText(todo.getTitle());
            checkBox.setChecked(todo.isDone());
            checkBox.setOnCheckedChangeListener((button, isChecked) -> todo.setDone(isChecked));
        }
    }
}
