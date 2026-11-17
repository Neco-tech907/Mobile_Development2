package ru.mirea.ivanovrr.lapka.presentation;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Review;

/** Карточки отзывов на странице приюта. */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.Holder> {

    private List<Review> items = new ArrayList<>();

    public void setItems(List<Review> reviews) {
        this.items = reviews == null ? new ArrayList<>() : reviews;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position), position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        private final TextView initial;
        private final TextView author;
        private final TextView text;

        Holder(@NonNull View itemView) {
            super(itemView);
            initial = itemView.findViewById(R.id.textInitial);
            author = itemView.findViewById(R.id.textAuthor);
            text = itemView.findViewById(R.id.textReview);
        }

        void bind(Review review, int position) {
            String name = review.getAuthor() == null ? "" : review.getAuthor();
            initial.setText(name.isEmpty() ? "" : name.substring(0, 1));
            author.setText(name);
            text.setText(review.getText());
            boolean coral = position % 2 == 0;
            initial.setBackgroundResource(R.drawable.bg_circle_white);
            initial.setBackgroundTintList(ColorStateList.valueOf(itemView.getContext().getColor(
                    coral ? R.color.colorPrimary : R.color.colorAccent)));
            initial.setTextColor(itemView.getContext().getColor(
                    coral ? R.color.white : R.color.colorTextPrimary));
        }
    }
}
