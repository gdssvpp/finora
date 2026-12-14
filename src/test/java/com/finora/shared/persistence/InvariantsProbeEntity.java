package com.finora.shared.persistence;

import com.finora.shared.money.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "invariants_probe")
class InvariantsProbeEntity {

    @Id
    private Long id;

    @Column(name = "amount", precision = 19, scale = 9)
    private BigDecimal amountColumn;

    @JdbcTypeCode(SqlTypes.DATE)
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    protected InvariantsProbeEntity() {}

    InvariantsProbeEntity(Long id, Money amount, LocalDate dueDate) {
        this.id = id;
        this.amountColumn = amount.amount();
        this.dueDate = dueDate;
    }

    Money getAmount() {
        return amountColumn == null ? null : Money.of(amountColumn);
    }

    LocalDate getDueDate() {
        return dueDate;
    }
}