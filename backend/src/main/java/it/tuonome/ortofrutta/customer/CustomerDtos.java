package it.tuonome.ortofrutta.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;

import java.time.Instant;

public final class CustomerDtos {

    private CustomerDtos() {
    }

    public record Request(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 30) String phone,
            @Email @Size(max = 120) String email,
            @Size(max = 500) String notes,
            Long typeId,
            Boolean whatsappOptIn
    ) {
        public Request(String name, String phone, String notes, Long typeId) {
            this(name, phone, null, notes, typeId, null);
        }
    }

    public record Response(Long id, String name, String phone, String email, String notes, Long typeId, String type,
                           boolean whatsappOptIn, Instant whatsappOptInAt) {
    }
}
