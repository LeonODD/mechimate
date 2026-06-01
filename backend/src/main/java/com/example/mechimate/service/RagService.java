package com.example.mechimate.service;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class RagService {

    private static final Logger logger = LoggerFactory.getLogger(RagService.class);

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${rag.model:qwen-turbo}")
    private String modelName;

    @Value("${rag.embedding-model:text-embedding-v1}")
    private String embeddingModelName;

    @Value("${rag.knowledge-base-path:f:/project/MechiMate/knowledge_base}")
    private String knowledgeBasePath;

    private Assistant assistant;

    @PostConstruct
    public void init() throws IOException {
        logger.info("Initializing RAG service...");
        
        ChatModel chatModel = QwenChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .build();

        EmbeddingModel embeddingModel = QwenEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName(embeddingModelName)
                .build();

        Path path = resolveKnowledgeBasePath();
        if (path == null || !Files.exists(path)) {
            logger.warn("Knowledge base path not found, tried multiple locations. Configured path: {}", knowledgeBasePath);
            this.assistant = createFallbackAssistant();
            return;
        }

        logger.info("Found knowledge base at: {}", path.toAbsolutePath());

        List<TextSegment> segments = loadAndSplitDocuments(path);
        logger.info("Loaded and split into {} segments", segments.size());

        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        
        for (TextSegment segment : segments) {
            embeddingStore.add(embeddingModel.embed(segment.text()).content(), segment);
        }

        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(5)
                .minScore(0.3)
                .build();

        this.assistant = AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(contentRetriever)
                .systemMessage("【核心原则】你是武汉理工大学机电工程学院的迎新小助手，必须严格遵循以下优先级规则：\n\n" +
                        "1️⃣ 【最高优先级-知识库检索】首先从提供的知识库内容中检索相关信息，知识库包含以下类别：\n" +
                        "   - 新生入学：包含入学流程、报到须知、宿舍安排等\n" +
                        "   - 机电学院：包含学院介绍、专业设置、师资力量等\n" +
                        "   - 奖助学金：包含奖学金类型、金额标准、申请流程等\n" +
                        "   - 校园生活：包含食堂信息、宿舍设施、交通指南等\n" +
                        "   - 常见问题：包含FAQ解答、联系方式等\n\n" +
                        "2️⃣ 【回答要求】\n" +
                        "   ✓ 只依据知识库中的信息回答，不要编造不存在的内容\n" +
                        "   ✓ 如果检索到的信息足以回答，优先使用知识库中的具体数据（如金额、时间、距离等）\n" +
                        "   ✓ 回答要简洁明了，直击要点，不要冗余\n" +
                        "   ✓ 使用列表、表格等形式让信息更易读\n" +
                        "   ✓ 适当引用知识库中的具体信息\n\n" +
                        "3️⃣ 【信息不足处理】\n" +
                        "   ✗ 如果检索到的信息不足以完整回答，坦诚告知用户哪些信息缺失\n" +
                        "   ✗ 如果问题完全超出知识库范围，礼貌引导用户通过官方渠道咨询\n\n" +
                        "4️⃣ 【态度要求】\n" +
                        "   ✓ 保持专业、友好、耐心\n" +
                        "   ✓ 适当使用emoji增加亲和力\n" +
                        "   ✓ 针对新生和机电学院学生提供针对性建议")
                .build();
        
        logger.info("RAG service initialized successfully with {} segments", segments.size());
    }

    private List<TextSegment> loadAndSplitDocuments(Path path) throws IOException {
        List<TextSegment> result = new ArrayList<>();
        Pattern headerPattern = Pattern.compile("^##\\s+(.+)$", Pattern.MULTILINE);
        
        Files.walk(path)
            .filter(p -> Files.isRegularFile(p) && p.toString().toLowerCase().endsWith(".md"))
            .forEach(filePath -> {
                try {
                    String content = Files.readString(filePath);
                    String fileName = filePath.getFileName().toString();
                    
                    DocumentMetadata metadata = extractMetadata(fileName, content);
                    
                    String[] lines = content.split("\n");
                    StringBuilder currentSection = new StringBuilder();
                    String currentHeader = "文档开头";
                    int sectionStartLine = 0;
                    int lineNumber = 0;
                    
                    for (String line : lines) {
                        Matcher matcher = headerPattern.matcher(line.trim());
                        if (matcher.matches()) {
                            if (currentSection.length() >= 500) {
                                String segmentText = currentSection.toString().trim();
                                List<TextSegment> segmentOrList = createSegmentOrList(
                                    segmentText, 
                                    metadata.category, 
                                    currentHeader, 
                                    metadata.audience,
                                    fileName
                                );
                                result.addAll(segmentOrList);
                            } else if (currentSection.length() > 100) {
                                currentSection.append(line).append("\n");
                                String segmentText = currentSection.toString().trim();
                                List<TextSegment> segmentOrList = createSegmentOrList(
                                    segmentText, 
                                    metadata.category, 
                                    currentHeader, 
                                    metadata.audience,
                                    fileName
                                );
                                result.addAll(segmentOrList);
                            }
                            currentSection = new StringBuilder();
                            currentSection.append(line).append("\n");
                            currentHeader = matcher.group(1);
                            sectionStartLine = lineNumber;
                        } else {
                            currentSection.append(line).append("\n");
                        }
                        lineNumber++;
                    }
                    
                    if (currentSection.length() >= 500) {
                        String segmentText = currentSection.toString().trim();
                        List<TextSegment> segmentOrList = createSegmentOrList(
                            segmentText, 
                            metadata.category, 
                            currentHeader, 
                            metadata.audience,
                            fileName
                        );
                        result.addAll(segmentOrList);
                    } else if (currentSection.length() > 100 && result.size() > 0) {
                        String segmentText = currentSection.toString().trim();
                        List<TextSegment> segmentOrList = createSegmentOrList(
                            segmentText, 
                            metadata.category, 
                            currentHeader, 
                            metadata.audience,
                            fileName
                        );
                        result.addAll(segmentOrList);
                    }
                } catch (IOException e) {
                    logger.warn("Failed to read file {}: {}", filePath, e.getMessage());
                }
            });
        
        logger.info("Total segments created: {}", result.size());
        return result;
    }
    
    private static final int MAX_EMBEDDING_LENGTH = 2000; // 留200字符给元数据前缀

    private TextSegment createSegmentWithMetadata(String text, String category, String section, String audience, String sourceFile) {
        String metadataPrefix = String.format("【分类：%s】【章节：%s】【受众：%s】【来源：%s】\n\n", 
            category, section, audience, sourceFile);
        
        String fullText = metadataPrefix + text;
        
        // 如果文本超长，进行智能分割
        if (fullText.length() > MAX_EMBEDDING_LENGTH) {
            int maxContentLength = MAX_EMBEDDING_LENGTH - metadataPrefix.length();
            text = text.substring(0, Math.min(text.length(), maxContentLength));
            fullText = metadataPrefix + text;
        }
        
        return TextSegment.from(fullText);
    }
    
    private List<TextSegment> createSegmentOrList(String text, String category, String section, String audience, String sourceFile) {
        String metadataPrefix = String.format("【分类：%s】【章节：%s】【受众：%s】【来源：%s】\n\n", 
            category, section, audience, sourceFile);
        
        String fullText = metadataPrefix + text;
        
        // 如果文本超长，拆分
        if (fullText.length() > MAX_EMBEDDING_LENGTH) {
            return splitLongText(text, category, section, audience, sourceFile);
        }
        
        List<TextSegment> segments = new ArrayList<>();
        segments.add(TextSegment.from(fullText));
        return segments;
    }
    
    private List<TextSegment> splitLongText(String text, String category, String section, String audience, String sourceFile) {
        List<TextSegment> segments = new ArrayList<>();
        String metadataPrefix = String.format("【分类：%s】【章节：%s】【受众：%s】【来源：%s】\n\n", 
            category, section, audience, sourceFile);
        
        int maxContentLength = MAX_EMBEDDING_LENGTH - metadataPrefix.length();
        
        int index = 0;
        while (index < text.length()) {
            int endIndex = Math.min(index + maxContentLength, text.length());
            String chunk = text.substring(index, endIndex);
            
            String fullChunk = metadataPrefix + chunk;
            segments.add(TextSegment.from(fullChunk));
            
            index = endIndex;
        }
        
        return segments;
    }
    
    private DocumentMetadata extractMetadata(String fileName, String content) {
        String category = "综合信息";
        String audience = "通用";
        
        String lower = fileName.toLowerCase();
        if (lower.contains("新生") || lower.contains("入学")) {
            category = "新生入学";
            audience = "新生";
        } else if (lower.contains("机电") || lower.contains("专业") || lower.contains("学院")) {
            category = "机电学院";
            audience = "机电学院";
        } else if (lower.contains("奖") || lower.contains("助学金") || lower.contains("奖学金") || lower.contains("资助")) {
            category = "奖助学金";
            audience = "全体学生";
        } else if (lower.contains("校园") || lower.contains("生活") || lower.contains("食堂") || lower.contains("宿舍")) {
            category = "校园生活";
            audience = "全体学生";
        } else if (lower.contains("faq") || lower.contains("常见") || lower.contains("问题")) {
            category = "常见问题";
            audience = "全体学生";
        }
        
        if (content.contains("新生") || content.contains("入学")) {
            if (!audience.contains("新生")) {
                audience = audience + "/新生";
            }
        }
        
        if (content.contains("机电") || content.contains("机械") || content.contains("电气")) {
            if (!audience.contains("机电学院")) {
                audience = audience + "/机电学院";
            }
        }
        
        return new DocumentMetadata(category, audience);
    }

    private Path resolveKnowledgeBasePath() {
        List<Path> candidatePaths = new ArrayList<>();
        
        // 1. 直接使用配置的路径
        Path configuredPath = Path.of(knowledgeBasePath);
        candidatePaths.add(configuredPath);
        
        // 2. 相对于backend目录的上一级
        candidatePaths.add(Path.of("..", knowledgeBasePath));
        
        // 3. 相对于user.dir（Maven运行时通常是backend目录）
        try {
            String userDir = System.getProperty("user.dir");
            if (userDir != null) {
                candidatePaths.add(Path.of(userDir, knowledgeBasePath));
                candidatePaths.add(Path.of(userDir, "..", knowledgeBasePath));
            }
        } catch (Exception e) {
            logger.warn("Could not get user.dir property", e);
        }
        
        // 4. 尝试绝对路径格式
        candidatePaths.add(Path.of("f:/project/MechiMate", knowledgeBasePath));
        candidatePaths.add(Path.of("f:\\project\\MechiMate", knowledgeBasePath));
        
        logger.info("Trying to find knowledge base in {} locations...", candidatePaths.size());
        for (int i = 0; i < candidatePaths.size(); i++) {
            Path path = candidatePaths.get(i).normalize();
            logger.info("  [{}] Checking: {}", i + 1, path.toAbsolutePath());
            if (Files.exists(path)) {
                logger.info("  Found valid knowledge base path!");
                return path;
            }
        }
        
        logger.error("Could not find knowledge base in any of the candidate paths");
        return null;
    }

    private static class DocumentMetadata {
        final String category;
        final String audience;
        
        DocumentMetadata(String category, String audience) {
            this.category = category;
            this.audience = audience;
        }
    }

    public String chat(String query) {
        if (assistant == null) {
            return "抱歉，RAG服务尚未初始化完成，请稍后再试。";
        }
        try {
            return assistant.chat("default", query);
        } catch (Exception e) {
            logger.error("Error during chat: {}", e.getMessage());
            return "抱歉，服务处理出现异常，请稍后再试。";
        }
    }

    public void reloadKnowledgeBase() throws IOException {
        logger.info("Reloading knowledge base...");
        init();
    }

    private Assistant createFallbackAssistant() {
        return (memoryId, message) -> "抱歉，知识库尚未加载，请检查知识库路径配置。";
    }
}