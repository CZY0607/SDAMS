
package sdams.facilities;

import java.util.ArrayList;
import sdams.instructor.FacilityProblem;
import sdams.instructor.FacilityProblemService;

public class FacilitiesProblemHandler {
    private FacilityProblemService service = new FacilityProblemService();

    public ArrayList<FacilityProblem> searchProblems(String keyword) {
        ArrayList<FacilityProblem> result = new ArrayList<>();
        for (FacilityProblem p : service.viewAllProblems()) {
            if (SearchFilter.matchKeyword(p.getProblemID(), p.getDescription(), keyword)) {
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
        p.updateStatus(newStatus);
        service.updateProblem(p);
    }
}