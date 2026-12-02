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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacilityProblemService {
    
    public final FileStore problemFile;
    private final FileStore sequenceFile;
    
    //Constructor
    public FacilityProblemService(){
        problemFile = new FileStore("facility_problems.txt");
        sequenceFile = new FileStore("facility_problem_sequence.txt");
    }
    
    //Automatically generate problem ID
    public String generateProblemID(){
        
        int highest = 0;
        
        //Check the saved ID sequence
        for(String[] row : sequenceFile.readAll()){
            
            if(row.length != 1){
                throw new IllegalStateException("Invalid problem ID sequence.");
            }
            
            int number = Integer.parseInt(row[0]);
            
            if(number > highest){
                highest = number;
            }
        }
        
        //Check existing problem ID
        for(String[] row : problemFile.readAll()){
            
            if(row.length != 5){
                throw new IllegalStateException("Invalid facility problem record.");
            }
            
            String problemID = row[0];
            
            if(!problemID.matches("FP\\d{3}")){
                throw new IllegalStateException("Invalid saved problem ID: " + problemID);
            }
            
            int number = Integer.parseInt(problemID.substring(2));
            
            if(number > highest){
                highest = number;
            }
        }
        
        if(highest >= 999){
            throw new IllegalStateException("Maximum problem ID FP999 been reached.");
        }
        return String.format("FP%03d", highest + 1);
    }
    
    //Create report with automatic information
    public FacilityProblem createProblem(String description, String reporterID){
        
        String problemID = generateProblemID();
        
        FacilityProblem problem = new FacilityProblem(problemID, description, LocalDate.now(), reporterID, "REPORTED");
        
        addProblem(problem);
        
        return problem;
    }
    
    //Add facility problem
    public void addProblem(FacilityProblem problem){
        
        if(problem == null){
            throw new IllegalArgumentException("Facility problem cannot be null.");
        }
        
        if(searchProblem(problem.getProblemID()) != null){
            throw new IllegalArgumentException("Problem ID already exists.");
        }
        
        List<String[]> rows = problemFile.readAll();
        rows.add(toRow(problem));
        problemFile.writeAll(rows);
        
        //Remember this ID even if the report is later deleted
        int number = Integer.parseInt(
                problem.getProblemID().substring(2));
        
        int highest = number;
        
        for(String[] row : sequenceFile.readAll()){
            if(row.length != 1){
                throw new IllegalStateException("Invalid problem ID sequence.");
            }
            
            int previous = Integer.parseInt(row[0]);
            
            if(previous > highest){
                highest = previous;
            }
        }
        
        List<String[]> sequence = new ArrayList<>();
        sequence.add(new String[]{String.valueOf(highest)});
        
        sequenceFile.writeAll(sequence);
    }
    
    //View all facility problems
    public List<FacilityProblem> viewAllProblems(){
        
        List<FacilityProblem> problems = new ArrayList<>();
        
        for(String[] row : problemFile.readAll()){
            FacilityProblem problem = fromRow(row);
            problems.add(problem);
        }
        
        return problems;
    }
    
    //Search by Problem ID
    public FacilityProblem searchProblem(String problemID){
        
        if(problemID == null || !problemID.trim().matches("FP\\d{3}")){
            throw new IllegalArgumentException("Problem ID must follow the format FP001.");
        }
        
        for(FacilityProblem problem : viewAllProblems()){
            if(problem.getProblemID().equals(problemID.trim())){
                
                return problem;
            }
        }
        
        return null;
    }
    
    //Update an existing problem
    public void updateProblem(FacilityProblem updatedProblem){
        
        if(updatedProblem == null){
            throw new IllegalArgumentException("Facility problem cannot be null.");
        }
        
        FacilityProblem existing = searchProblem(
                updatedProblem.getProblemID());
        
        if(existing == null){
            throw new IllegalArgumentException("Facility problem not found.");
        }
        
        //Preserve the original report information
        if(!existing.getReporterID().equals(
                updatedProblem.getReporterID())
                || !existing.getReportDate().equals(updatedProblem.getReportDate())){
            
            throw new IllegalArgumentException("Reporter ID and report date cannot be changed.");
        }
        
        List<String[]> rows = problemFile.readAll();
        
        for(int i = 0; i < rows.size(); i++){
            if(rows.get(i)[0].equals(updatedProblem.getProblemID())){
                rows.set(i, toRow(updatedProblem));
                problemFile.writeAll(rows);
                return;
            }
        }
        
        throw new IllegalArgumentException("Facility problem not found.");
    }
    
    //Delete a facility problem
    public void deleteProblem(String problemID){
        
        FacilityProblem problem = searchProblem(problemID);
        
        if(problem == null){
            throw new IllegalArgumentException("Facility problem not found.");
        }
        
        List<String[]> rows = problemFile.readAll();
        
        for(int i = 0; i < rows.size(); i++){
            if(rows.get(i)[0].equals(problemID.trim())){
                rows.remove(i);
                problemFile.writeAll(rows);
                return;
            }
        }
    }
    
    //Convert FacilityProblem to text
    private String[] toRow(FacilityProblem problem){
        
        return new String[]{
            problem.getProblemID(),
            problem.getDescription(),
            problem.getReportDate().toString(),
            problem.getReporterID(),
            problem.getStatus()
        };
    }
    
    //Convert text back to FacilityProblem object
    private FacilityProblem fromRow(String[] row){
        
        if(row.length != 5){
            throw new IllegalStateException("Facility problem record must have 5 fields.");
        }
        
        return new FacilityProblem(
                row[0],
                row[1],
                LocalDate.parse(row[2]),
                row[3],
                row[4]
        );
    }
}
