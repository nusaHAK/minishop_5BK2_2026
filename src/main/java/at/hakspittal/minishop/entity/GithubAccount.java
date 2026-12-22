package at.hakspittal.minishop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "github_accounts")
public class GithubAccount {

    @Id
    @Column(name = "githubId")
    private Long githubId;

    @OneToOne
    @JoinColumn(name = "userId", nullable = false, unique = true)
    private User customer;

    protected GithubAccount() {
    }

    public GithubAccount(Long githubId, User customer) {
        this.githubId = githubId;
        this.customer = customer;
    }

    public User getCustomer() {
        return customer;
    }
}
