package at.hakspittal.minishop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "google_accounts")
public class GoogleAccount {

    @Id
    @Column(name = "googleSubject")
    private String subject;

    @OneToOne
    @JoinColumn(name = "userId", nullable = false, unique = true)
    private User customer;

    protected GoogleAccount() {
    }

    public GoogleAccount(String subject, User customer) {
        this.subject = subject;
        this.customer = customer;
    }

    public User getCustomer() {
        return customer;
    }
}
