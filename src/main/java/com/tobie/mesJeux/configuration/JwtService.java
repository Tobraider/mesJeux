package com.tobie.mesJeux.configuration;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Service;

import com.tobie.mesJeux.models.TokenJoueur;
import com.tobie.mesJeux.salon.services.SalonService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final KeyPair keyPair;

    private final PrivateKey privateKey;

    private final PublicKey publicKey;

    private final String SALON_ID_CLAIM = "salon";

    private final Map<String, TokenJoueur> listToken;

    @Autowired
    private final SalonService salonService;

    @Autowired
    public JwtService(SalonService salonService) {
        this.salonService = salonService;
        try {
            this.keyPair = generateRsaKeyPair(2048);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur lors de la génération des clés RSA", e);
        }
        this.privateKey = keyPair.getPrivate();
        this.publicKey = keyPair.getPublic();
        this.listToken = new HashMap<>();
    }

    public static KeyPair generateRsaKeyPair(int keySize) throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(keySize);
        return keyPairGenerator.generateKeyPair();
    }
    

    public String extractUsername(String token) {
        System.out.println("ici ca bug");
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver){
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails){
        String token = Jwts.builder()
            .subject(userDetails.getUsername())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 30))
            .signWith(privateKey)
            .compact();
        if (listToken.keySet().contains(userDetails.getUsername())){
            listToken.get(userDetails.getUsername()).setTokenUser(token);
        }else{
            listToken.put(userDetails.getUsername(), TokenJoueur.builder().tokenUser(token).tokenSalon("").build());
        }
        return token;
    }

    public String generateTokenSalon(UserDetails userDetails, String salonId){
        if (salonService.salonExist(salonId)){
            String token = Jwts.builder()
            .subject(userDetails.getUsername())
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 3))
            .signWith(privateKey)
            .claim(SALON_ID_CLAIM, salonId)
            .compact();
            if (listToken.keySet().contains(userDetails.getUsername())){
                listToken.get(userDetails.getUsername()).setTokenSalon(token);
            }else{
                listToken.put(userDetails.getUsername(), TokenJoueur.builder().tokenSalon(token).tokenUser("").build());
            }
            return token;
        }
        return null;
    }

    public String generateTokenByTwoToken(String tokenUser, String tokenSalon, UserDetails userDetails){
        System.out.println("je passe dans la fonction");
        final String username = extractUsername(tokenSalon);
        TokenJoueur tokenJoueur = listToken.get(username);
        if (tokenJoueur.getTokenUser().equals(tokenUser) && tokenJoueur.getTokenSalon().equals(tokenSalon)){
            listToken.get(username).setTokenSalon("");
            return generateToken(userDetails);
        }else{
            listToken.remove(username);
        }
        return null;
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        final String username = extractUsername(token);
        final String salonID = extractSalonID(token);
        System.out.println(listToken.get(username));
        System.out.println(token);
        System.out.println((listToken.get(username).getTokenUser().equals(token) || listToken.get(username).getTokenSalon().equals(token)));
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token) && salonService.joueurIn(username, salonID) && (listToken.get(username).getTokenUser().equals(token) || listToken.get(username).getTokenSalon().equals(token));
    }

    private String extractSalonID(String token) {
        final Claims claims = extractAllClaims(token);
        return claims.get(SALON_ID_CLAIM, String.class);
    }

    private boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }
    
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token){
        return Jwts
            .parser()
            .verifyWith(publicKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public void disconnect(String username, String token) {
        System.out.println(listToken);
        TokenJoueur tokenJoueur = listToken.get(username);
        if(tokenJoueur.getTokenSalon().equals(token) || tokenJoueur.getTokenUser().equals(token)){
            listToken.remove(username);
        }
        System.out.println(listToken);
    }

}
