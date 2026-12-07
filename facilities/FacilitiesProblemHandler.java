
package sdams.facilities;

import java.util.ArrayList;
import sdams.instructor.FacilityProblem;
import sdams.instructor.FacilityProblemService;

public class FacilitiesProblemHandler {
    private FacilityProblemService service = new FacilityProblemService();

    public ArrayList<FacilityProblem> searchProblems(String keyword) {
        ArrayList<FacilityProblem> result = new ArrayList<>();
        String k = keyword.trim().toLowerCase();
        for (FacilityProblem p : service.viewAllProblems()) {
            if (k.isEmpty()
                    || p.getProblemID().toLowerCase().contains(k)
                    || p.getDescription().toLowerCase().contains(k)
                    || p.getStatus().toLowerCase().contains(k)) {
                result.add(p);
            }
        }
        return result;
    }

    public void updateStatus(String problemID, String newStatus) {
        FacilityProblem p = service.searchProblem(problemID);
        if (p == null) {
            throw new IllegalArgumentException("Problem not found.");
        }
        if (p.getStatus().equals("RESOLVED")) {
            throw new IllegalArgumentException("This problem is already resolved.");
        }
        p.updateStatus(newStatus);    // validation from Member 4's class
        service.updateProblem(p);     // saves to the text file
    }
}