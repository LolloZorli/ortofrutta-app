package it.tuonome.ortofrutta.customer;

import it.tuonome.ortofrutta.company.CompanyScopedEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "customers")
@SQLRestriction(CompanyScopedEntity.RESTRICTION)
public class Customer extends CompanyScopedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 30)
    private String phone;

    @Column(length = 120)
    private String email;

    @Column(length = 500)
    private String notes;

    @Column(name = "whatsapp_opt_in", nullable = false)
    private boolean whatsappOptIn;

    @Column(name = "whatsapp_opt_in_at")
    private Instant whatsappOptInAt;

    /** Tipo di cliente (tipologica: privato, ristorante, azienda...). Facoltativo. */
    private Long typeId;

    protected Customer() {
    }

    public Customer(String name, String phone, String notes, Long typeId) {
        this(name, phone, null, notes, typeId);
    }

    public Customer(String name, String phone, String email, String notes, Long typeId) {
        this(name, phone, email, notes, typeId, null);
    }

    public Customer(String name, String phone, String email, String notes, Long typeId, Boolean whatsappOptIn) {
        update(name, phone, email, notes, typeId, whatsappOptIn);
    }

    public void update(String name, String phone, String notes, Long typeId) {
        update(name, phone, email, notes, typeId, null);
    }

    public void update(String name, String phone, String email, String notes, Long typeId) {
        update(name, phone, email, notes, typeId, null);
    }

    public void update(String name, String phone, String email, String notes, Long typeId, Boolean whatsappOptIn) {
        String normalizedPhone = phone == null || phone.isBlank() ? null : phone.trim();
        boolean phoneChanged = !Objects.equals(this.phone, normalizedPhone);
        this.typeId = typeId;
        this.name = name.trim();
        this.phone = normalizedPhone;
        this.email = email == null || email.isBlank() ? null : email.trim();
        this.notes = notes == null || notes.isBlank() ? null : notes.trim();
        if (this.phone == null || Boolean.FALSE.equals(whatsappOptIn)
                || (phoneChanged && !Boolean.TRUE.equals(whatsappOptIn))) {
            this.whatsappOptIn = false;
            this.whatsappOptInAt = null;
        } else if (Boolean.TRUE.equals(whatsappOptIn)) {
            if (!this.whatsappOptIn || phoneChanged) {
                this.whatsappOptInAt = Instant.now();
            }
            this.whatsappOptIn = true;
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getNotes() { return notes; }
    public Long getTypeId() { return typeId; }
    public boolean isWhatsappOptIn() { return whatsappOptIn; }
    public Instant getWhatsappOptInAt() { return whatsappOptInAt; }
}
