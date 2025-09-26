package com.sara.contact_update_be.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/otp")
public class VerifyOTPController {
    private static final Map<String, String> emailOtps = new ConcurrentHashMap<>();
    private static final Map<String, String> mobileOtps = new ConcurrentHashMap<>();

    private String generateOtp() {
        return String.valueOf(100000 + new Random().nextInt(900000));
    }


    @PostMapping("/send-email")
    public ResponseEntity<Map<String, String>> sendEmailOtp(@RequestBody Map<String, String> body) {

        if (body == null || !body.containsKey("email") || body.get("email").isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Email mancante");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
        String email = body.get("email");

        if (!isValidEmail(email)) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Email non valida");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        String sessionId = UUID.randomUUID().toString();
        String otp = generateOtp();
        emailOtps.put(sessionId, otp);

        System.out.println("OTP EMAIL generato per la sessione " + sessionId + ": " + otp);

        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("sessionId", sessionId);
        successResponse.put("message", "OTP inviato con successo.");

        return new ResponseEntity<>(successResponse, HttpStatus.OK);
    }


    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmailOtp(@RequestBody Map<String, String> body) {

        if (body == null || !body.containsKey("sessionId") || !body.containsKey("otp")) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Email o sessionId mancanti");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        String sessionId = body.get("sessionId");
        String otp = body.get("otp");
        String storedOtp = emailOtps.get(sessionId);

        boolean verified = storedOtp != null && storedOtp.equals(otp);

        if (verified) {
            emailOtps.remove(sessionId);
            System.out.println("OTP EMAIL VERIFICATO con sessionId: " + sessionId);
            Map<String, String> successResponse = new HashMap<>();
            successResponse.put("verified", "true");
            successResponse.put("message", "Verifica OTP riuscita.");
            return new ResponseEntity<>(successResponse, HttpStatus.OK);
        } else {
            // Se l'OTP non è corretto, non lo rimuoviamo per consentire un altro tentativo
            System.out.println("OTP EMAIL ERRATO per sessionId: " + sessionId);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("verified", "false");
            errorResponse.put("message", "OTP errato o scaduto. Riprova.");
            return new ResponseEntity<>(errorResponse, HttpStatus.OK);
        }
    }



    @PostMapping("/send-mobile")
    public ResponseEntity<Map<String, String>> sendMobileOtp(@RequestBody Map<String, String> body) {

        if (body == null || !body.containsKey("mobile") || body.get("mobile").isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Mobile mancante");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        String mobile = body.get("mobile");

        if (!isValidMobile(mobile)) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Mobile non valido");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        String sessionId = UUID.randomUUID().toString();
        String otp = generateOtp();
        mobileOtps.put(sessionId, otp);

        System.out.println("OTP MOBILE generato per la sessione " + sessionId + ": " + otp);

        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("sessionId", sessionId);
        successResponse.put("message", "OTP inviato con successo.");


        return new ResponseEntity<>(successResponse, HttpStatus.OK);
    }




    @PostMapping("/verify-mobile")
    public ResponseEntity<Map<String, String>> verifyMobileOtp(@RequestBody Map<String, String> body) {

        if (body == null || !body.containsKey("sessionId") || !body.containsKey("otp")) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Mobile o sessionId mancanti");
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        String sessionId = body.get("sessionId");
        String otp = body.get("otp");
        String storedOtp = mobileOtps.get(sessionId);

        boolean verified = storedOtp != null && storedOtp.equals(otp);

        if (verified) {
            mobileOtps.remove(sessionId);
            System.out.println("OTP MOBILE VERIFICATO con sessionId: " + sessionId);
            Map<String, String> successResponse = new HashMap<>();
            successResponse.put("verified", "true");
            successResponse.put("message", "OTP Verificato");
            return new ResponseEntity<>(successResponse, HttpStatus.OK);
        } else {
            System.out.println("OTP MOBILE ERRATO per sessionId: " + sessionId);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("verified", "false");
            errorResponse.put("message", "OTP errato");
            return new ResponseEntity<>(errorResponse, HttpStatus.OK);
        }
    }


    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    private boolean isValidMobile(String mobile) {
        String mobileRegex = "^(\\+39|0039)?3[0-9]{9}$";
        Pattern pattern = Pattern.compile(mobileRegex);
        return pattern.matcher(mobile).matches();
    }
}