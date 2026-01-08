package com.logistics.shipmentservice.auth.AuthController;

import com.logistics.shipmentservice.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService=authService;
    }
    @PostMapping("/register")
    public ResponseEntity<?>registerUser(@RequestBody Map<String,String> request){
        System.out.println("Register Controller");
        try {
            String email = request.get("email");
            String password = request.get("password");
            String role = request.get("roleName");
            String token = authService.register(email, password, role);
            System.out.println(email+password+role);
            return ResponseEntity.ok(Map.of("token", token));

        }catch(Exception e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }
    }
    @PostMapping("/login")
    public ResponseEntity<?>loginUser(@RequestBody Map<String,String>request){
        try{
            String email=request.get("email");
            String password=request.get("password");
            String token=authService.login(email,password);
            return ResponseEntity.ok(Map.of("token",token));
        }
        catch(Exception e){
            return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));
        }

    }
}
