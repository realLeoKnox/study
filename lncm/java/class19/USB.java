package class19;

public interface USB {
    int MAX_SPEED = 480;//常量

    void connect();
    void disconnect();
    void transferData(String data);
}
