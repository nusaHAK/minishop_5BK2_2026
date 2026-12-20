package at.hakspittal.minishop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stripe_checkouts")
public class StripeCheckout {

    @Id
    @Column(name = "orderId")
    private Integer orderId;

    @Column(name = "sessionId", nullable = false, unique = true)
    private String sessionId;

    protected StripeCheckout() {
    }

    public StripeCheckout(Integer orderId, String sessionId) {
        this.orderId = orderId;
        this.sessionId = sessionId;
    }

    public String getSessionId() {
        return sessionId;
    }
}
