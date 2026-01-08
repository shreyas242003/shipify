package com.logistics.shipmentservice.auth.service;

import com.logistics.shipmentservice.auth.entity.User;
import com.logistics.shipmentservice.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.task.TaskExecutionProperties;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException{
        System.out.println("UserDetails called xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        User user =userRepository.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("User not found with given email"));
        GrantedAuthority authority=new SimpleGrantedAuthority("ROLE_"+user.getRole().getName());
        //Used to create the userDetails
        UserDetails userDetails=new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.getEnabled(),
                true,true,true,
                Collections.singleton(authority)
        );

        return  userDetails;

    }
}
