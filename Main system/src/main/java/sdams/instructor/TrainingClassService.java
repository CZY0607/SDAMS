/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.instructor;

/**
 *
 * @author Cheong Wen Kang
 */

import sdams.general.FileStore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TrainingClassService {
    
    private final FileStore classFile;
    private final FileStore registrationFile;
    
    public TrainingClassService(){
        classFile = new FileStore("training_classes.txt");
        registrationFile = new FileStore("registrations.txt");
    }
    
    //Automatic generete classID
    public String generateClassID(){
        
        int highest = 0;
        
        for(String[] row : classFile.readAll()){
            if(row.length != 8){
                throw new IllegalStateException("Invalid training class record.");
            }
            
            String classID = row[0];
            
            if(!classID.matches("C\\d{3}")){
                throw new IllegalStateException("Invalid saved class ID: " + classID);
            }
            
            int number = Integer.parseInt(classID.substring(1));
            
            if(number > highest){
                highest = number;
            }
        }
            
            if(highest >= 999){
                throw new IllegalStateException("Maximum class ID C999 has been reached.");
            }
            return String.format("C%03d", highest + 1);
        }
        
        
        //Create class without manual enter ID
        public TrainingClass createClass(
                String discipline, 
                LocalDateTime schedule, 
                Integer durationMinutes, 
                String instructorID, 
                Integer capacity, 
                BigDecimal fee){
            
            String classID = generateClassID();
            
            TrainingClass trainingClass = new TrainingClass(
                classID,
                discipline,
                schedule,
                durationMinutes,
                instructorID,
                capacity,
                fee,
                "AVAILABLE"
            );
            
            addClass(trainingClass);
            
            return trainingClass;
        }
        
        //UML: Add training class
        public void addClass(TrainingClass trainingClass){
            
            if(trainingClass == null){
                throw new IllegalArgumentException("Training class cannot be null.");
            }
            
            if(searchClass(trainingClass.getClassID()) != null){
                throw new IllegalArgumentException("Class ID already exist.");
            }
            
            if(hasScheduleConflict(trainingClass)){
                throw new IllegalArgumentException("Instructor has another class at this time.");
            }
            
            List<String[]> rows = classFile.readAll();
            rows.add(toRow(trainingClass));
            classFile.writeAll(rows);
        }
        
        //Auto mark finished classes as complted
        private void updateCompletedClasses(){
            
            List<String[]> rows = classFile.readAll();
            LocalDateTime now = LocalDateTime.now();
            
            boolean changed = false;
            
            for(String[] row : rows){
                if(row.length != 8 ){
                    throw new IllegalStateException("Invalid training class record.");
                }
                
                String status = row[7];
                
                if(!status.equals("AVAILABLE")){
                    continue;
                }
                
                LocalDateTime startTime = LocalDateTime.parse(row[2]);
                
                int durationMinutes = Integer.parseInt(row[3]);
                
                LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
                
                if(!now.isBefore(endTime)){
                    row[7] = "COMPLETED";
                    changed = true;
                }
            }
            
            if(changed){
                classFile.writeAll(rows);
            }
        }
        
        //View all classes include cancelled classes
        public List<TrainingClass> viewAllClasses(){
            
            updateCompletedClasses();
            
            List<TrainingClass> classes = new ArrayList<>();
            
            for(String[] row : classFile.readAll()){
                TrainingClass trainingClass = fromRow(row);
                int booked = countBookedStudents(trainingClass.getClassID());
                trainingClass.updateBookedSlots(booked);
                classes.add(trainingClass);
            }
            return classes;
        }
        
        //View available training class
        public List<TrainingClass> viewAvailableClasses(){
            List<TrainingClass> available = new ArrayList<>();
            
            for(TrainingClass trainingClass : viewAllClasses()){
                if(trainingClass.getStatus().equals("AVAILABLE") && !trainingClass.isFull()){
                    available.add(trainingClass);
                }
            }
            return available;
        }
        
        //Search class by classID
        public TrainingClass searchClass(String classID){
            
            if(classID == null || !classID.trim().matches("C\\d{3}")){
                throw new IllegalArgumentException("Class ID must follow the format C001.");
            }
            
            for(TrainingClass trainingClass : viewAllClasses()){
                
                if(trainingClass.getClassID().equals(classID.trim())){
                    return trainingClass;
                }
            }
            return null;
        }
        
        //Update existing training class
        public void updateClass(TrainingClass updatedClass){
            
            if(updatedClass == null){
                throw new IllegalArgumentException("Training class cannot be null.");
            }
            
            TrainingClass existing = searchClass(updatedClass.getClassID());
            
            if(existing == null){
                throw new IllegalArgumentException("Training class not found.");
            }
            
            if(existing.getStatus().equals("CANCELLED")){
                throw new IllegalArgumentException("Cancelled classes cannot be updated.");
            }
            
            if(existing.getStatus().equals("COMPLETED")){
                throw new IllegalArgumentException("Completed classes cannot be updated.");
            }
            
            if(!updatedClass.getStatus().equals(existing.getStatus())){
                throw new IllegalArgumentException("Class status cannot be changed manually.");
            }
            
            int booked = countBookedStudents(updatedClass.getClassID());
            
            //prevent reducing capacity below existing bookings
            updatedClass.updateBookedSlots(booked);
            
            if(hasScheduleConflict(updatedClass)){
                throw new IllegalArgumentException("Instructor has another class at this time.");
            }
            
            List<String[]> rows = classFile.readAll();
            
            for(int i = 0; i < rows.size(); i++){
                
                if(rows.get(i)[0].equals(
                    updatedClass.getClassID())){
                    
                   rows.set(i, toRow(updatedClass));
                   classFile.writeAll(rows);
                   return;
                }
            }
            throw new IllegalArgumentException("Training class not found.");
        }
        
        //Cancel training class
        public void cancelClass(String classID){
            
            TrainingClass trainingClass = searchClass(classID);
            
            if(trainingClass == null){
                throw new IllegalArgumentException("Training class not found.");
            }
            
            if(trainingClass.getStatus().equals("CANCELLED")){
                throw new IllegalArgumentException("Training class is already cancelled.");
            }
            
            if(trainingClass.getStatus().equals("COMPLETED")){
                throw new IllegalArgumentException("Completed classes cannot be cancelled.");
            }
            
            if(countBookedStudents(classID) > 0){
                throw new IllegalArgumentException("Class has active bookings. " + 
                                                   "Resolve student registration before cancellation.");
            }
            
            trainingClass.updateStatus("CANCELLED");
            
            List<String[]> rows = classFile.readAll();
            
            for(int i = 0; i < rows.size(); i++){
                if(rows.get(i)[0].equals(classID)){
                    rows.set(i, toRow(trainingClass));
                    classFile.writeAll(rows);
                    return;
                }
            }
        }
        
        //Integration: Count active student registerations
        public int countBookedStudents(String classID){
            
            int count = 0;
            
            for(String[] row : registrationFile.readAll()){
                
                //Student record
                if(row.length != 5){
                    throw new IllegalStateException("Invalid student registration record.");
                }
                
                if(row[2].equals(classID) && row[4].equals("Booked")){
                    count++;
                }
            }
            return count;
        }
        
        //Check instructor schedule overlap
        private boolean hasScheduleConflict(TrainingClass candidate){
            
            LocalDateTime newStart = candidate.getSchedule();
            LocalDateTime newEnd = newStart.plusMinutes(candidate.getDurationMinutes());
            
            for(TrainingClass existing : viewAllClasses()){
                
                if(existing.getClassID().equals(candidate.getClassID())){
                    continue;
                }
                
                if(existing.getStatus().equals("CANCELLED")){
                    continue;
                }
                
                if(!existing.getInstructorID().equals(candidate.getInstructorID())){
                    continue;
                }
                
                LocalDateTime oldStart = existing.getSchedule();
                LocalDateTime oldEnd = oldStart.plusMinutes(existing.getDurationMinutes());
                
                if(newStart.isBefore(oldEnd) && oldStart.isBefore(newEnd)){
                    return true;
                }
            }
            return false;
        }
        
        // Convert TrainingClass object into text-file fields
        private String[] toRow(TrainingClass trainingClass) {

            return new String[]{
                trainingClass.getClassID(),
                trainingClass.getDiscipline(),
                trainingClass.getSchedule().toString(),
                trainingClass.getDurationMinutes().toString(),
                trainingClass.getInstructorID(),
                trainingClass.getCapacity().toString(),
                trainingClass.getFee().toPlainString(),
                trainingClass.getStatus()
            };
        }
        
        // Convert text-file fields into TrainingClass object
    private TrainingClass fromRow(String[] row) {

        if (row.length != 8) {
            throw new IllegalStateException(
                    "Training class record must have 8 fields.");
        }

        return new TrainingClass(
                row[0],
                row[1],
                LocalDateTime.parse(row[2]),
                Integer.valueOf(row[3]),
                row[4],
                Integer.valueOf(row[5]),
                new BigDecimal(row[6]),
                row[7]
        );
    }
}
