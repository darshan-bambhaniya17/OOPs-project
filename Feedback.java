public class Feedback<T> {
    private student author;
    private T feedbackData;

    public Feedback(student author, T feedbackData) {
        this.author = author;
        this.feedbackData = feedbackData;
    }

    public student getAuthor() {
        return author;
    }

    public T getFeedbackData() {
        return feedbackData;
    }

    @Override
    public String toString() {
        return "Student: " + author.getName() + " | Feedback: " + feedbackData.toString();
    }
}
