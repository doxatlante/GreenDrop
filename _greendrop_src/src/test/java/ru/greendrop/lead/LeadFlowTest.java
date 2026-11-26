package ru.greendrop.lead;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:leads;DB_CLOSE_DELAY=-1",
        "leads.dispatch-interval=PT1H"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class LeadFlowTest {
    private static final String VALID = """
        {"service":"Автополив","area":22,"name":"Иван","phone":"8 (936) 265-82-95",
         "contactMethod":"Написать в Telegram","comment":"Хочу осенью <b>","consent":true,"page":"/uslugi/avtopoliv"}""";

    @Autowired MockMvc mvc;
    @Autowired LeadRepository leads;
    @Autowired LeadDispatcher dispatcher;
    @MockitoBean TelegramClient telegram;

    @BeforeEach
    void setUp() {
        leads.deleteAll();
        when(telegram.configured()).thenReturn(true);
    }

    private void postLead(String json, int expected) throws Exception {
        mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expected));
    }

    @Test
    void validLeadIsSavedAndDeliveredWithContactDetails() throws Exception {
        postLead(VALID, 202);
        assertThat(leads.count()).isEqualTo(1);

        doNothing().when(telegram).send(anyString());
        dispatcher.dispatch();

        ArgumentCaptor<String> text = ArgumentCaptor.forClass(String.class);
        verify(telegram).send(text.capture());
        assertThat(text.getValue()).contains("Имя: Иван", "Телефон: +7 936 265-82-95",
                "Как связаться: Написать в Telegram", "Услуга: Автополив", "Площадь: 22 сотки",
                "Комментарий: Хочу осенью <b>", "Страница: /uslugi/avtopoliv");
        assertThat(leads.findAll().get(0).getDeliveredAt()).isNotNull();

        dispatcher.dispatch();
        verify(telegram).send(anyString()); // повторно не отправляется
    }

    @Test
    void failedDeliveryKeepsLeadForRetry() throws Exception {
        postLead(VALID, 202);
        doThrow(new TelegramClient.TelegramException("нет связи")).when(telegram).send(anyString());

        dispatcher.dispatch();

        Lead lead = leads.findAll().get(0);
        assertThat(lead.getDeliveredAt()).isNull();
        assertThat(lead.getAttempts()).isEqualTo(1);
    }

    @Test
    void invalidFieldsReturnMessagesPerField() throws Exception {
        mvc.perform(post("/api/leads").contentType(MediaType.APPLICATION_JSON).content("""
                {"service":"Взлом","area":10,"name":" ","phone":"abc","contactMethod":"Голубь","consent":false}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.service").exists())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.contactMethod").exists())
                .andExpect(jsonPath("$.errors.consent").exists());
        assertThat(leads.count()).isZero();
    }

    @Test
    void honeypotLeadIsIgnoredSilently() throws Exception {
        postLead(VALID.replace("\"consent\":true", "\"consent\":true,\"website\":\"spam.example\""), 202);
        assertThat(leads.count()).isZero();
        dispatcher.dispatch();
        verify(telegram, never()).send(anyString());
    }

    @Test
    void tooManyLeadsFromOneAddressAreRejected() throws Exception {
        for (int i = 0; i < 5; i++) postLead(VALID, 202);
        postLead(VALID, 429);
        assertThat(leads.count()).isEqualTo(5);
    }

    @Test
    void everyPublicPageRenders() throws Exception {
        for (String path : List.of("/", "/uslugi", "/uslugi/avtopoliv", "/uslugi/gazon", "/uslugi/blagoustrojstvo",
                "/uslugi/landshaftnyj-dizajn", "/uslugi/osveshchenie", "/uslugi/ozelenenie-i-uhod", "/portfolio", "/blog",
                "/blog/avtopoliv-zimoj", "/blog/rulonnyj-ili-posevnoj-gazon", "/blog/nuzhen-li-drenazh",
                "/o-kompanii", "/yuridicheskim-licam", "/kontakty", "/politika")) {
            mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("GreenDrop")));
        }
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk());
        mvc.perform(get("/uslugi/net-takoy")).andExpect(status().isNotFound());
    }
}
