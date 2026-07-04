package notification.system.Controller;

import notification.system.Entity.User;
import notification.system.Services.userServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class userController {

    @Autowired
    private userServices userServices;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        User savedUser = userServices.registerUser(user);
        return ResponseEntity.ok(savedUser);
    }
}
