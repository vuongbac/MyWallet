package bac.vuongtoan.application.mywallet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import bac.vuongtoan.application.mywallet.R;
import bac.vuongtoan.application.mywallet.models.Category;

public class CategorySpinnerAdapter extends ArrayAdapter<Category> {

    public CategorySpinnerAdapter(@NonNull Context context, @NonNull List<Category> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_category_spinner, parent, false);
        }

        ImageView ivIcon = convertView.findViewById(R.id.ivCategoryIcon);
        TextView tvName = convertView.findViewById(R.id.tvCategoryName);

        Category category = getItem(position);
        if (category != null) {
            ivIcon.setImageResource(category.getIconResId());
            tvName.setText(category.getName());
        }

        return convertView;
    }
}
