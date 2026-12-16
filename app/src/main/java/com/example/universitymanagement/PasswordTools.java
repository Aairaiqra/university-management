package com.example.universitymanagement;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 hashes for the app's local accounts. */
final class PasswordTools {
    private PasswordTools(){}
    static final class Hash {
        final byte[] salt,value;
        final String algorithm;
        final int iterations;
        Hash(byte[] salt,byte[] value,String algorithm,int iterations){
            this.salt=salt;this.value=value;this.algorithm=algorithm;this.iterations=iterations;
        }
    }
    static Hash create(char[] password)throws GeneralSecurityException{
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        String algorithm="PBKDF2WithHmacSHA256";int rounds=600000;
        try{SecretKeyFactory.getInstance(algorithm);}
        catch(java.security.NoSuchAlgorithmException unavailable){
            // Older Android versions may only expose PBKDF2-HMAC-SHA1.
            algorithm="PBKDF2WithHmacSHA1";rounds=1300000;
        }
        return new Hash(salt,derive(password,salt,algorithm,rounds),algorithm,rounds);
    }
    static boolean matches(char[] password,byte[] salt,byte[] expected,String algorithm,int rounds)
            throws GeneralSecurityException{
        byte[] actual=derive(password,salt,algorithm,rounds);
        try{return MessageDigest.isEqual(expected,actual);}
        finally{java.util.Arrays.fill(actual,(byte)0);}
    }
    private static byte[] derive(char[] password,byte[] salt,String algorithm,int rounds)throws GeneralSecurityException{
        PBEKeySpec spec=new PBEKeySpec(password,salt,rounds,256);
        try{return SecretKeyFactory.getInstance(algorithm).generateSecret(spec).getEncoded();}
        finally{spec.clearPassword();}
    }
}
