package com.example.tez.utils;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.spec.RSAKeyGenParameterSpec;
import java.security.SecureRandom;
import java.security.Signature;

import org.json.JSONObject;



public class KeyStoreHelper {

    private static final String KEY_ALIAS = "myKeyAlias";
    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";

    public static boolean isKeyAlreadyGenerated() throws Exception{
        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        // Anahtar mevcut mu kontrol et
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            System.out.println("Anahtar mevcut değil.");
            return false;
        } else {
            System.out.println("Anahtar zaten mevcut.");
            return true;
        }
    }


    // RSA Anahtar Çifti Oluştur
    public static void generateKeyPair() throws Exception {
        long startTime = System.nanoTime();

        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_RSA, ANDROID_KEYSTORE
        );

        KeyGenParameterSpec keyGenParameterSpec = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                .setAlgorithmParameterSpec(
                        new java.security.spec.RSAKeyGenParameterSpec(2048, RSAKeyGenParameterSpec.F4)
                )
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
                .build();

        keyPairGenerator.initialize(keyGenParameterSpec);
        keyPairGenerator.generateKeyPair();

        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        System.out.println("Anahtar oluşturma süresi: " + durationInMillis + " ms");

    }

    // Public Key'i Al
    public static String getPublicKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (entry instanceof KeyStore.PrivateKeyEntry) {
            PublicKey publicKey = ((KeyStore.PrivateKeyEntry) entry).getCertificate().getPublicKey();
            System.out.println(Base64.encodeToString(publicKey.getEncoded(), Base64.NO_WRAP));
            return Base64.encodeToString(publicKey.getEncoded(), Base64.NO_WRAP);

        } else {
            throw new Exception("Anahtar bulunamadı.");
        }
    }

    // 128bit Nonce Üret
    public static byte[] generateNonce() {
        SecureRandom secureRandom = new SecureRandom();
        byte[] nonce = new byte[16];
        secureRandom.nextBytes(nonce);
        return nonce;
    }

    // Nonce'ı İmzala
    public static byte[] signNonce(byte[] nonce) throws Exception {
        long startTime = System.nanoTime();

        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (!(entry instanceof KeyStore.PrivateKeyEntry)) {
            throw new Exception("PrivateKeyEntry bulunamadı.");
        }

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(((KeyStore.PrivateKeyEntry) entry).getPrivateKey());
        signature.update(nonce);

        byte[] signatureBytes = signature.sign();

        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        System.out.println("Nonce imzalama süresi: " + durationInMillis + " ms");

        return signatureBytes;
    }

    // İmzalanmış Nonce'ı Doğrula
    public static boolean verifySignedNonce(byte[] nonce, byte[] signatureBytes) throws Exception {
        long startTime = System.nanoTime();

        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        PublicKey publicKey = keyStore.getCertificate(KEY_ALIAS).getPublicKey();
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(nonce);

        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        System.out.println("Nonce doğrulama süresi: " + durationInMillis + " ms");

        return signature.verify(signatureBytes);
    }

    //Mevcut anahtarı sil
    public static void deleteKeyPair() throws Exception{
        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        keyStore.deleteEntry(KEY_ALIAS);
    }

    //Json formatında consent form oluştur
    public static String createConsentForm() throws Exception {
        JSONObject json = new JSONObject();
        json.put("signer", "Ezgi Ersan");
        json.put("phone", "535555555");
        json.put("public key", getPublicKey());
        json.put("date", "April 2 2025");
        System.out.println("form" + json);
        return json.toString();
    }

    //Consent formu imzala
    public static byte[] signConsentForm(String json) throws Exception {
        long startTime = System.nanoTime();

        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        KeyStore.Entry entry = keyStore.getEntry(KEY_ALIAS, null);
        if (!(entry instanceof KeyStore.PrivateKeyEntry)) {
            throw new Exception("PrivateKeyEntry bulunamadı.");
        }

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(((KeyStore.PrivateKeyEntry) entry).getPrivateKey());
        signature.update(json.getBytes("UTF-8"));

        byte[] signatureBytes = signature.sign();

        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        System.out.println("Consent formu imzalama süresi: " + durationInMillis + " ms");

        return signatureBytes;
    }

    //İmzalanmış consent formu doğrula
    public static boolean verifySignedConsentForm(String jsonString, byte[] signatureBytes) throws Exception {
        long startTime = System.nanoTime();

        KeyStore keyStore = KeyStore.getInstance(ANDROID_KEYSTORE);
        keyStore.load(null);

        PublicKey publicKey = keyStore.getCertificate(KEY_ALIAS).getPublicKey();
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(jsonString.getBytes("UTF-8"));

        long endTime = System.nanoTime();
        long durationInMillis = (endTime - startTime) / 1_000_000;
        System.out.println("Consent formu doğrulama süresi: " + durationInMillis + " ms");

        return signature.verify(signatureBytes);
    }


}
