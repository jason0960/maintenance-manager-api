package com.setservicesinc.api.service;

import com.setservicesinc.api.config.StripeConfig;
import com.setservicesinc.api.exception.BadRequestException;
import com.setservicesinc.api.exception.ResourceNotFoundException;
import com.setservicesinc.api.model.Invoice;
import com.setservicesinc.api.model.InvoiceLineItem;
import com.setservicesinc.api.model.User;
import com.setservicesinc.api.model.enums.InvoiceStatus;
import com.setservicesinc.api.model.enums.Role;
import com.setservicesinc.api.repository.InvoiceRepository;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final InvoiceRepository invoiceRepository;
    private final StripeConfig stripeConfig;

    /**
     * Create a Stripe Checkout Session for an invoice.
     * Returns the checkout session URL to redirect the user to.
     */
    public String createCheckoutSession(Long invoiceId, User user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.PROPERTY_MANAGER) {
            throw new BadRequestException("Only admins or property managers can initiate payments");
        }

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));

        // Must belong to same company
        if (!invoice.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Invoice", invoiceId);
        }

        // Can only pay SENT or OVERDUE invoices
        if (invoice.getStatus() != InvoiceStatus.SENT && invoice.getStatus() != InvoiceStatus.OVERDUE) {
            throw new BadRequestException("Only sent or overdue invoices can be paid. Current status: " + invoice.getStatus());
        }

        try {
            // Build line items for Stripe
            List<SessionCreateParams.LineItem> stripeLineItems = new ArrayList<>();

            for (InvoiceLineItem item : invoice.getLineItems()) {
                long unitAmountCents = item.getUnitPrice().movePointRight(2).longValue();

                stripeLineItems.add(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity((long) item.getQuantity())
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount(unitAmountCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName(item.getDescription())
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                );
            }

            // Add tax as a separate line item if applicable
            if (invoice.getTaxAmount().signum() > 0) {
                long taxCents = invoice.getTaxAmount().movePointRight(2).longValue();
                stripeLineItems.add(
                        SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(
                                        SessionCreateParams.LineItem.PriceData.builder()
                                                .setCurrency("usd")
                                                .setUnitAmount(taxCents)
                                                .setProductData(
                                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                .setName("Tax (" + invoice.getTaxRate() + "%)")
                                                                .build()
                                                )
                                                .build()
                                )
                                .build()
                );
            }

            String successUrl = stripeConfig.getSuccessUrl()
                    .replace("{invoiceId}", invoiceId.toString());
            String cancelUrl = stripeConfig.getCancelUrl()
                    .replace("{invoiceId}", invoiceId.toString());

            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .addAllLineItem(stripeLineItems)
                    .putMetadata("invoiceId", invoiceId.toString())
                    .putMetadata("invoiceNumber", invoice.getInvoiceNumber())
                    .setCustomerEmail(user.getEmail())
                    .build();

            Session session = Session.create(params);

            log.info("Stripe checkout session created for invoice {}: {}", invoice.getInvoiceNumber(), session.getId());

            return session.getUrl();

        } catch (StripeException e) {
            log.error("Failed to create Stripe checkout session for invoice {}", invoiceId, e);
            throw new BadRequestException("Payment processing error: " + e.getMessage());
        }
    }

    /**
     * Handle Stripe webhook events.
     * Called when payment succeeds — marks invoice as PAID.
     */
    @Transactional
    public void handleWebhookEvent(String payload, String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
        } catch (SignatureVerificationException e) {
            log.warn("Stripe webhook signature verification failed", e);
            throw new BadRequestException("Invalid webhook signature");
        } catch (Exception e) {
            log.error("Failed to parse Stripe webhook", e);
            throw new BadRequestException("Invalid webhook payload");
        }

        if ("checkout.session.completed".equals(event.getType())) {
            Session session = (Session) event.getDataObjectDeserializer()
                    .getObject()
                    .orElseThrow(() -> new BadRequestException("Failed to deserialize session"));

            String invoiceIdStr = session.getMetadata().get("invoiceId");
            if (invoiceIdStr == null) {
                log.warn("Stripe webhook missing invoiceId metadata");
                return;
            }

            Long invoiceId = Long.valueOf(invoiceIdStr);
            Invoice invoice = invoiceRepository.findById(invoiceId).orElse(null);
            if (invoice == null) {
                log.warn("Invoice {} not found for Stripe webhook", invoiceId);
                return;
            }

            if (invoice.getStatus() != InvoiceStatus.PAID) {
                invoice.setStatus(InvoiceStatus.PAID);
                invoice.setPaidAt(LocalDateTime.now());
                invoiceRepository.save(invoice);
                log.info("Invoice {} marked as PAID via Stripe webhook", invoice.getInvoiceNumber());
            }
        }
    }
}
