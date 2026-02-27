package com.example.healthapp.service;

import com.example.healthapp.dto.HomeCareTipsRequest;
import com.example.healthapp.dto.HomeCareTipsResponse;
import com.example.healthapp.entity.User;


public interface AiHomeCareTipsService {
    HomeCareTipsResponse getHomeCareTipsForUser(User user,HomeCareTipsRequest tipsRequest);
}
