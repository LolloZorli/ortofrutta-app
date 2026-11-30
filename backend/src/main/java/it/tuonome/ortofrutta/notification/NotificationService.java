package it.tuonome.ortofrutta.notification;

import it.tuonome.ortofrutta.config.AppProperties;
import it.tuonome.ortofrutta.common.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Arrays;
import java.util.List;

@Service
public class NotificationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    private final JdbcClient jdbc;
    private final JavaMailSender mailSender;
    private final AppProperties props;

    public record CustomerOrderNotice(long companyId, String customerEmail, String customerName, String companyName,
                                      long orderId, String status, String fulfillment, String date,
                                      String items, String total, boolean alertStore) { }

    public NotificationService(JdbcClient jdbc, JavaMailSender mailSender, AppProperties props) {
        this.jdbc = jdbc;
        this.mailSender = mailSender;
        this.props = props;
    }

    @TransactionalEventListener
    public void sendCustomerOrderNotice(CustomerOrderNotice notice) {
        String subject = "Ordine " + notice.orderId() + " - " + notice.status();
        String body = "Ciao " + notice.customerName() + ",\n\n"
                + "il tuo ordine presso " + notice.companyName() + " è " + notice.status().toLowerCase() + ".\n"
                + notice.fulfillment() + " · " + notice.date() + "\n\n"
                + notice.items() + "\nTotale: " + notice.total() + "\n\n"
                + "Per informazioni contatta il negozio.";
        sendMail(notice.customerEmail(), subject, body, "avviso ordine cliente " + notice.orderId());

        if (notice.alertStore()) {
            String recipients = jdbc.sql("""
                    select string_agg(distinct u.email, ',')
                    from company_memberships m
                    join roles r on r.id = m.role_id and r.company_id = m.company_id
                    join users u on u.id = m.user_id
                    where m.company_id = :companyId and r.code = 'ADMIN'
                      and m.enabled and m.approved and u.enabled and u.email is not null
                    """).param("companyId", notice.companyId()).query(String.class).optional()
                    .orElseGet(() -> props.notifications() == null ? null : props.notifications().recipientEmails());
            sendMail(recipients, "Nuovo ordine cliente - " + notice.companyName(),
                    "È arrivato un nuovo ordine cliente (#" + notice.orderId() + ").\n"
                            + notice.customerName() + " · " + notice.fulfillment() + " · " + notice.date() + "\n\n"
                            + notice.items() + "\nTotale: " + notice.total(),
                    "avviso nuovo ordine cliente " + notice.orderId());
        }
    }

    public void sendSupplierOrder(String recipient, String supplierName, long orderId, String items, String notes) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject("Ordine di acquisto " + orderId);
        message.setText("Buongiorno " + supplierName + ",\n\n"
                + "inviamo il seguente ordine:\n\n" + items
                + (notes == null || notes.isBlank() ? "" : "\n\nNote: " + notes) + "\n\nGrazie.");
        try {
            mailSender.send(message);
        } catch (RuntimeException mailError) {
            LOGGER.warn("Impossibile inviare l'ordine fornitore {}", orderId, mailError);
            throw new BusinessException("Email non inviata. Controlla la configurazione SMTP e riprova");
        }
    }

    private void sendMail(String recipients, String subject, String body, String context) {
        if (recipients == null || recipients.isBlank()) return;
        String[] to = Arrays.stream(recipients.split(","))
                .map(String::trim).filter(value -> !value.isEmpty()).toArray(String[]::new);
        if (to.length == 0) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (RuntimeException mailError) {
            LOGGER.warn("Impossibile inviare {}", context, mailError);
        }
    }

    @Scheduled(cron = "${NOTIFICATION_CRON:0 0 8 * * *}", zone = "Europe/Rome")
    public void sendStockAlerts() {
        String recipients = props.notifications() == null ? null : props.notifications().recipientEmails();
        if (recipients == null || recipients.isBlank()) return;

        List<String> lowStock = jdbc.sql("""
                select c.name || ': ' || p.name || ' (' || coalesce(sum(l.remaining_quantity), 0) || '/' || p.min_stock || ')'
                from products p
                join companies c on c.id = p.company_id
                join units u on u.id = p.unit_id and u.company_id = p.company_id
                left join lots l on l.product_id = p.id and l.company_id = p.company_id
                where p.active and p.min_stock > 0
                group by c.name, p.name, p.min_stock
                having coalesce(sum(l.remaining_quantity), 0) < p.min_stock
                order by c.name, p.name
                """).query((rs, row) -> rs.getString(1)).list();

        List<String> expiring = jdbc.sql("""
                select c.name || ': ' || p.name || ' (' || l.remaining_quantity || ' ' || u.short_label || ') scade il ' || l.expires_at
                from lots l
                join companies c on c.id = l.company_id
                join products p on p.id = l.product_id and p.company_id = l.company_id
                join units u on u.id = p.unit_id and u.company_id = p.company_id
                where l.remaining_quantity > 0 and l.expires_at is not null
                  and l.expires_at <= current_date + interval '3 days'
                order by c.name, l.expires_at, p.name
                """).query((rs, row) -> rs.getString(1)).list();

        List<String> customerOrders = jdbc.sql("""
                select c.name || ': ordine #' || o.id || ' · ' || cu.name || ' · '
                       || to_char(o.pickup_date, 'DD/MM/YYYY') || ' · ' || o.status
                from customer_orders o
                join companies c on c.id = o.company_id
                join customers cu on cu.id = o.customer_id and cu.company_id = o.company_id
                where o.status in ('NEW', 'READY') and o.pickup_date <= current_date + 1
                order by o.pickup_date, o.id
                limit 100
                """).query((rs, row) -> rs.getString(1)).list();

        List<String> supplierOrders = jdbc.sql("""
                select c.name || ': ordine fornitore #' || o.id || ' · ' || s.name
                       || ' · inviato il ' || to_char(o.sent_at, 'DD/MM/YYYY')
                from supplier_orders o
                join companies c on c.id = o.company_id
                join suppliers s on s.id = o.supplier_id and s.company_id = o.company_id
                where o.status = 'SENT' and o.sent_at < now() - interval '2 days'
                order by o.sent_at
                limit 100
                """).query((rs, row) -> rs.getString(1)).list();

        if (lowStock.isEmpty() && expiring.isEmpty() && customerOrders.isEmpty() && supplierOrders.isEmpty()) return;

        StringBuilder body = new StringBuilder("Avvisi Ortofrutta\n\n");
        if (!lowStock.isEmpty()) {
            body.append("Prodotti sotto scorta:\n").append(String.join("\n", lowStock)).append("\n\n");
        }
        if (!expiring.isEmpty()) {
            body.append("Lotti in scadenza entro 3 giorni:\n").append(String.join("\n", expiring));
        }
        if (!customerOrders.isEmpty()) {
            body.append("\n\nOrdini clienti da preparare oggi o domani:\n").append(String.join("\n", customerOrders));
        }
        if (!supplierOrders.isEmpty()) {
            body.append("\n\nOrdini fornitori inviati da oltre 2 giorni:\n").append(String.join("\n", supplierOrders));
        }

        sendMail(recipients, "Ortofrutta - riepilogo giornaliero e avvisi", body.toString(),
                "gli avvisi giornalieri");
    }
}
