package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.mirea.ivanovrr.lapka.R;
import ru.mirea.ivanovrr.lapka.domain.models.Pet;
import ru.mirea.ivanovrr.lapka.domain.models.Review;
import ru.mirea.ivanovrr.lapka.domain.models.Shelter;

/** Экран 09. Страница приюта: контакты, питомцы, отзывы. */
public class ShelterDetailsFragment extends Fragment {

    private String shelterId = "";
    private String phone = "";
    private String address = "";
    private String shortName = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shelter_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        InkHeader.padTop(view.findViewById(R.id.buttonBack));
        view.findViewById(R.id.buttonBack).setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());

        shelterId = getArguments() == null ? "" : getArguments().getString("shelterId", "");
        MainViewModel vm = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireActivity()))
                .get(MainViewModel.class);

        TextView name = view.findViewById(R.id.textName);
        TextView type = view.findViewById(R.id.textType);
        TextView addressView = view.findViewById(R.id.textAddress);
        TextView phoneView = view.findViewById(R.id.textPhone);
        TextView hours = view.findViewById(R.id.textHours);
        TextView allPets = view.findViewById(R.id.textAllPets);
        TextView rating = view.findViewById(R.id.textRating);
        TextView message = view.findViewById(R.id.textMessage);

        PetTileAdapter pets = new PetTileAdapter();
        pets.setOnPetClickListener(pet -> openPet(view, pet));
        RecyclerView petList = view.findViewById(R.id.recyclerPets);
        petList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        petList.setAdapter(pets);

        ReviewAdapter reviews = new ReviewAdapter();
        RecyclerView reviewList = view.findViewById(R.id.recyclerReviews);
        reviewList.setLayoutManager(new LinearLayoutManager(requireContext()));
        reviewList.setAdapter(reviews);

        vm.getSelectedShelter().observe(getViewLifecycleOwner(), shelter -> {
            if (shelter == null) {
                return;
            }
            shortName = LapkaFormat.shortName(shelter.getName());
            phone = shelter.getPhone() == null ? "" : shelter.getPhone();
            address = shelter.getAddress() == null ? "" : shelter.getAddress();
            name.setText(shortName);
            type.setText(shelter.getType());
            boolean shop = shelter.getType() != null && shelter.getType().contains("Магазин");
            type.setBackgroundResource(shop ? R.drawable.bg_chip_outline : R.drawable.bg_chip_accent);
            String distance = LapkaFormat.distance(shelter.getId());
            addressView.setText(distance.isEmpty() ? address : address + "  · " + distance);
            phoneView.setText(phone);
            hours.setText(shelter.getWorkingHours() + "  " + getString(R.string.shelter_daily));
        });
        vm.getPets().observe(getViewLifecycleOwner(), list -> {
            List<Pet> shown = withMarta(list);
            pets.setItems(shown);
            allPets.setText(getString(R.string.shelter_all, shown.size()));
        });
        vm.getReviews().observe(getViewLifecycleOwner(), list -> {
            reviews.setItems(list);
            rating.setText(formatRating(list));
        });
        vm.getScreenMessage().observe(getViewLifecycleOwner(), text -> {
            if (text != null && text.startsWith("guest-review")) {
                message.setText(R.string.shelter_review_guest);
                message.setVisibility(View.VISIBLE);
            }
        });

        view.findViewById(R.id.buttonCall).setOnClickListener(v -> dial());
        view.findViewById(R.id.buttonRoute).setOnClickListener(v -> route());
        view.findViewById(R.id.buttonReview).setOnClickListener(v -> askReview(vm));
        vm.openShelter(shelterId);
    }

    private List<Pet> withMarta(List<Pet> list) {
        List<Pet> shown = list == null ? new ArrayList<>() : new ArrayList<>(list);
        if (!"s1".equals(shelterId)) {
            return shown;
        }
        for (Pet pet : shown) {
            if ("Марта".equals(pet.getName())) {
                return shown;
            }
        }
        shown.add(new Pet("p-marta", "s1", "Марта", "Шпиц", 11, "Девочка", "",
                "Ласковая, спокойно сидит на руках."));
        return shown;
    }

    private void openPet(View view, Pet pet) {
        String distance = LapkaFormat.distance(shelterId);
        String line = address;
        if (!distance.isEmpty()) {
            line = line + " · " + distance;
        }
        Bundle args = new Bundle();
        args.putString("name", pet.getName());
        args.putString("breed", pet.getBreedName());
        args.putString("meta", pet.getBreedName() + " · " + LapkaFormat.age(pet.getAgeMonths())
                + " · " + (pet.getGender() == null ? "" : pet.getGender().toLowerCase(Locale.forLanguageTag("ru"))));
        args.putString("description", pet.getDescription() == null ? "" : pet.getDescription());
        args.putString("shelterTitle", getString(R.string.pet_shelter, shortName));
        args.putString("shelterLine", line);
        args.putString("phone", phone);
    }

    private void askReview(MainViewModel vm) {
        View form = getLayoutInflater().inflate(R.layout.dialog_review, null);
        TextView edit = form.findViewById(R.id.editReview);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.shelter_review)
                .setView(form)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.shelter_review_send, (dialog, which) -> {
                    String text = edit.getText() == null ? "" : edit.getText().toString().trim();
                    if (!text.isEmpty()) {
                        vm.submitReview(shelterId, text);
                    }
                })
                .show();
    }

    private void dial() {
        if (phone.isEmpty()) {
            return;
        }
        String digits = phone.replace(" ", "").replace("–", "").replace("-", "");
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + digits)));
    }

    private void route() {
        if (address.isEmpty()) {
            return;
        }
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address))));
    }

    private static String formatRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return "0 · 0";
        }
        float sum = 0;
        for (Review review : reviews) {
            sum += review.getRating();
        }
        String score = String.format(Locale.forLanguageTag("ru"), "%.1f", sum / reviews.size());
        return score + "  · " + reviews.size();
    }
}
