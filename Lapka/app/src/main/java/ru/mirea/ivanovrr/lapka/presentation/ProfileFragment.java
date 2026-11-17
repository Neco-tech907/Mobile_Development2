package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Encounter;
import ru.mirea.ivanovrr.lapka.domain.models.User;

/** Экран 12. Гость видит приглашение войти, пользователь — имя, встречи и выход. */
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
        View guest = view.findViewById(R.id.profileGuest);
        View userBlock = view.findViewById(R.id.profileUser);
        TextView name = view.findViewById(R.id.textName);
        TextView email = view.findViewById(R.id.textEmail);
        TextView encounters = view.findViewById(R.id.textEncounters);
        TextView reviewCount = view.findViewById(R.id.textReviewCount);
        TextView create = view.findViewById(R.id.textCreate);

        InkHeader.padTop(view.findViewById(R.id.guestTitle));
        InkHeader.padTop(userBlock);

        String prefix = getString(R.string.profile_no_account) + " ";
        String action = getString(R.string.profile_create);
        SpannableString link = new SpannableString(prefix + action);
        int start = prefix.length();
        link.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), start, link.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        link.setSpan(new ForegroundColorSpan(requireContext().getColor(R.color.colorTextPrimary)),
                start, link.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        create.setText(link);

        view.findViewById(R.id.buttonLogin).setOnClickListener(v -> openAuth(false));
        create.setOnClickListener(v -> openAuth(true));
        view.findViewById(R.id.buttonLogout).setOnClickListener(v -> vm.logout());

        vm.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            boolean signedIn = user != null;
            guest.setVisibility(signedIn ? View.GONE : View.VISIBLE);
            userBlock.setVisibility(signedIn ? View.VISIBLE : View.GONE);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).setLightStatusBar(signedIn);
            }
            if (user != null) {
                showUser(user, name, email);
            }
        });
        vm.getEncounters().observe(getViewLifecycleOwner(), list ->
                encounters.setText(countLabel(list)));
        vm.getMyReviewCount().observe(getViewLifecycleOwner(), count ->
                reviewCount.setText(String.valueOf(count == null ? 0 : count)));
        vm.refreshProfile();
    }

    private void showUser(User user, TextView name, TextView email) {
        name.setText(user.getName());
        email.setText(user.getEmail());
    }

    private String countLabel(List<Encounter> list) {
        int size = list == null ? 0 : list.size();
        return getResources().getQuantityString(R.plurals.encounters_count, size, size);
    }

    private void openAuth(boolean register) {
        Intent intent = new Intent(requireContext(), AuthActivity.class);
        intent.putExtra(AuthActivity.EXTRA_REGISTER, register);
        startActivity(intent);
        requireActivity().finish();
    }
}
