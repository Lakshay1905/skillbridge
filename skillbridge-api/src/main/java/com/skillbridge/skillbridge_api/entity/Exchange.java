package com.skillbridge.skillbridge_api.entity;

import com.skillbridge.skillbridge_api.enums.ExchangeStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "exchanges")
public class Exchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private ExchangeRequest request;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ExchangeStatus status = ExchangeStatus.ACTIVE;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @PrePersist
    void onCreate() { if (this.startDate == null) this.startDate = LocalDate.now(); }

    public Long getId() { return id; }
    public ExchangeRequest getRequest() { return request; }
    public void setRequest(ExchangeRequest request) { this.request = request; }
    public ExchangeStatus getStatus() { return status; }
    public void setStatus(ExchangeStatus status) { this.status = status; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
