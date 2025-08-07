package com.vhh.PrescriptionAppBackend.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.google.auto.value.AutoValue.Builder;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Schedule extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime date;
    private int status;
    private boolean editted;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="drug_in_pres_id")
    DrugInPrescription drugInPrescription;

    @ManyToOne
    @JoinColumn(name="time_dosage_id")
    Dosage timeDosage;
    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserDrug> useDrugs = new ArrayList<>();
}