package dev.damda.template.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@Sql("/sql/templates.sql")
public class TemplateApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("공개된 것만 최신순")
    void list_publishedOnly_newestFirst() throws Exception {
        mockMvc.perform(get("/api/v1/templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(1003, 1002, 1001)))
                .andExpect(jsonPath("$.page.totalElements").value(3));
    }

    @Test
    @DisplayName("카테고리 필터")
    void list_filterCategory() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("category", "PLANNER"))
                .andExpect(jsonPath("$.content[*].id").value(contains(1001)));
    }

    @Test
    @DisplayName("형식 필터")
    void list_filterFormat() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("format", "PPT"))
                .andExpect(jsonPath("$.content[*].id").value(contains(1003)));
    }

    @Test
    @DisplayName("제목 검색, 앞뒤 공백 무시")
    void list_searchTitle_trimmed() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("q", "  노트 "))
                .andExpect(jsonPath("$.content[*].id").value(contains(1003, 1002)));
    }

    @Test
    @DisplayName("%는 글자 그대로")
    void list_searchPercentIsLiteral() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("q", "%"))
                .andExpect(jsonPath("$.content[*].id").value(contains(1003)));
    }

    @Test
    @DisplayName("없는 카테고리는 400")
    void list_unknownCategory_400() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("category", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("상세")
    void detail_found() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creator.name").value("damda"))
                .andExpect(jsonPath("$.downloadCount").value(5))
                .andExpect(jsonPath("$.deliveryType").value("LINK"))
                .andExpect(jsonPath("$.thumbnailUrl").value(endsWith("/a.png")))
                .andExpect(jsonPath("$.firstPublishedAt").exists());
    }

    @Test
    @DisplayName("받은 수 줄·썸네일 없음")
    void detail_noStatNoThumbnail() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1002"))
                .andExpect(jsonPath("$.downloadCount").value(0))
                .andExpect(jsonPath("$.thumbnailUrl").value(nullValue()));
    }

    @Test
    @DisplayName("공개 전은 404")
    void detail_draft_404() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1004"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TEMPLATE_NOT_FOUND"));
    }

    @Test
    @DisplayName("내린 것도 404")
    void detail_unpublished_404() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1005"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TEMPLATE_NOT_FOUND"));
    }

    @Test
    @DisplayName("HEAD도 공개")
    void head_list_200() throws Exception {
        mockMvc.perform(head("/api/v1/templates")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("한 쪽은 24개")
    @Sql({"/sql/templates.sql", "/sql/templates-page.sql"})
    void list_pageSize24() throws Exception {
        mockMvc.perform(get("/api/v1/templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(24))
                .andExpect(jsonPath("$.page.totalElements").value(25))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    @DisplayName("다음 쪽에 나머지")
    @Sql({"/sql/templates.sql", "/sql/templates-page.sql"})
    void list_secondPage() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("page", "1"))
                .andExpect(jsonPath("$.content[*].id").value(contains(1001)))
                .andExpect(jsonPath("$.page.number").value(1));
    }

    @Test
    @DisplayName("검색어 100자 초과는 400")
    void list_queryTooLong_400() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("q", "가".repeat(101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("파일로 받는 템플릿의 상세에는 파일이 번호 순서로 들어 있다")
    void detail_files_inIdOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.files[*].id").value(contains(2011, 2012)))
                .andExpect(jsonPath("$.files[0].color").value("NAVY"))
                .andExpect(jsonPath("$.files[0].colorName").value("남색"))
                .andExpect(jsonPath("$.files[0].fileSize").value(262000))
                .andExpect(jsonPath("$.files[0].fileKey").doesNotExist())
                .andExpect(jsonPath("$.files[0].thumbnailUrl")
                        .value(endsWith("/7a0d5c1e-0000-4000-8000-000000000011.webp")))
                .andExpect(jsonPath("$.files[1].thumbnailUrl").value(nullValue()))
                .andExpect(jsonPath("$.tone").value(nullValue()));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("링크로 받는 템플릿의 파일 목록은 비어 있다")
    void detail_linkTemplate_noFiles() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.files").isArray())
                .andExpect(jsonPath("$.files").isEmpty())
                .andExpect(jsonPath("$.images").isArray())
                .andExpect(jsonPath("$.images").isEmpty());
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("색 이름은 템플릿의 톤을 따른다")
    void detail_colorName_followsTone() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1011"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tone").value("PASTEL"))
                .andExpect(jsonPath("$.files[0].color").value("BLUE"))
                .andExpect(jsonPath("$.files[0].colorName").value("하늘"));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("PDF로 거르면 PDF 템플릿만 나온다")
    void list_filterFormat_pdf() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("format", "PDF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(1012)));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("톤으로 걸러지고, 시각이 같으면 번호가 큰 것부터 나온다")
    void list_filterTone() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("tone", "PASTEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(1012, 1011)));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("톤을 포함한 조건이 AND로 걸러진다")
    void list_filterFormatAndTone() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("format", "PDF").param("tone", "PASTEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(1012)));

        mockMvc.perform(get("/api/v1/templates").param("format", "PPT").param("tone", "PASTEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(1011)));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("톤에 맞는 템플릿이 없으면 에러가 아니라 빈 목록이 나온다")
    void list_filterTone_empty() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("tone", "DEEP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    @DisplayName("없는 톤은 400")
    void list_unknownTone_400() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("tone", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("PDF 템플릿의 상세에는 베이지 파일이 나온다")
    void detail_pdf_beigeFile() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1012"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryType").value("FILE"))
                .andExpect(jsonPath("$.files[0].color").value("BEIGE"))
                .andExpect(jsonPath("$.files[0].colorName").value("베이지"));
    }

    @Test
    @Sql({"/sql/templates.sql", "/sql/download-files.sql"})
    @DisplayName("안쪽 그림은 보이는 순서대로 들어 있다")
    void detail_images_inSortOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates/1008"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images[*].caption").value(contains("일정", "예산")))
                .andExpect(jsonPath("$.images[0].orientation").value("NONE"))
                .andExpect(jsonPath("$.images[0].color").value("NAVY"))
                .andExpect(jsonPath("$.images[0].url").value(endsWith("/9b3e7f2a-0000-4000-8000-000000000002.webp")))
                .andExpect(jsonPath("$.images[0].imageKey").doesNotExist());
    }
}
