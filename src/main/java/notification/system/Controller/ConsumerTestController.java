package notification.system.Controller;

import notification.system.Consumer.EmailConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class ConsumerTestController {

    @Autowired
    private EmailConsumer emailConsumer;

    @GetMapping("/consume")
    public String consume(){
        emailConsumer.readMessages();
        return "Consumer trigger ho gaya, console check karo";
    }
}
