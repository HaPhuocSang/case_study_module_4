package com.example.project_web_real_estate.exception.old_password;

import com.example.project_web_real_estate.repository.IAccountRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class OldPasswordValidator implements ConstraintValidator<ValidOldPassword, String> {
    private final IAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public OldPasswordValidator(IAccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean isValid(String oldPassword, ConstraintValidatorContext context) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return accountRepository.findByUsername(authentication.getName()).map(account -> passwordEncoder.matches(oldPassword, account.getPassword())).orElse(false);
    }
}
