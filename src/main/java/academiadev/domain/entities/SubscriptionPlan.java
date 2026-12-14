package academiadev.domain.entities;

public abstract class SubscriptionPlan {

    public abstract String getName();

    public abstract boolean allowsEnrollment(long activeEnrollments);

    public abstract String describeLimit();

    @Override
    public boolean equals(Object other) {
        return other != null && other.getClass() == getClass();
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return getName();
    }
}
