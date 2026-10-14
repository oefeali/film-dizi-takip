package com.efeocakli.filmtakip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Film ve Dizi Takip Sistemi - uygulama giris noktasi.
 *
 * @SpringBootApplication anotasyonu; otomatik yapilandirma (auto-configuration),
 * bilesen taramasi (component scan) ve yapilandirma ozelliklerini tek seferde acar.
 */
@SpringBootApplication
public class FilmTakipApplication {

    public static void main(String[] args) {
        SpringApplication.run(FilmTakipApplication.class, args);
    }
}
