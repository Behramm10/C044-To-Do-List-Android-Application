package com.c044.todolist;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> tasks = new ArrayList<>();
    private final OnTaskClickListener listener;

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    public TaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void submitList(List<Task> newTasks) {
        this.tasks.clear();
        this.tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    public Task getTaskAt(int position) {
        return tasks.get(position);
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView descriptionTextView;
        private final TextView priorityTextView;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            descriptionTextView = itemView.findViewById(R.id.tvTaskDescription);
            priorityTextView = itemView.findViewById(R.id.tvTaskPriority);
        }

        public void bind(final Task task, final OnTaskClickListener listener) {
            descriptionTextView.setText(task.getDescription());
            priorityTextView.setText(task.getPriority());

            int backgroundResId;
            switch (task.getPriority()) {
                case "High":
                    backgroundResId = R.drawable.priority_background_high;
                    break;
                case "Medium":
                    backgroundResId = R.drawable.priority_background_medium;
                    break;
                default: // Low
                    backgroundResId = R.drawable.priority_background_low;
                    break;
            }
            priorityTextView.setBackgroundResource(backgroundResId);

            itemView.setOnClickListener(v -> listener.onTaskClick(task));
        }
    }
}