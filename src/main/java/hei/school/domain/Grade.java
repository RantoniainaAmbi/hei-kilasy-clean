package hei.school.domain;

public record Grade(double rawPoints, double maxPoints, double value, double penalty, long daysLate) {
}
