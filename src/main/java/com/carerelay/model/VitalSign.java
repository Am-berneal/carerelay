package com.carerelay.model;

import com.carerelay.core.News2Calculator;
import com.carerelay.core.Vitals;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vitals", indexes = @Index(name = "idx_vitals_patient_time", columnList = "patient_id, recorded_at"))
public class VitalSign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser recordedBy;

    private int respRate;
    private int spo2;
    private boolean onOxygen;
    private int systolicBp;
    private int pulse;
    @Column(length = 1)
    private String consciousness;
    private double temperature;
    private int news2Score;
    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private News2Calculator.Risk risk;
    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    protected VitalSign() { }

    public VitalSign(Patient patient, AppUser recordedBy, Vitals v, LocalDateTime recordedAt) {
        this.patient = patient;
        this.recordedBy = recordedBy;
        this.respRate = v.respRate();
        this.spo2 = v.spo2();
        this.onOxygen = v.onOxygen();
        this.systolicBp = v.systolicBp();
        this.pulse = v.pulse();
        this.consciousness = String.valueOf(v.consciousness()).toUpperCase();
        this.temperature = v.temperature();
        this.news2Score = News2Calculator.total(v);
        this.risk = News2Calculator.risk(v);
        this.recordedAt = recordedAt;
    }

    public Vitals toVitals() {
        return new Vitals(respRate, spo2, onOxygen, systolicBp, pulse, consciousness.charAt(0), temperature);
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public AppUser getRecordedBy() { return recordedBy; }
    public int getRespRate() { return respRate; }
    public int getSpo2() { return spo2; }
    public boolean isOnOxygen() { return onOxygen; }
    public int getSystolicBp() { return systolicBp; }
    public int getPulse() { return pulse; }
    public String getConsciousness() { return consciousness; }
    public double getTemperature() { return temperature; }
    public int getNews2Score() { return news2Score; }
    public News2Calculator.Risk getRisk() { return risk; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
