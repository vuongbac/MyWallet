package bac.vuongtoan.application.mywallet.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import bac.vuongtoan.application.mywallet.R;

public class SettingFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting, container, false);
        
        View llAddCategory = view.findViewById(R.id.llAddCategory);
        if (llAddCategory != null) {
            llAddCategory.setOnClickListener(v -> {
                if (getActivity() != null) {
                    android.content.Intent intent = new android.content.Intent(getActivity(), bac.vuongtoan.application.mywallet.CategoryListActivity.class);
                    startActivity(intent);
                }
            });
        }
        
        return view;
    }
}
