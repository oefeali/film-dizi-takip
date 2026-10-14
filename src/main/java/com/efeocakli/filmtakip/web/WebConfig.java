package com.efeocakli.filmtakip.web;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Locale;

/**
 * Sayfa katmanı yapılandırması.
 * <ul>
 *   <li>Adres parametrelerindeki enum değerleri büyük/küçük harf duyarsız çevrilir
 *       ({@code ?status=izleniyor} = {@code ?status=IZLENIYOR}).</li>
 *   <li>Form alanlarındaki baştaki/sondaki boşluklar kırpılır; boş metin {@code null} olur.</li>
 * </ul>
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(new LenientEnumConverterFactory());
    }

    /** Enum dönüştürücü: boşluk kırpılır, harf büyütülür ({@link Locale#ROOT}: Türkçe "i" sorunu yok); boş değer {@code null}. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static final class LenientEnumConverterFactory implements ConverterFactory<String, Enum> {

        @Override
        public <T extends Enum> Converter<String, T> getConverter(Class<T> targetType) {
            return source -> {
                String value = source.strip();
                return value.isEmpty() ? null : (T) Enum.valueOf(targetType, value.toUpperCase(Locale.ROOT));
            };
        }
    }

    @ControllerAdvice(basePackageClasses = WebConfig.class)
    static class FormBindingAdvice {

        @InitBinder
        void trimStrings(WebDataBinder binder) {
            binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        }
    }
}
