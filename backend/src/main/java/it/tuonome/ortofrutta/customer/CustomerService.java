package it.tuonome.ortofrutta.customer;

import it.tuonome.ortofrutta.common.BusinessException;
import it.tuonome.ortofrutta.common.NotFoundException;
import it.tuonome.ortofrutta.lookup.LookupService;
import it.tuonome.ortofrutta.lookup.LookupType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customers;
    private final LookupService lookups;

    public CustomerService(CustomerRepository customers, LookupService lookups) {
        this.customers = customers;
        this.lookups = lookups;
    }

    public List<CustomerDtos.Response> list() {
        return customers.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CustomerDtos.Response create(CustomerDtos.Request r) {
        requirePhoneForWhatsAppOptIn(r);
        checkType(r.typeId(), null);
        return toResponse(customers.save(new Customer(r.name(), r.phone(), r.email(), r.notes(),
                r.typeId(), r.whatsappOptIn())));
    }

    @Transactional
    public CustomerDtos.Response update(Long id, CustomerDtos.Request r) {
        requirePhoneForWhatsAppOptIn(r);
        Customer c = customers.findById(id).orElseThrow(() -> new NotFoundException("Cliente", id));
        checkType(r.typeId(), c.getTypeId());
        c.update(r.name(), r.phone(), r.email(), r.notes(), r.typeId(), r.whatsappOptIn());
        return toResponse(c);
    }

    private void requirePhoneForWhatsAppOptIn(CustomerDtos.Request request) {
        if (Boolean.TRUE.equals(request.whatsappOptIn())
                && (request.phone() == null || request.phone().isBlank())) {
            throw new BusinessException("Inserisci un numero di telefono prima di registrare il consenso WhatsApp");
        }
    }

    private void checkType(Long typeId, Long currentTypeId) {
        if (typeId != null && !typeId.equals(currentTypeId)) {
            lookups.requireActive(LookupType.CUSTOMER_TYPE, typeId, "Tipo di cliente");
        }
    }

    private CustomerDtos.Response toResponse(Customer c) {
        return new CustomerDtos.Response(c.getId(), c.getName(), c.getPhone(), c.getEmail(), c.getNotes(),
                c.getTypeId(), lookups.name(LookupType.CUSTOMER_TYPE, c.getTypeId()), c.isWhatsappOptIn(),
                c.getWhatsappOptInAt());
    }

    /** Un cliente con prenotazioni non si può eliminare: il vincolo del database risponde con HTTP 409. */
    @Transactional
    public void delete(Long id) {
        if (!customers.existsById(id)) {
            throw new NotFoundException("Cliente", id);
        }
        customers.deleteById(id);
        customers.flush();
    }
}
