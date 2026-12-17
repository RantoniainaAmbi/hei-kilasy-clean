package hei.school.service;

public interface NotificationService {

    void sendGradeEmail(String to, String firstName, String title, double grade, String feedback);

    void sendGradeSms(String phone, String title, double grade);
}
