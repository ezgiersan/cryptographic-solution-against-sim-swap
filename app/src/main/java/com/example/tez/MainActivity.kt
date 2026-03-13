package com.example.tez

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.tez.ui.theme.TezTheme
import com.example.tez.utils.KeyStoreHelper
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import android.util.Log
import android.util.Base64
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.sp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import org.json.JSONObject
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TezTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DynamicKeyInfoScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun DynamicKeyInfoScreen(modifier: Modifier = Modifier) {
    // State değişkenleri
    var statusMessage by remember { mutableStateOf("Anahtar çifti oluşturuluyor...") }
    var publicKey by remember { mutableStateOf("Henüz oluşturulmadı.") }
    var isPublicKeyVisible by remember { mutableStateOf(false) }
    var nonceBase64 by remember { mutableStateOf("Henüz üretilmedi.") }
    var signatureBase64 by remember { mutableStateOf("Henüz oluşturulmadı.") }
    var verificationMessage by remember { mutableStateOf("Henüz doğrulama yapılmadı.") }
    var isSignedNonceVisible by remember { mutableStateOf(false) }
    var isVerificationValid by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showKeyInfo by remember { mutableStateOf(false) }
    var consentForm by remember { mutableStateOf("Henüz oluşturulmadı.") }
    var signedConsentForm by remember { mutableStateOf("Henüz imzalanmadı.") }
    var isSignedConsentFormVisible by remember { mutableStateOf(false) }
    var isConsentFormVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()



    // Anahtar oluşturma işlemini başlat
    LaunchedEffect(Unit) {
        try {

            if (KeyStoreHelper.isKeyAlreadyGenerated()) {
                showDialog = true
            } else {

                val (nonceAndSignInfo, keyInfo, consentFormInfo) = handleKeyOperations(generateNewKey = true)
                statusMessage = keyInfo.first
                publicKey = keyInfo.second

                nonceBase64 = nonceAndSignInfo.first
                signatureBase64 = nonceAndSignInfo.second
                isVerificationValid = nonceAndSignInfo.third

                consentForm = consentFormInfo.first
                signedConsentForm = consentFormInfo.second

                showKeyInfo=true

            }


        } catch (e: Exception) {
            Log.e("DynamicKeyInfoScreen", "Hata oluştu: ${e.message}", e)
            statusMessage = "Hata oluştu: ${e.message}"
            nonceBase64 = "Nonce üretilemedi."
            signatureBase64 = "İmza oluşturulamadı."
            verificationMessage = "Doğrulama yapılamadı."
        }
    }

    // UI
    Column(
        modifier = modifier
            .padding(start = 16.dp, top = 32.dp, end = 16.dp, bottom = 32.dp)
            .verticalScroll(scrollState)) {

        if (showKeyInfo){
            // Durum mesajını göster
            Text(text = statusMessage)

            Spacer(modifier = Modifier.height(16.dp))

            // Toggle butonu

            Button(
                onClick = {
                    isPublicKeyVisible = !isPublicKeyVisible
                }
            ) {
                Text(text = if (isPublicKeyVisible) "Public Key'i Gizle" else "Public Key'i Göster")
            }


            // Public Key'i göster
            if (isPublicKeyVisible) {
                // Text(text = "Public Key:")
                Text(text = publicKey)
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Nonce'ı göster
            Row {
                Text(
                    text = "Nonce:",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 8.dp)
                )

                // nonceBase64 değerini göster
                Text(text = nonceBase64)
            }


            // İmzalanmış nonce'ı göster
            Button(onClick = {
                isSignedNonceVisible = !isSignedNonceVisible
            }) {
                Text(text = if (isSignedNonceVisible) "İmzalanmış Nonce'ı Gizle" else "İmzalanmış Nonce'ı Göster")
            }

            // Imzalanmış Nonce'ı göster
            if (isSignedNonceVisible) {
                Text(text = signatureBase64)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Doğrulama sonucunu göster
            VerificationBadge(isValid = isVerificationValid)

            Spacer(modifier = Modifier.height(32.dp))

            //Consent formu göster
            Button(onClick = {
                isConsentFormVisible = !isConsentFormVisible
            }) {
                Text(text = if (isConsentFormVisible) "Onay Formunu Gizle" else "Onay Formunu Göster")
            }
            if (isConsentFormVisible) {
                Text(text = consentForm)
            }

            Spacer(modifier = Modifier.height(16.dp))

            //İmzalanmış Consent formu göster
            Button(onClick = {
                isSignedConsentFormVisible = !isSignedConsentFormVisible
            }) {
                Text(text = if (isSignedConsentFormVisible) "İmzalanmış Onay Formunu Gizle" else "İmzalanmış Onay Formunu Göster")
            }
            if (isSignedConsentFormVisible) {
                Text(text = signedConsentForm)
            }

        }



        // Eğer showDialog true ise, AlertDialog'u göster
        if (showDialog) {
            AlertDialog(
                onDismissRequest = {},
                title = {
                    Text(text = "Anahtar Zaten Mevcut")
                },
                text = {
                    Text(text = "Anahtar zaten oluşturulmuş. Yeni bir anahtar çifti oluşturmak ister misiniz?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val (nonceAndSignInfo, keyInfo, consentFormInfo) = handleKeyOperations(generateNewKey = true)
                            statusMessage = keyInfo.first
                            publicKey = keyInfo.second

                            nonceBase64 = nonceAndSignInfo.first
                            signatureBase64 = nonceAndSignInfo.second
                            isVerificationValid = nonceAndSignInfo.third

                            consentForm = consentFormInfo.first
                            signedConsentForm = consentFormInfo.second

                            showDialog = false
                            showKeyInfo=true
                        }
                    ) {
                        Text("Evet")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            val (nonceAndSignInfo, keyInfo, consentFormInfo) = handleKeyOperations(generateNewKey = false)
                            statusMessage = keyInfo.first
                            publicKey = keyInfo.second

                            nonceBase64 = nonceAndSignInfo.first
                            signatureBase64 = nonceAndSignInfo.second
                            isVerificationValid = nonceAndSignInfo.third

                            consentForm = consentFormInfo.first
                            signedConsentForm = consentFormInfo.second

                            showDialog = false
                            showKeyInfo=true

                        }
                    ) {
                        Text("Hayır")
                    }
                }
            )
        }
    }
}

