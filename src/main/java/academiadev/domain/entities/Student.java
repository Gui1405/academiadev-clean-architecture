package academiadev.domain.entities;

import academiadev.domain.exceptions.BusinessException;
import academiadev.domain.exceptions.EnrollmentException;

import java.util.List;

public class Student extends User {

    private SubscriptionPlan subscriptionPlan;

    public Student(String name, String email, SubscriptionPlan subscriptionPlan) {
        super(name, email);
        this.subscriptionPlan = Validation.requireNonNull(subscriptionPlan, "O aluno precisa de um plano de assinatura.");
    }

    @Override
    public boolean isAdmin() {
        return false;
    }

    public boolean canEnroll(long activeEnrollments) {
        return subscriptionPlan.allowsEnrollment(activeEnrollments);
    }

    public Enrollment enrollIn(Course course, List<Enrollment> currentEnrollments) {
        Validation.requireNonNull(course, "Informe o curso da matrícula.");
        if (!course.isActive()) {
            throw new EnrollmentException("O curso '" + course.getTitle() + "' está inativo e não aceita novas matrículas.");
        }
        List<Enrollment> activeEnrollments = currentEnrollments.stream()
                .filter(enrollment -> enrollment.belongsTo(this) && enrollment.isActive())
                .toList();
        if (activeEnrollments.stream().anyMatch(enrollment -> enrollment.isFor(course))) {
            throw new EnrollmentException("Você já está matriculado no curso '" + course.getTitle() + "'.");
        }
        if (!canEnroll(activeEnrollments.size())) {
            throw new EnrollmentException("O plano " + subscriptionPlan.getName() + " permite "
                    + subscriptionPlan.describeLimit() + ". Cancele uma matrícula ou mude de plano.");
        }
        return new Enrollment(this, course);
    }

    public void changePlan(SubscriptionPlan newPlan) {
        Validation.requireNonNull(newPlan, "Informe o novo plano do aluno.");
        if (newPlan.equals(subscriptionPlan)) {
            throw new BusinessException("O aluno " + getName() + " já está no plano " + newPlan.getName() + ".");
        }
        this.subscriptionPlan = newPlan;
    }

    public SubscriptionPlan getSubscriptionPlan() {
        return subscriptionPlan;
    }
}
