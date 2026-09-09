package com.dev.MindTrack.service;

import com.dev.MindTrack.entity.User;
import com.dev.MindTrack.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailServiceIMPL implements UserDetailsService {


    private final UserRepo userRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user = userRepo.findByUserName(username);

        if(user != null) {

            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUserName())
                    .password(user.getPassword())
//                    .roles(user.getRoles().toArray(new String[0]))
                    .build();
        } else {
            throw new UsernameNotFoundException("User Not Found with this Username :" + username);
        }

    }
}
