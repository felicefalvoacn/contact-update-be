package com.sara.contact_update_be.controller;

import com.sara.contact_update_be.model.User;
import com.sara.contact_update_be.services.LDAPService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/user-info")
public class UserInfoController {
    private static final String MOBILE_PREFIX_REGEX = "^((\\+|00)39)";
    @Autowired
    private LDAPService ldapService;

    @GetMapping("/get-email-mobile")
    public ResponseEntity<Map<String, String>> getUserInfo() {
        String uid = "felice"; //HEADER

        if (uid == null || uid.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "utente non riconosciuto"));
        }

        User u = ldapService.getUserInfoByUid(uid);

        if (u == null) {
            return ResponseEntity.ok(Map.of("email", "", "mobile", ""));
        }


        return ResponseEntity.ok(Map.of("email", (u.getEmail() != null) ? u.getEmail() : "", "mobile", (u.getMobile() != null) ? u.getMobile() : ""));

    }

    @PostMapping("/update")
    public ResponseEntity<Map<String, String>> updateUserInfo(@RequestBody Map<String, String> body) {
        String uid = "felice"; //header

        if (body.get("email") == null || body.get("email").isEmpty() ||  body.get("mobile") == null || body.get("mobile").isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Almeno un campo (email o mobile) deve essere valorizzato."));
        }

        String rawEmail = body.get("email");
        String rawMobile = body.get("mobile");

        User u = ldapService.getUserInfoByUid(uid);

        if (u == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "utente non riconosciuto o errore LDAP."));
        }

        String newEmail = (rawEmail != null) ? rawEmail.trim() : null;
        String newMobile = (rawMobile != null) ? normalizeMobile(rawMobile) : null;

        String oldEmail = u.getEmail();
        String oldMobile = normalizeMobile(u.getMobile());


        User userUpdates = new User();
        boolean isChanged = false;

        if (newEmail != null && !newEmail.equalsIgnoreCase(oldEmail)) {
            userUpdates.setEmail(newEmail);
            isChanged = true;
        }

        if (newMobile != null && !newMobile.equalsIgnoreCase(oldMobile)) {
            userUpdates.setMobile(newMobile);
            isChanged = true;
        }

        if (!isChanged) {
            return ResponseEntity.badRequest().body(Map.of("message", "dati uguali ai precedenti"));
        }

        if (ldapService.setUserInfoByUid(userUpdates)) {
            return ResponseEntity.ok(Map.of("message", "Aggiornamento eseguito con successo."));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Errore durante la modifica su LDAP"));
        }

    }


    private String normalizeMobile(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return null;
        }
        String normalized = mobile.replaceAll(MOBILE_PREFIX_REGEX, "");

        return normalized.trim();
    }
}