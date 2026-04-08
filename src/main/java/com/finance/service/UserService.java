package com.finance.service;

import com.finance.dto.UserDTO;

public interface UserService {

    UserDTO getUserByUsername(String username);
}