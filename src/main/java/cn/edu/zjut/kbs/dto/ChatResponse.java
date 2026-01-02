package cn.edu.zjut.kbs.dto;

import java.util.List;

public class ChatResponse {
    private String answer;
    private List<KnowledgeSourceResponse> sources;

    public ChatResponse() {}

    public ChatResponse(String answer, List<KnowledgeSourceResponse> sources) {
        this.answer = answer;
        this.sources = sources;
    }

    // --- 手动添加 Getter/Setter ---
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public List<KnowledgeSourceResponse> getSources() { return sources; }
    public void setSources(List<KnowledgeSourceResponse> sources) { this.sources = sources; }
}