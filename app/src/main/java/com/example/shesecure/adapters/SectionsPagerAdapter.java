package com.example.shesecure.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.shesecure.fragments.HomeFragment;
import com.example.shesecure.fragments.MapFragment;

public class SectionsPagerAdapter extends FragmentStateAdapter {

    public SectionsPagerAdapter(Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new MapFragment();
            case 1:
                return new HomeFragment();
            default:
                return new MapFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
