package notification.system.Consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class EmailConsumer {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private JavaMailSender mailSender;

    public void readMessages(){
        List<MapRecord<String, Object, Object>> messages = redisTemplate.opsForStream()
                .read(Consumer.from("email-group", "consumer-1"),
                        StreamReadOptions.empty().count(1),
                        StreamOffset.create("notifications", ReadOffset.lastConsumed()));

        if(messages != null) {
            for(MapRecord<String, Object, Object> message : messages) {
                Map<Object , Object> data = message.getValue();
                String email = (String) data.get("email");

                SimpleMailMessage mail = new SimpleMailMessage();

                mail.setTo(email);
                mail.setSubject("welcome!");
                mail.setText("Signup successful. Welcome aboard!");

                mailSender.send(mail);

                System.out.println("Email bheja: " + email);
            }
        }
    }
}
