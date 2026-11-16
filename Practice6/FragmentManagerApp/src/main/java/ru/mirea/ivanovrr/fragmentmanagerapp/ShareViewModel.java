package ru.mirea.ivanovrr.fragmentmanagerapp;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/** Общие данные списка и экрана подробностей. Живёт у Activity. */
public class ShareViewModel extends ViewModel {

    private final MutableLiveData<Country> selected = new MutableLiveData<>();

    public void select(Country country) {
        selected.setValue(country);
    }

    public LiveData<Country> getSelected() {
        return selected;
    }
}
