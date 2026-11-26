package ru.greendrop.lead;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeadRequest(
        @NotBlank(message = "Укажите услугу") String service,
        @Min(value = 1, message = "Укажите площадь от 1 сотки") @Max(value = 1000, message = "Слишком большая площадь") Integer area,
        @NotBlank(message = "Укажите имя") @Size(max = 80, message = "Имя слишком длинное") String name,
        @NotBlank(message = "Укажите телефон") @Size(max = 30, message = "Проверьте номер телефона") String phone,
        @NotBlank(message = "Выберите способ связи") String contactMethod,
        @Size(max = 120, message = "Название слишком длинное") String company,
        @Size(max = 1000, message = "Сократите комментарий до 1000 символов") String comment,
        @Size(max = 200) String page,
        @NotNull(message = "Нужно согласие на обработку данных") @AssertTrue(message = "Нужно согласие на обработку данных") Boolean consent,
        /* Скрытое поле-ловушка: его заполняют только спам-боты. */
        @Size(max = 200) String website) {

    @AssertTrue(message = "Выберите услугу из списка")
    public boolean isServiceKnown() { return service == null || LeadOptions.SERVICES.contains(service); }

    @AssertTrue(message = "Выберите способ связи из списка")
    public boolean isContactMethodKnown() { return contactMethod == null || LeadOptions.CONTACT_METHODS.contains(contactMethod); }

    @AssertTrue(message = "Проверьте номер телефона")
    public boolean isPhoneValid() { return phone == null || phone.isBlank() || PhoneFormat.normalize(phone) != null; }
}
