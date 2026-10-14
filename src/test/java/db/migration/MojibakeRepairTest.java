package db.migration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("V4 göçü — çift kodlanmış Türkçe metin onarımı")
class MojibakeRepairTest {

    @Test
    @DisplayName("Bozuk metin onarılır")
    void repairs() {
        assertThat(V4__bozuk_karakterleri_onar.fix("Orgun mÃ¼ziÄŸi ve kitaplÄ±k sahnesi iÃ§in"))
                .isEqualTo("Orgun müziği ve kitaplık sahnesi için");
        assertThat(V4__bozuk_karakterleri_onar.fix("Ä°kinci izlemede ritim"))
                .isEqualTo("İkinci izlemede ritim");
    }

    @Test
    @DisplayName("Doğru yazılmış ya da geri çözülemeyen metne dokunulmaz")
    void leavesCleanTextAlone() {
        assertThat(V4__bozuk_karakterleri_onar.fix("Çağ, şövalye, ığdır")).isEqualTo("Çağ, şövalye, ığdır");
        assertThat(V4__bozuk_karakterleri_onar.fix("Ã ve ğ birlikte")).isEqualTo("Ã ve ğ birlikte");
        assertThat(V4__bozuk_karakterleri_onar.fix(null)).isNull();
    }
}
