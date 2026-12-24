package system_design.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import system_design.entity.User;
import system_design.mapper.UserMapper;
import system_design.model.UserDetails;
import system_design.repository.UserRepository;
import system_design.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public String createUser(UserDetails userDetails) {
        // Map DTO to JPA Entity using MapStruct
        User user = userMapper.toEntity(userDetails);

        // Save to PostgreSQL public.users table
        User savedUser = userRepository.save(user);

        return "User created successfully with ID: " + savedUser.getId();
    }
}
