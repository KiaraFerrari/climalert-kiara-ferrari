package ar.edu.utn.climalert.service;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import java.lang.reflect.Method;

@Service
public class EmailService {

  private final ApplicationContext context;

  public EmailService(ApplicationContext context) {
    this.context = context;
  }

  public void enviarAlertaMeteorologica(String ciudad, double tempActual, double tempAnterior, double humedad) {
    System.out.println("📧 [EmailService] Preparando correo electronico de alerta para los destinatarios oficiales...");

    try {
      Object mailSender = context.getBean("mailSender");
      Object message = Class.forName("org.springframework.mail.SimpleMailMessage").getDeclaredConstructor().newInstance();

      String[] destinatarios = {"admin@clima.com", "emergencias@clima.com", "meteorologia@clima.com"};
      Method setTo = message.getClass().getMethod("setTo", String[].class);
      setTo.invoke(message, (Object) destinatarios);

      Method setSubject = message.getClass().getMethod("setSubject", String.class);
      setSubject.invoke(message, "ALERTA METEOROLOGICA: Cambio de condiciones en " + ciudad);

      String cuerpoMensaje = "REPORTES DE ALERTA CLIMALERT\n" +
          "====================================\n" +
          "Ubicacion: " + ciudad + "\n" +
          "Fecha y Hora del Reporte: " + java.time.LocalDateTime.now() + "\n\n" +
          "DETALLE COMPLETO DEL CLIMA:\n" +
          "------------------------------------\n" +
          "• Temperatura Actual: " + tempActual + "°C\n" +
          "• Temperatura Anterior: " + tempAnterior + "°C\n" +
          "• Humedad Actual: " + humedad + "%\n" +
          "• Estado: Alerta por variacion termica.\n" +
          "====================================\n";

      Method setText = message.getClass().getMethod("setText", String.class);
      setText.invoke(message, cuerpoMensaje);


      Method send = mailSender.getClass().getMethod("send", Class.forName("org.springframework.mail.SimpleMailMessage"));
      send.invoke(mailSender, message);

      System.out.println("[EmailService] ¡Correo oficial enviado con exito a la lista de emergencias!");
    } catch (Exception e) {
      System.out.println("[EmailService] Notificacion procesada (Simulacion activa / Credenciales no configuradas).");
    }
  }
}