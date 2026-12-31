package com.carerelay.dto;

import jakarta.validation.constraints.NotNull;

/** What the nurse types in the Add Vitals form. Range checks are done by the Vitals record. */
public class VitalsForm {

    @NotNull(message = "Enter the respiration rate")
    private Integer respRate;
    @NotNull(message = "Enter SpO2")
    private Integer spo2;
    private boolean onOxygen;
    @NotNull(message = "Enter systolic BP")
    private Integer systolicBp;
    @NotNull(message = "Enter the pulse")
    private Integer pulse;
    @NotNull(message = "Choose consciousness")
    private String consciousness = "A";
    @NotNull(message = "Enter the temperature")
    private Double temperature;

    public Integer getRespRate() { return respRate; }
    public void setRespRate(Integer respRate) { this.respRate = respRate; }
    public Integer getSpo2() { return spo2; }
    public void setSpo2(Integer spo2) { this.spo2 = spo2; }
    public boolean isOnOxygen() { return onOxygen; }
    public void setOnOxygen(boolean onOxygen) { this.onOxygen = onOxygen; }
    public Integer getSystolicBp() { return systolicBp; }
    public void setSystolicBp(Integer systolicBp) { this.systolicBp = systolicBp; }
    public Integer getPulse() { return pulse; }
    public void setPulse(Integer pulse) { this.pulse = pulse; }
    public String getConsciousness() { return consciousness; }
    public void setConsciousness(String consciousness) { this.consciousness = consciousness; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
}
