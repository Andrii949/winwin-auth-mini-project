package data_api.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TransformController {
    @Value("${app.internal-token}")
    private String internalToken;


    @PostMapping("/transform")
    public Map<String, String> transform(
            @RequestHeader(value ="X-Internal-Token", required = false) String token,
            @RequestBody Map<String, String> body
    ) {

        if(token == null || !token.equals(internalToken)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid token");
        }

        String text = body.get("text");
        if(text == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing text");

        }

        String transformed = text.toUpperCase();

        return Map.of("result", transformed);


    }

}

