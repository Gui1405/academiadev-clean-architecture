package academiadev.domain.entities;

public class PremiumPlan extends SubscriptionPlan {

    @Override
    public String getName() {
        return "Premium";
    }

    @Override
    public boolean allowsEnrollment(long activeEnrollments) {
        return true;
    }

    @Override
    public String describeLimit() {
        return "matrículas ilimitadas";
    }
}
