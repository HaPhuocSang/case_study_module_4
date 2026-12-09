package com.example.project_web_real_estate.service.user_info_service;

import com.example.project_web_real_estate.dto.UserInfoUserDetails;
import com.example.project_web_real_estate.entity.Account;
import com.example.project_web_real_estate.repository.IAccountRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserInfoDetailService implements UserDetailsService {
    private final IAccountRepository accountRepository;

    public UserInfoDetailService(IAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = accountRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Username not found"));
        return new UserInfoUserDetails(account);
    }
}
