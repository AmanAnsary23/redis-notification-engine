package notification.system.Services;

import notification.system.Entity.User;
import notification.system.Repository.userRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class userServices {

    @Autowired
    private userRepository userRepository;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public User registerUser(User user) {
        User savedUser = userRepository.save(user);

        redisTemplate.opsForStream().add("notifications",
                Map.of(
                        "userId", savedUser.getId().toString(),
                        "email", savedUser.getEmail(),
                        "type","welcome_email"
                )
        );

        return savedUser;
    }
}
