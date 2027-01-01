package dev.damda.template.infrastructure;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import dev.damda.creator.domain.QCreator;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.QTemplate;
import dev.damda.template.domain.QTemplateStat;
import dev.damda.template.domain.TemplateStatus;
import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.file.QTemplateFile;
import dev.damda.template.domain.query.TemplateDetailRow;
import dev.damda.template.domain.query.TemplateDownloadRow;
import dev.damda.template.domain.query.TemplateFileDownloadRow;
import dev.damda.template.domain.query.TemplateQueryRepository;
import dev.damda.template.domain.query.TemplateRow;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class QuerydslTemplateQueryRepository implements TemplateQueryRepository {

    private final JPAQueryFactory queryFactory;

    private static final QTemplate t = QTemplate.template;
    private static final QCreator c = QCreator.creator;
    private static final QTemplateStat s = QTemplateStat.templateStat;
    private static final QTemplateFile f = QTemplateFile.templateFile;

    @Override
    public Page<TemplateRow> findPublished(
            @Nullable Category category,
            @Nullable Format format,
            @Nullable TemplateTone tone,
            @Nullable String q,
            Pageable pageable) {
        List<TemplateRow> content = queryFactory
                .select(Projections.constructor(
                        TemplateRow.class,
                        t.id,
                        t.title,
                        t.thumbnailKey,
                        t.format,
                        t.category,
                        t.accessType,
                        s.downloadCount.coalesce(0L),
                        c.name,
                        c.official,
                        t.firstPublishedAt))
                .from(t)
                .join(c)
                .on(c.id.eq(t.creatorId))
                .leftJoin(s)
                .on(s.templateId.eq(t.id))
                .where(listConditions(category, format, tone, q))
                .orderBy(t.firstPublishedAt.desc(), t.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery =
                queryFactory.select(t.count()).from(t).where(listConditions(category, format, tone, q));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Optional<TemplateDetailRow> findPublishedById(Long id) {
        TemplateDetailRow content = queryFactory
                .select(Projections.constructor(
                        TemplateDetailRow.class,
                        t.id,
                        t.title,
                        t.thumbnailKey,
                        t.format,
                        t.category,
                        t.accessType,
                        s.downloadCount.coalesce(0L),
                        c.name,
                        c.official,
                        t.firstPublishedAt,
                        t.description,
                        t.tone))
                .from(t)
                .join(c)
                .on(c.id.eq(t.creatorId))
                .leftJoin(s)
                .on(s.templateId.eq(t.id))
                .where(t.id.eq(id), t.status.eq(TemplateStatus.PUBLISHED))
                .fetchOne();

        return Optional.ofNullable(content);
    }

    @Override
    public Optional<TemplateDownloadRow> findPublishedForDownload(Long id) {
        TemplateDownloadRow content = queryFactory
                .select(Projections.constructor(TemplateDownloadRow.class, t.format, t.accessType, t.linkUrl))
                .from(t)
                .where(t.id.eq(id), t.status.eq(TemplateStatus.PUBLISHED))
                .fetchOne();

        return Optional.ofNullable(content);
    }

    @Override
    public Optional<TemplateFileDownloadRow> findPublishedFileForDownload(Long templateId, Long fileId) {
        TemplateFileDownloadRow content = queryFactory
                .select(Projections.constructor(
                        TemplateFileDownloadRow.class, t.title, t.tone, f.fileKey, f.orientation, f.pageSize, f.color))
                .from(f)
                .join(f.template, t)
                .where(f.id.eq(fileId), t.id.eq(templateId), t.status.eq(TemplateStatus.PUBLISHED))
                .fetchOne();

        return Optional.ofNullable(content);
    }

    private @Nullable BooleanExpression categoryEq(@Nullable Category category) {
        return category != null ? t.category.eq(category) : null;
    }

    private @Nullable BooleanExpression formatEq(@Nullable Format format) {
        return format != null ? t.format.eq(format) : null;
    }

    private @Nullable BooleanExpression toneEq(@Nullable TemplateTone tone) {
        return tone != null ? t.tone.eq(tone) : null;
    }

    private @Nullable BooleanExpression titleContains(@Nullable String q) {
        return q == null || q.isBlank() ? null : t.title.contains(q.strip());
    }

    private @Nullable BooleanExpression[] listConditions(
            @Nullable Category category, @Nullable Format format, @Nullable TemplateTone tone, @Nullable String q) {
        return new BooleanExpression[] {
            t.status.eq(TemplateStatus.PUBLISHED),
            categoryEq(category),
            formatEq(format),
            toneEq(tone),
            titleContains(q)
        };
    }
}
