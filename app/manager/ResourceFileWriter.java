package manager;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class ResourceFileWriter {

  private static final String FILE_NAME = "resources.txt";  // 프로젝트 내부 파일

  /**
   * 자원 1개를 파일에 Append 저장
   * 포맷: TYPE, NAME, DEPOSIT
   */
  public static void appendResource(String type, String name, int deposit) {
    String line = String.format("%s, %s, %d", type, name, deposit);

    try {
      Path path = Paths.get(FILE_NAME);

      // 파일이 없으면 생성
      if (!Files.exists(path)) {
        Files.createFile(path);
      }

      try (BufferedWriter writer = Files.newBufferedWriter(
          path, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {

        writer.write(line);
        writer.newLine();
      }

    } catch (IOException e) {
      System.out.println("[파일 저장 오류] " + e.getMessage());
    }
  }
}
