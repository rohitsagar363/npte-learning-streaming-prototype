package com.npte.streaming;

public class UserTopicStat {
    public String userId;
    public String topicId;
    public int attempts;
    public double totalScore;
    public int scoredCount;
    public int wrongCount;
    public int viewCount;
    public int caseCount;
    public boolean weakSignal;
    public String lastEventTs;

    public UserTopicStat() {}

    public UserTopicStat(String userId, String topicId) {
        this.userId = userId;
        this.topicId = topicId;
        this.attempts = 0;
        this.totalScore = 0.0;
        this.scoredCount = 0;
        this.wrongCount = 0;
        this.viewCount = 0;
        this.caseCount = 0;
        this.weakSignal = false;
        this.lastEventTs = null;
    }

    public double getAvgScore() {
        return scoredCount == 0 ? 0.0 : totalScore / scoredCount;
    }
}