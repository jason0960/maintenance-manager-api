package com.setservicesinc.api.service;

import com.setservicesinc.api.dto.UserResponse;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.model.enums.Role;
import com.setservicesinc.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<UserResponse> getUsersByRole(Role role, User requestingUser) {
        return userRepository.findByRoleAndCompanyId(role, requestingUser.getCompany().getId())
                .stream()
                .map(UserResponse::from)
                .toList();
    }
}
