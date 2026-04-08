package com.finance.service.impl;

import org.springframework.stereotype.Service;

import com.finance.dto.UserDTO;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.repository.UserRepository;
import com.finance.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserDTO getUserByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .build();
    }
}