package academiadev.domain.entities;

public class BasicPlan extends SubscriptionPlan {

    public static final int MAX_ACTIVE_ENROLLMENTS = 3;

    @Override
    public String getName() {
        return "Basic";
    }

    @Override
    public boolean allowsEnrollment(long activeEnrollments) {
        return activeEnrollments < MAX_ACTIVE_ENROLLMENTS;
    }

    @Override
    public String describeLimit() {
        return "no máximo " + MAX_ACTIVE_ENROLLMENTS + " matrículas ativas";
    }
}
