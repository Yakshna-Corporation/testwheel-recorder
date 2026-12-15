import java.util.*;
import java.nio.file.*;
import org.testwheel.recorder.engine.*;
import org.testwheel.recorder.model.*;
import org.testwheel.recorder.exporter.*;
public class TwSmoke {
 public static void main(String[] args) throws Exception {
  var s=new RecordingSession(true); s.navigate("https://example.com/path?secret=bad");
  s.accept(Map.of("eventType","INPUT","locator","#name","value","a"));
  s.accept(Map.of("eventType","INPUT","locator","#name","value","a\"b\\c\n"));
  s.accept(Map.of("eventType","INPUT","locator","#password","value","supersecret"));
  var c=Map.of("eventType","CLICK","locator","#button"); s.accept(c);s.accept(c);s.accept(Map.of("eventType","DOUBLE_CLICK","locator","#button"));
  s.accept(Map.of("eventType","SELECT","locator","#country","value","us"));
  s.accept(Map.of("eventType","CHECK","locator","#terms"));s.accept(Map.of("eventType","UNCHECK","locator","#terms"));s.accept(Map.of("eventType","PRESS_KEY","locator","#name","value","Enter"));
  assert s.snapshot().size()==8; assert s.snapshot().get(2).value()==null; assert s.snapshot().get(3).action()==ActionType.DOUBLE_CLICK;
  var a=new ActionProcessor(false).map(1,Map.of("eventType","INPUT","locator","#name","value","secret")); assert a.sensitive() && a.value()==null;
  Path dir=Files.createTempDirectory("tw-demo-");Files.createDirectories(dir);
  new JavaCodeExporter().write(dir.resolve("RecordedTest.java"),s.snapshot());new JsonExporter().write(dir.resolve("recording.json"),s.snapshot());
  assert !Files.readString(dir.resolve("recording.json")).contains("supersecret");assert !Files.readString(dir.resolve("RecordedTest.java")).contains("supersecret");
  System.out.println("SMOKE PASS");
 }
}
