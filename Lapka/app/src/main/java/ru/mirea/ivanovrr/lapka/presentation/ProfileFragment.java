package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.User;

/** Экран профиля по данным авторизации. У гостя и у вошедшего пользователя он разный. */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);
        TextView name = view.findViewById(R.id.textProfileName);
        TextView email = view.findViewById(R.id.textProfileEmail);
        Button action = view.findViewById(R.id.buttonProfileAction);

        vm.getCurrentUser().observe(getViewLifecycleOwner(), user -> show(user, name, email, action, vm));
    }

    private void show(User user, TextView name, TextView email, Button action, MainViewModel vm) {
        if (user == null) {
            name.setText(R.string.nav_guest_name);
            email.setText(R.string.nav_guest_hint);
            action.setText(R.string.main_login);
            action.setOnClickListener(v -> {
                startActivity(new Intent(requireContext(), AuthActivity.class));
                requireActivity().finish();
            });
            return;
        }
        name.setText(user.getName());
        email.setText(user.getEmail());
        action.setText(R.string.main_logout);
        action.setOnClickListener(v -> vm.logout());
    }
}
