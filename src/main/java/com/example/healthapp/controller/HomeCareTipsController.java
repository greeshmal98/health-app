package com.example.healthapp.controller;

import com.example.healthapp.dto.AlternateRecepieRequest;
import com.example.healthapp.dto.HomeCareTipsRequest;
import com.example.healthapp.dto.HomeCareTipsResponse;
import com.example.healthapp.entity.User;
import com.example.healthapp.repository.UserRepo;
import com.example.healthapp.service.AiHomeCareTipsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/healthcare")
public class HomeCareTipsController {

    private final UserRepo userRepo;
    private final AiHomeCareTipsService aiHomeCareTipsService;

    public HomeCareTipsController(UserRepo userRepo, AiHomeCareTipsService aiHomeCareTipsService) {
        this.userRepo = userRepo;
        this.aiHomeCareTipsService = aiHomeCareTipsService;
    }


    @PostMapping("/tips")
    public ResponseEntity<HomeCareTipsResponse> getTips(@Valid @RequestBody HomeCareTipsRequest tipsRequest){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();

        User user = userRepo.findByUserName(userName)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(aiHomeCareTipsService.getHomeCareTipsForUser(user, tipsRequest));
    }
}
