/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.instructor;

/**
 *
 * @author Cheong Wen Kang
 */

import java.time.LocalDate;
import java.util.Locale;

public class FacilityProblem {
    
    private final String problemID;
    private String description;
    private final LocalDate reportDate;
    private final String reporterID;
    private String status;
    
    //Constructor
    public FacilityProblem(String problemID, String description, LocalDate reportDate, String reporterID, String status){
        
        //Validate problem ID
        if(problemID == null || !problemID.trim().matches("FP\\d{3}")){
            throw new IllegalArgumentException("Problem ID must follow the format FP001.");
        }
        
        //Validate report date
        if(reportDate == null){
            throw new IllegalArgumentException("Report date cannot be empty.");
        }
        
        //Validate reporter ID
        if(reporterID == null || !reporterID.trim().matches("I\\d{3}")){
            throw new IllegalArgumentException("Reporter ID must follow the format I001.");
        }
        
        this.problemID = problemID.trim();
        this.reportDate = reportDate;
        this.reporterID = reporterID.trim();
        
        //Use existing update methods for validation
        updateDescription(description);
        updateStatus(status);
    }
    
    //Getter methods
    public String getProblemID(){
        return problemID;
    }
    
    public String getDescription(){
        return description;
    }
    
    public LocalDate getReportDate(){
        return reportDate;
    }
    
    public String getReporterID(){
        return reporterID;
    }
    
    public String getStatus(){
        return status;
    }
    
    //Update description
    public void updateDescription(String description){
        
        if(description == null || description.trim().isEmpty()){
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        
        this.description = description.trim();
    }
    
    //Update problem status
    public void updateStatus(String status){
        
        if(status == null || status.trim().isEmpty()){
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        
        String newStatus = status.trim().toUpperCase(Locale.ROOT);
        
        if(!newStatus.equals("REPORTED")
                && !newStatus.equals("IN PROGRESS")
                && !newStatus.equals("RESOLVED")){
            
            throw new IllegalArgumentException("Invalid facility problem status.");
        }
        
        this.status = newStatus;
    }
}
