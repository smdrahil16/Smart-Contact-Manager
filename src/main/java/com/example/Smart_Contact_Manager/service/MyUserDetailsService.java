package com.example.Smart_Contact_Manager.service;

import com.example.Smart_Contact_Manager.model.User;
import com.example.Smart_Contact_Manager.model.UserPrincipal;
import com.example.Smart_Contact_Manager.repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
        User user = repo.findByUserName(username);
        if(user == null){
            throw new UsernameNotFoundException("Error 404 User Not Found");
        }
        return new UserPrincipal(user);
    }

}
