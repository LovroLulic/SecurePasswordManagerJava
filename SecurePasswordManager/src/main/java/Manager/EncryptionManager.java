package Manager;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;



public class EncryptionManager {

    private static final String ALGORITHM="AES";
    private static final String PBKDF2_ALGORITHM="PBKDF2WithHmacSHA256";
    private static final String TRANSFORMATION="AES/GCM/NoPadding";
    private static final int PBKDF2_ITERATIONS = 600000;
    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_TAG_LENGTH = 128;
    private static final SecureRandom RANDOM=new SecureRandom();

    public static byte[] generateSalt(){
        byte[]salt=new byte[16];
        RANDOM.nextBytes(salt);
        return salt;
    }
    public static byte[] generateIV(){
        byte[] iv=new byte[12];
        RANDOM.nextBytes(iv);
        return iv;
    }

    public static SecretKey deriveKey(String masterpassword, byte[] salt){
        try {
            char[] masterPasswordChars = masterpassword.toCharArray();
            PBEKeySpec spec = new PBEKeySpec(masterPasswordChars, salt, PBKDF2_ITERATIONS, AES_KEY_SIZE);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM);
            byte[]key=factory.generateSecret(spec).getEncoded();
            return new SecretKeySpec(key, ALGORITHM);
        }catch(Exception _) {
            throw new RuntimeException("Could not derive key");
        }
    }

    public static byte[] encrypt(String data, SecretKey key, byte[] iv){
        try {
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE,key,gcmParameterSpec);
            byte[]plaintext=data.getBytes(StandardCharsets.UTF_8);
            return cipher.doFinal(plaintext);
        }catch(Exception _) {
            throw new RuntimeException("Could not encrypt data");
        }

    }

    public static String decrypt(byte[]encrypted, SecretKey key, byte[] iv){
        try{
            GCMParameterSpec gcmParameterSpec=new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            Cipher cipher=Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE,key,gcmParameterSpec);
            return new String((cipher.doFinal(encrypted)), StandardCharsets.UTF_8);

        }catch(Exception _) {
            throw new RuntimeException("Could not decrypt data");
        }
    }
}
