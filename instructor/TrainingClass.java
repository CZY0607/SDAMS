/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.instructor;

/**
 *
 * @author Cheong Wen Kang
 */

import java.time.LocalDateTime;
import java.math.BigDecimal; 

public class TrainingClass {
    
    private final String classID;
    private String discipline;
    private LocalDateTime schedule;
    private Integer durationMinutes;
    private String instructorID;
    private Integer capacity;
    private BigDecimal fee;
    private String status;
    
    // ADDITIONAL: Updated from Student registration records
    private int bookedSlots;
    
    public TrainingClass(String classID, String discipline, LocalDateTime schedule, Integer durationMinutes, String instructorID, Integer capacity, BigDecimal fee,String status){
        
        if(classID == null || !classID.trim().matches("C\\d{3}")){
                throw new IllegalArgumentException("Class ID must follow the format C001.");
        }
        
        this.classID = classID.trim();
        this.bookedSlots = 0;
        
        updateDiscipline(discipline);
        updateSchedule(schedule);
        updateDurationMinutes(durationMinutes);
        updateInstructor(instructorID);
        updateCapacity(capacity);
        updateFee(fee);
        updateStatus(status);
    }
    
    //Getter methods
    public String getClassID(){
        return classID;
    }
    
    public String getDiscipline(){
        return discipline;
    }
    
    public LocalDateTime getSchedule(){
        return schedule;
    }
    
    public Integer getDurationMinutes(){
        return durationMinutes;
    }
    
    public String getInstructorID(){
        return instructorID;
    }
    
    public Integer getCapacity(){
        return capacity;
    }
    
    public BigDecimal getFee(){
        return fee;
    }
    
    public String getStatus(){
        return status;
    }
    
    //Update discipline
    public void updateDiscipline(String discipline){
        
        if(discipline == null || discipline.trim().isEmpty()){
            throw new IllegalArgumentException("Discipline cannot be empty.");
        }
        this.discipline = discipline.trim();
    }
    
    //Update schedule
    public void updateSchedule(LocalDateTime schedule){
        
        if(schedule == null){
            throw new IllegalArgumentException("Schedule cannot be empty.");
        }
        this.schedule = schedule;
    }
    
    //Update class duration
    public void updateDurationMinutes(Integer durationMinutes){
        
        if(durationMinutes == null || durationMinutes <= 0){
            throw new IllegalArgumentException("Duration must be greater than zero.");
        }
        
        this.durationMinutes = durationMinutes;
    }
    
    //Update instructor
    public void updateInstructor(String instructorID){
        
        if(instructorID == null || !instructorID.trim().matches("I\\d{3}")){
            throw new IllegalArgumentException("Instructor ID must follow the format I001.");
        }
        
        this.instructorID = instructorID.trim();
    }
    
    //Update maximum capacity
    public void updateCapacity(Integer capacity){
        
        if(capacity == null || capacity <= 0){
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        
        if(capacity < bookedSlots){
            throw new IllegalArgumentException("Capacity cannot be less than existing bookings.");
        }
        
        this.capacity = capacity;
    }
    
    //Update class fee
    public void updateFee(BigDecimal fee){
        
        if(fee == null || fee.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Fee cannot be negative.");
        }
        
        this.fee = fee;
    }
    
    //Update status
    public void updateStatus(String status){
        
        if(status == null || status.trim().isEmpty()){
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        
        String newStatus = status.trim().toUpperCase();
        
        if(!newStatus.equals("AVAILABLE") &&
           !newStatus.equals("CANCELLED") &&
           !newStatus.equals("COMPLETED")){
            
            throw new IllegalArgumentException("Status must be AVAILABLE, CANCELLED or COMPLETED.");
        }
        
        this.status = newStatus;
    }
    
    //Update number of registered students
    public void updateBookedSlots(int bookedSlots){
        
        if(bookedSlots < 0 || bookedSlots > capacity){
            throw new IllegalArgumentException("Invalid number of booked slots.");
        }
        
        this.bookedSlots = bookedSlots;
    }
    
    // Calculate remaining available spaces
    public Integer getAvailableSlots(){
        return capacity - bookedSlots;
    }
    
    //Check class is full
    public Boolean isFull(){
        return getAvailableSlots() == 0;
    }
}
