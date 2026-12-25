package dev.damda.template.domain.file;

import static org.assertj.core.api.Assertions.*;

import dev.damda.TestcontainersConfiguration;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@Sql({"/sql/templates.sql", "/sql/template-files.sql"})
@DisplayName("템플릿 파일 저장소")
class TemplateFileRepositoryTest {

    @Autowired
    TemplateFileRepository templateFileRepository;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("템플릿과 방향·크기·색으로 파일 하나를 찾는다")
    void findsFileByTemplateAndOptions() {
        Optional<TemplateFile> found = templateFileRepository.findByTemplateIdAndOrientationAndPageSizeAndColor(
                1001L, Orientation.LANDSCAPE, PageSize.A4, ThemeColor.NAVY);
        assertThat(found).isPresent();

        TemplateFile file = found.get();
        assertThat(file.getId()).isEqualTo(2002L);
        assertThat(file.getTemplate().getId()).isEqualTo(1001L);
        assertThat(file.getFileKey()).isEqualTo("6f1c2a9e-0000-4000-8000-000000000002.pdf");
        assertThat(file.getFileSize()).isEqualTo(190000L);
        assertThat(file.getContentType()).isEqualTo("application/pdf");
        assertThat(file.getOrientation()).isEqualTo(Orientation.LANDSCAPE);
        assertThat(file.getPageSize()).isEqualTo(PageSize.A4);
        assertThat(file.getColor()).isEqualTo(ThemeColor.NAVY);
    }

    @Test
    @DisplayName("같은 템플릿에 방향·크기·색이 같은 파일은 두 번 들어가지 않는다")
    void rejectsDuplicateOptions() {
        assertThatThrownBy(() -> insertFile("6f1c2a9e-0000-4000-8000-000000000003.pdf", "LANDSCAPE", "A4", "BLUE"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_template_file_option");
    }

    @Test
    @DisplayName("방향·크기·색이 모두 NONE인 파일도 두 번 들어가지 않는다")
    void rejectsDuplicateNoneOptions() {
        insertFile("6f1c2a9e-0000-4000-8000-000000000004.pdf", "NONE", "NONE", "NONE");

        assertThatThrownBy(() -> insertFile("6f1c2a9e-0000-4000-8000-000000000005.pdf", "NONE", "NONE", "NONE"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_template_file_option");
    }

    @Test
    @DisplayName("같은 창고 키를 가진 파일은 두 번 들어가지 않는다")
    void rejectsDuplicateFileKey() {
        assertThatThrownBy(() -> insertFile("6f1c2a9e-0000-4000-8000-000000000001.pdf", "PORTRAIT", "A4", "BLUE"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_template_file_key");
    }

    private void insertFile(String fileKey, String orientation, String pageSize, String color) {
        String sql =
                "INSERT INTO template_file (template_id, file_key, file_size, content_type, orientation, page_size, color, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(
                sql, 1001L, fileKey, 190000L, "application/pdf", orientation, pageSize, color, "2026-12-18 00:00:00");
    }
}