fun handleKeyOperations(generateNewKey: Boolean): Triple<Triple<String, String, Boolean>, Pair<String, String>, Pair<String, String>> {
    return try {
        // Eğer yeni anahtar oluşturulacaksa mevcut anahtarı sil
        if (generateNewKey) {
            if (KeyStoreHelper.isKeyAlreadyGenerated()) {
                KeyStoreHelper.deleteKeyPair()
            }
            KeyStoreHelper.generateKeyPair()
        }

        // Public Key'i al
        val publicKey = KeyStoreHelper.getPublicKey()

        // Nonce üret ve imzala
        val nonce = KeyStoreHelper.generateNonce()
        val nonceBase64 = Base64.encodeToString(nonce, Base64.DEFAULT)

        val signature = KeyStoreHelper.signNonce(nonce)
        val signatureBase64 = Base64.encodeToString(signature, Base64.DEFAULT)

        // Doğrulama
        val isValid = KeyStoreHelper.verifySignedNonce(nonce, signature)

        //Consent Formu imzala ve doğrula
        val consentForm = KeyStoreHelper.createConsentForm()
        val consentFormJson = JSONObject(consentForm).toString(4)

        val signedConsentForm = KeyStoreHelper.signConsentForm(consentForm)
        val signedConsentFormBase64 = Base64.encodeToString(signedConsentForm, Base64.DEFAULT)

        Log.d("KeyOperations", "İmzalanmış Consent Form: ${Base64.encodeToString(signedConsentForm, Base64.DEFAULT)}")

        val verifySignedConsentForm = KeyStoreHelper.verifySignedConsentForm(consentForm, signedConsentForm)
        Log.d("KeyOperations", "Consent Form imzası doğrulandı mı? $verifySignedConsentForm")


        // Değerleri döndür
        Triple(
            Triple(nonceBase64, signatureBase64, isValid),
            Pair(
                if (generateNewKey) "RSA 2048 bit yeni anahtar çifti başarıyla oluşturuldu."
                else "RSA 2048 bit mevcut anahtar kullanılıyor.",
                publicKey
            ),
            Pair(consentFormJson, signedConsentFormBase64)
        )
    } catch (e: Exception) {
        Triple(
            Triple("Nonce üretilemedi.", "İmza oluşturulamadı.", false),
            Pair("Hata oluştu: ${e.message}", "Public key oluşturulamadı."),
            Pair("ConsentForm üretilemedi.", "İmzalanmış ConsentForm alınamadı.")
        )
    }
}


@Preview(showBackground = true)
@Composable
fun KeyInfoScreenPreview() {
    TezTheme {
        DynamicKeyInfoScreen()
    }
}

@Composable
fun VerificationBadge(isValid: Boolean) {
    val backgroundColor = if (isValid) Color(0xFFDFF5E1) else Color(0xFFFDECEA)
    val borderColor = if (isValid) Color(0xFF4CAF50) else Color(0xFFF44336)
    val icon = if (isValid) Icons.Default.Check else Icons.Default.Close
    val text = if (isValid) "Doğrulama Başarılı" else "Doğrulama Hatalı"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, shape = RoundedCornerShape(32.dp))
            .border(1.dp, borderColor, shape = RoundedCornerShape(32.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = borderColor,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = borderColor,
            fontSize = 18.sp
        )
    }
}




