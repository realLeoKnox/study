package class25;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeDemo {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime customTime = LocalDateTime.of(2026, 12, 18, 8, 39, 13);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        System.out.println("当前时间：" + now.format(fmt));
        System.out.println("手动创建时间：" + customTime.format(fmt));

        LocalDateTime after30Minutes = now.plusMinutes(30);
        System.out.println("30 分钟后：" + after30Minutes.format(fmt));

        System.out.println("日期：" + now.toLocalDate());
        System.out.println("时间：" + now.toLocalTime());
    }
}
