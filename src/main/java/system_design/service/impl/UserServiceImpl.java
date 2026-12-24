package system_design.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import system_design.entity.User;
import system_design.event.UserRegisteredEvent;
import system_design.mapper.UserMapper;
import system_design.model.UserDetails;
import system_design.repository.UserRepository;
import system_design.service.UserService;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;

    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    @Value("${app.kafka.topic}")
    private String userRegisteredTopic;

    @Override
    @Transactional
    public String createUser(UserDetails userDetails) {
        // 1. Map DTO to Entity and persist to PostgreSQL
        User user = userMapper.toEntity(userDetails);
        User savedUser = userRepository.save(user);

        // 2. Build the Kafka event payload
        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .mobile(savedUser.getMobile())
                .registeredAt(savedUser.getCreatedAt())
                .build();

        // 3. Publish event to Kafka (using userId as partition key)
        kafkaTemplate.send(userRegisteredTopic, String.valueOf(savedUser.getId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish UserRegisteredEvent for userId={}", savedUser.getId(), ex);
                    } else {
                        log.info("Published UserRegisteredEvent for userId={} to topic={} [partition={}, offset={}]",
                                savedUser.getId(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });

        return "User created successfully with ID: " + savedUser.getId();
    }
}
