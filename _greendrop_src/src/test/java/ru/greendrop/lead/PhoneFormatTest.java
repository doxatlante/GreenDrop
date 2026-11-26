package ru.greendrop.lead;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PhoneFormatTest {
    @Test
    void normalizesRussianFormats() {
        for (String raw : new String[] {"+7 936 265-82-95", "8 (936) 265-82-95", "79362658295", "9362658295"}) {
            assertThat(PhoneFormat.normalize(raw)).isEqualTo("+79362658295");
        }
        assertThat(PhoneFormat.display("+79362658295")).isEqualTo("+7 936 265-82-95");
    }

    @Test
    void acceptsInternationalAndRejectsGarbage() {
        assertThat(PhoneFormat.normalize("+49 151 2345 6789")).isEqualTo("+4915123456789");
        assertThat(PhoneFormat.normalize("12345")).isNull();
        assertThat(PhoneFormat.normalize("abc")).isNull();
    }

    @Test
    void pluralizesSotki() {
        assertThat(LeadMessage.sotki(1)).isEqualTo("1 сотка");
        assertThat(LeadMessage.sotki(22)).isEqualTo("22 сотки");
        assertThat(LeadMessage.sotki(11)).isEqualTo("11 соток");
        assertThat(LeadMessage.sotki(100)).isEqualTo("100 соток");
    }
}
