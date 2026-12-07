/********************************************************************************************************
 * File:  NewProcedureView.java
 * Course Materials CST 8277
 *
 * View-scoped bean that holds the values typed in the "Add New Procedure" form.
 */
package com.algonquincollege.cst8277.jsf;

import java.io.Serializable;

import com.algonquincollege.cst8277.entity.Procedure;

import jakarta.faces.annotation.ManagedProperty;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("newProcedure")
@ViewScoped
public class NewProcedureView implements Serializable {
    /** explicit set serialVersionUID */
    private static final long serialVersionUID = 1L;

    protected String procedureCode;
    protected String procedureTitle;
    protected Integer durationMinutes;
    protected Short teleHealth;

    @Inject
    @ManagedProperty("#{procedureController}")
    protected ProcedureController procedureController;

    public NewProcedureView() {
    }

    public String getProcedureCode() {
        return procedureCode;
    }

    public void setProcedureCode(String procedureCode) {
        this.procedureCode = procedureCode;
    }

    public String getProcedureTitle() {
        return procedureTitle;
    }

    public void setProcedureTitle(String procedureTitle) {
        this.procedureTitle = procedureTitle;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Short getTeleHealth() {
        return teleHealth;
    }

    public void setTeleHealth(Short teleHealth) {
        this.teleHealth = teleHealth;
    }

    public void addProcedure() {
        Procedure theNewProcedure = new Procedure();
        theNewProcedure.setProcedureCode(getProcedureCode());
        theNewProcedure.setProcedureTitle(getProcedureTitle());
        theNewProcedure.setDurationMinutes(getDurationMinutes());
        theNewProcedure.setTeleHealth(getTeleHealth() == null ? Short.valueOf((short) 0) : getTeleHealth());

        procedureController.addNewProcedure(theNewProcedure);

        //clean up
        procedureController.toggleAdding();
        setProcedureCode(null);
        setProcedureTitle(null);
        setDurationMinutes(null);
        setTeleHealth(null);
    }

}