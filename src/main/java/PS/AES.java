package PS;
import javax.crypto.Cipher;
import javax.crypto.spec.*;
import java.util.Base64;


public class AES {

	private static final String KEY = "YourSecretKey123"; 
    private static final byte[] IV = new byte[16];
    
    public static String encrypt(String plainText) { // 123 
        try {
            
         IvParameterSpec ivSpec = new IvParameterSpec(IV);
      SecretKeySpec keySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");

         Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
         cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
            // 11001100
            return Base64.getEncoder().encodeToString(encrypted);
            //oBjYwclNA00Kt/CERz+ECg==
        
        } catch (Exception e) {
            System.err.println(e);
            return "ENCRYPT_ERR";
        }
    }

    public static String decrypt(String cipherText) {
        try {
            
   IvParameterSpec ivspec = new IvParameterSpec(IV);
  SecretKeySpec skeySpec = new SecretKeySpec(KEY.getBytes("UTF-8"), "AES");
    
   Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
    cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivspec);
    
    byte[] decodedBytes = Base64.getDecoder().decode(cipherText);
    // oBjYwclNA00Kt/CERz+ECg==
    byte[] original = cipher.doFinal(decodedBytes); // 001100011101
    return new String(original, "UTF-8"); // 123 
    
        } catch (Exception e) {
            System.err.println(e);
            return "DECRYPT_ERR";
        }
    }
	
}
