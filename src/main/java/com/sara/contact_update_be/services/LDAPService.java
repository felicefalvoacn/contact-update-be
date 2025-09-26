package com.sara.contact_update_be.services;

import com.sara.contact_update_be.model.User;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLSocketFactory;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

import com.unboundid.ldap.sdk.*;
import com.unboundid.util.ssl.SSLUtil;
import com.unboundid.util.ssl.TrustAllTrustManager;

@Service
public class LDAPService {

    public User getUserInfoByUid(String uid) {
        if (uid == null || uid.trim().isEmpty()) {
            return null;
        }

        try (LDAPConnection forgerockConnection = ldapsConnection("192.168.1.34", 1636, "uid=admin", "forgerock4Sara_")) {
            SearchRequest searchRequest = new SearchRequest(
                    "o=sara",
                    SearchScope.SUB,
                    "(uid=" + uid + ")",
                    "mail", "mobile"
            );

            SearchResult result = forgerockConnection.search(searchRequest);

            if (result.getEntryCount() <= 0) {
                return null;
            }

            SearchResultEntry userEntry = result.getSearchEntries().get(0);
            User user = new User();

            if (userEntry.hasAttribute("mail")) {
                user.setEmail(userEntry.getAttribute("mail").getValue());
            }

            if (userEntry.hasAttribute("mobile")) {
                user.setMobile(userEntry.getAttribute("mobile").getValue());
            }

            return user;

        } catch (LDAPException e) {
            System.err.println("Errore durante la ricerca LDAP per l'UID " + uid + ": " + e.getMessage());
            return null;
        }
    }

    public Boolean setUserInfoByUid1(User u) {
        String uid = "felice"; //Header

        if (uid == null || uid.trim().isEmpty() || u == null) {
            System.err.println("Errore: UID o oggetto User non validi.");
            return false;
        }

        String userDn = getUserDnByUid(uid);

        List<Modification> modifications = new ArrayList<>();

        String newEmail = u.getEmail();
        String newMobile = u.getMobile();

        if (newEmail != null && !newEmail.trim().isEmpty()) {
            modifications.add(new Modification(
                    ModificationType.REPLACE,
                    "mail",
                    newEmail
            ));
        }

        if (newMobile != null && !newMobile.trim().isEmpty()) {
            modifications.add(new Modification(
                    ModificationType.REPLACE,
                    "mobile",
                    newMobile
            ));
        }

        if (modifications.isEmpty()) {
            System.out.println("Nessun campo valido ricevuto per l'aggiornamento per l'UID: " + uid);
            return false;
        }

        try (LDAPConnection forgerockConnection = ldapsConnection("192.168.1.34", 1636, "uid=admin", "forgerock4Sara_")) {

            ModifyRequest modifyRequest = new ModifyRequest(
                    userDn,
                    modifications
            );

            forgerockConnection.modify(modifyRequest);
            return true;

        } catch (LDAPException e) {
            System.err.println("Errore LDAP durante l'aggiornamento parziale per l'UID " + uid + ": " + e.getMessage());
            return false;
        }
    }


    public Boolean setUserInfoByUid(User u) {
        String uid = "felice";

        if (uid == null || uid.trim().isEmpty() || u == null) {
            System.err.println("Errore: UID o oggetto User non validi.");
            return false;
        }

        String userDn = getUserDnByUid(uid);
        if (userDn == null) {
            System.err.println("Errore: Impossibile trovare il DN per l'UID: " + uid);
            return false;
        }

        List<Modification> modifications = new ArrayList<>();
        String newEmail = u.getEmail();
        String newMobile = u.getMobile();

        boolean emailExists = false;
        boolean mobileExists = false;

        try (LDAPConnection forgerockConnection = ldapsConnection("192.168.1.34", 1636, "uid=admin", "forgerock4Sara_")) {
            SearchRequest currentDataRequest = new SearchRequest(
                    userDn,
                    SearchScope.BASE,
                    "(objectClass=inetOrgPerson)",
                    "mail", "mobile"
            );

            SearchResult currentResult = forgerockConnection.search(currentDataRequest);

            if (currentResult.getEntryCount() > 0) {
                SearchResultEntry entry = currentResult.getSearchEntries().get(0);
                emailExists = entry.hasAttribute("mail");
                mobileExists = entry.hasAttribute("mobile");
            }


            if (newEmail != null && !newEmail.trim().isEmpty()) {
                ModificationType type = emailExists ? ModificationType.REPLACE : ModificationType.ADD;
                modifications.add(new Modification(type, "mail", newEmail));
            }

            if (newMobile != null && !newMobile.trim().isEmpty()) {
                ModificationType type = mobileExists ? ModificationType.REPLACE : ModificationType.ADD;
                modifications.add(new Modification(type, "mobile", newMobile));
            }

            if (modifications.isEmpty()) {
                System.out.println("Nessun campo da aggiornare per l'UID: " + uid);
                return true;
            }

            ModifyRequest modifyRequest = new ModifyRequest(userDn, modifications);
            forgerockConnection.modify(modifyRequest);

            return true;

        } catch (LDAPException e) {
            System.err.println("Errore LDAP durante l'aggiornamento parziale per l'UID " + uid + ": " + e.getMessage());
            return false;
        }
    }



    private LDAPConnection ldapsConnection(String ldapHost, int ldapPort, String ldapBindDb, String ldapBindDnPassword) {
        LDAPConnection ldapConnection = null;
        try {
            SSLUtil sslUtil = new SSLUtil(null, new TrustAllTrustManager());
            SSLSocketFactory socketFactory = sslUtil.createSSLSocketFactory();
            ldapConnection = new LDAPConnection(socketFactory, ldapHost, ldapPort, ldapBindDb, ldapBindDnPassword);
        }catch (LDAPException | GeneralSecurityException e) {
            throw new RuntimeException("Errore nella connessione LDAP", e);
        }

        return ldapConnection;

    }

    private String getUserDnByUid(String uid) {

        if (uid == null || uid.trim().isEmpty()) {
            return null;
        }

        try (LDAPConnection forgerockConnection = ldapsConnection("192.168.1.34", 1636, "uid=admin", "forgerock4Sara_")) {
            SearchRequest searchRequest = new SearchRequest(
                    "o=sara",
                    SearchScope.SUB,
                    "(uid=" + uid + ")",
                    "dn"
            );

            SearchResult result = forgerockConnection.search(searchRequest);

            if (result.getEntryCount() <= 0) {
                return null;
            }

            SearchResultEntry userEntry = result.getSearchEntries().get(0);

            return userEntry.getDN();

        } catch (LDAPException e) {
            System.err.println("Errore LDAP durante la ricerca del DN per l'UID " + uid + ": " + e.getMessage());
            return null;
        }
    }
}
