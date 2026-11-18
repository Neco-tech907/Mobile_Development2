package ru.mirea.ivanovrr.lapka.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.mirea.ivanovrr.lapka.R;

/**
 * Экран входа, регистрации и сброса пароля.
 * Activity только рисует состояние из AuthViewModel и передаёт ей нажатия.
 */
public class AuthActivity extends AppCompatActivity {

    private static final String TAG = AuthActivity.class.getSimpleName();
    public static final String EXTRA_REGISTER = "register";

    private AuthViewModel vm;

    private TextView textTitle;
    private TextView textSubtitle;
    private View layoutName;
    private View layoutPasswordRepeat;
    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextPasswordRepeat;
    private Button buttonLogin;
    private Button buttonRegister;
    private Button buttonCreateAccount;
    private Button buttonGuest;
    private View buttonBack;
    private View imageLogo;
    private TextView textToLogin;
    private TextView textForgot;
    private ProgressBar progressBar;
    private TextView textViewStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "AuthActivity created");

        vm = new ViewModelProvider(this, new ViewModelFactory(this)).get(AuthViewModel.class);

        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_auth);
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return insets;
        });

        textTitle = findViewById(R.id.textTitle);
        textSubtitle = findViewById(R.id.textSubtitle);
        layoutName = findViewById(R.id.layoutName);
        layoutPasswordRepeat = findViewById(R.id.layoutPasswordRepeat);
        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextPasswordRepeat = findViewById(R.id.editTextPasswordRepeat);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        buttonCreateAccount = findViewById(R.id.buttonCreateAccount);
        buttonGuest = findViewById(R.id.buttonGuest);
        buttonBack = findViewById(R.id.buttonBack);
        imageLogo = findViewById(R.id.imageLogo);
        textToLogin = findViewById(R.id.textToLogin);
        textForgot = findViewById(R.id.textForgot);
        progressBar = findViewById(R.id.progressBar);
        textViewStatus = findViewById(R.id.textViewStatus);

        vm.getRegisterMode().observe(this, this::showRegisterMode);
        vm.getLoading().observe(this, this::showLoading);
        vm.getError().observe(this, message -> {
            if (!TextUtils.isEmpty(message)) {
                textViewStatus.setTextColor(getColor(R.color.colorError));
                textViewStatus.setText(message);
                textViewStatus.setVisibility(View.VISIBLE);
            } else if (TextUtils.isEmpty(vm.getInfoMessage().getValue())) {
                textViewStatus.setVisibility(View.GONE);
            }
        });
        vm.getInfoMessage().observe(this, message -> {
            if (!TextUtils.isEmpty(message)) {
                textViewStatus.setTextColor(getColor(R.color.colorSuccess));
                textViewStatus.setText(message);
                textViewStatus.setVisibility(View.VISIBLE);
            } else if (TextUtils.isEmpty(vm.getError().getValue())) {
                textViewStatus.setVisibility(View.GONE);
            }
        });
        vm.getSignedInUser().observe(this, user -> {
            if (user == null) {
                return;
            }
            openMain(getString(R.string.auth_welcome, user.getName()));
        });

        buttonLogin.setOnClickListener(v -> vm.login(
                editTextEmail.getText().toString(),
                editTextPassword.getText().toString()));

        buttonRegister.setOnClickListener(v -> vm.register(
                editTextName.getText().toString(),
                editTextEmail.getText().toString(),
                editTextPassword.getText().toString(),
                editTextPasswordRepeat.getText().toString()));

        buttonCreateAccount.setOnClickListener(v -> vm.setRegisterMode(true));
        textToLogin.setOnClickListener(v -> vm.setRegisterMode(false));
        buttonBack.setOnClickListener(v -> vm.setRegisterMode(false));
        buttonGuest.setOnClickListener(v -> openMain(null));
        textForgot.setOnClickListener(v -> openResetPasswordDialog());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (vm.isRegisterMode()) {
                    vm.setRegisterMode(false);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            vm.checkSession();
            if (getIntent().getBooleanExtra(EXTRA_REGISTER, false)) {
                vm.setRegisterMode(true);
            }
        }
    }

    private void openResetPasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_input, null);
        TextInputLayout inputLayout = dialogView.findViewById(R.id.inputLayout);
        TextInputEditText editInput = dialogView.findViewById(R.id.editInput);
        inputLayout.setHint(getString(R.string.auth_email_hint));
        editInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        editInput.setText(editTextEmail.getText());

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.auth_reset_title)
                .setView(dialogView)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.auth_reset_send, (dialog, which) -> {
                    String email = editInput.getText() == null ? "" : editInput.getText().toString();
                    vm.resetPassword(email);
                })
                .show();
    }

    private void showRegisterMode(Boolean enabled) {
        boolean register = Boolean.TRUE.equals(enabled);
        int registerOnly = register ? View.VISIBLE : View.GONE;
        int loginOnly = register ? View.GONE : View.VISIBLE;

        textTitle.setText(register ? R.string.auth_register_title : R.string.auth_login_title);
        textSubtitle.setText(register ? R.string.auth_register_subtitle
                : R.string.auth_login_subtitle);

        layoutName.setVisibility(registerOnly);
        layoutPasswordRepeat.setVisibility(registerOnly);
        buttonRegister.setVisibility(registerOnly);
        textToLogin.setVisibility(registerOnly);
        buttonBack.setVisibility(registerOnly);

        buttonLogin.setVisibility(loginOnly);
        buttonCreateAccount.setVisibility(loginOnly);
        buttonGuest.setVisibility(loginOnly);
        textForgot.setVisibility(loginOnly);
    }

    private void showLoading(Boolean isLoading) {
        boolean loading = Boolean.TRUE.equals(isLoading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!loading);
        buttonRegister.setEnabled(!loading);
        buttonCreateAccount.setEnabled(!loading);
        buttonGuest.setEnabled(!loading);
        textForgot.setEnabled(!loading);
    }

    private void openMain(String welcomeMessage) {
        Intent intent = new Intent(this, MainActivity.class);
        if (welcomeMessage != null && !welcomeMessage.isEmpty()) {
            intent.putExtra(MainActivity.EXTRA_WELCOME_MESSAGE, welcomeMessage);
        }
        startActivity(intent);
        finish();
    }
}
