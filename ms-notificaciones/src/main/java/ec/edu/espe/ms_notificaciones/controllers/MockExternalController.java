package ec.edu.espe.ms_notificaciones.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/mock-external")
public class MockExternalController {

    @PostMapping("/email")
    public ResponseEntity<Map<String, String>> mockEmailService(@RequestBody Map<String, Object> emailData) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Email simulado enviado correctamente");
        response.put("recipient", emailData.get("recipient").toString());
        response.put("subject", emailData.get("subject").toString());
        response.put("timestamp", LocalDateTime.now().toString());

        System.out.println("📧 MOCK EMAIL SERVICE:");
        System.out.println("   Para: " + emailData.get("recipient"));
        System.out.println("   Asunto: " + emailData.get("subject"));
        System.out.println("   Cuerpo: " + emailData.get("body"));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/sms")
    public ResponseEntity<Map<String, String>> mockSMSService(@RequestBody Map<String, Object> smsData) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "SMS simulado enviado correctamente");
        response.put("phone", smsData.get("phone").toString());
        response.put("timestamp", LocalDateTime.now().toString());

        System.out.println("📱 MOCK SMS SERVICE:");
        System.out.println("   Para: " + smsData.get("phone"));
        System.out.println("   Mensaje: " + smsData.get("message"));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/push")
    public ResponseEntity<Map<String, String>> mockPushService(@RequestBody Map<String, Object> pushData) {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Push notification simulada enviada correctamente");
        response.put("deviceId", pushData.get("deviceId").toString());
        response.put("timestamp", LocalDateTime.now().toString());

        System.out.println("🔔 MOCK PUSH NOTIFICATION SERVICE:");
        System.out.println("   Device ID: " + pushData.get("deviceId"));
        System.out.println("   Título: " + pushData.get("title"));
        System.out.println("   Mensaje: " + pushData.get("message"));

        return ResponseEntity.ok(response);
    }
}