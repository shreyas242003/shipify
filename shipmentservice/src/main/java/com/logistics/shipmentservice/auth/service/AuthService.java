package com.logistics.shipmentservice.auth.service;

import com.logistics.shipmentservice.auth.config.JwtUtils;
import com.logistics.shipmentservice.auth.repository.RoleRepository;
import com.logistics.shipmentservice.auth.repository.UserRepository;
import com.logistics.shipmentservice.auth.entity.User;
import com.logistics.shipmentservice.auth.entity.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private JwtUtils jwtUtils;

    @Autowired
    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }
    public String register(String email,String password,String roleName)throws Exception{
        System.out.println("Register Service");
        if(userRepository.existsByEmail(email)){
            return "User already exists";
        }
        User user =new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        //orElseThrow is used because we have to handle the null pointer exception
        Role role=roleRepository.findByName(roleName).orElseThrow(()->new Exception("Role Not found"));

        if(!roleName.equals("SHIPPER") && !roleName.equals("DRIVER")){
            throw new Exception("Invalid role.Only Shipper or Driver alllowed");

        }

        user.setRole(role);
        userRepository.save(user);
        return jwtUtils.generateToken(user.getEmail());
    }
    public String login(String email,String password)throws Exception{
        Optional<User> userOpt=userRepository.findByEmail(email);
        if(!userOpt.isPresent()){
            throw new Exception("User not exist");
        }
        User user=userOpt.get();
        if(!passwordEncoder.matches(password,user.getPassword())){
            throw new Exception("Invalid Email or Password");
        }
        return jwtUtils.generateToken(user.getEmail());
    }

}
