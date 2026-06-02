package com.example.lessonai.service.impl;

import com.example.lessonai.config.LessonProperties;
import com.example.lessonai.dto.AiLessonParseRequest;
import com.example.lessonai.dto.AiLessonParseResultDTO;
import com.example.lessonai.service.AiLessonParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "lesson.ai", name = "mock", havingValue = "true", matchIfMissing = true)
/**
 * mock AI 教案解析服务。
 *
 * <p>该实现不读取文件正文，也不调用真实大模型，而是根据文件名推断标题、年级和学科，
 * 再返回固定但结构完整的教学目标、关键词和摘要。这样可以在没有 API Key 的情况下完整演示系统流程。</p>
 */
public class MockAiLessonParserService implements AiLessonParserService {

    private final LessonProperties lessonProperties;

    @Override
    /**
     * 执行 mock 解析。
     *
     * <p>先按配置 sleep 一段时间模拟真实 AI 调用耗时，然后生成解析结果。
     * 返回结果会被 LessonFileServiceImpl 保存到 lesson_parse_result 表。</p>
     */
    public AiLessonParseResultDTO parse(AiLessonParseRequest request) {
        sleepForMockDelay();
        String title = buildTitle(request.getOriginalName());
        String grade = inferGrade(request.getOriginalName());
        String subject = inferSubject(request.getOriginalName());
        return AiLessonParseResultDTO.builder()
                .title(title)
                .grade(grade)
                .subject(subject)
                .objectives(buildObjectives(subject))
                .keywords(buildKeywords(subject))
                .summary(buildSummary(grade, subject, title))
                .build();
    }

    /**
     * 根据原始文件名生成标题。
     */
    private String buildTitle(String originalName) {
        String filename = StringUtils.hasText(originalName) ? originalName : "未命名教案";
        int dotIndex = filename.lastIndexOf('.');
        String baseName = dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
        return baseName + " 教案解析";
    }

    /**
     * 从文件名推断年级。
     *
     * <p>测试文件名中包含“三年级、四年级”等关键词时，可以得到更贴近文件内容的 mock 结果。</p>
     */
    private String inferGrade(String originalName) {
        String filename = StringUtils.hasText(originalName) ? originalName : "";
        if (filename.contains("一年级")) {
            return "一年级";
        }
        if (filename.contains("二年级")) {
            return "二年级";
        }
        if (filename.contains("四年级")) {
            return "四年级";
        }
        if (filename.contains("五年级")) {
            return "五年级";
        }
        if (filename.contains("六年级")) {
            return "六年级";
        }
        return "三年级";
    }

    /**
     * 从文件名推断学科。
     */
    private String inferSubject(String originalName) {
        String filename = StringUtils.hasText(originalName) ? originalName : "";
        if (filename.contains("数学")) {
            return "数学";
        }
        if (filename.contains("科学")) {
            return "科学";
        }
        if (filename.contains("英语")) {
            return "英语";
        }
        return "语文";
    }

    /**
     * 根据学科生成教学目标。
     */
    private List<String> buildObjectives(String subject) {
        if ("数学".equals(subject)) {
            return List.of(
                    "理解本课核心概念，能用规范数学语言进行描述。",
                    "通过观察、操作和比较，提升空间观念与归纳能力。",
                    "能运用所学知识解决简单实际问题。",
                    "在合作交流中形成清晰表达和主动验证的学习习惯。"
            );
        }
        if ("科学".equals(subject)) {
            return List.of(
                    "理解本课科学现象和主要概念之间的联系。",
                    "能通过观察实验记录证据，并基于证据进行解释。",
                    "能用图示或语言表达探究过程和结论。",
                    "形成关注自然、保护资源和严谨求证的科学态度。"
            );
        }
        return List.of(
                "能正确、流利、有感情地朗读课文。",
                "理解课文主要内容，抓住关键词句体会表达效果。",
                "通过合作探究提升阅读理解和语言表达能力。",
                "联系生活经验，形成积极的学习态度。"
        );
    }

    /**
     * 根据学科生成关键词。
     */
    private List<String> buildKeywords(String subject) {
        if ("数学".equals(subject)) {
            return List.of("概念建构", "观察操作", "图形特征", "数学表达", "应用提升");
        }
        if ("科学".equals(subject)) {
            return List.of("实验探究", "观察记录", "证据解释", "模型建构", "科学态度");
        }
        return List.of("朗读", "理解", "表达", "合作探究", "语文素养");
    }

    /**
     * 根据年级、学科和标题生成较完整的 mock 摘要。
     *
     * <p>当前 mock 模式并不会真正读取 PDF/DOC/DOCX 正文，因此摘要本质上是基于文件名和学科模板生成。
     * 这样可以让演示效果更接近真实 AI 输出，但如果要根据教案正文生成摘要，需要接入文件文本提取和真实大模型。</p>
     */
    private String buildSummary(String grade, String subject, String title) {
        String cleanTitle = title.replace(" 教案解析", "");
        if ("数学".equals(subject)) {
            return cleanTitle + "面向" + grade + "数学课堂，围绕核心概念建构、直观操作、辨析练习和应用表达展开。"
                    + "教学设计注重让学生在观察、比较、交流和归纳中理解知识本质，并通过生活化任务巩固数学表达与问题解决能力。";
        }
        if ("科学".equals(subject)) {
            return cleanTitle + "面向" + grade + "科学课堂，围绕现象观察、实验探究、证据记录和模型解释组织学习。"
                    + "课堂强调从生活问题出发，引导学生通过实验发现规律、表达结论，并形成关注自然、尊重证据的科学态度。";
        }
        if ("英语".equals(subject)) {
            return cleanTitle + "面向" + grade + "英语课堂，围绕词汇理解、句型操练、情境交流和综合运用展开。"
                    + "教学设计关注听说读写的衔接，通过任务活动帮助学生在真实语境中理解语言、表达观点并提升学习兴趣。";
        }
        return cleanTitle + "面向" + grade + subject + "课堂，围绕文本朗读、内容理解、关键词句品析和迁移表达组织教学。"
                + "课堂注重引导学生在阅读中想象画面、体会表达效果，并通过交流与练笔提升语言理解、审美感受和综合表达能力。";
    }

    /**
     * 模拟 AI 解析耗时。
     *
     * <p>延迟时间来自 lesson.ai.mock-delay-ms。
     * 如果线程被中断，会恢复中断标记并抛出异常，交给业务层记录失败原因。</p>
     */
    private void sleepForMockDelay() {
        long delayMs = Math.max(0, lessonProperties.getAi().getMockDelayMs());
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("mock解析被中断", ex);
        }
    }
}
