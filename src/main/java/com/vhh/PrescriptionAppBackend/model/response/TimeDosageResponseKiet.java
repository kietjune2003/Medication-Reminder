package com.vhh.PrescriptionAppBackend.model.response;

import java.util.List;

public class TimeDosageResponseKiet {
    private String time;
    private List<DrugResponseKiet> drugs;
    private Long id;
    private int status;
    private boolean editted;
    private String note;
    private String prescriptionName;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPrescriptionName(String name) {
        return prescriptionName;
    }

    public void setPrescriptionName(String prescriptionName) {
        this.prescriptionName = prescriptionName;
    }

    public boolean isEditted() {
        return editted;
    }

    public void setEditted(boolean editted) {
        this.editted = editted;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public List<DrugResponseKiet> getDrugs() {
        return drugs;
    }

    public void setDrugs(List<DrugResponseKiet> drugs) {
        this.drugs = drugs;
    }
}
