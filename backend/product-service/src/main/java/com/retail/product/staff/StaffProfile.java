package com.retail.product.staff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "staff_directory")
public class StaffProfile {
  @Id @UuidGenerator private UUID id;
  @Column(nullable = false, length = 150) private String name;
  @Column(nullable = false, length = 150) private String store;
  @Column(nullable = false, length = 100) private String position;
  @Column(nullable = false, length = 20) private String status;
  @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

  public UUID getId() { return id; }
  public String getName() { return name; }
  public String getStore() { return store; }
  public String getPosition() { return position; }
  public String getStatus() { return status; }
  public void update(String name, String store, String position, String status) {
    this.name = name;
    this.store = store;
    this.position = position;
    this.status = status;
  }
}
