package com.efeocakli.filmtakip.config;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.time.Clock;

/** Genel yapılandırma: saat kaynağı (test edilebilirlik için) ve form alanlarını kırpma. */
@Configuration
public class AppConfig {

    /** Tarih hesaplarının test edilebilmesi için saat bir bean olarak enjekte edilir. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** Tüm form alanlarındaki baştaki/sondaki boşlukları kırpar; boş metin null olur. */
    @ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
    static class FormBindingAdvice {

        @InitBinder
        void trimStrings(WebDataBinder binder) {
            binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        }
    }
}
