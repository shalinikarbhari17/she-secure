package com.example.shesecure.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.shesecure.fragments.WizardFragment1;
import com.example.shesecure.fragments.WizardFragment2;
import com.example.shesecure.fragments.WizardFragment3;

public class WizardPagerAdapter extends FragmentStateAdapter {

    public WizardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new WizardFragment1();
            case 1:
                return new WizardFragment2();
            case 2:
                return new WizardFragment3();
            default:
                throw new IllegalArgumentException("Invalid position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
